package com.quizapp.service;

import com.quizapp.config.RequestLang;
import com.quizapp.dto.WeeklyGridPlanDto;
import com.quizapp.exception.ResourceNotFoundException;
import com.quizapp.model.Lineup;
import com.quizapp.model.WeeklyLineupSlot;
import com.quizapp.repository.LineupAttemptRepository;
import com.quizapp.repository.LineupRepository;
import com.quizapp.repository.LineupSummaryProjection;
import com.quizapp.repository.WeeklyGridSlotRepository;
import com.quizapp.repository.WeeklyLineupSlotRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * "Ukens Starting XI": the same weekly planning as Ukens grid (WeeklyGridScheduleService - see there for the whole
 * story), for Starting XI boards. Boards are made without a date, into a pool; each week gets one drawn at random
 * (WeeklyLineupSlot), preferring boards that have never run, then the fewest uses and longest ago. An admin can keep
 * the draw, re-draw it or pick a specific board for the next two weeks, until a week starts or is played.
 *
 * The week arithmetic, the ranking of the random pick, the attempt-to-week mapping and the plan DTO are shared with
 * the grid version; what's here is only what has to talk to the Starting XI tables.
 */
@Service
public class WeeklyLineupScheduleService {

    private static final Logger log = LoggerFactory.getLogger(WeeklyLineupScheduleService.class);

    static final int PLAN_WEEKS = WeeklyGridScheduleService.PLAN_WEEKS;
    static final int HISTORY_WEEKS = WeeklyGridScheduleService.HISTORY_WEEKS;
    static final int POOL_SEARCH_LIMIT = WeeklyGridScheduleService.POOL_SEARCH_LIMIT;

    private final WeeklyLineupSlotRepository slotRepository;
    private final LineupRepository lineupRepository;
    private final LineupAttemptRepository attemptRepository;
    private final TransactionTemplate newTransaction;

