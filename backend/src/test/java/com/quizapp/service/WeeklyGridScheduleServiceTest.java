package com.quizapp.service;

import com.quizapp.config.WeeklyGridScheduleMigration;
import com.quizapp.dto.WeeklyGridPlanDto;
import com.quizapp.model.AppUser;
import com.quizapp.model.Athlete;
import com.quizapp.model.Grid;
import com.quizapp.model.GridAttempt;
import com.quizapp.model.GridEntry;
import com.quizapp.model.WeeklyGridSlot;
import com.quizapp.repository.AppUserRepository;
import com.quizapp.repository.AthleteRepository;
import com.quizapp.repository.GridAttemptRepository;
import com.quizapp.repository.GridRepository;
import com.quizapp.repository.WeeklyGridSlotRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Ukens grid drawn from an undated pool (WeeklyGridScheduleService): the draw is stored and stable, prefers unused
 * grids, survives two requests racing for the same week, can be changed by an admin until the week locks, and
 * old fixed-date grids are carried over by WeeklyGridScheduleMigration.
 *
 * The suite shares one database, so these tests mostly work on weeks far in the future (nobody else touches
 * them) and remove every grid they made - which also removes their slots (ON DELETE CASCADE).
 */
@SpringBootTest
class WeeklyGridScheduleServiceTest {

    @Autowired private WeeklyGridScheduleService service;
    @Autowired private WeeklyGridSlotRepository slotRepository;
    @Autowired private GridRepository gridRepository;
    @Autowired private GridAttemptRepository attemptRepository;
    @Autowired private AthleteRepository athleteRepository;
    @Autowired private AppUserRepository appUserRepository;
    @Autowired private GridPlayService gridPlayService;
    @Autowired private WeeklyGridScheduleMigration migration;
    @Autowired private JdbcTemplate jdbc;

    private final List<Long> gridsToRemove = new ArrayList<>();
    private final List<LocalDate> weeksToFree = new ArrayList<>();

    @AfterEach
    void cleanUp() {
        weeksToFree.forEach(w -> slotRepository.findByWeekStartDate(w).ifPresent(slotRepository::delete));
        for (Long id : gridsToRemove) {
            attemptRepository.findByGrid_Id(id).forEach(attemptRepository::delete);
            if (gridRepository.existsById(id)) gridRepository.deleteById(id);
        }
        gridsToRemove.clear();
        weeksToFree.clear();
    }

    // A week nobody else's test will ever ask for (one per test, so leftovers can't collide).
    private LocalDate farWeek(int offset) {
        LocalDate w = WeeklyGridScheduleService.currentWeek().plusWeeks(1000 + offset);
        weeksToFree.add(w);
        return w;
    }

    private Grid newGrid(String title) {
        Grid g = new Grid();
        g.setTitle(title + " " + System.nanoTime());
        g.setSport("Football");
        g.setMaxStrikes(3);
        // Grid Battle tests draw from every grid in the shared database - stay out of their way.
        g.setExcludedFromGridBattle(true);
        Set<GridEntry> entries = new HashSet<>();
        for (int i = 0; i < 2; i++) {
            Athlete a = new Athlete();
            a.setName("Weekly subject " + System.nanoTime());
            a.setSport("Football");
            GridEntry e = new GridEntry();
            e.setAthlete(athleteRepository.save(a));
            e.setOrderIndex(i);
            e.setHintLabel("Goals");
            e.setHintValue(10 + i);
            entries.add(e);
        }
        g.setEntries(entries);
        g = gridRepository.save(g);
        gridsToRemove.add(g.getId());
        return g;
    }

    private WeeklyGridSlot slot(LocalDate week, Grid grid) {
        weeksToFree.add(week);
        return slotRepository.save(new WeeklyGridSlot(week, grid, false, Instant.now()));
    }

