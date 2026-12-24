package com.quizapp.service;

import com.quizapp.config.RequestLang;
import com.quizapp.dto.AdminStatisticsDto;
import com.quizapp.dto.AdminStatisticsDto.CountEntry;
import com.quizapp.dto.AdminStatisticsDto.DailyQuizDayStat;
import com.quizapp.model.DailyQuizAttemptStatus;
import com.quizapp.model.DailyQuizResult;
import com.quizapp.model.LineupAttempt;
import com.quizapp.model.ReportStatus;
import com.quizapp.model.SubmissionStatus;
import com.quizapp.repository.DailyQuizAttemptRepository;
import com.quizapp.repository.DailyQuizResultRepository;
import com.quizapp.repository.LineupAttemptRepository;
import com.quizapp.repository.LineupSummaryProjection;
import com.quizapp.repository.QuestionRepository;
import com.quizapp.repository.ReportRepository;
import com.quizapp.repository.SubmittedQuestionRepository;
import com.quizapp.dto.AdminStatisticsDto.WeeklyGridStat;
import com.quizapp.model.Athlete;
import com.quizapp.model.BattleGameType;
import com.quizapp.model.Grid;
import com.quizapp.model.GridAttempt;
import com.quizapp.model.TensionQuestion;
import com.quizapp.repository.AppUserRepository;
import com.quizapp.repository.AthleteRepository;
import com.quizapp.repository.BullseyeQuestionRepository;
import com.quizapp.repository.FiveOhOneCategoryRepository;
import com.quizapp.repository.FlashbackYearRepository;
import com.quizapp.repository.GridAttemptRepository;
import com.quizapp.repository.GridCategoryRepository;
import com.quizapp.repository.GridRepository;
import com.quizapp.repository.ImposterGridRepository;
import com.quizapp.repository.LineupRepository;
import com.quizapp.repository.PenaltyShootoutRepository;
import com.quizapp.repository.TensionQuestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Assembles the admin Statistics page payload. Read-only and intentionally
 * straightforward - every collection it groups over (grids, athletes, tension
 * questions, users) is small enough to pull in full and tally in memory rather
 * than pushing a dozen aggregate queries into the repositories.
 */
@Service
public class StatisticsService {

    private final AppUserRepository appUserRepository;
    private final AthleteRepository athleteRepository;
    private final GridCategoryRepository gridCategoryRepository;
    private final GridRepository gridRepository;
    private final GridAttemptRepository gridAttemptRepository;
    @org.springframework.beans.factory.annotation.Autowired
    private com.quizapp.repository.WeeklyGridSlotRepository weeklyGridSlotRepository;
    @org.springframework.beans.factory.annotation.Autowired
    private com.quizapp.repository.WeeklyLineupSlotRepository weeklyLineupSlotRepository;
    private final LineupRepository lineupRepository;
    private final ImposterGridRepository imposterGridRepository;
    private final BullseyeQuestionRepository bullseyeQuestionRepository;
    private final FiveOhOneCategoryRepository fiveOhOneCategoryRepository;
    private final TensionQuestionRepository tensionQuestionRepository;
    private final PenaltyShootoutRepository penaltyShootoutRepository;
    private final FlashbackYearRepository flashbackYearRepository;
    private final GamePlayEventService gamePlayEventService;
    private final QuestionRepository questionRepository;
    private final SubmittedQuestionRepository submittedQuestionRepository;
    private final ReportRepository reportRepository;
    private final DailyQuizResultRepository dailyQuizResultRepository;
    private final DailyQuizAttemptRepository dailyQuizAttemptRepository;
    private final LineupAttemptRepository lineupAttemptRepository;