    public WeeklyLineupScheduleService(WeeklyLineupSlotRepository slotRepository, LineupRepository lineupRepository,
                                       LineupAttemptRepository attemptRepository,
                                       PlatformTransactionManager transactionManager) {
        this.slotRepository = slotRepository;
        this.lineupRepository = lineupRepository;
        this.attemptRepository = attemptRepository;
        this.newTransaction = new TransactionTemplate(transactionManager);
        this.newTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    private static LocalDate weekStart(LocalDate date) {
        return WeeklyGridScheduleService.weekStart(date);
    }

    private static LocalDate currentWeek() {
        return WeeklyGridScheduleService.currentWeek();
    }

    /** The week's slot if it has one; never draws. */
    @Transactional(readOnly = true)
    public Optional<WeeklyLineupSlot> find(LocalDate anyDayInWeek) {
        return slotRepository.findByWeekStartDate(weekStart(anyDayInWeek));
    }

    /**
     * The week's slot, drawing a board for it first if it has none. Empty only when there's no board to draw.
     * Race-safe the same way as WeeklyGridScheduleService#ensure: the draw runs in its own transaction and the
     * unique constraint on the week lets only one insert through; the loser reads the winner's row.
     */
    public Optional<WeeklyLineupSlot> ensure(LocalDate anyDayInWeek) {
        LocalDate week = weekStart(anyDayInWeek);
        Optional<WeeklyLineupSlot> existing = slotRepository.findByWeekStartDate(week);
        if (existing.isPresent()) return existing;
        try {
            newTransaction.executeWithoutResult(status -> {
                if (slotRepository.findByWeekStartDate(week).isPresent()) return;
                pickRandom(week, null).ifPresent(id -> slotRepository.saveAndFlush(
                        new WeeklyLineupSlot(week, lineupRepository.getReferenceById(id), false, Instant.now())));
            });
        } catch (DataIntegrityViolationException raced) {
            log.debug("Weekly Starting XI for {} was drawn by a concurrent request - using that one", week);
        }
        return slotRepository.findByWeekStartDate(week);
    }

    /** Nightly: make sure this week and next already have their board. */
    @Scheduled(cron = "0 6 0 * * *")
    public void drawUpcoming() {
        try {
            ensure(currentWeek());
            ensure(currentWeek().plusWeeks(1));
        } catch (RuntimeException e) {
            log.warn("Could not draw upcoming weekly Starting XI boards: {}", e.getMessage());
        }
    }

    // ------------------------------------------------------------------ locking

    /** Null when the week can still be changed, otherwise why not (WeeklyGridScheduleService.LOCK_*). */
    public String lockReason(WeeklyLineupSlot slot) {
        if (!slot.getWeekStartDate().isAfter(LocalDate.now())) return WeeklyGridScheduleService.LOCK_STARTED;
        if (attemptRepository.existsByLineup_IdAndCreatedAtGreaterThanEqual(slot.getLineup().getId(), slot.getAssignedAt())) {
            return WeeklyGridScheduleService.LOCK_PLAYED;
        }
        return null;
    }

    public boolean isLocked(WeeklyLineupSlot slot) {
        return lockReason(slot) != null;
    }

    private WeeklyLineupSlot requireOpen(LocalDate anyDayInWeek) {
        LocalDate week = weekStart(anyDayInWeek);
        if (!week.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(RequestLang.t(
                    "Uken har allerede startet, så brettet kan ikke byttes.",
                    "That week has already started, so its board can't be changed."));
        }
        WeeklyLineupSlot slot = ensure(week).orElseThrow(() -> new IllegalArgumentException(RequestLang.t(
                "Det finnes ingen Starting XI-brett å velge mellom.", "There are no Starting XI boards to choose from.")));
        if (WeeklyGridScheduleService.LOCK_PLAYED.equals(lockReason(slot))) {
            throw new IllegalArgumentException(RequestLang.t(
                    "Noen har allerede spilt dette brettet, så uken er låst.",
                    "Someone has already played this board, so the week is locked."));
        }
        return slot;
    }

    // ------------------------------------------------------------------ admin changes
    // As for grids, these return nothing: the controller reads plan() afterwards, once the change is committed.

    /** Re-draws an upcoming week at random (never the board it has now). */
    @Transactional
    public void reroll(LocalDate week) {
        WeeklyLineupSlot slot = requireOpen(week);
        Long newId = pickRandom(slot.getWeekStartDate(), slot.getLineup().getId())
                .orElseThrow(() -> new IllegalArgumentException(RequestLang.t(
                        "Fant ingen andre brett å bytte til.", "Couldn't find another board to switch to.")));
        assign(slot, lineupRepository.getReferenceById(newId), false);
    }

    /**
     * Puts a specific board in an upcoming week. One already lined up for another open week is moved here: the two
     * weeks swap within the planning window, a week further ahead is freed and drawn again when it comes up.
     */
    @Transactional
    public void choose(LocalDate week, Long lineupId) {
        if (lineupId == null) {
            throw new IllegalArgumentException(RequestLang.t("Velg et brett.", "Choose a board."));
        }
        WeeklyLineupSlot slot = requireOpen(week);
        Lineup lineup = lineupRepository.findById(lineupId).orElseThrow(() -> new ResourceNotFoundException(
                RequestLang.t("Fant ikke Starting XI-brett med id " + lineupId, "Starting XI board " + lineupId + " not found")));
        if (lineup.getEntries().isEmpty()) {
            throw new IllegalArgumentException(RequestLang.t(
                    "Det brettet har ingen spillere ennå.", "That board has no players yet."));
        }
        if (lineup.getId().equals(slot.getLineup().getId())) {
            slot.setManual(true);
            slotRepository.save(slot);
            return;
        }
        LocalDate current = currentWeek();
        Optional<WeeklyLineupSlot> elsewhere = slotRepository.findByLineup_Id(lineupId).stream()
                .filter(s -> !s.getWeekStartDate().isBefore(current) && !s.getId().equals(slot.getId()))
                .findFirst();
        if (elsewhere.isPresent()) {
            WeeklyLineupSlot other = elsewhere.get();
            if (isLocked(other)) {
                String when = WeeklyGridScheduleService.formatWeek(other.getWeekStartDate());
                throw new IllegalArgumentException(RequestLang.t(
                        "Det brettet er Ukens Starting XI i uke " + when + ", som er låst.",
                        "That board is the Weekly Starting XI for week " + when + ", which is locked."));
            }
            if (other.getWeekStartDate().isAfter(current.plusWeeks(PLAN_WEEKS - 1))) {
                slotRepository.delete(other);
            } else {
                Lineup displaced = slot.getLineup();
                // Swap: this week gets the chosen board, the other week this week's old one.
                assign(slot, lineup, true);
                assign(other, displaced, true);
                return;
            }
        }
        assign(slot, lineup, true);
    }

    /** Confirms the drawn board - it stays as it is, but shows as checked by an admin. */
    @Transactional
    public void keep(LocalDate week) {
        WeeklyLineupSlot slot = ensure(week).orElseThrow(() -> new IllegalArgumentException(RequestLang.t(
                "Det finnes ingen Starting XI-brett å velge mellom.", "There are no Starting XI boards to choose from.")));
        slot.setManual(true);
        slotRepository.save(slot);
    }

    private void assign(WeeklyLineupSlot slot, Lineup lineup, boolean manual) {
        slot.setLineup(lineup);
        slot.setManual(manual);
        slot.setAssignedAt(Instant.now());
        slotRepository.save(slot);
    }

    // ------------------------------------------------------------------ the random pick

    /**
     * A board for the given week, ranked exactly like a grid (WeeklyGridScheduleService#shortlist). Skips boards
     * with no players, retired boards ("ikke i Battle" - an outdated copy) and boards already lined up for the
     * current or another upcoming week - unless that leaves nothing.
     */
    Optional<Long> pickRandom(LocalDate week, Long excludeId) {
        LocalDate current = currentWeek();
        List<LineupSummaryProjection> all = lineupRepository.findAllSummaries().stream()
                .filter(l -> l.getEntryCount() != null && l.getEntryCount() > 0)
                .filter(l -> !l.getId().equals(excludeId))
                .collect(Collectors.toList());
        if (all.isEmpty()) return Optional.empty();

        Map<Long, List<LocalDate>> uses = slotRepository.findAllUses().stream()
                .filter(u -> !u.getWeekStartDate().equals(week))
                .collect(Collectors.groupingBy(WeeklyGridSlotRepository.SlotUse::getGridId,
                        Collectors.mapping(WeeklyGridSlotRepository.SlotUse::getWeekStartDate, Collectors.toList())));
        Set<Long> linedUp = uses.entrySet().stream()
                .filter(e -> e.getValue().stream().anyMatch(d -> !d.isBefore(current)))
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());

        List<LineupSummaryProjection> candidates = all.stream()
                .filter(l -> !Boolean.TRUE.equals(l.getExcludedFromBattle()))
                .filter(l -> !linedUp.contains(l.getId()))
                .collect(Collectors.toList());
        if (candidates.isEmpty()) {
            candidates = all.stream().filter(l -> !linedUp.contains(l.getId())).collect(Collectors.toList());
        }
        if (candidates.isEmpty()) {
            candidates = all;
        }
        List<Long> shortlist = WeeklyGridScheduleService.shortlist(
                candidates.stream().map(LineupSummaryProjection::getId).collect(Collectors.toList()), uses);
        return Optional.of(shortlist.get(ThreadLocalRandom.current().nextInt(shortlist.size())));
    }

