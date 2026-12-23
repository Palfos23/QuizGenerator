package com.quizapp.dto;

import com.quizapp.model.RoomGameType;
import com.quizapp.model.RoomStatus;

import java.util.List;

public class RoomDto {
    private Long id;
    private String roomCode;
    private RoomGameType gameType;
    private RoomStatus status;
    private List<RoomParticipantDto> participants;
    private Long yourParticipantId;
    private boolean isHost;
    // Bullseye only - lets the lobby show the right round count / rules to everyone, guests included.
    private boolean bullseyePointsMode;
    private int turnSeconds; // the room's per-turn timer, 0 = off - shown in the lobby
    public int getTurnSeconds() { return turnSeconds; }
    public void setTurnSeconds(int turnSeconds) { this.turnSeconds = turnSeconds; }
    public boolean isBullseyePointsMode() { return bullseyePointsMode; }
    public void setBullseyePointsMode(boolean bullseyePointsMode) { this.bullseyePointsMode = bullseyePointsMode; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRoomCode() { return roomCode; }
    public void setRoomCode(String roomCode) { this.roomCode = roomCode; }
    public RoomGameType getGameType() { return gameType; }
    public void setGameType(RoomGameType gameType) { this.gameType = gameType; }
    public RoomStatus getStatus() { return status; }
    public void setStatus(RoomStatus status) { this.status = status; }
    public List<RoomParticipantDto> getParticipants() { return participants; }
    public void setParticipants(List<RoomParticipantDto> participants) { this.participants = participants; }
    public Long getYourParticipantId() { return yourParticipantId; }
    public void setYourParticipantId(Long yourParticipantId) { this.yourParticipantId = yourParticipantId; }
    public boolean isHost() { return isHost; }
    public void setHost(boolean host) { isHost = host; }
}
