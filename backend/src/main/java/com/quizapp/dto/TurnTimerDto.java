package com.quizapp.dto;

/**
 * The running turn's timer in an online room, sent with every game's state: how long a turn is, when this
 * one runs out (epoch ms, the server's clock) and the server's clock when the state was made - the client
 * shows the time left as deadline - serverNow, so a device whose clock is off still counts down right.
 * Null in the state when the room has no timer or nobody is on turn.
 */
public class TurnTimerDto {
    private int secondsPerTurn;
    private long deadline;
    private long serverNow;

    public TurnTimerDto() {}

    public TurnTimerDto(int secondsPerTurn, long deadline, long serverNow) {
        this.secondsPerTurn = secondsPerTurn;
        this.deadline = deadline;
        this.serverNow = serverNow;
    }

    public int getSecondsPerTurn() { return secondsPerTurn; }
    public void setSecondsPerTurn(int secondsPerTurn) { this.secondsPerTurn = secondsPerTurn; }
    public long getDeadline() { return deadline; }
    public void setDeadline(long deadline) { this.deadline = deadline; }
    public long getServerNow() { return serverNow; }
    public void setServerNow(long serverNow) { this.serverNow = serverNow; }

    public boolean expired() { return serverNow >= deadline; }
}