    public StatisticsService(AppUserRepository appUserRepository,
                             AthleteRepository athleteRepository,
                             GridCategoryRepository gridCategoryRepository,
                             GridRepository gridRepository,
                             GridAttemptRepository gridAttemptRepository,
                             LineupRepository lineupRepository,
                             ImposterGridRepository imposterGridRepository,
                             BullseyeQuestionRepository bullseyeQuestionRepository,
                             FiveOhOneCategoryRepository fiveOhOneCategoryRepository,
                             TensionQuestionRepository tensionQuestionRepository,
                             PenaltyShootoutRepository penaltyShootoutRepository,
                             FlashbackYearRepository flashbackYearRepository,
                             GamePlayEventService gamePlayEventService,
                             QuestionRepository questionRepository,
                             SubmittedQuestionRepository submittedQuestionRepository,
                             ReportRepository reportRepository,
                             DailyQuizResultRepository dailyQuizResultRepository,
                             DailyQuizAttemptRepository dailyQuizAttemptRepository,
                             LineupAttemptRepository lineupAttemptRepository) {
        this.appUserRepository = appUserRepository;
        this.athleteRepository = athleteRepository;
        this.gridCategoryRepository = gridCategoryRepository;
        this.gridRepository = gridRepository;
        this.gridAttemptRepository = gridAttemptRepository;
        this.lineupRepository = lineupRepository;
        this.imposterGridRepository = imposterGridRepository;
        this.bullseyeQuestionRepository = bullseyeQuestionRepository;
        this.fiveOhOneCategoryRepository = fiveOhOneCategoryRepository;
        this.tensionQuestionRepository = tensionQuestionRepository;
        this.penaltyShootoutRepository = penaltyShootoutRepository;
        this.flashbackYearRepository = flashbackYearRepository;
        this.gamePlayEventService = gamePlayEventService;
        this.questionRepository = questionRepository;
        this.submittedQuestionRepository = submittedQuestionRepository;
        this.reportRepository = reportRepository;
        this.dailyQuizResultRepository = dailyQuizResultRepository;
        this.dailyQuizAttemptRepository = dailyQuizAttemptRepository;
        this.lineupAttemptRepository = lineupAttemptRepository;
    }

    @Transactional(readOnly = true)
    public AdminStatisticsDto build() {
        AdminStatisticsDto dto = new AdminStatisticsDto();

        dto.setTotalUsers(appUserRepository.count());
        dto.setTotalSubjects(athleteRepository.count());
        dto.setTotalCategories(gridCategoryRepository.count());

        dto.setUsersByMonth(usersByMonth());
        dto.setBoardsByGameMode(boardsByGameMode());
        dto.setBattleGamesPlayed(battleGamesPlayed());
        dto.setSubjectsByCategory(subjectsByCategory());
        dto.setGridsByCategory(gridsByCategory());
        dto.setTensionQuestionsByCategory(tensionQuestionsByCategory());
        dto.setWeeklyGrids(weeklyGridStats());
        dto.setWeeklyLineups(weeklyLineupStats());

        dto.setTotalQuestions(questionRepository.count());
        dto.setQuestionsByLanguage(questionsByLanguage());
        dto.setPendingSubmissions(submittedQuestionRepository.findAll().stream()
                .filter(q -> q.getStatus() == SubmissionStatus.PENDING).count());
        dto.setOpenReports(reportRepository.findAll().stream()
                .filter(r -> r.getStatus() == ReportStatus.OPEN).count());
        dto.setDailyQuizPendingReviews(dailyQuizAttemptRepository.findByStatus(DailyQuizAttemptStatus.SUBMITTED).size());
        dto.setActivePlayersThisWeek(activePlayersThisWeek());
        dto.setNewUsersLast7Days(newUsersLast7Days());
        dto.setDailyQuizActivity(dailyQuizActivity());

        return dto;
    }

    private List<CountEntry> usersByMonth() {
        ZoneId zone = ZoneId.systemDefault();
        YearMonth current = YearMonth.now(zone);
        YearMonth earliest = current.minusMonths(11);

        // Seed the last 12 months at zero so gaps show as gaps, not as missing bars.
        Map<YearMonth, Long> counts = new TreeMap<>();
        for (YearMonth m = earliest; !m.isAfter(current); m = m.plusMonths(1)) {
            counts.put(m, 0L);
        }

        appUserRepository.findAll().forEach(u -> {
            if (u.getCreatedAt() == null) return;
            YearMonth m = YearMonth.from(u.getCreatedAt().atZone(zone));
            if (m.isBefore(earliest)) return; // older sign-ups fall outside the 12-month window
            counts.merge(m, 1L, Long::sum);
        });

        List<CountEntry> out = new ArrayList<>();
        counts.forEach((month, count) -> out.add(new CountEntry(month.toString(), count)));
        return out;
    }

    private List<CountEntry> boardsByGameMode() {
        List<CountEntry> out = new ArrayList<>();
        out.add(new CountEntry(RequestLang.t("Ukentlige grids", "Weekly grids"), gridRepository.count()));
        out.add(new CountEntry("Starting XI", lineupRepository.count()));
        out.add(new CountEntry("Tension", tensionQuestionRepository.count()));
        out.add(new CountEntry("501", fiveOhOneCategoryRepository.count()));
        out.add(new CountEntry("Imposter", imposterGridRepository.count()));
        out.add(new CountEntry("Bullseye", bullseyeQuestionRepository.count()));
        out.add(new CountEntry(RequestLang.t("Straffekonkurranse", "Penalty Shootout"), penaltyShootoutRepository.count()));
        out.add(new CountEntry("Flashback", flashbackYearRepository.count()));
        return out;
    }

