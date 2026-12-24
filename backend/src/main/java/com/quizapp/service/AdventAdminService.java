package com.quizapp.service;

import com.quizapp.dto.AdventDto.*;
import com.quizapp.exception.ResourceNotFoundException;
import com.quizapp.model.AdventAlias;
import com.quizapp.model.AdventAnswerLink;
import com.quizapp.model.AdventChangeRequest;
import com.quizapp.model.AdventComplaint;
import com.quizapp.model.AdventDay;
import com.quizapp.model.AdventEntry;
import com.quizapp.model.AdventType;
import com.quizapp.repository.AdventAliasRepository;
import com.quizapp.repository.AdventAnswerLinkRepository;
import com.quizapp.repository.AdventChangeRequestRepository;
import com.quizapp.repository.AdventComplaintRepository;
import com.quizapp.repository.AdventDayRepository;
import com.quizapp.repository.AdventEntryRepository;
import com.quizapp.repository.AppUserRepository;
import com.quizapp.model.AppUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * The advent calendar, game master side: fill in the 24 doors ahead of time, and - once players have answered - go
 * through what they wrote. Players' answers are matched automatically (same text after ignoring case, accents and
 * punctuation); the game master fixes the rest by deciding how a spelling should be read, which is stored once for the
 * normalised text and so applies to everyone who wrote it. Points are recalculated from that every time, nothing to redo.
 */
@Service
public class AdventAdminService {

    private final AdventDayRepository dayRepository;
    private final AdventEntryRepository entryRepository;
    private final AdventAliasRepository aliasRepository;
    private final AdventClock clock;
    private final AppUserRepository userRepository;
    private final AdventComplaintRepository complaintRepository;
    private final AdventAnswerLinkRepository linkRepository;
    private final AdventChangeRequestRepository changeRequestRepository;
    static final int MAX_VALID_ANSWERS = 80;
    static final int MAX_NOTE = 300;

    private final AdventService adventService;

    public AdventAdminService(AdventDayRepository dayRepository, AdventEntryRepository entryRepository,
                              AdventAliasRepository aliasRepository, AdventClock clock, AppUserRepository userRepository,
                              AdventComplaintRepository complaintRepository, AdventAnswerLinkRepository linkRepository,
                              AdventChangeRequestRepository changeRequestRepository, AdventService adventService) {
        this.adventService = adventService;
        this.changeRequestRepository = changeRequestRepository;
        this.complaintRepository = complaintRepository;
        this.linkRepository = linkRepository;
        this.clock = clock;
        this.userRepository = userRepository;
        this.dayRepository = dayRepository;
        this.entryRepository = entryRepository;
        this.aliasRepository = aliasRepository;
    }

    private static void checkDay(int day) {
        if (day < 1 || day > AdventService.DOORS) throw new ResourceNotFoundException("Fant ikke luke " + day + ".");
    }

    // ------------------------------------------------------------------ the 24 doors

    @Transactional(readOnly = true)
    public AdminSeasonDto season() {
        return season(clock.today());
    }

    @Transactional(readOnly = true)
    AdminSeasonDto season(LocalDate today) {
        int year = AdventService.seasonYear(today);
        Map<Integer, AdventDay> days = dayRepository.findBySeasonYearOrderByDayNumberAsc(year).stream()
                .collect(Collectors.toMap(AdventDay::getDayNumber, d -> d));
        Map<Long, Long> entryCounts = days.isEmpty() ? Map.of() : entryRepository
                .findByDayIdIn(days.values().stream().map(AdventDay::getId).collect(Collectors.toList())).stream()
                .collect(Collectors.groupingBy(AdventEntry::getDayId, Collectors.counting()));
        Map<Long, Long> openComplaints = days.isEmpty() ? Map.of() : complaintRepository
                .findByDayIdIn(days.values().stream().map(AdventDay::getId).collect(Collectors.toList())).stream()
                .filter(c -> c.getStatus() == AdventComplaint.Status.OPEN)
                .collect(Collectors.groupingBy(AdventComplaint::getDayId, Collectors.counting()));
        List<AdminDayRowDto> rows = new ArrayList<>();
        for (int n = 1; n <= AdventService.DOORS; n++) {
            LocalDate date = AdventService.doorDate(year, n);
            AdventDay d = days.get(n);
            rows.add(new AdminDayRowDto(n, date, d != null && d.isReady(), d == null ? null : d.getCategory(),
                    d == null ? null : d.getType().name(), d == null ? 0 : entryCounts.getOrDefault(d.getId(), 0L),
                    d != null && d.isApproved(), date.isBefore(today), d == null ? 0 : openComplaints.getOrDefault(d.getId(), 0L)));
        }
        AdminDrawDto draw = adventService.drawWinner(year).map(this::adminDraw).orElse(null);
        return new AdminSeasonDto(year, today, rows, draw);
    }

