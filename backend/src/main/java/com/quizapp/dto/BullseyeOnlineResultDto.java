package com.quizapp.dto;

// One player's resolved guess, once a round's revealed. The list is sent closest
// first (equal distances in submission order) - the order the reveal numbers its
// rows in, same as the pass-and-play component's own ranking.
public class BullseyeOnlineResultDto {
    private Long participantId;
    private String name;
    private String guessedName;
    private int statValue;
    private int distance;
    private boolean eliminatedThisRound;
    // Points variant only: this round's shared placement (1 = closest; equal
    // distances share the better place, the next one skips: 1, 2, 2, 4) - which
    // is also the points it adds to the player's total. Null in elimination mode.
    private Integer placement;

    public BullseyeOnlineResultDto(Long participantId, String name, String guessedName, int statValue,
                                    int distance, boolean eliminatedThisRound) {
        this.participantId = participantId;
        this.name = name;
        this.guessedName = guessedName;
        this.statValue = statValue;
        this.distance = distance;
        this.eliminatedThisRound = eliminatedThisRound;
    }

    public Long getParticipantId() { return participantId; }
    public String getName() { return name; }
    public String getGuessedName() { return guessedName; }
    public int getStatValue() { return statValue; }
    public int getDistance() { return distance; }
    public boolean isEliminatedThisRound() { return eliminatedThisRound; }
    public Integer getPlacement() { return placement; }
    public void setPlacement(Integer placement) { this.placement = placement; }
}
