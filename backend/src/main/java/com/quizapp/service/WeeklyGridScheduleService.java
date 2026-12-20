package com.quizapp.service;

import com.quizapp.config.RequestLang;
import com.quizapp.dto.WeeklyGridPlanDto;
import com.quizapp.exception.ResourceNotFoundException;
import com.quizapp.model.Grid;
import com.quizapp.model.WeeklyGridSlot;
import com.quizapp.repository.GridAttemptRepository;
import com.quizapp.repository.GridRepository;
import com.quizapp.repository.GridSummaryProjection;
import com.quizapp.repository.WeeklyGridSlotRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * Decides which grid is "Ukens grid" each week. Admins build grids without a date, into a pool; each week gets one
 * drawn from it at random (WeeklyGridSlot), preferring grids that have never run, then those that have run the
 * fewest times and longest ago. The draw happens the first time anything asks for the week - a player, the admin
 * planning page, or the nightly job below - and the result is stored, so everyone gets the same grid.
 *
 * Like "Morgendagens quiz" (DailyQuizPreviewService), an admin can look ahead and change an upcoming week: keep
 * the draw, re-draw it, or pick a specific grid. A week locks when it starts, or earlier if someone has already
 * played its grid since it was put there - from then on it can't be changed.
 */
@Service
public class WeeklyGridScheduleService {

    private static final Logger log = LoggerFactory.getLogger(WeeklyGridScheduleService.class);

    /** The current week (read-only) and the next PLAN_WEEKS - 1 = 2 weeks are shown (and drawn) on the planning page. */
    static final int PLAN_WEEKS = 3;
    static final int HISTORY_WEEKS = 6;
    /** A random pick is made among this many of the least-used, longest-unused grids. */
    static final int SHORTLIST = 5;
    static final int POOL_SEARCH_LIMIT = 60;

    public static final String LOCK_STARTED = "STARTED";
    public static final String LOCK_PLAYED = "PLAYED";

    private final WeeklyGridSlotRepository slotRepository;
    private final GridRepository gridRepository;
    private final GridAttemptRepository attemptRepository;
    private final TransactionTemplate newTransaction;