    private AdminDrawDto adminDraw(com.quizapp.model.AdventDraw d) {
        List<String> previous = d.getPreviousWinnerIds().stream()
                .map(id -> userRepository.findById(id).map(u -> u.getName()).orElse("?")).toList();
        return userRepository.findById(d.getUserId())
                .map(u -> new AdminDrawDto(u.getName(), u.getEmail(), d.getParticipants(), previous)).orElse(null);
    }

    /** "Trekk på nytt": a new random winner, leaving out the top three and everyone drawn before. */
    @Transactional
    public AdminSeasonDto redraw() {
        LocalDate today = clock.today();
        int year = AdventService.seasonYear(today);
        if (adventService.drawWinner(year).isEmpty()) {
            throw new IllegalStateException(com.quizapp.config.RequestLang.t("Trekningen skjer når siste luke er stengt.", "The draw happens once the last door has closed."));
        }
        adventService.redrawWinner(year);
        return season(today);
    }

    @Transactional(readOnly = true)
    public AdminDayDto day(int day) {
        return day(day, clock.today());
    }

    @Transactional(readOnly = true)
    AdminDayDto day(int n, LocalDate today) {
        checkDay(n);
        int year = AdventService.seasonYear(today);
        LocalDate date = AdventService.doorDate(year, n);
        Optional<AdventDay> found = dayRepository.findBySeasonYearAndDayNumber(year, n);
        if (found.isEmpty()) {
            return new AdminDayDto(n, date, null, AdventType.NORMAL.name(), List.of(), null, 0, false, date.isBefore(today), false, List.of());
        }
        AdventDay d = found.get();
        long entries = entryRepository.countByDayId(d.getId());
        return new AdminDayDto(n, date, d.getCategory(), d.getType().name(), d.getAnswers(), d.getWildcardIndex(), entries,
                d.isApproved(), date.isBefore(today), entries > 0, d.getValidAnswers());
    }

    @Transactional
    public AdminDayDto saveDay(int day, AdminDayRequest request) {
        return saveDay(day, request, clock.today());
    }

