package com.quizapp.controller;

import com.quizapp.dto.DailyQuizComplaintVoteDto;
import com.quizapp.dto.DailyQuizPlayStateDto;
import com.quizapp.dto.DailyQuizScoreboardDto;
import com.quizapp.dto.DailyQuizSetSummaryDto;
import com.quizapp.dto.DailyQuizSubmitRequest;
import com.quizapp.dto.DailyQuizWeeklyDto;
import com.quizapp.dto.DailyQuizReviewDto;
import com.quizapp.service.DailyQuizComplaintService;
import com.quizapp.service.DailyQuizService;
import com.quizapp.service.DailyQuizWeeklyService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/daily-quiz")
public class DailyQuizController {

    private final DailyQuizService dailyQuizService;
    private final DailyQuizWeeklyService dailyQuizWeeklyService;
    private final DailyQuizComplaintService complaintService;

    public DailyQuizController(DailyQuizService dailyQuizService, DailyQuizWeeklyService dailyQuizWeeklyService,
                               DailyQuizComplaintService complaintService) {
        this.dailyQuizService = dailyQuizService;
        this.dailyQuizWeeklyService = dailyQuizWeeklyService;
        this.complaintService = complaintService;
    }

    // "Be om ny vurdering" on one of your wrong answers; answers with the updated result.
    @PostMapping("/{id}/answers/{answerId}/complaint")
    public DailyQuizPlayStateDto complain(@PathVariable Long id, @PathVariable Long answerId,
                                          @RequestBody DailyQuizReviewDto.ComplaintRequest request, Authentication authentication) {
        return complaintService.complain(id, answerId, authentication.getName(), request.comment());
    }

    // The other players' complaints on a quiz you've handed in, to vote on ("should this answer count?").
    @GetMapping("/{id}/complaint-votes")
    public List<DailyQuizComplaintVoteDto> complaintVotes(@PathVariable Long id, Authentication authentication) {
        return complaintService.votesFor(id, authentication.getName());
    }

    // approve true/false, or null to take the vote back; answers with the quiz's list again.
    @PutMapping("/complaints/{complaintId}/vote")
    public List<DailyQuizComplaintVoteDto> vote(@PathVariable Long complaintId, @RequestBody DailyQuizComplaintVoteDto.VoteRequest request,
                                                Authentication authentication) {
        return complaintService.vote(complaintId, authentication.getName(), request.approve());
    }

    // Open to everyone (see SecurityConfig): a visitor can read and answer today's questions before
    // signing in. Handing the answers in - and so seeing a score - still needs an account.
    @GetMapping("/today")
    public DailyQuizPlayStateDto today() {
        return dailyQuizService.getTodayForVisitor();
    }

    @GetMapping("/active")
    public List<DailyQuizSetSummaryDto> active(Authentication authentication) {
        return dailyQuizService.findActive(authentication.getName());
    }

    @GetMapping("/archive")
    public List<DailyQuizSetSummaryDto> archive(Authentication authentication) {
        return dailyQuizService.findArchive(authentication.getName());
    }

    @GetMapping("/weekly")
    public DailyQuizWeeklyDto weekly(Authentication authentication) {
        return dailyQuizWeeklyService.getWeekly(authentication.getName());
    }

    @GetMapping("/review-notifications")
    public List<com.quizapp.dto.DailyQuizReviewNotificationDto> reviewNotifications(Authentication authentication) {
        return dailyQuizService.getReviewNotifications(authentication.getName());
    }

    @PostMapping("/{id}/review-notification/dismiss")
    public void dismissReviewNotification(@PathVariable Long id, Authentication authentication) {
        dailyQuizService.dismissReviewNotification(id, authentication.getName());
    }

    @GetMapping("/{id}/play")
    public DailyQuizPlayStateDto play(@PathVariable Long id, Authentication authentication) {
        return dailyQuizService.getPlayState(id, authentication.getName());
    }

    @PostMapping("/{id}/submit")
    public DailyQuizPlayStateDto submit(@PathVariable Long id, @Valid @RequestBody DailyQuizSubmitRequest request, Authentication authentication) {
        return dailyQuizService.submitAnswers(id, authentication.getName(), request);
    }

    @PutMapping("/{id}/draft")
    public void saveDraft(@PathVariable Long id, @Valid @RequestBody DailyQuizSubmitRequest request, Authentication authentication) {
        dailyQuizService.saveDraft(id, authentication.getName(), request);
    }

    @GetMapping("/{id}/scoreboard")
    public DailyQuizScoreboardDto scoreboard(@PathVariable Long id, Authentication authentication) {
        return dailyQuizService.getScoreboard(id, authentication.getName());
    }

    @PutMapping("/{id}/leaderboard-preference")
    public void setLeaderboardPreference(@PathVariable Long id, @RequestParam boolean include, Authentication authentication) {
        dailyQuizService.setLeaderboardPreference(id, authentication.getName(), include);
    }
}
