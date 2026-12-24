package com.quizapp.model;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Which Starting XI board is "Ukens Starting XI" for one week - the same model as WeeklyGridSlot (see there for
 * the details): boards are an undated pool, each week gets one drawn at random (WeeklyLineupScheduleService), one
 * row per week enforced by the unique constraint, swappable by an admin until the week starts or is played.
 */
@Entity
@Table(name = "weekly_lineup_slots", uniqueConstraints = @UniqueConstraint(name = "uk_weekly_lineup_slots_week", columnNames = "week_start_date"))
public class WeeklyLineupSlot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Always a Monday.
    @Column(name = "week_start_date", nullable = false)
    private LocalDate weekStartDate;

    // ON DELETE CASCADE: deleting a board takes its weeks with it (an unplayed future week is simply re-drawn the
    // next time it's asked for), the same way deleting a board used to take it out of the archive.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lineup_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Lineup lineup;

    // True when an admin picked or confirmed this board (or it was carried over from a board's old fixed date);
    // false for a plain random pick nobody has looked at yet.
    @Column(name = "manual", nullable = false, columnDefinition = "boolean default false")
    private boolean manual = false;

    // When the current board was put in this slot. Attempts on the board older than this belong to an earlier
    // week it was used in, so they neither lock this week nor count towards it.
    @Column(name = "assigned_at", nullable = false)
    private Instant assignedAt = Instant.now();

    public WeeklyLineupSlot() {
    }

    public WeeklyLineupSlot(LocalDate weekStartDate, Lineup lineup, boolean manual, Instant assignedAt) {
        this.weekStartDate = weekStartDate;
        this.lineup = lineup;
        this.manual = manual;
        this.assignedAt = assignedAt;
    }

    public Long getId() {
        return id;
    }

    public LocalDate getWeekStartDate() {
        return weekStartDate;
    }

    public void setWeekStartDate(LocalDate weekStartDate) {
        this.weekStartDate = weekStartDate;
    }

    public Lineup getLineup() {
        return lineup;
    }

    public void setLineup(Lineup lineup) {
        this.lineup = lineup;
    }

    public boolean isManual() {
        return manual;
    }

    public void setManual(boolean manual) {
        this.manual = manual;
    }

    public Instant getAssignedAt() {
        return assignedAt;
    }

    public void setAssignedAt(Instant assignedAt) {
        this.assignedAt = assignedAt;
    }
}
