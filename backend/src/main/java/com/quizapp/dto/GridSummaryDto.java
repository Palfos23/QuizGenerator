package com.quizapp.dto;

import com.quizapp.config.Translated;
import com.quizapp.model.ContentTranslation;


import java.time.Instant;
import java.time.LocalDate;

@Translated(type = ContentTranslation.TYPE_GRID, fields = {"title"})
public class GridSummaryDto {

    private Long id;
    private String title;
    private String sport;
    private LocalDate weekStartDate;
    private int entryCount;

    // Only meaningful on the user-facing active/archive lists - null on the admin
    // management list, where "your own progress" isn't a relevant concept.
    private String status; // "NOT_STARTED" | "IN_PROGRESS" | "COMPLETED"
    private Integer guessedCount;

    // Only set on the admin management list - lets an admin see strike count
    // at a glance without opening each grid to edit it.
    private Integer maxStrikes;

    public Integer getMaxStrikes() {
        return maxStrikes;
    }

    public void setMaxStrikes(Integer maxStrikes) {
        this.maxStrikes = maxStrikes;
    }

    // Whether this grid should be hidden from Grid Battle's random/manual pick
    // pool - set once a newer, corrected version of this grid exists. Doesn't
    // affect visibility on the regular Weekly Grid page at all.
    private boolean excludedFromGridBattle;

    public boolean isExcludedFromGridBattle() {
        return excludedFromGridBattle;
    }

    public void setExcludedFromGridBattle(boolean excludedFromGridBattle) {
        this.excludedFromGridBattle = excludedFromGridBattle;
    }

    // Flags this grid's content as time-sensitive for the admin "Can expire"
    // review page - see Grid.canExpire.
    private boolean canExpire;

    public boolean isCanExpire() {
        return canExpire;
    }

    public void setCanExpire(boolean canExpire) {
        this.canExpire = canExpire;
    }

    // Only set on the admin management list - lets an admin see at a glance
    // which grids auto-draw their whole candidate pool from a category
    // instead of an explicitly curated list.
    private boolean entireCategoryPool;

    public boolean isEntireCategoryPool() {
        return entireCategoryPool;
    }

    public void setEntireCategoryPool(boolean entireCategoryPool) {
        this.entireCategoryPool = entireCategoryPool;
    }

    public GridSummaryDto(Long id, String title, String sport, LocalDate weekStartDate, int entryCount,
                           String status, Integer guessedCount) {
        this.id = id;
        this.title = title;
        this.sport = sport;
        this.weekStartDate = weekStartDate;
        this.entryCount = entryCount;
        this.status = status;
        this.guessedCount = guessedCount;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getSport() {
        return sport;
    }

    public LocalDate getWeekStartDate() {
        return weekStartDate;
    }

    // On the weekly lists: the week this grid ran (or runs) as Ukens grid - from WeeklyGridSlot, not the grid.
    public void setWeekStartDate(LocalDate weekStartDate) {
        this.weekStartDate = weekStartDate;
    }

    // Only set on the admin management list: how this grid sits in the weekly pool (see WeeklyGridSlot).
    private Integer timesUsed;        // weeks it has already run as Ukens grid
    private LocalDate lastUsedWeek;   // the most recent of those
    private LocalDate plannedWeek;    // the current or an upcoming week it is lined up for, if any

    public Integer getTimesUsed() {
        return timesUsed;
    }

    public void setTimesUsed(Integer timesUsed) {
        this.timesUsed = timesUsed;
    }

    public LocalDate getLastUsedWeek() {
        return lastUsedWeek;
    }

    public void setLastUsedWeek(LocalDate lastUsedWeek) {
        this.lastUsedWeek = lastUsedWeek;
    }

    public LocalDate getPlannedWeek() {
        return plannedWeek;
    }

    public void setPlannedWeek(LocalDate plannedWeek) {
        this.plannedWeek = plannedWeek;
    }

    public int getEntryCount() {
        return entryCount;
    }

    public String getStatus() {
        return status;
    }

    public Integer getGuessedCount() {
        return guessedCount;
    }

    // When this grid's content was last saved - shown to players as a
    // "might be outdated" signal, and to admins on the management list.
    private Instant updatedAt;

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