    // ------------------------------------------------------------------ reading the plan

    /** The same shape as the grid plan - WeeklyGridPlanDto's "grid" is the board here. */
    @Transactional
    public WeeklyGridPlanDto plan() {
        LocalDate current = currentWeek();
        for (int i = 0; i < PLAN_WEEKS; i++) ensure(current.plusWeeks(i));

        List<WeeklyLineupSlot> slots = slotRepository.findByWeekStartDateBetweenOrderByWeekStartDateAsc(
                current.minusWeeks(HISTORY_WEEKS), current.plusWeeks(PLAN_WEEKS - 1));
        Map<Long, List<LocalDate>> uses = usesByLineup();
        Map<Long, LineupSummaryProjection> summaries = lineupRepository.findSummariesByIdIn(
                        slots.stream().map(s -> s.getLineup().getId()).distinct().collect(Collectors.toList())).stream()
                .collect(Collectors.toMap(LineupSummaryProjection::getId, l -> l));

        List<WeeklyGridPlanDto.Week> weeks = new ArrayList<>();
        List<WeeklyGridPlanDto.Week> history = new ArrayList<>();
        for (WeeklyLineupSlot s : slots) {
            LineupSummaryProjection l = summaries.get(s.getLineup().getId());
            if (l == null) continue;
            WeeklyGridPlanDto.Week w = new WeeklyGridPlanDto.Week(
                    s.getWeekStartDate(), s.getWeekStartDate().plusDays(6), s.getWeekStartDate().equals(current),
                    isLocked(s), lockReason(s), s.isManual(),
                    attemptRepository.countByLineup_IdAndCreatedAtGreaterThanEqual(l.getId(), s.getAssignedAt()),
                    toPoolBoard(l, uses.get(l.getId()), current));
            if (s.getWeekStartDate().isBefore(current)) history.add(0, w);
            else weeks.add(w);
        }

        List<LineupSummaryProjection> drawable = lineupRepository.findAllSummaries().stream()
                .filter(l -> l.getEntryCount() != null && l.getEntryCount() > 0)
                .filter(l -> !Boolean.TRUE.equals(l.getExcludedFromBattle()))
                .collect(Collectors.toList());
        int unused = (int) drawable.stream().filter(l -> !uses.containsKey(l.getId())).count();
        return new WeeklyGridPlanDto(current, weeks, history, drawable.size(), unused);
    }