    // Fixed order matching how these are presented everywhere else in the
    // admin (Games menu order), not sorted by count - unlike the other
    // breakdowns here, the whole point is comparing modes against each
    // other in a stable position, not spotlighting whichever is biggest.
    private List<CountEntry> battleGamesPlayed() {
        Map<BattleGameType, Long> counts = gamePlayEventService.countsByGameType();
        List<CountEntry> out = new ArrayList<>();
        out.add(new CountEntry("501", counts.get(BattleGameType.FIVE_O_ONE)));
        out.add(new CountEntry("Grid Battle", counts.get(BattleGameType.GRID_BATTLE)));
        out.add(new CountEntry("XI Battle", counts.get(BattleGameType.STARTING_XI_BATTLE)));
        out.add(new CountEntry("Imposter", counts.get(BattleGameType.IMPOSTER)));
        out.add(new CountEntry("Bullseye", counts.get(BattleGameType.BULLSEYE)));
        out.add(new CountEntry(RequestLang.t("Straffekonkurranse", "Penalty Shootout"), counts.get(BattleGameType.PENALTY_SHOOTOUT)));
        out.add(new CountEntry("Flashback", counts.get(BattleGameType.FLASHBACK)));
        out.add(new CountEntry("Tension", counts.get(BattleGameType.TENSION)));
        return out;
    }

    private List<CountEntry> subjectsByCategory() {
        Map<String, Long> byCategory = athleteRepository.findAll().stream()
                .collect(Collectors.groupingBy(Athlete::getSport, Collectors.counting()));
        return toSortedEntries(byCategory);
    }

    private List<CountEntry> gridsByCategory() {
        Map<String, Long> byCategory = gridRepository.findAllSummaries().stream()
                .collect(Collectors.groupingBy(p -> p.getSport() == null ? RequestLang.t("Uten kategori", "Uncategorized") : p.getSport(),
                        Collectors.counting()));
        return toSortedEntries(byCategory);
    }

    private List<CountEntry> tensionQuestionsByCategory() {
        Map<String, Long> byCategory = tensionQuestionRepository.findAll().stream()
                .collect(Collectors.groupingBy(StatisticsService::tensionCategoryOf, Collectors.counting()));
        return toSortedEntries(byCategory);
    }

    private static String tensionCategoryOf(TensionQuestion q) {
        String c = q.getMainCategory();
        return (c == null || c.isBlank()) ? RequestLang.t("Uten kategori", "Uncategorized") : c;
    }

    private List<WeeklyGridStat> weeklyGridStats() {
        // This week's grid (WeeklyGridSlot) - read only, the statistics page never draws a week itself.
        com.quizapp.model.WeeklyGridSlot slot = weeklyGridSlotRepository
                .findByWeekStartDate(WeeklyGridScheduleService.currentWeek()).orElse(null);
        if (slot == null) return new ArrayList<>();
        Grid grid = slot.getGrid();
        List<LocalDate> gridWeeks = weeklyGridSlotRepository.findByGrid_Id(grid.getId()).stream()
                .map(com.quizapp.model.WeeklyGridSlot::getWeekStartDate).collect(Collectors.toList());

        int entryCount = grid.getEntries().size();

        List<Integer> scores = gridAttemptRepository.findByGrid_Id(grid.getId()).stream()
                .filter(GridAttempt::isCompleted)
                // A grid can have run before - only this week's attempts count.
                .filter(a -> slot.getWeekStartDate().equals(
                        WeeklyGridScheduleService.weekOfAttempt(gridWeeks, a.getCreatedAt())))
                .map(StatisticsService::scoreOf)
                .collect(Collectors.toList());

        int players = scores.size();
        double average = players == 0 ? 0
                : scores.stream().mapToInt(Integer::intValue).average().orElse(0);
        int lowest = scores.stream().mapToInt(Integer::intValue).min().orElse(0);
        int highest = scores.stream().mapToInt(Integer::intValue).max().orElse(0);

        List<WeeklyGridStat> out = new ArrayList<>();
        out.add(new WeeklyGridStat(grid.getId(), grid.getTitle(), grid.getSport(), slot.getWeekStartDate(),
                entryCount, players, average, lowest, highest));
        return out;
    }

