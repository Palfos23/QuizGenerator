package com.quizapp.service;

import com.quizapp.dto.DailyQuizWeeklyDto;
import com.quizapp.model.GridAttempt;
import com.quizapp.model.LineupAttempt;
import com.quizapp.repository.GridAttemptRepository;
import com.quizapp.repository.LineupAttemptRepository;
import com.quizapp.repository.WeeklyGridSlotRepository;
import com.quizapp.repository.WeeklyLineupSlotRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Weekly standings for the two weekly games (Weekly Grid and Starting XI), shaped like the daily
 * quiz's (DailyQuizWeeklyDto) so the front end shows them in the same panel: a week runs Monday to
 * Sunday, counted by when each board went live, a player's weekly total is what they found across
 * that week's boards, and the highest total wins (a tie shares it).
 *
 * Like each board's own leaderboard, only completed attempts count, and players who've opted out are
 * left out (apart from seeing their own row). For grids, overtime solves don't count toward the score.
 * `daysPlayed` in the shared DTO is the number of boards the player completed that week.
 */
@Service
public class WeeklyBoardStandingsService {

    // How many finished weeks' winners to list below the current standings.
    static final int PAST_WEEKS = 10;

    private final GridAttemptRepository gridAttemptRepository;
    private final LineupAttemptRepository lineupAttemptRepository;
    private final WeeklyGridSlotRepository slotRepository;
    private final WeeklyLineupSlotRepository lineupSlotRepository;

    public WeeklyBoardStandingsService(GridAttemptRepository gridAttemptRepository,
                                        LineupAttemptRepository lineupAttemptRepository,
                                        WeeklyGridSlotRepository slotRepository,
                                        WeeklyLineupSlotRepository lineupSlotRepository) {
        this.gridAttemptRepository = gridAttemptRepository;
        this.slotRepository = slotRepository;
        this.lineupSlotRepository = lineupSlotRepository;
        this.lineupAttemptRepository = lineupAttemptRepository;
    }

    /** One completed attempt, reduced to what the standings need. */
    record Row(Long userId, String userName, String userEmail, LocalDate weekStart, int score, boolean includeOnLeaderboard) {}

    @Transactional(readOnly = true)
    public DailyQuizWeeklyDto getGridWeekly(String requestingEmail) {
        return getGridWeekly(requestingEmail, LocalDate.now());
    }