    @Transactional
    AdminDayDto saveDay(int n, AdminDayRequest request, LocalDate today) {
        checkDay(n);
        int year = AdventService.seasonYear(today);
        AdventType type;
        try {
            type = AdventType.valueOf(request.type() == null ? "NORMAL" : request.type());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Ukjent type luke.");
        }
        String category = request.category() == null ? "" : request.category().trim();
        if (category.length() > 200) throw new IllegalArgumentException("Kategorien kan ikke være lengre enn 200 tegn.");

        List<String> answers = (request.answers() == null ? List.<String>of() : request.answers()).stream()
                .map(a -> a == null ? "" : a.replaceAll("\\s+", " ").trim())
                .filter(a -> !a.isEmpty()).collect(Collectors.toList());
        if (answers.size() > type.answersRequired()) {
            throw new IllegalArgumentException(type == AdventType.ONE_OF_FOUR
                    ? "«Én av fire»-luka har bare ett svar."
                    : "En luke har 4 svar.");
        }
        if (answers.stream().anyMatch(a -> a.length() > AdventService.MAX_ANSWER_LENGTH)) {
            throw new IllegalArgumentException("Svarene kan ikke være lengre enn " + AdventService.MAX_ANSWER_LENGTH + " tegn.");
        }
        if (answers.stream().map(AdventScoring::normalize).distinct().count() != answers.size()) {
            throw new IllegalArgumentException("Du har skrevet det samme svaret to ganger.");
        }
        // other answers that fit the category: only the upside-down door uses them
        List<String> pool = type != AdventType.OPPOSITE || request.validAnswers() == null ? List.<String>of()
                : request.validAnswers().stream().map(a -> a == null ? "" : a.replaceAll("\\s+", " ").trim())
                        .filter(a -> !a.isEmpty()).collect(Collectors.toList());
        if (pool.size() > MAX_VALID_ANSWERS) throw new IllegalArgumentException("Maks " + MAX_VALID_ANSWERS + " gyldige svar i listen.");
        if (pool.stream().anyMatch(a -> a.length() > AdventService.MAX_ANSWER_LENGTH)) {
            throw new IllegalArgumentException("Svarene kan ikke være lengre enn " + AdventService.MAX_ANSWER_LENGTH + " tegn.");
        }
        Integer wildcard = type == AdventType.WILDCARD ? request.wildcardIndex() : null;
        if (wildcard != null && (wildcard < 0 || wildcard >= answers.size())) {
            throw new IllegalArgumentException("Wildcard må være ett av svarene.");
        }

        AdventDay d = dayRepository.findBySeasonYearAndDayNumber(year, n).orElseGet(() -> {
            AdventDay fresh = new AdventDay();
            fresh.setSeasonYear(year);
            fresh.setDayNumber(n);
            return fresh;
        });
        boolean hasEntries = d.getId() != null && entryRepository.countByDayId(d.getId()) > 0;
        boolean rulesChanged = d.getType() != type || !d.getAnswers().equals(answers) || !Objects.equals(d.getWildcardIndex(), wildcard);
        if (hasEntries && rulesChanged) {
            throw new IllegalStateException("Spillere har allerede svart på denne luka - type og svar kan ikke endres. "
                    + "Bruk gjennomgangen for å rette hvordan et svar leses.");
        }
        d.setCategory(category);
        d.setType(type);
        d.setAnswers(answers);
        d.setWildcardIndex(wildcard);
        // the list of other valid answers is a kind of correction, so it can still be changed once players have answered
        d.setValidAnswers(pool);
        dayRepository.save(d);
        return day(n, today);
    }

    // ------------------------------------------------------------------ going through the answers

    @Transactional(readOnly = true)
    public ReviewDto review(int day) {
        return review(day, clock.today());
    }

    @Transactional(readOnly = true)
    ReviewDto review(int n, LocalDate today) {
        checkDay(n);
        int year = AdventService.seasonYear(today);
        AdventDay d = dayRepository.findBySeasonYearAndDayNumber(year, n)
                .orElseThrow(() -> new ResourceNotFoundException("Denne luka er ikke fylt ut ennå."));
        boolean closed = AdventService.doorDate(year, n).isBefore(today);
        List<AdventEntry> entries = entryRepository.findByDayId(d.getId());
        Map<String, Integer> corrections = corrections(d.getId());
        List<String> hidden = d.getAnswers();
        List<String> pool = d.getValidAnswers();

        Map<String, Map<String, Integer>> spellings = new HashMap<>();
        Map<String, Integer> counts = new HashMap<>();
        for (AdventEntry e : entries) {
            Set<String> seen = new HashSet<>();
            for (String raw : e.getAnswers()) {
                String norm = AdventScoring.normalize(raw);
                if (norm.isEmpty() || !seen.add(norm)) continue;
                counts.merge(norm, 1, Integer::sum);
                spellings.computeIfAbsent(norm, k -> new HashMap<>()).merge(raw.trim(), 1, Integer::sum);
            }
        }
        List<ReviewAnswerDto> items = counts.entrySet().stream()
                .map(c -> {
                    String shown = spellings.get(c.getKey()).entrySet().stream()
                            .max(Map.Entry.<String, Integer>comparingByValue().thenComparing(Map.Entry.comparingByKey()))
                            .orElseThrow().getKey();
                    return new ReviewAnswerDto(shown, c.getKey(), c.getValue(),
                            AdventScoring.matchIndex(shown, hidden, corrections),
                            AdventScoring.fits(shown, hidden, pool, corrections), corrections.get(c.getKey()), null, null, false);
                })
                .sorted(Comparator.comparingInt(ReviewAnswerDto::count).reversed().thenComparing(ReviewAnswerDto::normalized))
                .collect(Collectors.toList());
        Map<String, String> links = new HashMap<>();
        linkRepository.findByDayId(d.getId()).forEach(l -> links.put(l.getNormalizedText(), l.getLeader()));
        items = grouped(items, hidden, links);
        AdventScoring.DayResult result = d.isReady() ? AdventScoring.DayResult.compute(d, entries, corrections) : null;
        int gm = result != null ? result.gamemasterPoints : 0;
        return new ReviewDto(n, d.getCategory(), d.getType().name(), hidden, entries.size(), d.isApproved(), closed, gm, items,
                players(entries, result, d.getType()), complaints(d.getId()));
    }