    private void play(Grid grid) {
        AppUser u = new AppUser();
        u.setEmail("weekly-" + System.nanoTime() + "@example.com");
        u.setName("Weekly player");
        u = appUserRepository.save(u);
        GridAttempt a = new GridAttempt();
        a.setGrid(grid);
        a.setUser(u);
        attemptRepository.save(a);
    }

    // ------------------------------------------------------------------ drawing

    @Test
    void aWeekIsDrawnOnceAndThenStaysTheSame() {
        newGrid("Pool");
        LocalDate week = farWeek(1);

        WeeklyGridSlot first = service.ensure(week.plusDays(3)).orElseThrow(); // any day of the week
        assertThat(first.getWeekStartDate()).isEqualTo(week);
        assertThat(first.isManual()).isFalse();
        for (int i = 0; i < 5; i++) {
            assertThat(service.ensure(week).orElseThrow().getGrid().getId()).isEqualTo(first.getGrid().getId());
        }
        assertThat(slotRepository.findAll().stream().filter(s -> s.getWeekStartDate().equals(week))).hasSize(1);
    }

    @Test
    void racingRequestsForANewWeekAllGetTheSameGrid() throws Exception {
        newGrid("Race A");
        newGrid("Race B");
        LocalDate week = farWeek(2);

        int threads = 6;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch go = new CountDownLatch(1);
        List<Future<Long>> results = new ArrayList<>();
        for (int i = 0; i < threads; i++) {
            results.add(pool.submit(() -> {
                go.await();
                return service.ensure(week).orElseThrow().getGrid().getId();
            }));
        }
        go.countDown();
        Set<Long> picked = new HashSet<>();
        for (Future<Long> f : results) picked.add(f.get(30, TimeUnit.SECONDS));
        pool.shutdown();

        assertThat(picked).hasSize(1);
        assertThat(slotRepository.findAll().stream().filter(s -> s.getWeekStartDate().equals(week))).hasSize(1);
    }

    @Test
    void shortlistPrefersUnusedThenFewestUsesThenLongestAgo() {
        LocalDate now = LocalDate.of(2026, 1, 5);
        Map<Long, List<LocalDate>> uses = Map.of(
                1L, List.of(now.minusWeeks(30)),
                2L, List.of(now.minusWeeks(40), now.minusWeeks(2)),
                3L, List.of(now.minusWeeks(10)));

        // A never-used grid always wins over used ones.
        for (int i = 0; i < 20; i++) {
            assertThat(WeeklyGridScheduleService.shortlist(List.of(1L, 2L, 3L, 4L), uses)).containsExactly(4L);
        }
        // All used: only the ones used the fewest times, longest-ago first.
        assertThat(WeeklyGridScheduleService.shortlist(List.of(1L, 2L, 3L), uses)).containsExactly(1L, 3L);
        // Never more than SHORTLIST to choose between.
        List<Long> many = new ArrayList<>();
        for (long id = 10; id < 30; id++) many.add(id);
        assertThat(WeeklyGridScheduleService.shortlist(many, Map.of())).hasSize(WeeklyGridScheduleService.SHORTLIST);
    }

    @Test
    void theDrawSkipsGridsThatHaveAlreadyRunWhileUnusedOnesRemain() {
        Grid used = newGrid("Already ran");
        used.setExcludedFromGridBattle(false); // drawable, but it has run before
        gridRepository.save(used);
        slot(WeeklyGridScheduleService.currentWeek().minusWeeks(900), used);
        newGrid("Never ran"); // retired grids are skipped by the draw...
        Grid fresh = newGrid("Never ran either");
        fresh.setExcludedFromGridBattle(false);
        gridRepository.save(fresh);

        LocalDate week = farWeek(3);
        for (int i = 0; i < 15; i++) {
            Long pick = service.pickRandom(week, null).orElseThrow();
            assertThat(pick).isNotEqualTo(used.getId());
        }
    }

