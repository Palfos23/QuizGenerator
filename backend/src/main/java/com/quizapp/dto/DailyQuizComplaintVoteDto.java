package com.quizapp.dto;

/**
 * One complaint on a daily quiz, as the other players who handed it in see it. yes/no are null until the viewer has
 * voted, can't vote, or the admin has decided - so the first votes don't sway the next. myVote: null = not voted.
 */
public record DailyQuizComplaintVoteDto(Long complaintId, int questionNumber, String questionText, String playerAnswer,
                                        String correctAnswer, String comment, String status, Boolean myVote,
                                        boolean canVote, String cannotVoteReason, Long yes, Long no) {

    public record VoteRequest(Boolean approve) {}
}
