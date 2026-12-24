package com.quizapp.service;

import com.quizapp.config.WeeklyGridScheduleMigration;
import com.quizapp.dto.WeeklyGridPlanDto;
import com.quizapp.model.AppUser;
import com.quizapp.model.Athlete;
import com.quizapp.model.Lineup;
import com.quizapp.model.LineupAttempt;
import com.quizapp.model.LineupEntry;
import com.quizapp.model.WeeklyLineupSlot;
import com.quizapp.repository.AppUserRepository;
import com.quizapp.repository.AthleteRepository;
import com.quizapp.repository.LineupAttemptRepository;
import com.quizapp.repository.LineupRepository;
import com.quizapp.repository.WeeklyLineupSlotRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.Instant;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Ukens Starting XI drawn from an undated pool (WeeklyLineupScheduleService) - the same rules as Ukens grid (see
 * WeeklyGridScheduleServiceTest for the shared ranking): stored and stable, race-safe, changeable by an admin for
 * the next two weeks until a week locks, and old fixed-date boards carried over by the startup migration.
 *
 * Shared test database: mostly weeks far in the future, and every board made here is removed afterwards (which
 * removes its slots too - ON DELETE CASCADE).
 */
@SpringBootTest
class WeeklyLineupScheduleServiceTest {

    @Autowired private WeeklyLineupScheduleService service;
    @Autowired private WeeklyLineupSlotRepository slotRepository;
    @Autowired private LineupRepository lineupRepository;
    @Autowired private LineupAttemptRepository attemptRepository;
    @Autowired private AthleteRepository athleteRepository;
    @Autowired private AppUserRepository appUserRepository;
    @Autowired private LineupPlayService lineupPlayService;
    @Autowired private WeeklyGridScheduleMigration migration;
    @Autowired private JdbcTemplate jdbc;

    private final List<Long> boardsToRemove = new ArrayList<>();
    private final List<LocalDate> weeksToFree = new ArrayList<>();

    @AfterEach
    void cleanUp() {
        weeksToFree.forEach(w -> slotRepository.findByWeekStartDate(w).ifPresent(slotRepository::delete));
        for (Long id : boardsToRemove) {
            attemptRepository.findByLineup_Id(id).forEach(attemptRepository::delete);
            if (lineupRepository.existsById(id)) lineupRepository.deleteById(id);
        }
        boardsToRemove.clear();
        weeksToFree.clear();
    }

    private LocalDate farWeek(int offset) {
        LocalDate w = WeeklyGridScheduleService.currentWeek().plusWeeks(2000 + offset);
        weeksToFree.add(w);
        return w;
    }

    private Lineup newBoard(String title) {
        Lineup l = new Lineup();
        l.setTitle(title + " " + System.nanoTime());
        l.setTeamName("Arsenal");
        l.setOpponentName("Chelsea");
        l.setFormation("4-3-3");
        l.setMaxStrikes(3);
        // The battle modes draw from every board in the shared database - stay out of their way.
        l.setExcludedFromBattle(true);
        Athlete a = new Athlete();
        a.setName("Weekly XI player " + System.nanoTime());
        a.setSport(Lineup.CATEGORY);
        LineupEntry e = new LineupEntry();
        e.setAthlete(athleteRepository.save(a));
        e.setSlotIndex(0);
        e.setShirtNumber(1);
        l.setEntries(new HashSet<>(Set.of(e)));
        l = lineupRepository.save(l);
        boardsToRemove.add(l.getId());
        return l;
    }

    private void slot(LocalDate week, Lineup board) {
        weeksToFree.add(week);
        slotRepository.findByWeekStartDate(week).ifPresent(slotRepository::delete);
        slotRepository.save(new WeeklyLineupSlot(week, board, false, Instant.now()));
    }

    private void play(Lineup board) {
        AppUser u = new AppUser();
        u.setEmail("weekly-xi-" + System.nanoTime() + "@example.com");
        u.setName("Weekly XI player");
        u = appUserRepository.save(u);
        LineupAttempt a = new LineupAttempt();
        a.setLineup(board);
        a.setUser(u);
        attemptRepository.save(a);
    }

    private Long boardIn(LocalDate week) {
        return slotRepository.findByWeekStartDate(week).orElseThrow().getLineup().getId();
    }