    static List<ReviewAnswerDto> grouped(List<ReviewAnswerDto> items, List<String> hidden) {
        return grouped(items, hidden, Map.of());
    }

    /**
     * Puts spellings of the same answer together, so the game master can judge "Dæhlie", "Bjørn Dæhlie" and "Bjørn Dæhli"
     * in one go. Answers counted as the same hidden answer always share a group ("Gygrid" once it counts as Hagrid).
     * Otherwise answers already counted as a hit lead (then the most common): each other answer joins the one leader it
     * looks like - never one counted as a different hidden answer, and not at all when it looks like two leaders ("United"
     * next to both "Manchester United" and "Newcastle United" stays on its own). links: the game master's own grouping
     * (text -> the answer whose group it joins, itself = on its own), which beats all of that.
     */
    static List<ReviewAnswerDto> grouped(List<ReviewAnswerDto> items, List<String> hidden, Map<String, String> links) {
        Set<String> present = items.stream().map(ReviewAnswerDto::normalized).collect(Collectors.toSet());
        List<ReviewAnswerDto> order = new ArrayList<>(items);
        // hits first, the game master's own spelling ahead of the other spellings of it, then the most common
        Set<String> theirs = hidden.stream().map(AdventScoring::normalize).collect(Collectors.toSet());
        order.sort(Comparator.comparing((ReviewAnswerDto a) -> a.matchedIndex() < 0)
                .thenComparing(a -> !theirs.contains(a.normalized()))
                .thenComparing(Comparator.comparingInt(ReviewAnswerDto::count).reversed())
                .thenComparing(ReviewAnswerDto::normalized));
        List<ReviewAnswerDto> leaders = new ArrayList<>();
        Map<String, String> groupOf = new HashMap<>();
        for (ReviewAnswerDto a : order) {
            if (links.containsKey(a.normalized()) && present.contains(links.get(a.normalized()))) continue; // placed by hand below
            Optional<ReviewAnswerDto> same = a.matchedIndex() < 0 ? Optional.empty()
                    : leaders.stream().filter(l -> l.matchedIndex() == a.matchedIndex()).findFirst();
            List<ReviewAnswerDto> like = same.map(List::of).orElseGet(() -> leaders.stream()
                    .filter(l -> a.matchedIndex() < 0 || l.matchedIndex() == a.matchedIndex())
                    .filter(l -> AnswerText.likelySame(a.normalized(), l.normalized()))
                    .collect(Collectors.toList()));
            if (like.size() == 1) {
                groupOf.put(a.normalized(), like.get(0).normalized());
            } else {
                leaders.add(a);
                groupOf.put(a.normalized(), a.normalized());
            }
        }
        // the hand-placed ones: follow the chain to an answer that was grouped automatically (or stands on its own)
        Set<String> manual = new HashSet<>();
        for (ReviewAnswerDto a : items) {
            String target = links.get(a.normalized());
            if (target == null || !present.contains(target)) continue;
            manual.add(a.normalized());
            String at = target;
            for (int hops = 0; hops < 20 && !groupOf.containsKey(at); hops++) {
                String next = links.get(at);
                if (next == null || next.equals(at) || !present.contains(next)) break;
                at = next;
            }
            groupOf.put(a.normalized(), groupOf.getOrDefault(at, at));
        }
        return items.stream().map(a -> {
            Integer looksLike = null;
            if (a.matchedIndex() < 0) {
                List<Integer> near = new ArrayList<>();
                for (int i = 0; i < hidden.size(); i++) if (AnswerText.likelySame(a.normalized(), hidden.get(i))) near.add(i);
                if (near.size() == 1) looksLike = near.get(0);
            }
            return new ReviewAnswerDto(a.text(), a.normalized(), a.count(), a.matchedIndex(), a.fits(), a.decision(),
                    groupOf.get(a.normalized()), looksLike, manual.contains(a.normalized()));
        }).collect(Collectors.toList());
    }

    /** The game master moves an answer into another answer's group, onto its own, or back to the automatic grouping. */
    @Transactional
    public ReviewDto group(int day, GroupRequest request) {
        return group(day, request, clock.today());
    }

