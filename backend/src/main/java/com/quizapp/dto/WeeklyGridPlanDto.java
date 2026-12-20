package com.quizapp.dto;

import java.time.LocalDate;
import java.util.List;

/** The admin planning page for Ukens grid (see WeeklyGridScheduleService). */
public record WeeklyGridPlanDto(
        LocalDate currentWeek,
        /** The current week first, then the upcoming ones - each already has its grid drawn. */
        List<Week> weeks,
        /** The weeks just before the current one, newest first. */
        List<Week> history,
        /** Grids that can be drawn at random (have entries, not retired). */
        int poolSize,
        /** ...of which never used as Ukens grid. */
        int unusedCount) {

    public record Week(
            LocalDate weekStart,
            LocalDate weekEnd,
            boolean current,
            boolean locked,
            /** STARTED (the week has begun) or PLAYED (someone has already played its grid); null when open. */
            String lockReason,
            /** Picked or confirmed by an admin, rather than a random draw nobody has looked at. */
            boolean manual,
            /** Players who have started this week's grid. */
            long players,
            PoolGrid grid) {
    }

    public record PoolGrid(
            Long id,
            String title,
            String sport,
            int entryCount,
            /** Earlier weeks (before the current one) it ran as Ukens grid. */
            int timesUsed,
            LocalDate lastUsedWeek,
            /** The current or upcoming weeks it is lined up for. */
            List<LocalDate> plannedWeeks,
            /** Marked "ikke i Grid Battle" (an older copy) - never drawn at random, but can still be chosen. */
            boolean retired) {
    }

    public record ChooseRequest(Long gridId) {
    }
}