    @Test
    void aWeekIsDrawnOnceAndThenStaysTheSame() {
        newBoard("Pool");
        LocalDate week = farWeek(1);

        Long first = service.ensure(week.plusDays(4)).orElseThrow().getLineup().getId();
        for (int i = 0; i < 5; i++) assertThat(service.ensure(week).orElseThrow().getLineup().getId()).isEqualTo(first);
        assertThat(slotRepository.findAll().stream().filter(s -> s.getWeekStartDate().equals(week))).hasSize(1);
    }

    @Test
    void racingRequestsForANewWeekAllGetTheSameBoard() throws Exception {
        newBoard("Race A");
        newBoard("Race B");
        LocalDate week = farWeek(2);

        ExecutorService pool = Executors.newFixedThreadPool(6);
        CountDownLatch go = new CountDownLatch(1);
        List<Future<Long>> results = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            results.add(pool.submit(() -> {
                go.await();
                return service.ensure(week).orElseThrow().getLineup().getId();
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
    void theDrawSkipsBoardsThatHaveAlreadyRunWhileUnusedOnesRemain() {
        Lineup used = newBoard("Already ran");
        used.setExcludedFromBattle(false);
        lineupRepository.save(used);
        slot(WeeklyGridScheduleService.currentWeek().minusWeeks(1900), used);
        Lineup fresh = newBoard("Never ran");
        fresh.setExcludedFromBattle(false);
        lineupRepository.save(fresh);

        LocalDate week = farWeek(3);
        for (int i = 0; i < 15; i++) {
            assertThat(service.pickRandom(week, null).orElseThrow()).isNotEqualTo(used.getId());
        }
    }

    @Test
    void anUpcomingWeekCanBeRerolledChosenAndKept() {
        Lineup a = newBoard("A");
        Lineup b = newBoard("B");
        LocalDate week = farWeek(4);
        slot(week, a);

        service.reroll(week);
        assertThat(boardIn(week)).isNotEqualTo(a.getId());

        service.choose(week, b.getId());
        assertThat(boardIn(week)).isEqualTo(b.getId());
        assertThat(slotRepository.findByWeekStartDate(week).orElseThrow().isManual()).isTrue();

        service.choose(week, a.getId());
        service.keep(week);
        assertThat(boardIn(week)).isEqualTo(a.getId());
    }

    @Test
    void choosingABoardPlannedForTheOtherUpcomingWeekSwapsTheTwoWeeks() {
        Lineup a = newBoard("A");
        Lineup b = newBoard("B");
        LocalDate next = WeeklyGridScheduleService.currentWeek().plusWeeks(1);
        LocalDate after = next.plusWeeks(1);
        slot(next, a);
        slot(after, b);

        service.choose(next, b.getId());

        assertThat(boardIn(next)).isEqualTo(b.getId());
        assertThat(boardIn(after)).isEqualTo(a.getId());
    }

    @Test
    void choosingABoardPlannedFurtherAheadMovesItAndFreesThatWeek() {
        Lineup a = newBoard("A");
        Lineup b = newBoard("B");
        LocalDate next = WeeklyGridScheduleService.currentWeek().plusWeeks(1);
        LocalDate farAway = farWeek(5);
        slot(next, a);
        slot(farAway, b);

        service.choose(next, b.getId());

        assertThat(boardIn(next)).isEqualTo(b.getId());
        assertThat(slotRepository.findByWeekStartDate(farAway)).isEmpty();
    }

    @Test
    void aWeekLocksOnceSomeoneHasPlayedItsBoard() {
        Lineup a = newBoard("A");
        Lineup b = newBoard("B");
        LocalDate week = farWeek(6);
        slot(week, a);
        play(a);

        assertThat(service.lockReason(slotRepository.findByWeekStartDate(week).orElseThrow()))
                .isEqualTo(WeeklyGridScheduleService.LOCK_PLAYED);
        assertThatThrownBy(() -> service.reroll(week)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.choose(week, b.getId())).isInstanceOf(IllegalArgumentException.class);
        assertThat(boardIn(week)).isEqualTo(a.getId());
    }

    @Test
    void theCurrentWeekCannotBeChanged() {
        Lineup a = newBoard("A");
        LocalDate current = WeeklyGridScheduleService.currentWeek();
        service.ensure(current);

        assertThat(service.lockReason(slotRepository.findByWeekStartDate(current).orElseThrow()))
                .isEqualTo(WeeklyGridScheduleService.LOCK_STARTED);
        assertThatThrownBy(() -> service.reroll(current)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.choose(current, a.getId())).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void planShowsThisWeekAndTheNextTwoAndMatchesWhatPlayersGet() {
        newBoard("Plan");
        WeeklyGridPlanDto plan = service.plan();

        assertThat(plan.weeks()).hasSize(3);
        assertThat(plan.weeks().get(0).current()).isTrue();
        assertThat(plan.weeks().get(0).locked()).isTrue();
        assertThat(plan.weeks().get(2).weekStart()).isEqualTo(plan.currentWeek().plusWeeks(2));
        assertThat(lineupPlayService.findActive("nobody@example.com"))
                .singleElement()
                .satisfies(l -> {
                    assertThat(l.getId()).isEqualTo(plan.weeks().get(0).grid().id());
                    assertThat(l.getWeekStartDate()).isEqualTo(plan.currentWeek());
                });
    }

    @Test
    void migrationCarriesOldBoardDatesIntoTheSchedule() {
        // The migration only runs against an empty schedule - set the shared one aside and put it back after.
        List<Object[]> saved = jdbc.query("SELECT week_start_date, lineup_id, manual, assigned_at FROM weekly_lineup_slots",
                (rs, i) -> new Object[]{rs.getDate(1), rs.getLong(2), rs.getBoolean(3), rs.getTimestamp(4)});
        List<Object[]> legacy = jdbc.query("SELECT id, week_start_date FROM lineups WHERE week_start_date IS NOT NULL",
                (rs, i) -> new Object[]{rs.getLong(1), rs.getDate(2)});
        jdbc.update("DELETE FROM weekly_lineup_slots");
        jdbc.update("UPDATE lineups SET week_start_date = NULL");
        try {
            LocalDate current = WeeklyGridScheduleService.currentWeek();
            Lineup past = newBoard("Past");
            Lineup future = newBoard("Future");
            Lineup sameWeekLater = newBoard("Same week, made later");
            Lineup undated = newBoard("Undated");
            jdbc.update("UPDATE lineups SET week_start_date = ? WHERE id = ?", java.sql.Date.valueOf(current.minusWeeks(4)), past.getId());
            jdbc.update("UPDATE lineups SET week_start_date = ? WHERE id = ?", java.sql.Date.valueOf(current.plusWeeks(2).plusDays(3)), future.getId());
            jdbc.update("UPDATE lineups SET week_start_date = ? WHERE id = ?", java.sql.Date.valueOf(current.plusWeeks(2)), sameWeekLater.getId());

            migration.relaxLegacyLineupDateColumn();
            migration.carryOverLineupDates();

            assertThat(boardIn(current.minusWeeks(4))).isEqualTo(past.getId());
            WeeklyLineupSlot planned = slotRepository.findByWeekStartDate(current.plusWeeks(2)).orElseThrow();
            assertThat(planned.getLineup().getId()).isEqualTo(future.getId());
            assertThat(planned.isManual()).isTrue();
            assertThat(service.isLocked(planned)).isFalse();
            assertThat(slotRepository.findByLineup_Id(sameWeekLater.getId())).isEmpty();
            assertThat(slotRepository.findByLineup_Id(undated.getId())).isEmpty();
            assertThat(slotRepository.count()).isEqualTo(2);
            // Played weeks still show the right board.
            assertThat(lineupPlayService.findArchive("nobody@example.com"))
                    .anySatisfy(l -> {
                        assertThat(l.getId()).isEqualTo(past.getId());
                        assertThat(l.getWeekStartDate()).isEqualTo(current.minusWeeks(4));
                    });

            // Runs once: a changed plan is not overwritten by the old dates on the next startup.
            service.choose(current.plusWeeks(2), undated.getId());
            migration.carryOverLineupDates();
            assertThat(boardIn(current.plusWeeks(2))).isEqualTo(undated.getId());
        } finally {
            jdbc.update("DELETE FROM weekly_lineup_slots");
            jdbc.update("UPDATE lineups SET week_start_date = NULL");
            for (Object[] l : legacy) jdbc.update("UPDATE lineups SET week_start_date = ? WHERE id = ?", l[1], l[0]);
            for (Object[] s : saved) {
                jdbc.update("INSERT INTO weekly_lineup_slots (week_start_date, lineup_id, manual, assigned_at) VALUES (?, ?, ?, ?)",
                        s[0], s[1], s[2], s[3]);
            }
        }
    }
}
