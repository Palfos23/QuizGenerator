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
}
