package com.quizapp.dto;

import java.time.LocalDate;
import java.util.List;

/** Topical ("Aktuelt") questions - written for the daily quiz only, used once (see TopicalQuestionService). */
public final class TopicalQuestionDto {

    private TopicalQuestionDto() {
    }

    /**
     * One topical question as the admin list shows it. status: QUEUED (waiting for a daily quiz), USED (in a daily
     * quiz - usedOn says which; that may be tomorrow's) or EXPIRED (its last day passed before it was used).
     */
    public record Item(Long id, String text, String answer, String category, Integer difficulty, String photoUrl,
                       LocalDate until, LocalDate usedOn, String status, List<String> alternatives) {}

    /** Writing or editing one. Only text, answer and category are required; until defaults to a week from tomorrow. */
    public record Request(String text, String answer, String category, Integer difficulty, String photoUrl,
                          LocalDate until, List<String> alternatives) {}

    /** Writing a new topical question straight into a slot of tomorrow's quiz, in place of questionId. */
    public record WriteIntoSlotRequest(Long questionId, Request question) {}
}
