package com.quizapp.dto;

import com.quizapp.config.Translated;
import com.quizapp.model.ContentTranslation;

import com.quizapp.model.RoomStatus;

import java.time.Instant;
import java.util.List;

@Translated(type = ContentTranslation.TYPE_BULLSEYE, id = "questionId", fields = {"statLabel"})
public class BullseyeOnlineStateDto {
    // Lets the translation overlay find this board's admin-written versions (see config/Translated).
    private Long questionId;
    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }

    private String roomCode;
    private RoomStatus status;
    private Long yourParticipantId;
    private int currentQuestionIndex;
    private int totalQuestions;
    private String sport;
    private Integer targetValue;
    private String statLabel;
    private boolean groupDigits;
    private Instant questionUpdatedAt;
    // No secrecy to protect (same trust model as pass-and-play's BullseyeGame.vue
    // and BullseyePlayService.getMultiplayerStartState) - shipped once per round,
    // not gated behind reveal, so the answer-picker's search works immediately.
    private List<BullseyeEntryViewDto> entries;
    private List<BullseyeOnlinePlayerDto> players;
    private Long currentTurnParticipantId;
    private List<BullseyeOnlineAnswerDto> answersSoFar;
    private boolean roundRevealed;
    private List<BullseyeOnlineResultDto> roundResults;
    private List<BullseyeOnlineTruthDto> bullseyeAnswers;
    private boolean finished;
    // true = no-elimination points variant (see GameRoom.bullseyePointsMode).
    private boolean pointsMode;
    public boolean isPointsMode() { return pointsMode; }
    public void setPointsMode(boolean pointsMode) { this.pointsMode = pointsMode; }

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
    public String getSport() { return sport; }
    public void setSport(String sport) { this.sport = sport; }
    public Integer getTargetValue() { return targetValue; }
    public void setTargetValue(Integer targetValue) { this.targetValue = targetValue; }
    public String getStatLabel() { return statLabel; }
    public void setStatLabel(String statLabel) { this.statLabel = statLabel; }
    public boolean isGroupDigits() { return groupDigits; }
    public void setGroupDigits(boolean groupDigits) { this.groupDigits = groupDigits; }
    public Instant getQuestionUpdatedAt() { return questionUpdatedAt; }
    public void setQuestionUpdatedAt(Instant questionUpdatedAt) { this.questionUpdatedAt = questionUpdatedAt; }
    public List<BullseyeEntryViewDto> getEntries() { return entries; }
    public void setEntries(List<BullseyeEntryViewDto> entries) { this.entries = entries; }
    public List<BullseyeOnlinePlayerDto> getPlayers() { return players; }
    public void setPlayers(List<BullseyeOnlinePlayerDto> players) { this.players = players; }
    public Long getCurrentTurnParticipantId() { return currentTurnParticipantId; }
    public void setCurrentTurnParticipantId(Long currentTurnParticipantId) { this.currentTurnParticipantId = currentTurnParticipantId; }
    public List<BullseyeOnlineAnswerDto> getAnswersSoFar() { return answersSoFar; }
    public void setAnswersSoFar(List<BullseyeOnlineAnswerDto> answersSoFar) { this.answersSoFar = answersSoFar; }
    public boolean isRoundRevealed() { return roundRevealed; }
    public void setRoundRevealed(boolean roundRevealed) { this.roundRevealed = roundRevealed; }
    public List<BullseyeOnlineResultDto> getRoundResults() { return roundResults; }
    public void setRoundResults(List<BullseyeOnlineResultDto> roundResults) { this.roundResults = roundResults; }
    public List<BullseyeOnlineTruthDto> getBullseyeAnswers() { return bullseyeAnswers; }
    public void setBullseyeAnswers(List<BullseyeOnlineTruthDto> bullseyeAnswers) { this.bullseyeAnswers = bullseyeAnswers; }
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
