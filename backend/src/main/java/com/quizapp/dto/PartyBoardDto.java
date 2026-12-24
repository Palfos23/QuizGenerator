package com.quizapp.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.List;

public final class PartyBoardDto {
    private PartyBoardDto() {}

    /** One question: its value (100-500), the question, the answer, an optional picture link, and whether it's a double. */
    public record Tile(Integer value, String q, String a, String image, @JsonProperty("double") Boolean doubleTile) {}

    public record Category(String name, List<Tile> tiles) {}

    public record Team(String name, String players) {}

    public record Final(Boolean enabled, String category, String q, String a, String image) {}

    /**
     * The board as the game uses it. rules: "classic" (every team may answer, a wrong answer costs the value, a right
     * one takes the turn) or "turns" (the teams take turns, only the team whose turn it is answers).
     * timerSeconds is the quizmaster's own countdown (started by hand); turnTimer is the optional automatic timer
     * per question - 0 (off), 15, 30 or 60 seconds; null on boards saved before it existed (= off).
     * theme is the board's look: "arcade" (default), "studio" or "paper"; null on older boards (= arcade).
     */
    public record Content(String title, String rules, Boolean minusOnWrong, Integer timerSeconds, List<Team> teams,
                          List<Category> categories, @JsonProperty("final") Final finalRound, Integer turnTimer,
                          String theme) {
        public Content(String title, String rules, Boolean minusOnWrong, Integer timerSeconds, List<Team> teams,
                       List<Category> categories, Final finalRound, Integer turnTimer) {
            this(title, rules, minusOnWrong, timerSeconds, teams, categories, finalRound, turnTimer, "arcade");
        }

        public Content(String title, String rules, Boolean minusOnWrong, Integer timerSeconds, List<Team> teams,
                       List<Category> categories, Final finalRound) {
            this(title, rules, minusOnWrong, timerSeconds, teams, categories, finalRound, 0);
        }
    }

    public record Summary(long id, String title, int categories, int questions, Instant updatedAt) {}

    public record Board(long id, Content content, Instant updatedAt) {}
}