    /** Every board an admin could put in a week, filtered by title, teams or competition. */
    @Transactional(readOnly = true)
    public List<WeeklyGridPlanDto.PoolGrid> pool(String search) {
        LocalDate current = currentWeek();
        String term = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        Map<Long, List<LocalDate>> uses = usesByLineup();
        return lineupRepository.findAllSummaries().stream()
                .filter(l -> l.getEntryCount() != null && l.getEntryCount() > 0)
                .filter(l -> term.isEmpty() || contains(l.getTitle(), term) || contains(l.getTeamName(), term)
                        || contains(l.getOpponentName(), term) || contains(l.getCompetition(), term))
                .map(l -> toPoolBoard(l, uses.get(l.getId()), current))
                .sorted(Comparator.comparingInt(WeeklyGridPlanDto.PoolGrid::timesUsed)
                        .thenComparing(WeeklyGridPlanDto.PoolGrid::lastUsedWeek, Comparator.nullsFirst(Comparator.naturalOrder()))
                        .thenComparing(WeeklyGridPlanDto.PoolGrid::title, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .limit(POOL_SEARCH_LIMIT)
                .collect(Collectors.toList());
    }

    private static boolean contains(String value, String term) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(term);
    }

    /** For each board, every week it has a slot in (past, current and upcoming). */
    public Map<Long, List<LocalDate>> usesByLineup() {
        return slotRepository.findAllUses().stream()
                .collect(Collectors.groupingBy(WeeklyGridSlotRepository.SlotUse::getGridId,
                        Collectors.mapping(WeeklyGridSlotRepository.SlotUse::getWeekStartDate, Collectors.toList())));
    }

    /** "Arsenal – Chelsea" (or just the team, for a board with no opponent) in place of a grid's category. */
    static String matchLabel(String teamName, String opponentName) {
        String team = teamName == null ? "" : teamName;
        return opponentName == null || opponentName.isBlank() ? team : team + " – " + opponentName;
    }

    private static WeeklyGridPlanDto.PoolGrid toPoolBoard(LineupSummaryProjection l, List<LocalDate> uses, LocalDate current) {
        List<LocalDate> all = uses == null ? List.of() : uses;
        List<LocalDate> past = all.stream().filter(d -> d.isBefore(current)).sorted().collect(Collectors.toList());
        List<LocalDate> planned = all.stream().filter(d -> !d.isBefore(current)).sorted().collect(Collectors.toList());
        return new WeeklyGridPlanDto.PoolGrid(l.getId(), l.getTitle(), matchLabel(l.getTeamName(), l.getOpponentName()),
                l.getEntryCount() == null ? 0 : l.getEntryCount().intValue(), past.size(),
                past.isEmpty() ? null : past.get(past.size() - 1), planned,
                Boolean.TRUE.equals(l.getExcludedFromBattle()));
    }
}
