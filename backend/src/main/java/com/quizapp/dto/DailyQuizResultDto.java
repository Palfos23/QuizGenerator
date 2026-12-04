package com.quizapp.dto;

import java.util.List;

// Doubles as both the "still under review" view (answers populated, score
// null) and the fully "graded" view (both populated) - see
// DailyQuizService.buildAnswersView. Score stays null until every answer has
// a final verdict, per the product decision that the whole score is withheld
// until nothing is left pending.
public class DailyQuizResultDto {

    private Integer score;
    private int maxScore;
    private int complaintsLeft; // how many more answers the player may ask to have looked at again (0 while under review)
    private int pendingCount; // answers still waiting for an admin (the whole list reads PENDING until all are decided)
    private List<AnswerResultDto> answers;
    public int getComplaintsLeft() {
        return complaintsLeft;
    }

    public void setComplaintsLeft(int complaintsLeft) {
        this.complaintsLeft = complaintsLeft;
    }

    public int getPendingCount() {
        return pendingCount;
    }

    public void setPendingCount(int pendingCount) {
        this.pendingCount = pendingCount;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public int getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(int maxScore) {
        this.maxScore = maxScore;
    }

    public List<AnswerResultDto> getAnswers() {
        return answers;
    }

    public void setAnswers(List<AnswerResultDto> answers) {
        this.answers = answers;
    }

    public static class AnswerResultDto {
        private int questionNumber;
        private String questionText;
        private String yourAnswer;
        private String correctAnswer; // null while verdict is PENDING - not spoiled before it's resolved
        private String verdict; // PENDING / CORRECT / INCORRECT
        private String photoUrl; // null for questions without a picture
        private boolean yearQuestion;
        private Integer pointsAwarded; // null while PENDING; 0 for a wrong answer
        private Integer percentCorrect; // how easy the question was: share of the points all players earned on it; null with too few answers to say
        private int playersCounted; // how many answers that percentage rests on
        private Long answerId; // what a complaint refers to
        private boolean canComplain; // a wrong answer, on a graded quiz, with complaints to spare and none sent for it yet
        private String complaintStatus; // null = no complaint; OPEN / ACCEPTED / REJECTED
        private String complaintNote; // what the admin wrote when turning it down
        private long complaintVotesYes; // other players who think the answer should count
        private long complaintVotesNo;

        public long getComplaintVotesYes() { return complaintVotesYes; }
        public void setComplaintVotesYes(long complaintVotesYes) { this.complaintVotesYes = complaintVotesYes; }
        public long getComplaintVotesNo() { return complaintVotesNo; }
        public void setComplaintVotesNo(long complaintVotesNo) { this.complaintVotesNo = complaintVotesNo; }

        public AnswerResultDto() {
        }

        public AnswerResultDto(int questionNumber, String questionText, String yourAnswer, String correctAnswer, String verdict,
                               String photoUrl, boolean yearQuestion, Integer pointsAwarded) {
            this.questionNumber = questionNumber;
            this.questionText = questionText;
            this.yourAnswer = yourAnswer;
            this.correctAnswer = correctAnswer;
            this.verdict = verdict;
            this.photoUrl = photoUrl;
            this.yearQuestion = yearQuestion;
            this.pointsAwarded = pointsAwarded;
        }

        public int getQuestionNumber() {
            return questionNumber;
        }

        public void setQuestionNumber(int questionNumber) {
            this.questionNumber = questionNumber;
        }

        public String getQuestionText() {
            return questionText;
        }

        public void setQuestionText(String questionText) {
            this.questionText = questionText;
        }

        public String getYourAnswer() {
            return yourAnswer;
        }

        public void setYourAnswer(String yourAnswer) {
            this.yourAnswer = yourAnswer;
        }

        public String getCorrectAnswer() {
            return correctAnswer;
        }

        public void setCorrectAnswer(String correctAnswer) {
            this.correctAnswer = correctAnswer;
        }

        public String getVerdict() {
            return verdict;
        }

        public void setVerdict(String verdict) {
            this.verdict = verdict;
        }

        public String getPhotoUrl() {
            return photoUrl;
        }

        public void setPhotoUrl(String photoUrl) {
            this.photoUrl = photoUrl;
        }

        public boolean isYearQuestion() {
            return yearQuestion;
        }

        public void setYearQuestion(boolean yearQuestion) {
            this.yearQuestion = yearQuestion;
        }

        public Integer getPercentCorrect() {
            return percentCorrect;
        }

        public void setPercentCorrect(Integer percentCorrect) {
            this.percentCorrect = percentCorrect;
        }

        public int getPlayersCounted() {
            return playersCounted;
        }

        public void setPlayersCounted(int playersCounted) {
            this.playersCounted = playersCounted;
        }

        public Long getAnswerId() {
            return answerId;
        }

        public void setAnswerId(Long answerId) {
            this.answerId = answerId;
        }

        public boolean isCanComplain() {
            return canComplain;
        }

        public void setCanComplain(boolean canComplain) {
            this.canComplain = canComplain;
        }

        public String getComplaintStatus() {
            return complaintStatus;
        }

        public void setComplaintStatus(String complaintStatus) {
            this.complaintStatus = complaintStatus;
        }

        public String getComplaintNote() {
            return complaintNote;
        }

        public void setComplaintNote(String complaintNote) {
            this.complaintNote = complaintNote;
        }

        public Integer getPointsAwarded() {
            return pointsAwarded;
        }

        public void setPointsAwarded(Integer pointsAwarded) {
            this.pointsAwarded = pointsAwarded;
        }
    }
}
