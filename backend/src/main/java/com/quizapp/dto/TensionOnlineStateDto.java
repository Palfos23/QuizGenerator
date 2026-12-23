package com.quizapp.dto;

import com.quizapp.config.Translated;
import com.quizapp.model.ContentTranslation;

import com.quizapp.model.RoomStatus;

import java.time.Instant;
import java.util.List;

@Translated(type = ContentTranslation.TYPE_TENSION, id = "questionId", fields = {"questionTitle:title", "source", "tiebreaker"})
public class TensionOnlineStateDto {
    // Lets the translation overlay find this board's admin-written versions (see config/Translated).
    private Long questionId;
    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }

    private String roomCode;
    private RoomStatus status;
    private Long yourParticipantId;
    private int currentQuestionIndex;
    private int totalQuestions;
    private String questionTitle;
    private Instant questionUpdatedAt;
    private String answersCategory;
    private boolean answersFromSubjects;
    private String answersSport;
    private String source;
    private String tiebreaker;
    private int tensionAnswerCount;
    private List<TensionOnlinePlayerDto> players;
    private Long currentTurnParticipantId;
    private List<TensionAnsweredSoFarDto> answersSoFar;
    private boolean roundRevealed;
    private List<TensionAnswerEntryDto> safeAnswers;
    private List<TensionAnswerEntryDto> tensionAnswers;
    private List<TensionRoundResultDto> roundResults;
    private boolean finished;

    public String getRoomCode() { return roomCode; }
    public void setRoomCode(String roomCode) { this.roomCode = roomCode; }
    public RoomStatus getStatus() { return status; }
    public void setStatus(RoomStatus status) { this.status = status; }
    public Long getYourParticipantId() { return yourParticipantId; }
    public void setYourParticipantId(Long yourParticipantId) { this.yourParticipantId = yourParticipantId; }
    public int getCurrentQuestionIndex() { return currentQuestionIndex; }
    public void setCurrentQuestionIndex(int currentQuestionIndex) { this.currentQuestionIndex = currentQuestionIndex; }
    public int getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(int totalQuestions) { this.totalQuestions = totalQuestions; }
    public String getQuestionTitle() { return questionTitle; }
    public void setQuestionTitle(String questionTitle) { this.questionTitle = questionTitle; }
    public Instant getQuestionUpdatedAt() { return questionUpdatedAt; }
    public void setQuestionUpdatedAt(Instant questionUpdatedAt) { this.questionUpdatedAt = questionUpdatedAt; }
    public String getAnswersCategory() { return answersCategory; }
    public void setAnswersCategory(String answersCategory) { this.answersCategory = answersCategory; }
    public boolean isAnswersFromSubjects() { return answersFromSubjects; }
    public void setAnswersFromSubjects(boolean answersFromSubjects) { this.answersFromSubjects = answersFromSubjects; }
    public String getAnswersSport() { return answersSport; }
    public void setAnswersSport(String answersSport) { this.answersSport = answersSport; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getTiebreaker() { return tiebreaker; }
    public void setTiebreaker(String tiebreaker) { this.tiebreaker = tiebreaker; }
    public int getTensionAnswerCount() { return tensionAnswerCount; }
    public void setTensionAnswerCount(int tensionAnswerCount) { this.tensionAnswerCount = tensionAnswerCount; }
    public List<TensionOnlinePlayerDto> getPlayers() { return players; }
    public void setPlayers(List<TensionOnlinePlayerDto> players) { this.players = players; }
    public Long getCurrentTurnParticipantId() { return currentTurnParticipantId; }
    public void setCurrentTurnParticipantId(Long currentTurnParticipantId) { this.currentTurnParticipantId = currentTurnParticipantId; }
    public List<TensionAnsweredSoFarDto> getAnswersSoFar() { return answersSoFar; }
    public void setAnswersSoFar(List<TensionAnsweredSoFarDto> answersSoFar) { this.answersSoFar = answersSoFar; }
    public boolean isRoundRevealed() { return roundRevealed; }
    public void setRoundRevealed(boolean roundRevealed) { this.roundRevealed = roundRevealed; }
    public List<TensionAnswerEntryDto> getSafeAnswers() { return safeAnswers; }
    public void setSafeAnswers(List<TensionAnswerEntryDto> safeAnswers) { this.safeAnswers = safeAnswers; }
    public List<TensionAnswerEntryDto> getTensionAnswers() { return tensionAnswers; }
    public void setTensionAnswers(List<TensionAnswerEntryDto> tensionAnswers) { this.tensionAnswers = tensionAnswers; }
    public List<TensionRoundResultDto> getRoundResults() { return roundResults; }
    public void setRoundResults(List<TensionRoundResultDto> roundResults) { this.roundResults = roundResults; }
    public boolean isFinished() { return finished; }
    public void setFinished(boolean finished) { this.finished = finished; }

    // the running turn's timer (null: no timer in this room, or nobody on turn) - see TurnTimerService
    private TurnTimerDto turnTimer;
    // set when this very request resolved a turn that ran out - the controller then pushes the new state
    // to the rest of the room, since nobody else's action did
    @com.fasterxml.jackson.annotation.JsonIgnore
    private boolean turnTimedOut;

    public TurnTimerDto getTurnTimer() { return turnTimer; }
    public void setTurnTimer(TurnTimerDto turnTimer) { this.turnTimer = turnTimer; }
    public boolean isTurnTimedOut() { return turnTimedOut; }
    public void setTurnTimedOut(boolean turnTimedOut) { this.turnTimedOut = turnTimedOut; }
}