    @Transactional
    ReviewDto group(int n, GroupRequest request, LocalDate today) {
        checkDay(n);
        int year = AdventService.seasonYear(today);
        AdventDay d = dayRepository.findBySeasonYearAndDayNumber(year, n)
                .orElseThrow(() -> new ResourceNotFoundException("Denne luka er ikke fylt ut ennå."));
        String norm = AdventScoring.normalize(request.text());
        if (norm.isEmpty()) throw new IllegalArgumentException("Mangler svaret.");
        Optional<AdventAnswerLink> existing = linkRepository.findByDayIdAndNormalizedText(d.getId(), norm);
        if (request.groupWith() == null) {
            existing.ifPresent(linkRepository::delete);
        } else {
            String leader = AdventScoring.normalize(request.groupWith());
            if (leader.isEmpty()) throw new IllegalArgumentException("Mangler svaret det skal samles med.");
            // never a loop: joining a group that (through the game master's links) already hangs under this answer
            Map<String, String> links = new HashMap<>();
            linkRepository.findByDayId(d.getId()).forEach(l -> links.put(l.getNormalizedText(), l.getLeader()));
            String at = leader;
            for (int hops = 0; hops < 50 && !at.equals(norm); hops++) {
                String next = links.get(at);
                if (next == null || next.equals(at)) break;
                at = next;
            }
            if (at.equals(norm) && !leader.equals(norm)) {
                throw new IllegalArgumentException("«" + request.groupWith() + "» er allerede samlet under dette svaret.");
            }
            AdventAnswerLink link = existing.orElseGet(AdventAnswerLink::new);
            link.setDayId(d.getId());
            link.setNormalizedText(norm);
            link.setLeader(leader);
            linkRepository.save(link);
        }
        return review(n, today);
    }

    // ------------------------------------------------------------------ requests to change sent-in answers

    @Transactional(readOnly = true)
    public List<AdminChangeRequestDto> changeRequests() {
        return changeRequests(clock.today());
    }

    /**
     * This season's requests to change sent-in answers: the ones still waiting on a door that is open first, then the
     * rest, newest first. Each comes with what the player sent in, so the game master can see what they'd be changing.
     */
    @Transactional(readOnly = true)
    List<AdminChangeRequestDto> changeRequests(LocalDate today) {
        int year = AdventService.seasonYear(today);
        Map<Long, AdventDay> days = dayRepository.findBySeasonYearOrderByDayNumberAsc(year).stream()
                .collect(Collectors.toMap(AdventDay::getId, d -> d));
        if (days.isEmpty()) return List.of();
        List<AdventChangeRequest> all = changeRequestRepository.findByDayIdIn(days.keySet());
        if (all.isEmpty()) return List.of();
        Map<String, AdventEntry> entries = entryRepository.findByDayIdIn(days.keySet()).stream()
                .collect(Collectors.toMap(e -> e.getDayId() + ":" + e.getUserId(), e -> e, (a, b) -> a));
        Map<Long, String> names = userRepository.findAllById(all.stream().map(AdventChangeRequest::getUserId).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(AppUser::getId, this::displayName));
        return all.stream().map(c -> {
                    AdventDay d = days.get(c.getDayId());
                    AdventEntry e = entries.get(c.getDayId() + ":" + c.getUserId());
                    boolean open = AdventService.doorDate(year, d.getDayNumber()).equals(today);
                    return new AdminChangeRequestDto(c.getId(), d.getDayNumber(), d.getCategory(), names.getOrDefault(c.getUserId(), "?"),
                            e == null ? List.of() : e.getAnswers(), e != null && e.isRisky(), e != null && e.isJokerUsed(),
                            c.getReason(), c.getStatus().name(), c.isUsed(), c.getAdminNote(), open, c.getCreatedAt());
                })
                .sorted(Comparator.comparing((AdminChangeRequestDto r) -> !("OPEN".equals(r.status()) && r.doorOpen()))
                        .thenComparing(AdminChangeRequestDto::createdAt, Comparator.reverseOrder()))
                .collect(Collectors.toList());
    }

    @Transactional
    public List<AdminChangeRequestDto> decideChange(long id, boolean accept, String note) {
        return decideChange(id, accept, note, clock.today());
    }

