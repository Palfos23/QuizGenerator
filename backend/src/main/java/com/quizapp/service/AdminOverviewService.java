package com.quizapp.service;

import com.quizapp.dto.AdminOverviewDto;
import com.quizapp.dto.AdminOverviewDto.Advent;
import com.quizapp.dto.AdminOverviewDto.Counts;
import com.quizapp.dto.AdminOverviewDto.DayStat;
import com.quizapp.dto.AdminStatisticsDto.DailyQuizDayStat;
import com.quizapp.dto.AdventDto.AdminDayRowDto;
import com.quizapp.dto.AdventDto.AdminSeasonDto;
import com.quizapp.model.ReportStatus;
import com.quizapp.model.SubmissionStatus;
import com.quizapp.repository.AppUserRepository;
import com.quizapp.repository.DailyQuizSetRepository;
import com.quizapp.repository.ReportRepository;
import com.quizapp.repository.SubmittedQuestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/** Gathers the admin dashboard's numbers from the services that own them, in one call. */
@Service
public class AdminOverviewService {

    private final DailyQuizReviewService reviewService;
    private final DailyQuizComplaintService complaintService;
    private final DailyQuizSetRepository setRepository;
    private final SubmittedQuestionRepository submittedQuestionRepository;
    private final ReportRepository reportRepository;
    private final AdventAdminService adventAdminService;
    private final StatisticsService statisticsService;
    private final AppUserRepository userRepository;

    public AdminOverviewService(DailyQuizReviewService reviewService, DailyQuizComplaintService complaintService,
                                DailyQuizSetRepository setRepository, SubmittedQuestionRepository submittedQuestionRepository,
                                ReportRepository reportRepository, AdventAdminService adventAdminService,
                                StatisticsService statisticsService, AppUserRepository userRepository) {
        this.reviewService = reviewService;
        this.complaintService = complaintService;
        this.setRepository = setRepository;
        this.submittedQuestionRepository = submittedQuestionRepository;
        this.reportRepository = reportRepository;
        this.adventAdminService = adventAdminService;
        this.statisticsService = statisticsService;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public AdminOverviewDto build() {
        LocalDate today = LocalDate.now();
        AdminSeasonDto season = adventAdminService.season();
        List<AdminDayRowDto> doors = season.days();
        long adventComplaints = doors.stream().mapToLong(AdminDayRowDto::openComplaints).sum();
        // requests to change sent-in answers only matter while their door is still open
        long adventChangesOpen = adventAdminService.changeRequests().stream()
                .filter(r -> "OPEN".equals(r.status()) && r.doorOpen()).count();
        long adventToReview = doors.stream().filter(d -> d.closed() && d.entries() > 0 && !d.approved()).count();
        Optional<AdminDayRowDto> todayDoor = doors.stream().filter(d -> d.date().equals(season.today())).findFirst();
        Optional<AdminDayRowDto> tomorrowDoor = doors.stream().filter(d -> d.date().equals(season.today().plusDays(1))).findFirst();
        Advent advent = new Advent(todayDoor.isPresent() || tomorrowDoor.isPresent() || adventComplaints > 0 || adventToReview > 0,
                todayDoor.map(AdminDayRowDto::day).orElse(null), todayDoor.map(AdminDayRowDto::ready).orElse(false),
                tomorrowDoor.map(AdminDayRowDto::day).orElse(null), tomorrowDoor.map(AdminDayRowDto::ready).orElse(false));

        Counts counts = new Counts(
                reviewService.listAnswerGroups().pendingTotal(),
                complaintService.listOpen().size(),
                submittedQuestionRepository.findAll().stream().filter(q -> q.getStatus() == SubmissionStatus.PENDING).count(),
                reportRepository.findAll().stream().filter(r -> r.getStatus() == ReportStatus.OPEN).count(),
                adventComplaints, adventToReview, adventChangesOpen);

        List<DailyQuizDayStat> stats = statisticsService.dailyQuizActivity();
        List<DayStat> activity = stats.stream()
                .map(d -> new DayStat(d.getDate(), d.getPlayers(), Math.round(d.getAveragePercent() * 10) / 10.0))
                .collect(Collectors.toList());
        DayStat last = activity.isEmpty() ? new DayStat(today, 0, 0) : activity.get(activity.size() - 1);

        return new AdminOverviewDto(today, counts,
                setRepository.findByQuizDate(DailyQuizPreviewService.previewDate()).isPresent(), advent,
                last.players(), last.averagePercent(), statisticsService.activePlayersThisWeek(),
                statisticsService.newUsersLast7Days(), userRepository.count(), activity);
    }
}
