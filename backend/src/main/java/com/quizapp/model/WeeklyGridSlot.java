package com.quizapp.model;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Which grid is "Ukens grid" for one week. Grids themselves carry no date any more - they sit in a pool, and
 * this table says which one each week got (see WeeklyGridScheduleService). One row per week, enforced by the
 * unique constraint, so two requests racing to create the same week can never end up with two different grids:
 * the loser's insert fails and it reads the winner's row instead.
 *
 * A week's row is created (by a random pick) the first time anything asks for that week - a player opening the
 * weekly grid, the admin planning page, or the nightly job - and is never changed automatically after that. An
 * admin can swap it until it locks: when the week starts, or as soon as anyone has played the grid since it was
 * put in the slot (see WeeklyGridScheduleService#isLocked).
 */
@Entity
@Table(name = "weekly_grid_slots", uniqueConstraints = @UniqueConstraint(name = "uk_weekly_grid_slots_week", columnNames = "week_start_date"))
public class WeeklyGridSlot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Always a Monday.
    @Column(name = "week_start_date", nullable = false)
    private LocalDate weekStartDate;

    // ON DELETE CASCADE: deleting a grid takes its weeks with it (an unplayed future week is simply re-drawn the
    // next time it's asked for), the same way deleting a grid used to take it out of the archive.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "grid_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Grid grid;

    // True when an admin picked or confirmed this grid (or it was carried over from a grid's old fixed date);
    // false for a plain random pick nobody has looked at yet.
    @Column(name = "manual", nullable = false, columnDefinition = "boolean default false")
    private boolean manual = false;

    // When the current grid was put in this slot. Attempts on the grid older than this belong to an earlier
    // week it was used in, so they neither lock this week nor count towards it.
    @Column(name = "assigned_at", nullable = false)
    private Instant assignedAt = Instant.now();

    public WeeklyGridSlot() {
    }

    public WeeklyGridSlot(LocalDate weekStartDate, Grid grid, boolean manual, Instant assignedAt) {
        this.weekStartDate = weekStartDate;
        this.grid = grid;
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

    public Grid getGrid() {
        return grid;
    }

    public void setGrid(Grid grid) {
        this.grid = grid;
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
