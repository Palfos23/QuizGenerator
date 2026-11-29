package com.quizapp.service;

import com.quizapp.model.DailyQuizAttempt;
import com.quizapp.model.DailyQuizAttemptStatus;
import com.quizapp.model.LeagueDayScore;
import com.quizapp.repository.DailyQuizAnswerRepository;
import com.quizapp.repository.DailyQuizAttemptRepository;
import com.quizapp.repository.LeagueDayScoreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Keeps the league day scores (LeagueDayScore) in step with graded daily-quiz attempts. Called from
 * DailyQuizResultService whenever an attempt is graded or regraded, and for a new member's recent attempts
 * when they join a league.
 *
 * Every graded attempt is kept, with the day it was handed in. The league deadline is applied when a
 * season is shown (LeagueService): head-to-head counts only a quiz handed in on its own day; a points
 * league also counts one taken later, if it was handed in before the season ended.
 */
@Service
public class LeagueScoreService {

    private final LeagueDayScoreRepository dayScoreRepository;
    private final DailyQuizAttemptRepository attemptRepository;
    private final DailyQuizAnswerRepository answerRepository;

    public LeagueScoreService(LeagueDayScoreRepository dayScoreRepository,
                              DailyQuizAttemptRepository attemptRepository,
                              DailyQuizAnswerRepository answerRepository) {
        this.dayScoreRepository = dayScoreRepository;
        this.attemptRepository = attemptRepository;
        this.answerRepository = answerRepository;
    }

    /** True when the attempt was handed in on the quiz's own day (the same clock that decides which quiz is "today"). */
    public static boolean submittedOnItsDay(DailyQuizAttempt attempt) {
        return attempt.getSubmittedAt() != null
                && LocalDate.ofInstant(attempt.getSubmittedAt(), ZoneId.systemDefault()).equals(attempt.getSet().getQuizDate());
    }

    /**
     * Records (or refreshes) a graded attempt's score for leagues. Safe to call any number of times. Kept for
     * everyone who plays, not just league members, so joining a points league later still brings in every day
     * of its season; whether a given row counts (on time or late, and which season) is up to the standings.
     */
    @Transactional
    public void record(DailyQuizAttempt attempt) {
        if (attempt.getStatus() != DailyQuizAttemptStatus.GRADED || attempt.getSubmittedAt() == null) {
            return;
        }
        Long userId = attempt.getUser().getId();
        LocalDate quizDate = attempt.getSet().getQuizDate();
        LeagueDayScore row = dayScoreRepository.findByUserIdAndQuizDate(userId, quizDate).orElseGet(LeagueDayScore::new);
        row.setUserId(userId);
        row.setQuizDate(quizDate);
        row.setScore(attempt.getScore());
        row.setMaxScore(answerRepository.findByAttempt_IdOrderByIdAsc(attempt.getId()).stream()
                .mapToInt(a -> DailyQuizScoring.maxPoints(a.getQuestion())).sum());
        row.setSubmittedOn(LocalDate.ofInstant(attempt.getSubmittedAt(), ZoneId.systemDefault()));
        dayScoreRepository.save(row);
    }

    /** A player just joined a league: make sure their recent graded quizzes are recorded (older ones already are). */
    @Transactional
    public void syncUser(String email) {
        attemptRepository.findByUser_Email(email).forEach(this::record);
    }
}
