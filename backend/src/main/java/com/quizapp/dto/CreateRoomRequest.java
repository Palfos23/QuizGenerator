package com.quizapp.dto;

import com.quizapp.model.RoomGameType;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class CreateRoomRequest {
    @NotNull
    private RoomGameType gameType;

    private String displayName;
    private String color;

    // Grid Battle only - either an explicit list of grid ids, or leave null/empty
    // and set randomCount to have the server pick that many at random.
    private List<Long> gridIds;
    private Integer randomGridCount;

    // Tension only.
    private Integer tensionNumQuestions;
    private String tensionCategory;
    private List<String> tensionExcludeCategories;

    // 501 only.
    private Long fiveOhOneCategoryId;

    // Starting XI Battle only - same "explicit ids, or leave null and let the
    // server pick randomLineupCount of them" shape as gridIds/randomGridCount.
    private List<Long> lineupIds;
    private Integer randomLineupCount;

    // Flashback only - the round sequence is picked once, right here at create
    // time, same as Tension's tensionNumQuestions. Bullseye needs no equivalent
    // field: its round count is derived from the final headcount at start time
    // instead (one elimination per round, game ends at 1 player left), which
    // isn't known yet when the room is first created - see BullseyeOnlineService.
    private Integer flashbackNumRounds;

    // Bullseye only - true for the no-elimination "points" variant (see GameRoom.bullseyePointsMode).
    private Boolean bullseyePointsMode;
    public Boolean getBullseyePointsMode() { return bullseyePointsMode; }
    public void setBullseyePointsMode(Boolean bullseyePointsMode) { this.bullseyePointsMode = bullseyePointsMode; }

    // Imposter only - tell the players how many imposters each board hides (off unless ticked).
    // the optional per-turn timer: 15, 30 or 60 seconds; anything else (or nothing) is off - see TurnTimerService
    private Integer turnSeconds;
    public Integer getTurnSeconds() { return turnSeconds; }
    public void setTurnSeconds(Integer turnSeconds) { this.turnSeconds = turnSeconds; }

    private Boolean imposterShowCount;
    public Boolean getImposterShowCount() { return imposterShowCount; }
    public void setImposterShowCount(Boolean imposterShowCount) { this.imposterShowCount = imposterShowCount; }

    public Integer getFlashbackNumRounds() { return flashbackNumRounds; }
    public void setFlashbackNumRounds(Integer flashbackNumRounds) { this.flashbackNumRounds = flashbackNumRounds; }

    public List<Long> getLineupIds() { return lineupIds; }
    public void setLineupIds(List<Long> lineupIds) { this.lineupIds = lineupIds; }
    public Integer getRandomLineupCount() { return randomLineupCount; }
    public void setRandomLineupCount(Integer randomLineupCount) { this.randomLineupCount = randomLineupCount; }

    public Long getFiveOhOneCategoryId() { return fiveOhOneCategoryId; }
    public void setFiveOhOneCategoryId(Long fiveOhOneCategoryId) { this.fiveOhOneCategoryId = fiveOhOneCategoryId; }

    public Integer getTensionNumQuestions() { return tensionNumQuestions; }
    public void setTensionNumQuestions(Integer tensionNumQuestions) { this.tensionNumQuestions = tensionNumQuestions; }
    public String getTensionCategory() { return tensionCategory; }
    public void setTensionCategory(String tensionCategory) { this.tensionCategory = tensionCategory; }
    public List<String> getTensionExcludeCategories() { return tensionExcludeCategories; }
    public void setTensionExcludeCategories(List<String> tensionExcludeCategories) { this.tensionExcludeCategories = tensionExcludeCategories; }

    public RoomGameType getGameType() { return gameType; }
    public void setGameType(RoomGameType gameType) { this.gameType = gameType; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public List<Long> getGridIds() { return gridIds; }
    public void setGridIds(List<Long> gridIds) { this.gridIds = gridIds; }
    public Integer getRandomGridCount() { return randomGridCount; }
    public void setRandomGridCount(Integer randomGridCount) { this.randomGridCount = randomGridCount; }
}