    /** Yes lets the player send the door in once more (while it is open); no sends the note back. */
    @Transactional
    List<AdminChangeRequestDto> decideChange(long id, boolean accept, String note, LocalDate today) {
        AdventChangeRequest c = changeRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fant ikke søknaden."));
        if (c.getStatus() != AdventChangeRequest.Status.OPEN) throw new IllegalStateException("Søknaden er allerede besvart.");
        AdventDay d = dayRepository.findById(c.getDayId()).orElseThrow(() -> new ResourceNotFoundException("Fant ikke luka."));
        if (accept && !AdventService.doorDate(d.getSeasonYear(), d.getDayNumber()).equals(today)) {
            throw new IllegalStateException("Luka er stengt - spilleren kan ikke endre svarene lenger.");
        }
        String clean = note == null ? "" : note.replaceAll("\\s+", " ").trim();
        if (clean.length() > 300) throw new IllegalArgumentException("Meldingen kan ikke være lengre enn 300 tegn.");
        c.setStatus(accept ? AdventChangeRequest.Status.ACCEPTED : AdventChangeRequest.Status.REJECTED);
        c.setAdminNote(clean.isEmpty() ? null : clean);
        c.setResolvedAt(java.time.Instant.now());
        changeRequestRepository.save(c);
        return changeRequests(today);
    }

    private String displayName(AppUser u) {
        return u.getName() != null && !u.getName().isBlank() ? u.getName() : u.getEmail();
    }

    // The players' complaints on this door: open ones first (oldest first), then the answered ones.
    private List<AdminComplaintDto> complaints(Long dayId) {
        List<AdventComplaint> all = complaintRepository.findByDayId(dayId);
        Map<Long, String> names = userRepository.findAllById(all.stream().map(AdventComplaint::getUserId).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(AppUser::getId, this::displayName));
        return all.stream()
                .sorted(Comparator.comparing((AdventComplaint c) -> c.getStatus() != AdventComplaint.Status.OPEN)
                        .thenComparing(AdventComplaint::getCreatedAt))
                .map(c -> new AdminComplaintDto(c.getId(), names.getOrDefault(c.getUserId(), "?"), c.getText(), c.getNormalizedText(),
                        c.getSuggestedIndex(), c.getComment(), c.getStatus().name(), c.getAdminNote(), c.getCreatedAt()))
                .collect(Collectors.toList());
    }

