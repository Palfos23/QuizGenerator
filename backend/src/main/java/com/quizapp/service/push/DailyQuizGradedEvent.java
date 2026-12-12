package com.quizapp.service.push;

import java.time.LocalDate;

/** An admin's review left nothing pending on a player's daily quiz attempt, which was then graded for the first time. */
public record DailyQuizGradedEvent(Long userId, Long setId, LocalDate quizDate, int score, int maxScore) {
}