    @Transactional(readOnly = true)
    DailyQuizWeeklyDto getGridWeekly(String requestingEmail, LocalDate today) {
        LocalDate thisMonday = weekStart(today);
        LocalDate from = thisMonday.minusWeeks(PAST_WEEKS);
        // Which grid ran which week lives in WeeklyGridSlot. A grid can run more than once, so each attempt is
        // placed in the week of the run it was made during (WeeklyGridScheduleService.weekOfAttempt).
        Map<Long, List<LocalDate>> weeksByGrid = slotRepository.findAllUses().stream()
                .collect(Collectors.groupingBy(WeeklyGridSlotRepository.SlotUse::getGridId,
                        Collectors.mapping(WeeklyGridSlotRepository.SlotUse::getWeekStartDate, Collectors.toList())));
        List<Long> gridIds = slotRepository.findByWeekStartDateBetweenOrderByWeekStartDateAsc(from, thisMonday).stream()
                .map(s -> s.getGrid().getId()).distinct().collect(Collectors.toList());
        if (gridIds.isEmpty()) return build(List.of(), requestingEmail, thisMonday);
        List<Row> rows = gridAttemptRepository.findByGrid_IdIn(gridIds).stream()
                .filter(GridAttempt::isCompleted)
                .map(a -> {
                    LocalDate week = WeeklyGridScheduleService.weekOfAttempt(weeksByGrid.get(a.getGrid().getId()), a.getCreatedAt());
                    if (week == null || week.isBefore(from) || week.isAfter(thisMonday)) return null;
                    return new Row(a.getUser().getId(), a.getUser().getName(), a.getUser().getEmail(), week,
                            a.getSolvedEntryIds().size() - a.getOvertimeSolvedEntryIds().size(), a.isIncludeOnLeaderboard());
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        return build(rows, requestingEmail, thisMonday);
    }

    @Transactional(readOnly = true)
    public DailyQuizWeeklyDto getLineupWeekly(String requestingEmail) {
        return getLineupWeekly(requestingEmail, LocalDate.now());
    }

    @Transactional(readOnly = true)
    DailyQuizWeeklyDto getLineupWeekly(String requestingEmail, LocalDate today) {
        LocalDate thisMonday = weekStart(today);
        LocalDate from = thisMonday.minusWeeks(PAST_WEEKS);
        // Same as the grid standings above, from WeeklyLineupSlot.
        Map<Long, List<LocalDate>> weeksByLineup = lineupSlotRepository.findAllUses().stream()
                .collect(Collectors.groupingBy(WeeklyGridSlotRepository.SlotUse::getGridId,
                        Collectors.mapping(WeeklyGridSlotRepository.SlotUse::getWeekStartDate, Collectors.toList())));
        List<Long> lineupIds = lineupSlotRepository.findByWeekStartDateBetweenOrderByWeekStartDateAsc(from, thisMonday).stream()
                .map(s -> s.getLineup().getId()).distinct().collect(Collectors.toList());
        if (lineupIds.isEmpty()) return build(List.of(), requestingEmail, thisMonday);
        List<Row> rows = lineupAttemptRepository.findByLineup_IdIn(lineupIds).stream()
                .filter(LineupAttempt::isCompleted)
                .map(a -> {
                    LocalDate week = WeeklyGridScheduleService.weekOfAttempt(weeksByLineup.get(a.getLineup().getId()), a.getCreatedAt());
                    if (week == null || week.isBefore(from) || week.isAfter(thisMonday)) return null;
                    return new Row(a.getUser().getId(), a.getUser().getName(), a.getUser().getEmail(), week,
                            a.getSolvedEntryIds().size(), a.isIncludeOnLeaderboard());
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        return build(rows, requestingEmail, thisMonday);
    }

    static DailyQuizWeeklyDto build(List<Row> all, String requestingEmail, LocalDate thisMonday) {
        LocalDate thisSunday = thisMonday.plusDays(6);
        DailyQuizWeeklyDto.WeekDto current = new DailyQuizWeeklyDto.WeekDto(
                thisMonday, thisSunday, standings(inWeek(all, thisMonday), requestingEmail));

        List<DailyQuizWeeklyDto.PastWeekDto> past = new ArrayList<>();
        for (int k = 1; k <= PAST_WEEKS; k++) {
            LocalDate start = thisMonday.minusWeeks(k);
            // Winners are named from opted-in results only, whoever is asking.
            List<DailyQuizWeeklyDto.StandingDto> ranked = standings(inWeek(all, start), null);
            if (ranked.isEmpty()) continue;
            int top = ranked.get(0).getTotal();
            List<String> winners = ranked.stream().filter(s -> s.getTotal() == top)
                    .map(DailyQuizWeeklyDto.StandingDto::getPlayerName).collect(Collectors.toList());
            past.add(new DailyQuizWeeklyDto.PastWeekDto(start, start.plusDays(6), winners, top, false));
        }
        return new DailyQuizWeeklyDto(current, past);
    }

    static LocalDate weekStart(LocalDate date) {
        return date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    private static List<Row> inWeek(List<Row> all, LocalDate monday) {
        return all.stream().filter(r -> r.weekStart().equals(monday)).collect(Collectors.toList());
    }

    /** Ranked best first. A row counts if its owner is on the leaderboard - or is the one asking about themselves. */
    private static List<DailyQuizWeeklyDto.StandingDto> standings(List<Row> rows, String requestingEmail) {
        Map<Long, List<Row>> byUser = rows.stream()
                .filter(r -> r.includeOnLeaderboard() || (requestingEmail != null && requestingEmail.equals(r.userEmail())))
                .collect(Collectors.groupingBy(Row::userId));

        return byUser.values().stream().map(mine -> {
            Row first = mine.get(0);
            return new DailyQuizWeeklyDto.StandingDto(first.userName(), mine.stream().mapToInt(Row::score).sum(), mine.size(),
                    requestingEmail != null && Objects.equals(requestingEmail, first.userEmail()));
        }).sorted(Comparator.comparingInt(DailyQuizWeeklyDto.StandingDto::getTotal).reversed()
                .thenComparing(DailyQuizWeeklyDto.StandingDto::getPlayerName, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }
}