    @Test
    void aGridLinedUpForAnotherUpcomingWeekIsNotDrawnAgain() {
        Grid only = newGrid("Lined up");
        only.setExcludedFromGridBattle(false);
        gridRepository.save(only);
        slot(farWeek(4), only);
        Grid other = newGrid("Free");
        other.setExcludedFromGridBattle(false);
        gridRepository.save(other);

        LocalDate week = farWeek(5);
        for (int i = 0; i < 15; i++) {
            assertThat(service.pickRandom(week, null).orElseThrow()).isNotEqualTo(only.getId());
        }
    }

    // ------------------------------------------------------------------ locking and admin changes

    @Test
    void anUpcomingWeekCanBeRerolledChosenAndKept() {
        Grid a = newGrid("A");
        Grid b = newGrid("B");
        LocalDate week = farWeek(6);
        slot(week, a);

        assertThat(service.isLocked(slotRepository.findByWeekStartDate(week).orElseThrow())).isFalse();

        service.reroll(week);
        WeeklyGridSlot rerolled = slotRepository.findByWeekStartDate(week).orElseThrow();
        assertThat(rerolled.getGrid().getId()).isNotEqualTo(a.getId());
        assertThat(rerolled.isManual()).isFalse();

        service.choose(week, b.getId());
        WeeklyGridSlot chosen = slotRepository.findByWeekStartDate(week).orElseThrow();
        assertThat(chosen.getGrid().getId()).isEqualTo(b.getId());
        assertThat(chosen.isManual()).isTrue();

        service.choose(week, a.getId());
        service.keep(week);
        WeeklyGridSlot kept = slotRepository.findByWeekStartDate(week).orElseThrow();
        assertThat(kept.getGrid().getId()).isEqualTo(a.getId());
        assertThat(kept.isManual()).isTrue();
    }

    @Test
    void choosingAGridPlannedForTheOtherUpcomingWeekSwapsTheTwoWeeks() {
        Grid a = newGrid("A");
        Grid b = newGrid("B");
        LocalDate next = WeeklyGridScheduleService.currentWeek().plusWeeks(1);
        LocalDate after = next.plusWeeks(1);
        slotRepository.findByWeekStartDate(next).ifPresent(slotRepository::delete);
        slotRepository.findByWeekStartDate(after).ifPresent(slotRepository::delete);
        slot(next, a);
        slot(after, b);

        service.choose(next, b.getId());

        assertThat(slotRepository.findByWeekStartDate(next).orElseThrow().getGrid().getId()).isEqualTo(b.getId());
        assertThat(slotRepository.findByWeekStartDate(after).orElseThrow().getGrid().getId()).isEqualTo(a.getId());
    }

    @Test
    void choosingAGridPlannedFurtherAheadMovesItAndFreesThatWeek() {
        Grid a = newGrid("A");
        Grid b = newGrid("B");
        LocalDate next = WeeklyGridScheduleService.currentWeek().plusWeeks(1);
        LocalDate farAway = farWeek(8);
        slotRepository.findByWeekStartDate(next).ifPresent(slotRepository::delete);
        slot(next, a);
        slot(farAway, b);

        service.choose(next, b.getId());

        assertThat(slotRepository.findByWeekStartDate(next).orElseThrow().getGrid().getId()).isEqualTo(b.getId());
        assertThat(slotRepository.findByWeekStartDate(farAway)).isEmpty(); // drawn again when it comes up
    }