    private List<WeeklyGridStat> weeklyLineupStats() {
        // This week's board (WeeklyLineupSlot) - read only, the statistics page never draws a week itself.
        com.quizapp.model.WeeklyLineupSlot slot = weeklyLineupSlotRepository
                .findByWeekStartDate(WeeklyGridScheduleService.currentWeek()).orElse(null);
        if (slot == null) return new ArrayList<>();
        List<LocalDate> lineupWeeks = weeklyLineupSlotRepository.findByLineup_Id(slot.getLineup().getId()).stream()
                .map(com.quizapp.model.WeeklyLineupSlot::getWeekStartDate).collect(Collectors.toList());
        List<LineupSummaryProjection> active = lineupRepository.findSummariesByIdIn(List.of(slot.getLineup().getId()));

        List<WeeklyGridStat> out = new ArrayList<>();
        for (LineupSummaryProjection l : active) {
            List<Integer> scores = lineupAttemptRepository.findByLineup_Id(l.getId()).stream()
                    .filter(LineupAttempt::isCompleted)
                    // A board can have run before - only this week's attempts count.
                    .filter(a -> slot.getWeekStartDate().equals(
                            WeeklyGridScheduleService.weekOfAttempt(lineupWeeks, a.getCreatedAt())))
                    .map(a -> a.getSolvedEntryIds().size())
                    .collect(Collectors.toList());
            int players = scores.size();
            double average = players == 0 ? 0 : scores.stream().mapToInt(Integer::intValue).average().orElse(0);
            out.add(new WeeklyGridStat(l.getId(), l.getTitle(), l.getOpponentName() == null || l.getOpponentName().isBlank() ? l.getTeamName() : l.getTeamName() + " vs " + l.getOpponentName(),
                    slot.getWeekStartDate(), l.getEntryCount().intValue(), players, average,
                    scores.stream().mapToInt(Integer::intValue).min().orElse(0),
                    scores.stream().mapToInt(Integer::intValue).max().orElse(0)));
        }
        return out;
    }

    private List<CountEntry> questionsByLanguage() {
        Map<String, Long> byLanguage = questionRepository.findAll().stream()
                .collect(Collectors.groupingBy(q -> q.getLanguage().name(), Collectors.counting()));
        return toSortedEntries(byLanguage);
    }

    // Anyone who finished a daily quiz this week, or started a weekly grid / Starting XI board.
    public long activePlayersThisWeek() {
        LocalDate monday = LocalDate.now().with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY));
        java.time.Instant since = monday.atStartOfDay(ZoneId.systemDefault()).toInstant();
        java.util.Set<Long> ids = new java.util.HashSet<>();
        dailyQuizResultRepository.findByQuizDateBetween(monday, LocalDate.now()).forEach(r -> ids.add(r.getUserId()));
        ids.addAll(gridAttemptRepository.findUserIdsActiveSince(since));
        ids.addAll(lineupAttemptRepository.findUserIdsActiveSince(since));
        return ids.size();
    }

    public long newUsersLast7Days() {
        java.time.Instant cutoff = java.time.Instant.now().minus(7, java.time.temporal.ChronoUnit.DAYS);
        return appUserRepository.findAll().stream()
                .filter(u -> u.getCreatedAt() != null && u.getCreatedAt().isAfter(cutoff))
                .count();
    }

    // The last 14 days, oldest first, including days nobody played (so the chart shows the gaps).
    public List<DailyQuizDayStat> dailyQuizActivity() {
        LocalDate today = LocalDate.now();
        LocalDate from = today.minusDays(13);
        Map<LocalDate, List<DailyQuizResult>> byDay = dailyQuizResultRepository.findByQuizDateBetween(from, today).stream()
                .collect(Collectors.groupingBy(DailyQuizResult::getQuizDate));
        List<DailyQuizDayStat> out = new ArrayList<>();
        for (LocalDate d = from; !d.isAfter(today); d = d.plusDays(1)) {
            List<DailyQuizResult> day = byDay.getOrDefault(d, List.of());
            double pct = day.stream().filter(r -> r.getMaxScore() > 0)
                    .mapToDouble(r -> 100.0 * r.getScore() / r.getMaxScore()).average().orElse(0);
            out.add(new DailyQuizDayStat(d, day.size(), pct));
        }
        return out;
    }

    // Correct answers found within the player's original lives - overtime solves
    // don't count, matching GridPlayService.getScoreboard.
    private static int scoreOf(GridAttempt a) {
        return a.getSolvedEntryIds().size() - a.getOvertimeSolvedEntryIds().size();
    }

    private static List<CountEntry> toSortedEntries(Map<String, Long> counts) {
        return counts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .map(e -> new CountEntry(e.getKey(), e.getValue()))
                .collect(Collectors.toCollection(ArrayList::new));
    }
}
