package com.quizapp.service;

import com.quizapp.dto.AthleteDto;
import com.quizapp.dto.GridEntryViewDto;
import com.quizapp.dto.GridPlayStateDto;
import com.quizapp.dto.GridSummaryDto;
import com.quizapp.dto.GuessResultDto;
import com.quizapp.dto.MultiplayerGuessRequest;
import com.quizapp.exception.ResourceNotFoundException;
import com.quizapp.model.AppUser;
import com.quizapp.model.Athlete;
import com.quizapp.model.Grid;
import com.quizapp.model.GridAttempt;
import com.quizapp.model.GridCandidate;
import com.quizapp.model.GridEntry;
import com.quizapp.repository.AppUserRepository;
import com.quizapp.repository.AthleteDescriptionRepository;
import com.quizapp.repository.AthleteRepository;
import com.quizapp.repository.GridAttemptRepository;
import com.quizapp.repository.GridRepository;
import com.quizapp.repository.GridSummaryProjection;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class GridPlayService {

    // Random picks favour boards that have a version in the player\'s language (see config/LanguagePreference).
    @org.springframework.beans.factory.annotation.Autowired
    private com.quizapp.config.LanguagePreference languagePreference;

    private final GridRepository gridRepository;
    private final GridAttemptRepository gridAttemptRepository;
    private final AppUserRepository appUserRepository;
    private final AthleteDescriptionRepository athleteDescriptionRepository;
    private final AthleteRepository athleteRepository;

    @org.springframework.beans.factory.annotation.Autowired
    private WeeklyGridScheduleService weeklyGridScheduleService;
    @org.springframework.beans.factory.annotation.Autowired
    private com.quizapp.repository.WeeklyGridSlotRepository weeklyGridSlotRepository;

    public GridPlayService(GridRepository gridRepository, GridAttemptRepository gridAttemptRepository,
                            AppUserRepository appUserRepository,
                            AthleteDescriptionRepository athleteDescriptionRepository,
                            AthleteRepository athleteRepository) {
        this.gridRepository = gridRepository;
        this.gridAttemptRepository = gridAttemptRepository;
        this.appUserRepository = appUserRepository;
        this.athleteDescriptionRepository = athleteDescriptionRepository;
        this.athleteRepository = athleteRepository;
    }

    /**
     * Reveals every entry on a grid regardless of solved status - used when a
     * pass-and-play Grid Battle session ends because everyone ran out of lives, so
     * players can see what the remaining answers actually were. No persisted state
     * to check here (pass-and-play tracks nothing server-side), so this trusts the
     * client to only call it once the session has genuinely ended.
     */
    @Transactional(readOnly = true)
    public List<GridEntryViewDto> revealAllEntries(Long gridId) {
        Grid grid = gridRepository.findById(gridId)
                .orElseThrow(() -> new ResourceNotFoundException("Fant ikke grid med id " + gridId));
        return grid.getEntries().stream()
                .sorted(entrySortOrder(grid))
                .map(e -> new GridEntryViewDto(e.getId(), e.getHintLabel(), e.getHintValue(), true, false, false,
                        e.getAthlete().getName(), resolvedPhotoUrl(e), logoUrl(e), hintColor(e), resolvedDescription(e)))
                .collect(Collectors.toList());
    }

    @Transactional
    public void setLeaderboardPreference(Long gridId, String userEmail, boolean includeOnLeaderboard) {
        GridAttempt attempt = gridAttemptRepository.findByGrid_IdAndUser_Email(gridId, userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Fant ikke forsøk for dette gridet."));
        attempt.setIncludeOnLeaderboard(includeOnLeaderboard);
        gridAttemptRepository.save(attempt);
    }

    @Transactional(readOnly = true)
    public com.quizapp.dto.GridScoreboardDto getScoreboard(Long gridId, String requestingUserEmail) {
        Grid grid = gridRepository.findById(gridId)
                .orElseThrow(() -> new ResourceNotFoundException("Fant ikke grid med id " + gridId));
        int entryCount = grid.getEntries().size();

        List<GridAttempt> completedAttempts = gridAttemptRepository.findByGrid_Id(gridId).stream()
                .filter(GridAttempt::isCompleted) // in-progress attempts aren't shown - they're still being played
                .collect(Collectors.toList());

        List<com.quizapp.dto.GridScoreboardEntryDto> entries = completedAttempts.stream()
                // Opted-out players are still counted in the average (it's just a
                // number, doesn't reveal who they are) but excluded from the visible
                // ranked list - except your own row, which you can always see.
                .filter(a -> a.isIncludeOnLeaderboard() || a.getUser().getEmail().equals(requestingUserEmail))
                .map(a -> {
                    // Overtime solves don't count toward the competitive score - only
                    // what you found within your original lives does.
                    int overtimeCount = a.getOvertimeSolvedEntryIds().size();
                    int scoredSolves = a.getSolvedEntryIds().size() - overtimeCount;
                    return new com.quizapp.dto.GridScoreboardEntryDto(
                            a.getUser().getName(), scoredSolves, entryCount,
                            a.isCompleted(), a.isOvertime(), overtimeCount, a.getUser().getEmail().equals(requestingUserEmail));
                })
                .sorted((a, b) -> {
                    // clean solves rank ahead of overtime-assisted ones at the same score
                    int scoreCompare = b.getGuessedCount() - a.getGuessedCount();
                    if (scoreCompare != 0) return scoreCompare;
                    return Boolean.compare(a.isUsedOvertime(), b.isUsedOvertime());
                })
                .collect(Collectors.toList());

        double averageScore = completedAttempts.isEmpty() ? 0
                : completedAttempts.stream()
                        .mapToInt(a -> a.getSolvedEntryIds().size() - a.getOvertimeSolvedEntryIds().size())
                        .average().orElse(0);

        com.quizapp.dto.GridScoreboardDto dto = new com.quizapp.dto.GridScoreboardDto(entries, averageScore, entryCount);
        completedAttempts.stream()
                .filter(a -> a.getUser().getEmail().equals(requestingUserEmail))
                .findFirst()
                .ifPresent(a -> dto.setYourLeaderboardPreference(a.isIncludeOnLeaderboard()));
        return dto;
    }

    // "Ukens grid": the grid in the current week's slot - drawn from the pool on the spot if this is the first
    // request of the week (see WeeklyGridScheduleService).
    @Transactional(readOnly = true)
    public List<GridSummaryDto> findActive(String userEmail) {
        return weeklyGridScheduleService.ensure(LocalDate.now())
                .map(slot -> toWeeklySummaries(List.of(slot), userEmail))
                .orElse(List.of());
    }

    @Transactional(readOnly = true)
    public List<GridSummaryDto> findArchive(String userEmail) {
        LocalDate currentWeek = WeeklyGridScheduleService.currentWeek();
        java.util.Set<Long> seen = new java.util.HashSet<>();
        // This week's grid is shown as this week's, not again in the archive (it can have run before).
        weeklyGridScheduleService.find(currentWeek).ifPresent(slot -> seen.add(slot.getGrid().getId()));
        List<com.quizapp.model.WeeklyGridSlot> slots = weeklyGridSlotRepository
                .findByWeekStartDateLessThanEqualOrderByWeekStartDateDesc(currentWeek.minusDays(1)).stream()
                // A grid that has run more than once is listed once, under its latest week.
                .filter(slot -> seen.add(slot.getGrid().getId()))
                .limit(9) // together with the 1 currently-active grid, matches the 12-grid
                          // window GridAttemptCleanupService keeps attempts for (with room to spare)
                .collect(Collectors.toList());
        return toWeeklySummaries(slots, userEmail);
    }

    // Grids already lined up for an upcoming week - not visible on the regular Weekly Grid page yet.
    @Transactional(readOnly = true)
    public List<GridSummaryDto> findFuture(String userEmail) {
        LocalDate currentWeek = WeeklyGridScheduleService.currentWeek();
        List<com.quizapp.model.WeeklyGridSlot> slots = weeklyGridSlotRepository
                .findByWeekStartDateBetweenOrderByWeekStartDateAsc(currentWeek.plusWeeks(1), currentWeek.plusYears(5));
        return toWeeklySummaries(slots, userEmail);
    }

    // Grid Battle draws from every grid in the pool, whether or not (or whenever) it has run as Ukens grid -
    // the one thing it excludes is a grid an admin has explicitly retired after duplicating it forward with
    // updated content. Newest grids first.
    @Transactional(readOnly = true)
    public List<GridSummaryDto> findEligibleForGridBattle(String userEmail) {
        List<GridSummaryProjection> rows = gridRepository.findAllSummaries().stream()
                .filter(row -> !row.getExcludedFromGridBattle())
                .sorted(java.util.Comparator.comparing(GridSummaryProjection::getId).reversed())
                .collect(Collectors.toList());
        return toSummariesWithStatusFromProjections(rows, userEmail, java.util.Map.of());
    }

    /** Summaries for the given weeks' grids, in the slots' order, each carrying the week it ran as weekStartDate. */
    private List<GridSummaryDto> toWeeklySummaries(List<com.quizapp.model.WeeklyGridSlot> slots, String userEmail) {
        if (slots.isEmpty()) return List.of();
        java.util.Map<Long, LocalDate> weekByGridId = new java.util.LinkedHashMap<>();
        slots.forEach(slot -> weekByGridId.putIfAbsent(slot.getGrid().getId(), slot.getWeekStartDate()));
        java.util.Map<Long, GridSummaryProjection> byId = gridRepository
                .findSummariesByIdIn(new java.util.ArrayList<>(weekByGridId.keySet())).stream()
                .collect(Collectors.toMap(GridSummaryProjection::getId, row -> row));
        List<GridSummaryProjection> rows = weekByGridId.keySet().stream()
                .map(byId::get)
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toList());
        return toSummariesWithStatusFromProjections(rows, userEmail, weekByGridId);
    }

    /**
     * For "Random" Grid Battle's round-start picker (mirrors TensionQuestionService
     * .getRoundChoices): a small pool of candidate grids for the upcoming round,
     * drawn from the same battle-eligible pool as findEligibleForGridBattle, minus
     * whatever's already been played this game so a repeat never gets offered.
     * Status/guessedCount aren't meaningful here (this isn't solo progress), so
     * they're left null - the battle UI never reads them.
     */
    @Transactional(readOnly = true)
    public List<GridSummaryDto> getBattleRoundChoices(int count, List<Long> excludeIds) {
        List<Long> ids = gridRepository.findBattleEligibleIds().stream()
                .filter(id -> excludeIds == null || !excludeIds.contains(id))
                .collect(Collectors.toList());
        Collections.shuffle(ids);
        ids = languagePreference.preferTranslated(com.quizapp.model.ContentTranslation.TYPE_GRID, ids);
        List<Long> sampled = ids.stream().limit(count).collect(Collectors.toList());
        if (sampled.isEmpty()) {
            return Collections.emptyList();
        }
        return gridRepository.findSummariesByIdIn(sampled).stream()
                .map(row -> new GridSummaryDto(row.getId(), row.getTitle(), row.getSport(), null,
                        row.getEntryCount().intValue(), null, null))
                .collect(Collectors.toList());
    }

    /**
     * One query for all the user's attempts across every grid being listed, rather
     * than a separate query per grid - matters once there are a lot of grids.
     */
    private List<GridSummaryDto> toSummariesWithStatusFromProjections(List<GridSummaryProjection> rows, String userEmail,
                                                                      java.util.Map<Long, LocalDate> weekByGridId) {
        List<Long> gridIds = rows.stream().map(GridSummaryProjection::getId).collect(Collectors.toList());
        java.util.Map<Long, GridAttempt> attemptByGridId = gridIds.isEmpty()
                ? java.util.Map.of()
                : gridAttemptRepository.findByGrid_IdInAndUser_Email(gridIds, userEmail).stream()
                        .collect(Collectors.toMap(a -> a.getGrid().getId(), a -> a));

        return rows.stream().map(row -> {
            GridAttempt attempt = attemptByGridId.get(row.getId());
            String status = attempt == null ? "NOT_STARTED" : (attempt.isCompleted() ? "COMPLETED" : "IN_PROGRESS");
            // solvedEntryIds only ever contains genuinely-correct guesses (overtime
            // included) - never entries that were merely revealed - so this is the
            // same "found" count shown during actual play, not an inflated one.
            Integer guessedCount = attempt == null ? null : attempt.getSolvedEntryIds().size();
            GridSummaryDto dto = new GridSummaryDto(row.getId(), row.getTitle(), row.getSport(), weekByGridId.get(row.getId()),
                    row.getEntryCount().intValue(), status, guessedCount);
            dto.setExcludedFromGridBattle(row.getExcludedFromGridBattle());
            return dto;
        }).collect(Collectors.toList());
    }

    @Transactional
    public GridPlayStateDto getPlayState(Long gridId, String userEmail) {
        Grid grid = gridRepository.findById(gridId)
                .orElseThrow(() -> new ResourceNotFoundException("Fant ikke grid med id " + gridId));
        GridAttempt attempt = findOrCreateAttempt(grid, userEmail);
        return toPlayStateDto(grid, attempt);
    }

    /**
     * The dashboard's peek at a grid: your board as it stands if you've started it, the untouched board if you
     * haven't - without starting an attempt (unlike getPlayState), so just looking at the dashboard never marks a
     * grid as begun.
     */
    @Transactional(readOnly = true)
    public GridPlayStateDto getPreview(Long gridId, String userEmail) {
        Grid grid = gridRepository.findById(gridId)
                .orElseThrow(() -> new ResourceNotFoundException("Fant ikke grid med id " + gridId));
        return gridAttemptRepository.findByGrid_IdAndUser_Email(gridId, userEmail)
                .map(attempt -> toPlayStateDto(grid, attempt))
                .orElseGet(() -> getMultiplayerStartState(gridId));
    }

    /**
     * Search within just this grid's candidate pool - the point of the pool is to
     * keep guessing scoped and relevant. When the grid is in "entire category"
     * mode there's no stored pool to search at all - every Athlete tagged with
     * this grid's sport is queried live instead, so a subject added to the
     * category after this grid was built is guessable immediately, with nothing
     * to re-import.
     */
    @Transactional(readOnly = true)
    public List<AthleteDto> searchCandidates(Long gridId, String nameContains) {
        Grid grid = gridRepository.findById(gridId)
                .orElseThrow(() -> new ResourceNotFoundException("Fant ikke grid med id " + gridId));
        String term = nameContains == null ? "" : nameContains.trim().toLowerCase();
        List<Athlete> pool = grid.isEntireCategoryPool()
                ? (term.isEmpty()
                        ? athleteRepository.findBySport(grid.getSport())
                        : athleteRepository.searchBySportAndEitherName(grid.getSport(), term))
                : grid.getCandidates().stream().map(GridCandidate::getAthlete).collect(Collectors.toList());
        return pool.stream()
                .filter(a -> term.isEmpty() || SubjectNameService.nameContains(a, term))
                .sorted(term.isEmpty() ? java.util.Comparator.comparing(Athlete::getName)
                        : java.util.Comparator.<Athlete>comparingInt(a -> SubjectNameService.matchRank(a, term))
                                .thenComparing(Athlete::getName))
                .map(AthleteService::toDto)
                .limit(SubjectNameService.SEARCH_LIMIT)
                .collect(Collectors.toList());
    }


    /**
     * Starting state for a multiplayer (local pass-and-play) game on this grid - all
     * tiles blank, nothing solved yet. Unlike the single-player /play endpoint, this
     * doesn't create or depend on a GridAttempt, since 2-4 local players share one
     * screen rather than each having their own persisted attempt.
     */
    @Transactional(readOnly = true)
    public GridPlayStateDto getMultiplayerStartState(Long gridId) {
        Grid grid = gridRepository.findById(gridId)
                .orElseThrow(() -> new ResourceNotFoundException("Fant ikke grid med id " + gridId));

        GridPlayStateDto dto = new GridPlayStateDto();
        dto.setId(grid.getId());
        dto.setTitle(grid.getTitle());
        dto.setTheme(grid.getTheme());
        dto.setSport(grid.getSport());
        dto.setUpdatedAt(grid.getUpdatedAt());
        dto.setMaxStrikes(grid.getMaxStrikes());
        dto.setStrikesUsed(0);
        dto.setCompleted(false);
        dto.setOvertime(false);
        dto.setRevealed(false);
        dto.setRevealMode(grid.getRevealMode().name());
        dto.setFitImages(grid.isFitImages());
        dto.setEntries(grid.getEntries().stream()
                .sorted(entrySortOrder(grid))
                .map(e -> new GridEntryViewDto(e.getId(), e.getHintLabel(), e.getHintValue(), false, false, false,
                        null, photoIsTheClue(grid, e) ? resolvedPhotoUrl(e) : null, logoUrl(e), hintColor(e), resolvedDescription(e)))
                .collect(Collectors.toList()));
        return dto;
    }

    @Transactional(readOnly = true)
    public java.util.Map<Long, String> getMultiplayerReveal(Long gridId) {
        Grid grid = gridRepository.findById(gridId)
                .orElseThrow(() -> new ResourceNotFoundException("Fant ikke grid med id " + gridId));
        return grid.getEntries().stream()
                .collect(Collectors.toMap(GridEntry::getId, e -> e.getAthlete().getName()));
    }

    /**
     * Stateless guess check for multiplayer mode - same core matching logic as the
     * single-player guess(), but takes "already revealed" from the request instead
     * of a persisted GridAttempt, since there's no single account to attach one to.
     */
    @Transactional(readOnly = true)
    public GuessResultDto multiplayerGuess(Long gridId, MultiplayerGuessRequest request) {
        Grid grid = gridRepository.findById(gridId)
                .orElseThrow(() -> new ResourceNotFoundException("Fant ikke grid med id " + gridId));

        Set<Long> revealed = request.getRevealedEntryIds() == null
                ? Collections.emptySet() : Set.copyOf(request.getRevealedEntryIds());

        GuessResultDto result = new GuessResultDto();
        GridEntry matched = grid.getEntries().stream()
                .filter(e -> e.getAthlete().getId().equals(request.getAthleteId()))
                .filter(e -> !revealed.contains(e.getId()))
                .findFirst()
                .orElse(null);

        if (matched != null) {
            result.setCorrect(true);
            result.setEntry(new GridEntryViewDto(matched.getId(), matched.getHintLabel(), matched.getHintValue(),
                    true, true, false, matched.getAthlete().getName(), resolvedPhotoUrl(matched),
                    logoUrl(matched), hintColor(matched), resolvedDescription(matched)));
            result.setAllSolved(revealed.size() + 1 >= grid.getEntries().size());
        } else {
            result.setCorrect(false);
            result.setAllSolved(false);
        }
        return result;
    }

    @Transactional
    public GuessResultDto guess(Long gridId, String userEmail, Long athleteId) {
        Grid grid = gridRepository.findById(gridId)
                .orElseThrow(() -> new ResourceNotFoundException("Fant ikke grid med id " + gridId));
        GridAttempt attempt = findOrCreateAttempt(grid, userEmail);

        if (attempt.isCompleted() && !attempt.isOvertime()) {
            throw new IllegalArgumentException("Dette gridet er allerede ferdig. Start overtid for å fortsette å gjette.");
        }

        GuessResultDto result = new GuessResultDto();

        GridEntry matched = grid.getEntries().stream()
                .filter(e -> e.getAthlete().getId().equals(athleteId))
                .filter(e -> !attempt.getSolvedEntryIds().contains(e.getId()))
                .findFirst()
                .orElse(null);

        if (matched != null) {
            attempt.getSolvedEntryIds().add(matched.getId());
            if (attempt.isOvertime()) {
                attempt.getOvertimeSolvedEntryIds().add(matched.getId());
            }
            result.setCorrect(true);
            result.setEntry(new GridEntryViewDto(matched.getId(), matched.getHintLabel(), matched.getHintValue(),
                    true, true, attempt.isOvertime(), matched.getAthlete().getName(), resolvedPhotoUrl(matched),
                    logoUrl(matched), hintColor(matched), resolvedDescription(matched)));

            boolean allSolved = attempt.getSolvedEntryIds().size() >= grid.getEntries().size();
            result.setAllSolved(allSolved);
            if (allSolved) {
                attempt.setCompleted(true);
            }
        } else {
            result.setCorrect(false);
            if (!attempt.isOvertime()) {
                attempt.setStrikesUsed(attempt.getStrikesUsed() + 1);
                if (attempt.getStrikesUsed() >= grid.getMaxStrikes()) {
                    attempt.setCompleted(true);
                }
            }
        }

        gridAttemptRepository.save(attempt);
        result.setStrikesUsed(attempt.getStrikesUsed());
        result.setMaxStrikes(grid.getMaxStrikes());
        result.setGameOver(attempt.isCompleted() && !result.isAllSolved());
        return result;
    }

    @Transactional
    public GridPlayStateDto enterOvertime(Long gridId, String userEmail) {
        Grid grid = gridRepository.findById(gridId)
                .orElseThrow(() -> new ResourceNotFoundException("Fant ikke grid med id " + gridId));
        GridAttempt attempt = findOrCreateAttempt(grid, userEmail);
        if (!attempt.isCompleted()) {
            throw new IllegalArgumentException("Overtid er bare tilgjengelig når gridet er ferdig.");
        }
        attempt.setOvertime(true);
        gridAttemptRepository.save(attempt);
        return toPlayStateDto(grid, attempt);
    }

    @Transactional
    public GridPlayStateDto reveal(Long gridId, String userEmail) {
        Grid grid = gridRepository.findById(gridId)
                .orElseThrow(() -> new ResourceNotFoundException("Fant ikke grid med id " + gridId));
        GridAttempt attempt = findOrCreateAttempt(grid, userEmail);
        attempt.setCompleted(true);
        attempt.setRevealed(true);
        gridAttemptRepository.save(attempt);
        return toPlayStateDto(grid, attempt);
    }

    private GridAttempt findOrCreateAttempt(Grid grid, String userEmail) {
        return gridAttemptRepository.findByGrid_IdAndUser_Email(grid.getId(), userEmail)
                .orElseGet(() -> {
                    AppUser owner = appUserRepository.findByEmail(userEmail)
                            .orElseThrow(() -> new ResourceNotFoundException("Fant ikke konto for " + userEmail));
                    GridAttempt fresh = new GridAttempt();
                    fresh.setGrid(grid);
                    fresh.setUser(owner);
                    return gridAttemptRepository.save(fresh);
                });
    }

    private GridPlayStateDto toPlayStateDto(Grid grid, GridAttempt attempt) {
        GridPlayStateDto dto = new GridPlayStateDto();
        dto.setId(grid.getId());
        dto.setTitle(grid.getTitle());
        dto.setTheme(grid.getTheme());
        dto.setSport(grid.getSport());
        dto.setUpdatedAt(grid.getUpdatedAt());
        dto.setMaxStrikes(grid.getMaxStrikes());
        dto.setStrikesUsed(attempt.getStrikesUsed());
        dto.setCompleted(attempt.isCompleted());
        dto.setOvertime(attempt.isOvertime());
        dto.setRevealed(attempt.isRevealed());
        dto.setRevealMode(grid.getRevealMode().name());
        dto.setFitImages(grid.isFitImages());

        boolean revealAll = attempt.isRevealed();
        List<GridEntryViewDto> entries = grid.getEntries().stream()
                .sorted(entrySortOrder(grid))
                .map(e -> {
                    boolean guessedByUser = attempt.getSolvedEntryIds().contains(e.getId());
                    boolean solved = revealAll || guessedByUser;
                    boolean solvedInOvertime = attempt.getOvertimeSolvedEntryIds().contains(e.getId());
                    boolean photoVisible = solved || photoIsTheClue(grid, e);
                    return new GridEntryViewDto(e.getId(), e.getHintLabel(), e.getHintValue(), solved, guessedByUser,
                            solvedInOvertime,
                            solved ? e.getAthlete().getName() : null,
                            photoVisible ? resolvedPhotoUrl(e) : null,
                            logoUrl(e), hintColor(e), resolvedDescription(e));
                })
                .collect(Collectors.toList());
        dto.setEntries(entries);
        return dto;
    }

    private java.util.Comparator<GridEntry> entrySortOrder(Grid grid) {
        // Tie-broken by id - without this, two entries with the exact same hint
        // value (e.g. two players tied on goals) have no defined relative order,
        // since entries is a Set with no guaranteed iteration order. That let their
        // relative position visibly shuffle between reads for no reason a player
        // could see, which is especially noticeable anywhere polling re-fetches
        // this repeatedly (online Grid Battle).
        if (!grid.isRanked()) {
            // No hint value to sort by at all - use the order the admin actually
            // built the entries in instead.
            return java.util.Comparator.comparingInt(GridEntry::getOrderIndex).thenComparing(GridEntry::getId);
        }
        java.util.Comparator<GridEntry> byValue = grid.isSortAscending()
                ? java.util.Comparator.comparingInt(GridEntry::getHintValue)
                : java.util.Comparator.comparingInt(GridEntry::getHintValue).reversed();
        return byValue.thenComparing(GridEntry::getId);
    }

    private String hintColor(GridEntry entry) {
        return entry.getClub() != null ? entry.getClub().getColor() : null;
    }

    // Before an entry is found, its photo is shown only when it IS the clue: an unranked
    // grid (no value to hint with) where the entry shows no logo. A visible logo - say an
    // "Oscars" badge on a best-picture grid - is the clue instead, and the photo (the
    // poster, with the answer written on it) waits until the entry is found.
    // Also true when the "logo" is the entry's own photo (useOwnPhotoAsLogo): it's
    // already on the tile, so sending it as the photo too gives nothing away - and it
    // lets the client draw it as a photo (cover, full card) instead of as a crest
    // (contain, padded), so a tile doesn't change size the moment it's found.
    private boolean photoIsTheClue(Grid grid, GridEntry entry) {
        if (entry.isShowLogo() && entry.isUseOwnPhotoAsLogo()) return true;
        return !grid.isRanked() && logoUrl(entry) == null;
    }

    // The logo is a hint shown alongside the label/value, visible whether or not the
    // tile is solved yet - unless the admin explicitly hid it for this entry, or no
    // club was set at all.
    private String logoUrl(GridEntry entry) {
        if (!entry.isShowLogo()) return null;
        if (entry.isUseOwnPhotoAsLogo()) return resolvedPhotoUrl(entry);
        return entry.getClub() != null ? entry.getClub().getLogoUrl() : null;
    }

    // The photo to actually show for this entry - a grid-specific override if
    // one was chosen, otherwise the athlete's own primary photo, same as
    // before this existed.
    private String resolvedPhotoUrl(GridEntry entry) {
        return entry.getSelectedPhoto() != null ? entry.getSelectedPhoto().getPhotoUrl() : entry.getAthlete().getPhotoUrl();
    }

    // Only meaningful when the grid's revealMode is DESCRIPTION - null
    // otherwise. Falls back to the athlete's first description if none was
    // specifically picked for this entry, and to null if the subject simply
    // has no descriptions at all (nothing honest to show).
    private String resolvedDescription(GridEntry entry) {
        if (entry.getGrid().getRevealMode() != Grid.RevealMode.DESCRIPTION) return null;
        if (entry.getSelectedDescription() != null) return entry.getSelectedDescription().getText();
        return athleteDescriptionRepository.findByAthlete_IdOrderByIdAsc(entry.getAthlete().getId()).stream()
                .findFirst()
                .map(com.quizapp.model.AthleteDescription::getText)
                .orElse(null);
    }
}
