package com.quizapp.model;

import jakarta.persistence.*;

import java.time.LocalDate;

/**
 * A league player's final daily-quiz score for one day - kept for good, so a league's history never
 * disappears (the quiz itself is deleted after 7 days and DailyQuizResult after 90).
 *
 * Written for every graded attempt, whoever played it - so a player who joins a points league mid-season
 * still gets every day of it they played, long after the quiz itself is gone. `submittedOn` says when it
 * was handed in: head-to-head only counts a quiz handed in on its own day, a points league also counts one
 * taken later from the archive (until the season ends). Written when the attempt is graded and refreshed if
 * an admin changes a decision later - see LeagueScoreService.
 */
@Entity
@Table(name = "league_day_scores",
        uniqueConstraints = @UniqueConstraint(name = "uq_league_day_scores_user_day", columnNames = {"user_id", "quiz_date"}))
public class LeagueDayScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "quiz_date", nullable = false)
    private LocalDate quizDate;

    @Column(nullable = false)
    private int score;

    @Column(name = "max_score", nullable = false)
    private int maxScore;

    // The day the answers were handed in. Null on rows from before this was kept - those were all on time.
    @Column(name = "submitted_on")
    private LocalDate submittedOn;

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public LocalDate getQuizDate() { return quizDate; }
    public void setQuizDate(LocalDate quizDate) { this.quizDate = quizDate; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    public int getMaxScore() { return maxScore; }
    public void setMaxScore(int maxScore) { this.maxScore = maxScore; }
    public LocalDate getSubmittedOn() { return submittedOn; }
    public void setSubmittedOn(LocalDate submittedOn) { this.submittedOn = submittedOn; }

    /** Handed in on the quiz's own day - the only kind head-to-head counts. */
    public boolean isOnTime() { return submittedOn == null || submittedOn.equals(quizDate); }
}