    // Who answered what, earliest first - the per-answer list above says how each spelling is read, this says by whom.
    private List<ReviewPlayerDto> players(List<AdventEntry> entries, AdventScoring.DayResult result, AdventType type) {
        Map<Long, String> names = userRepository.findAllById(entries.stream().map(AdventEntry::getUserId).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(AppUser::getId, this::displayName));
        return entries.stream()
                .sorted(Comparator.comparing(AdventEntry::getSubmittedAt, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(e -> {
                    AdventScoring.EntryResult er = result == null ? null : result.byUser.get(e.getUserId());
                    List<Integer> matches = er == null ? e.getAnswers().stream().map(a -> -1).collect(Collectors.toList())
                            : Arrays.stream(er.answerMatches()).boxed().collect(Collectors.toList());
                    List<Boolean> fits = null;
                    if (er != null && er.answerFits() != null && type == AdventType.OPPOSITE) {
                        fits = new ArrayList<>();
                        for (boolean f : er.answerFits()) fits.add(f);
                    }
                    return new ReviewPlayerDto(names.getOrDefault(e.getUserId(), "?"), e.getSubmittedAt(), e.getAnswers(), matches,
                            fits, e.isRisky(), e.isJokerUsed(), er == null ? 0 : er.points());
                })
                .collect(Collectors.toList());
    }

    /** Read this text as hidden answer answerIndex, as no match (-1), or - null - the automatic way again. */
    @Transactional
    public ReviewDto decide(int day, DecisionRequest request) {
        return decide(day, request, clock.today());
    }

    @Transactional
    ReviewDto decide(int n, DecisionRequest request, LocalDate today) {
        checkDay(n);
        int year = AdventService.seasonYear(today);
        AdventDay d = dayRepository.findBySeasonYearAndDayNumber(year, n)
                .orElseThrow(() -> new ResourceNotFoundException("Denne luka er ikke fylt ut ennå."));
        applyDecision(d, request);
        return review(n, today);
    }

    private void applyDecision(AdventDay d, DecisionRequest request) {
        String norm = AdventScoring.normalize(request.text());
        if (norm.isEmpty()) throw new IllegalArgumentException("Mangler svaret.");
        Optional<AdventAlias> existing = aliasRepository.findByDayIdAndNormalizedText(d.getId(), norm);
        if (request.answerIndex() == null) {
            existing.ifPresent(aliasRepository::delete);
        } else {
            int idx = request.answerIndex();
            if (idx < AdventScoring.FITS_CATEGORY || idx >= d.getAnswers().size()) throw new IllegalArgumentException("Ugyldig svar å knytte til.");
            if (idx == AdventScoring.FITS_CATEGORY && d.getType() != AdventType.OPPOSITE) {
                throw new IllegalArgumentException("Dette valget finnes bare på opp-ned-luker.");
            }
            AdventAlias alias = existing.orElseGet(AdventAlias::new);
            alias.setDayId(d.getId());
            alias.setNormalizedText(norm);
            alias.setAnswerIndex(idx);
            aliasRepository.save(alias);
        }
        acceptSettled(d, norm);
    }

    /** Complaints about a spelling that now counts are answered: the player got what they asked for. */
    private void acceptSettled(AdventDay d, String norm) {
        List<AdventComplaint> open = complaintRepository.findByDayIdAndNormalizedTextAndStatus(d.getId(), norm, AdventComplaint.Status.OPEN);
        if (open.isEmpty()) return;
        Map<String, Integer> corrections = corrections(d.getId());
        boolean counts = d.getType() == AdventType.OPPOSITE
                ? AdventScoring.matchIndex(norm, d.getAnswers(), corrections) < 0
                        && AdventScoring.fits(norm, d.getAnswers(), d.getValidAnswers(), corrections)
                : AdventScoring.matchIndex(norm, d.getAnswers(), corrections) >= 0;
        if (!counts) return;
        open.forEach(c -> resolve(c, AdventComplaint.Status.ACCEPTED, null));
        complaintRepository.saveAll(open);
    }

    private static void resolve(AdventComplaint c, AdventComplaint.Status status, String note) {
        c.setStatus(status);
        c.setAdminNote(note);
        c.setResolvedAt(java.time.Instant.now());
    }

    // ------------------------------------------------------------------ complaints

    private AdventComplaint complaint(long id) {
        return complaintRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Fant ikke klagen."));
    }

    /**
     * Agrees with a complaint: the spelling is read as answerIndex (or what the player suggested) for everyone who wrote
     * it, and every open complaint about it is accepted.
     */
    @Transactional
    public ReviewDto acceptComplaint(long id, Integer answerIndex) {
        return acceptComplaint(id, answerIndex, clock.today());
    }

    @Transactional
    ReviewDto acceptComplaint(long id, Integer answerIndex, LocalDate today) {
        AdventComplaint c = complaint(id);
        AdventDay d = dayRepository.findById(c.getDayId()).orElseThrow(() -> new ResourceNotFoundException("Fant ikke luka."));
        Integer idx = answerIndex != null ? answerIndex : c.getSuggestedIndex();
        if (idx == null || idx == AdventScoring.NOT_A_MATCH) throw new IllegalArgumentException("Velg hva svaret skal telle som.");
        applyDecision(d, new DecisionRequest(c.getText(), idx));
        return review(d.getDayNumber(), today);
    }

    /** Turns down every open complaint about the same spelling, with a short note the players see. */
    @Transactional
    public ReviewDto rejectComplaint(long id, String note) {
        return rejectComplaint(id, note, clock.today());
    }

    @Transactional
    ReviewDto rejectComplaint(long id, String note, LocalDate today) {
        AdventComplaint c = complaint(id);
        String clean = note == null ? "" : note.replaceAll("\\s+", " ").trim();
        if (clean.length() > MAX_NOTE) throw new IllegalArgumentException("Begrunnelsen kan ikke være lengre enn " + MAX_NOTE + " tegn.");
        List<AdventComplaint> same = new ArrayList<>(complaintRepository
                .findByDayIdAndNormalizedTextAndStatus(c.getDayId(), c.getNormalizedText(), AdventComplaint.Status.OPEN));
        if (same.stream().noneMatch(x -> x.getId().equals(c.getId()))) same.add(c);
        same.forEach(x -> resolve(x, AdventComplaint.Status.REJECTED, clean.isEmpty() ? null : clean));
        complaintRepository.saveAll(same);
        AdventDay d = dayRepository.findById(c.getDayId()).orElseThrow(() -> new ResourceNotFoundException("Fant ikke luka."));
        return review(d.getDayNumber(), today);
    }

    /** Opens a complaint again (an answer given by mistake). */
    @Transactional
    public ReviewDto reopenComplaint(long id) {
        return reopenComplaint(id, clock.today());
    }

    @Transactional
    ReviewDto reopenComplaint(long id, LocalDate today) {
        AdventComplaint c = complaint(id);
        c.setStatus(AdventComplaint.Status.OPEN);
        c.setAdminNote(null);
        c.setResolvedAt(null);
        complaintRepository.save(c);
        AdventDay d = dayRepository.findById(c.getDayId()).orElseThrow(() -> new ResourceNotFoundException("Fant ikke luka."));
        return review(d.getDayNumber(), today);
    }

    /** Marks the door as gone through - players stop seeing its results as preliminary. */
    @Transactional
    public ReviewDto approve(int day, boolean approved) {
        return approve(day, approved, clock.today());
    }

    @Transactional
    ReviewDto approve(int n, boolean approved, LocalDate today) {
        checkDay(n);
        AdventDay d = dayRepository.findBySeasonYearAndDayNumber(AdventService.seasonYear(today), n)
                .orElseThrow(() -> new ResourceNotFoundException("Denne luka er ikke fylt ut ennå."));
        d.setApproved(approved);
        dayRepository.save(d);
        return review(n, today);
    }

    // ------------------------------------------------------------------ test mode

    /** Whether a pretend date is on, and whether the test data may be wiped (only while the real season hasn't started). */
    @Transactional(readOnly = true)
    public TestModeDto testMode() {
        return testMode(clock.realToday());
    }

    TestModeDto testMode(LocalDate realToday) {
        LocalDate date = clock.simulatedDate();
        return new TestModeDto(date != null, date, clock.simulatedUntil(), realToday, canReset(realToday));
    }

    private static boolean canReset(LocalDate realToday) {
        return realToday.isBefore(AdventService.doorDate(AdventService.seasonYear(realToday), 1));
    }

    /** Pretend it is this date for the next few hours (null = back to the real date). Everyone sees the calendar on it. */
    public TestModeDto setTestDate(LocalDate date) {
        return setTestDate(date, clock.realToday());
    }

    TestModeDto setTestDate(LocalDate date, LocalDate realToday) {
        if (date == null) {
            clock.clear();
        } else {
            int year = AdventService.seasonYear(realToday);
            if (date.isBefore(LocalDate.of(year, 11, 1)) || date.isAfter(LocalDate.of(year + 1, 1, 31))) {
                throw new IllegalArgumentException("Velg en dato mellom 1. november og 31. januar.");
            }
            clock.simulate(date);
        }
        return testMode(realToday);
    }

    /**
     * Wipes everything players did on this season's doors (entries, the game master's corrections, "gjennomgått" marks) so
     * a test run leaves nothing behind. The doors themselves stay. Only allowed before the season really starts - never
     * once real players have answered.
     */
    @Transactional
    public TestModeDto resetTestData() {
        return resetTestData(clock.realToday());
    }

    @Transactional
    TestModeDto resetTestData(LocalDate realToday) {
        if (!canReset(realToday)) throw new IllegalStateException("Testdata kan bare nullstilles før julekalenderen har startet.");
        List<AdventDay> days = dayRepository.findBySeasonYearOrderByDayNumberAsc(AdventService.seasonYear(realToday));
        List<Long> ids = days.stream().map(AdventDay::getId).collect(Collectors.toList());
        if (!ids.isEmpty()) {
            entryRepository.deleteByDayIdIn(ids);
            aliasRepository.deleteByDayIdIn(ids);
            linkRepository.deleteByDayIdIn(ids);
            complaintRepository.deleteByDayIdIn(ids);
            changeRequestRepository.deleteByDayIdIn(ids);
            days.forEach(d -> d.setApproved(false));
            dayRepository.saveAll(days);
        }
        return testMode(realToday);
    }

    private Map<String, Integer> corrections(Long dayId) {
        Map<String, Integer> out = new HashMap<>();
        aliasRepository.findByDayId(dayId).forEach(a -> out.put(a.getNormalizedText(), a.getAnswerIndex()));
        return out;
    }
}