    @Test
    void aGridCannotBeTakenFromAWeekThatIsLocked() {
        Grid a = newGrid("A");
        Grid b = newGrid("B");
        LocalDate first = farWeek(7);
        LocalDate played = farWeek(11);
        slot(first, a);
        slot(played, b);
        play(b);

        assertThatThrownBy(() -> service.choose(first, b.getId()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("låst");
        assertThat(slotRepository.findByWeekStartDate(first).orElseThrow().getGrid().getId()).isEqualTo(a.getId());
        assertThat(slotRepository.findByWeekStartDate(played).orElseThrow().getGrid().getId()).isEqualTo(b.getId());
    }

    @Test
    void aWeekLocksOnceSomeoneHasPlayedItsGrid() {
        Grid a = newGrid("A");
        Grid b = newGrid("B");
        LocalDate week = farWeek(9);
        slot(week, a);
        play(a);

        WeeklyGridSlot slot = slotRepository.findByWeekStartDate(week).orElseThrow();
        assertThat(service.lockReason(slot)).isEqualTo(WeeklyGridScheduleService.LOCK_PLAYED);
        assertThatThrownBy(() -> service.reroll(week)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.choose(week, b.getId())).isInstanceOf(IllegalArgumentException.class);
        assertThat(slotRepository.findByWeekStartDate(week).orElseThrow().getGrid().getId()).isEqualTo(a.getId());
    }

    @Test
    void anOlderPlayFromAnEarlierRunDoesNotLockTheWeek() {
        Grid a = newGrid("A");
        play(a); // played during an earlier run, before it was put in this week
        LocalDate week = farWeek(10);
        WeeklyGridSlot s = slotRepository.save(new WeeklyGridSlot(week, a, false, Instant.now().plusSeconds(5)));

        assertThat(service.lockReason(s)).isNull();
    }

    @Test
    void theCurrentWeekAndPastWeeksCannotBeChanged() {
        Grid a = newGrid("A");
        LocalDate current = WeeklyGridScheduleService.currentWeek();
        service.ensure(current);

        assertThat(service.lockReason(slotRepository.findByWeekStartDate(current).orElseThrow()))
                .isEqualTo(WeeklyGridScheduleService.LOCK_STARTED);
        assertThatThrownBy(() -> service.reroll(current)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.choose(current, a.getId())).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.reroll(current.minusWeeks(3))).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void planShowsTheCurrentAndUpcomingWeeksWithTheirGrids() {
        newGrid("Plan");
        WeeklyGridPlanDto plan = service.plan();

        assertThat(plan.weeks()).hasSize(WeeklyGridScheduleService.PLAN_WEEKS);
        assertThat(plan.weeks().get(0).current()).isTrue();
        assertThat(plan.weeks().get(0).locked()).isTrue();
        assertThat(plan.weeks().get(1).weekStart()).isEqualTo(plan.currentWeek().plusWeeks(1));
        assertThat(plan.weeks()).allSatisfy(w -> assertThat(w.grid()).isNotNull());
        // Different grids each week when the pool allows it.
        if (plan.poolSize() >= WeeklyGridScheduleService.PLAN_WEEKS) {
            assertThat(plan.weeks().stream().map(w -> w.grid().id()).distinct()).hasSize(WeeklyGridScheduleService.PLAN_WEEKS);
        }
        // Whatever the planning page shows for this week is what players get.
        assertThat(gridPlayService.findActive("nobody@example.com"))
                .singleElement()
                .satisfies(g -> {
                    assertThat(g.getId()).isEqualTo(plan.weeks().get(0).grid().id());
                    assertThat(g.getWeekStartDate()).isEqualTo(plan.currentWeek());
                });
    }

    @Test
    void attemptsArePlacedInTheRunTheyWereMadeDuring() {
        LocalDate w1 = LocalDate.of(2026, 1, 5);
        LocalDate w2 = LocalDate.of(2026, 6, 1);
        List<LocalDate> weeks = List.of(w2, w1);
        ZoneId zone = ZoneId.systemDefault();

        assertThat(WeeklyGridScheduleService.weekOfAttempt(weeks, w1.plusDays(2).atStartOfDay(zone).toInstant())).isEqualTo(w1);
        assertThat(WeeklyGridScheduleService.weekOfAttempt(weeks, w1.plusWeeks(5).atStartOfDay(zone).toInstant())).isEqualTo(w1);
        assertThat(WeeklyGridScheduleService.weekOfAttempt(weeks, w2.plusDays(1).atStartOfDay(zone).toInstant())).isEqualTo(w2);
        // Played before its first week started (e.g. an admin trying it out) - counts towards the first week.
        assertThat(WeeklyGridScheduleService.weekOfAttempt(weeks, w1.minusDays(3).atStartOfDay(zone).toInstant())).isEqualTo(w1);
        assertThat(WeeklyGridScheduleService.weekOfAttempt(List.of(), Instant.now())).isNull();
    }

    // ------------------------------------------------------------------ migration

    @Test
    void migrationCarriesOldDatesIntoTheSchedule() {
        // The migration only runs against an empty schedule - set the shared one aside and put it back after.
        List<Object[]> saved = jdbc.query("SELECT week_start_date, grid_id, manual, assigned_at FROM weekly_grid_slots",
                (rs, i) -> new Object[]{rs.getDate(1), rs.getLong(2), rs.getBoolean(3), rs.getTimestamp(4)});
        List<Object[]> legacy = jdbc.query("SELECT id, week_start_date FROM grids WHERE week_start_date IS NOT NULL",
                (rs, i) -> new Object[]{rs.getLong(1), rs.getDate(2)});
        jdbc.update("DELETE FROM weekly_grid_slots");
        jdbc.update("UPDATE grids SET week_start_date = NULL");
        try {
            LocalDate current = WeeklyGridScheduleService.currentWeek();
            Grid past = newGrid("Past");
            Grid future = newGrid("Future");
            Grid sameWeekLater = newGrid("Same week, made later");
            Grid undated = newGrid("Undated");
            jdbc.update("UPDATE grids SET week_start_date = ? WHERE id = ?", java.sql.Date.valueOf(current.minusWeeks(2)), past.getId());
            // Not a Monday: still lands on its week.
            jdbc.update("UPDATE grids SET week_start_date = ? WHERE id = ?", java.sql.Date.valueOf(current.plusWeeks(3).plusDays(2)), future.getId());
            jdbc.update("UPDATE grids SET week_start_date = ? WHERE id = ?", java.sql.Date.valueOf(current.plusWeeks(3)), sameWeekLater.getId());

            migration.relaxLegacyDateColumn();
            migration.carryOverDates();

            assertThat(slotRepository.findByWeekStartDate(current.minusWeeks(2)).orElseThrow().getGrid().getId()).isEqualTo(past.getId());
            WeeklyGridSlot planned = slotRepository.findByWeekStartDate(current.plusWeeks(3)).orElseThrow();
            assertThat(planned.getGrid().getId()).isEqualTo(future.getId());
            assertThat(planned.isManual()).isTrue();
            assertThat(service.isLocked(planned)).isFalse();
            assertThat(slotRepository.findByGrid_Id(sameWeekLater.getId())).isEmpty();
            assertThat(slotRepository.findByGrid_Id(undated.getId())).isEmpty();
            assertThat(slotRepository.count()).isEqualTo(2);

            // Runs once: a changed plan is not overwritten by the old dates on the next startup.
            service.choose(current.plusWeeks(3), undated.getId());
            migration.carryOverDates();
            assertThat(slotRepository.findByWeekStartDate(current.plusWeeks(3)).orElseThrow().getGrid().getId()).isEqualTo(undated.getId());
            assertThat(slotRepository.count()).isEqualTo(2);
        } finally {
            jdbc.update("DELETE FROM weekly_grid_slots");
            jdbc.update("UPDATE grids SET week_start_date = NULL");
            for (Object[] l : legacy) jdbc.update("UPDATE grids SET week_start_date = ? WHERE id = ?", l[1], l[0]);
            for (Object[] s : saved) {
                jdbc.update("INSERT INTO weekly_grid_slots (week_start_date, grid_id, manual, assigned_at) VALUES (?, ?, ?, ?)",
                        s[0], s[1], s[2], s[3]);
            }
        }
    }
}
