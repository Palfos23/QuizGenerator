package com.quizapp.model;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * The advent calendar's extra prize (one Flax ticket "to one random participant", as the rules say): who was drawn for
 * a season. One row per season, drawn once when the season is over and never redrawn (see AdventDrawService).
 */
@Entity
@Table(name = "advent_draws")
public class AdventDraw {

    @Id
    @Column(name = "season_year")
    private Integer seasonYear;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    /** How many took part in the draw - shown next to the winner ("drawn among 37"). */
    @Column(name = "participants", nullable = false)
    private int participants;

    @Column(name = "drawn_at", nullable = false)
    private Instant drawnAt = Instant.now();

    /** Earlier winners this season, if the game master drew again ("Trekk på nytt"): comma-separated user ids. */
    @Column(name = "previous_winners", length = 1000)
    private String previousWinners;

    public AdventDraw() {}

    public AdventDraw(Integer seasonYear, Long userId, int participants) {
        this.seasonYear = seasonYear;
        this.userId = userId;
        this.participants = participants;
    }

    public Integer getSeasonYear() { return seasonYear; }
    public Long getUserId() { return userId; }
    public int getParticipants() { return participants; }
    public Instant getDrawnAt() { return drawnAt; }

    public java.util.List<Long> getPreviousWinnerIds() {
        if (previousWinners == null || previousWinners.isBlank()) return java.util.List.of();
        return java.util.Arrays.stream(previousWinners.split(",")).map(String::strip).filter(x -> !x.isEmpty()).map(Long::valueOf).toList();
    }

    /** A new winner replaces this one, who joins the earlier winners (left out of any later draw). */
    public void redrawTo(Long newWinner, int participants) {
        previousWinners = previousWinners == null || previousWinners.isBlank() ? String.valueOf(userId) : previousWinners + "," + userId;
        userId = newWinner;
        this.participants = participants;
        drawnAt = Instant.now();
    }
}