    public WeeklyGridScheduleService(WeeklyGridSlotRepository slotRepository, GridRepository gridRepository,
                                     GridAttemptRepository attemptRepository,
                                     PlatformTransactionManager transactionManager) {
        this.slotRepository = slotRepository;
        this.gridRepository = gridRepository;
        this.attemptRepository = attemptRepository;
        this.newTransaction = new TransactionTemplate(transactionManager);
        this.newTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    public static LocalDate weekStart(LocalDate date) {
        return date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    /** By the server's clock - the same LocalDate.now() every other weekly/daily feature uses. */
    public static LocalDate currentWeek() {
        return weekStart(LocalDate.now());
    }

    /** The week's slot if it has one; never draws. */
    @Transactional(readOnly = true)
    public Optional<WeeklyGridSlot> find(LocalDate anyDayInWeek) {
        return slotRepository.findByWeekStartDate(weekStart(anyDayInWeek));
    }

    /**
     * The week's slot, drawing a grid for it first if it has none. Empty only when there's no grid to draw.
     *
     * The draw runs in its own transaction, so a caller's read-only transaction is fine, and so the losing side
     * of a race doesn't poison the caller's transaction: two requests can both see "no slot yet" and both draw,
     * but the unique constraint on the week lets only one insert through - the other gets a constraint violation,
     * and simply reads the row that won.
     */
    public Optional<WeeklyGridSlot> ensure(LocalDate anyDayInWeek) {
        LocalDate week = weekStart(anyDayInWeek);
        Optional<WeeklyGridSlot> existing = slotRepository.findByWeekStartDate(week);
        if (existing.isPresent()) return existing;
        try {
            newTransaction.executeWithoutResult(status -> {
                if (slotRepository.findByWeekStartDate(week).isPresent()) return;
                pickRandom(week, null).ifPresent(gridId -> slotRepository.saveAndFlush(
                        new WeeklyGridSlot(week, gridRepository.getReferenceById(gridId), false, Instant.now())));
            });
        } catch (DataIntegrityViolationException raced) {
            log.debug("Weekly grid for {} was drawn by a concurrent request - using that one", week);
        }
        return slotRepository.findByWeekStartDate(week);
    }

    /** Nightly: make sure this week and next already have their grid, so the admin page and players agree early. */
    @Scheduled(cron = "0 5 0 * * *")
    public void drawUpcoming() {
        try {
            ensure(currentWeek());
            ensure(currentWeek().plusWeeks(1));
        } catch (RuntimeException e) {
            log.warn("Could not draw upcoming weekly grids: {}", e.getMessage());
        }
    }

    // ------------------------------------------------------------------ locking

    /** Null when the week can still be changed, otherwise why not. */
    public String lockReason(WeeklyGridSlot slot) {
        if (!slot.getWeekStartDate().isAfter(LocalDate.now())) return LOCK_STARTED;
        if (attemptRepository.existsByGrid_IdAndCreatedAtGreaterThanEqual(slot.getGrid().getId(), slot.getAssignedAt())) {
            return LOCK_PLAYED;
        }
        return null;
    }

    public boolean isLocked(WeeklyGridSlot slot) {
        return lockReason(slot) != null;
    }

    private WeeklyGridSlot requireOpen(LocalDate anyDayInWeek) {
        LocalDate week = weekStart(anyDayInWeek);
        if (!week.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(RequestLang.t(
                    "Uken har allerede startet, så gridet kan ikke byttes.",
                    "That week has already started, so its grid can't be changed."));
        }
        WeeklyGridSlot slot = ensure(week).orElseThrow(() -> new IllegalArgumentException(RequestLang.t(
                "Det finnes ingen grids å velge mellom.", "There are no grids to choose from.")));
        if (LOCK_PLAYED.equals(lockReason(slot))) {
            throw new IllegalArgumentException(RequestLang.t(
                    "Noen har allerede spilt dette gridet, så uken er låst.",
                    "Someone has already played this grid, so the week is locked."));
        }
        return slot;
    }

    // ------------------------------------------------------------------ admin changes
    // These return nothing: the controller reads plan() afterwards, once the change is committed - plan() may
    // draw other weeks in their own transactions, and those must see this change so they don't pick the same grid.

    /** Re-draws an upcoming week at random (never the grid it has now). */
    @Transactional
    public void reroll(LocalDate week) {
        WeeklyGridSlot slot = requireOpen(week);
        Long newGridId = pickRandom(slot.getWeekStartDate(), slot.getGrid().getId())
                .orElseThrow(() -> new IllegalArgumentException(RequestLang.t(
                        "Fant ingen andre grids å bytte til.", "Couldn't find another grid to switch to.")));
        assign(slot, gridRepository.getReferenceById(newGridId), false);
    }

    /** Puts a specific grid in an upcoming week - also one already lined up for another open week (see below). */
    @Transactional
    public void choose(LocalDate week, Long gridId) {
        if (gridId == null) {
            throw new IllegalArgumentException(RequestLang.t("Velg et grid.", "Choose a grid."));
        }
        WeeklyGridSlot slot = requireOpen(week);
        Grid grid = gridRepository.findById(gridId).orElseThrow(() -> new ResourceNotFoundException(
                RequestLang.t("Fant ikke grid med id " + gridId, "Grid " + gridId + " not found")));
        if (grid.getEntries().isEmpty()) {
            throw new IllegalArgumentException(RequestLang.t(
                    "Det gridet har ingen oppføringer ennå.", "That grid has no entries yet."));
        }
        if (grid.getId().equals(slot.getGrid().getId())) {
            slot.setManual(true);
            slotRepository.save(slot);
            return;
        }
        // Already lined up for another week? Move it here. Within the planning window the two weeks swap, so the
        // other week isn't left empty; a week further ahead is simply freed and drawn again when it comes up.
        // Only a week that has started (the current one) or been played holds on to its grid.
        LocalDate current = currentWeek();
        Optional<WeeklyGridSlot> elsewhere = slotRepository.findByGrid_Id(gridId).stream()
                .filter(s -> !s.getWeekStartDate().isBefore(current) && !s.getId().equals(slot.getId()))
                .findFirst();
        if (elsewhere.isPresent()) {
            WeeklyGridSlot other = elsewhere.get();
            if (isLocked(other)) {
                String when = formatWeek(other.getWeekStartDate());
                throw new IllegalArgumentException(RequestLang.t(
                        "Det gridet er Ukens grid i uke " + when + ", som er låst.",
                        "That grid is the Weekly Grid for week " + when + ", which is locked."));
            }
            if (other.getWeekStartDate().isAfter(current.plusWeeks(PLAN_WEEKS - 1))) {
                slotRepository.delete(other);
            } else {
                Grid displaced = slot.getGrid();
                // Swap: this week gets the chosen grid, the other week this week's old one.
                assign(slot, grid, true);
                assign(other, displaced, true);
                return;
            }
        }
        assign(slot, grid, true);
    }

    /** Confirms the drawn grid - it stays as it is, but shows as checked by an admin. */
    @Transactional
    public void keep(LocalDate week) {
        WeeklyGridSlot slot = ensure(week).orElseThrow(() -> new IllegalArgumentException(RequestLang.t(
                "Det finnes ingen grids å velge mellom.", "There are no grids to choose from.")));
        slot.setManual(true);
        slotRepository.save(slot);
    }

    private void assign(WeeklyGridSlot slot, Grid grid, boolean manual) {
        slot.setGrid(grid);
        slot.setManual(manual);
        slot.setAssignedAt(Instant.now());
        slotRepository.save(slot);
    }

    // ------------------------------------------------------------------ the random pick

    /**
     * A grid for the given week: never-used grids first, then the fewest uses, then the longest since last use,
     * picked at random among the best few so a re-draw actually changes something. Skips grids with no entries,
     * retired grids (marked "ikke i Grid Battle" - an older copy of a grid that has since been updated) and
     * grids already lined up for the current or another upcoming week - unless that leaves nothing.
     */
    Optional<Long> pickRandom(LocalDate week, Long excludeGridId) {
        LocalDate current = currentWeek();
        List<GridSummaryProjection> all = gridRepository.findAllSummaries().stream()
                .filter(g -> g.getEntryCount() != null && g.getEntryCount() > 0)
                .filter(g -> !g.getId().equals(excludeGridId))
                .collect(Collectors.toList());
        if (all.isEmpty()) return Optional.empty();

        Map<Long, List<LocalDate>> usesByGrid = slotRepository.findAllUses().stream()
                .filter(u -> !u.getWeekStartDate().equals(week))
                .collect(Collectors.groupingBy(WeeklyGridSlotRepository.SlotUse::getGridId,
                        Collectors.mapping(WeeklyGridSlotRepository.SlotUse::getWeekStartDate, Collectors.toList())));
        Set<Long> linedUp = usesByGrid.entrySet().stream()
                .filter(e -> e.getValue().stream().anyMatch(d -> !d.isBefore(current)))
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());

        List<GridSummaryProjection> candidates = all.stream()
                .filter(g -> !Boolean.TRUE.equals(g.getExcludedFromGridBattle()))
                .filter(g -> !linedUp.contains(g.getId()))
                .collect(Collectors.toList());
        if (candidates.isEmpty()) {
            candidates = all.stream().filter(g -> !linedUp.contains(g.getId())).collect(Collectors.toList());
        }
        if (candidates.isEmpty()) {
            candidates = all;
        }

        List<Long> shortlist = shortlist(
                candidates.stream().map(GridSummaryProjection::getId).collect(Collectors.toList()), usesByGrid);
        return Optional.of(shortlist.get(ThreadLocalRandom.current().nextInt(shortlist.size())));
    }

    /**
     * The grids a random pick chooses between: those used the fewest times (never, if any), the longest-unused of
     * them first, at most SHORTLIST. Shuffled before a stable sort, so equally good grids come in random order.
     */
    static List<Long> shortlist(List<Long> candidateIds, Map<Long, List<LocalDate>> usesByGrid) {
        List<Long> ids = new ArrayList<>(candidateIds);
        Collections.shuffle(ids);
        Comparator<Long> byUse = Comparator.<Long>comparingInt(id -> usesByGrid.getOrDefault(id, List.of()).size())
                .thenComparing(id -> lastUse(usesByGrid.get(id)), Comparator.nullsFirst(Comparator.naturalOrder()));
        ids.sort(byUse);
        int fewest = usesByGrid.getOrDefault(ids.get(0), List.of()).size();
        return ids.stream()
                .filter(id -> usesByGrid.getOrDefault(id, List.of()).size() == fewest)
                .limit(SHORTLIST)
                .collect(Collectors.toList());
    }

    private static LocalDate lastUse(List<LocalDate> uses) {
        return uses == null ? null : uses.stream().max(Comparator.naturalOrder()).orElse(null);
    }

    // ------------------------------------------------------------------ reading the plan

    @Transactional
    public WeeklyGridPlanDto plan() {
        LocalDate current = currentWeek();
        for (int i = 0; i < PLAN_WEEKS; i++) ensure(current.plusWeeks(i));

        List<WeeklyGridSlot> slots = slotRepository.findByWeekStartDateBetweenOrderByWeekStartDateAsc(
                current.minusWeeks(HISTORY_WEEKS), current.plusWeeks(PLAN_WEEKS - 1));
        Map<Long, List<LocalDate>> usesByGrid = usesByGrid();
        Map<Long, GridSummaryProjection> summaries = gridRepository.findSummariesByIdIn(
                        slots.stream().map(s -> s.getGrid().getId()).distinct().collect(Collectors.toList())).stream()
                .collect(Collectors.toMap(GridSummaryProjection::getId, g -> g));

        List<WeeklyGridPlanDto.Week> weeks = new ArrayList<>();
        List<WeeklyGridPlanDto.Week> history = new ArrayList<>();
        for (WeeklyGridSlot s : slots) {
            GridSummaryProjection g = summaries.get(s.getGrid().getId());
            if (g == null) continue;
            WeeklyGridPlanDto.Week w = new WeeklyGridPlanDto.Week(
                    s.getWeekStartDate(), s.getWeekStartDate().plusDays(6), s.getWeekStartDate().equals(current),
                    isLocked(s), lockReason(s), s.isManual(),
                    attemptRepository.countByGrid_IdAndCreatedAtGreaterThanEqual(g.getId(), s.getAssignedAt()),
                    toPoolGrid(g, usesByGrid.get(g.getId()), current));
            if (s.getWeekStartDate().isBefore(current)) history.add(0, w);
            else weeks.add(w);
        }

        List<GridSummaryProjection> drawable = gridRepository.findAllSummaries().stream()
                .filter(g -> g.getEntryCount() != null && g.getEntryCount() > 0)
                .filter(g -> !Boolean.TRUE.equals(g.getExcludedFromGridBattle()))
                .collect(Collectors.toList());
        int unused = (int) drawable.stream().filter(g -> !usesByGrid.containsKey(g.getId())).count();
        return new WeeklyGridPlanDto(current, weeks, history, drawable.size(), unused);
    }

    /** Every grid an admin could put in a week, filtered by title or category. */
    @Transactional(readOnly = true)
    public List<WeeklyGridPlanDto.PoolGrid> pool(String search) {
        LocalDate current = currentWeek();
        String term = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        Map<Long, List<LocalDate>> usesByGrid = usesByGrid();
        return gridRepository.findAllSummaries().stream()
                .filter(g -> g.getEntryCount() != null && g.getEntryCount() > 0)
                .filter(g -> term.isEmpty()
                        || (g.getTitle() != null && g.getTitle().toLowerCase(Locale.ROOT).contains(term))
                        || (g.getSport() != null && g.getSport().toLowerCase(Locale.ROOT).contains(term)))
                .map(g -> toPoolGrid(g, usesByGrid.get(g.getId()), current))
                // Never-used and long-unused grids first - those are the ones worth putting on.
                .sorted(Comparator.comparingInt(WeeklyGridPlanDto.PoolGrid::timesUsed)
                        .thenComparing(WeeklyGridPlanDto.PoolGrid::lastUsedWeek, Comparator.nullsFirst(Comparator.naturalOrder()))
                        .thenComparing(WeeklyGridPlanDto.PoolGrid::title, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .limit(POOL_SEARCH_LIMIT)
                .collect(Collectors.toList());
    }

    /** For each grid, every week it has a slot in (past, current and upcoming). */
    public Map<Long, List<LocalDate>> usesByGrid() {
        return slotRepository.findAllUses().stream()
                .collect(Collectors.groupingBy(WeeklyGridSlotRepository.SlotUse::getGridId,
                        Collectors.mapping(WeeklyGridSlotRepository.SlotUse::getWeekStartDate, Collectors.toList())));
    }

    private static WeeklyGridPlanDto.PoolGrid toPoolGrid(GridSummaryProjection g, List<LocalDate> uses, LocalDate current) {
        List<LocalDate> all = uses == null ? List.of() : uses;
        List<LocalDate> past = all.stream().filter(d -> d.isBefore(current)).sorted().collect(Collectors.toList());
        List<LocalDate> planned = all.stream().filter(d -> !d.isBefore(current)).sorted().collect(Collectors.toList());
        return new WeeklyGridPlanDto.PoolGrid(g.getId(), g.getTitle(), g.getSport(),
                g.getEntryCount() == null ? 0 : g.getEntryCount().intValue(), past.size(),
                past.isEmpty() ? null : past.get(past.size() - 1), planned,
                Boolean.TRUE.equals(g.getExcludedFromGridBattle()));
    }

    /**
     * Which of a grid's weeks an attempt belongs to: the latest week that had started when it was made (a grid
     * can run more than once), or its first week for an attempt made before any of them started.
     */
    public static LocalDate weekOfAttempt(List<LocalDate> gridWeeks, Instant createdAt) {
        if (gridWeeks == null || gridWeeks.isEmpty()) return null;
        LocalDate played = createdAt == null ? LocalDate.now() : createdAt.atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate best = null;
        LocalDate first = null;
        for (LocalDate w : gridWeeks) {
            if (first == null || w.isBefore(first)) first = w;
            if (!w.isAfter(played) && (best == null || w.isAfter(best))) best = w;
        }
        return best != null ? best : first;
    }

    private static String formatWeek(LocalDate monday) {
        return monday.get(java.time.temporal.IsoFields.WEEK_OF_WEEK_BASED_YEAR) + " ("
                + monday.format(DateTimeFormatter.ofPattern("d.M.yyyy")) + ")";
    }
}
