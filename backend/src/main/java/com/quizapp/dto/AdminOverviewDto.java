package com.quizapp.dto;

import java.time.LocalDate;
import java.util.List;

/**
 * The admin dashboard's "I dag" page and the counters in its side menu: what is waiting for the admin, whether tomorrow is
 * ready, and a few numbers on how the app is doing.
 */
public record AdminOverviewDto(LocalDate today, Counts counts, boolean tomorrowQuizCreated, Advent advent,
                               int playersToday, double averagePercentToday, long activePlayersThisWeek,
                               long newUsersLast7Days, long totalUsers, List<DayStat> activity) {

    /** Things waiting for the admin - each one a counter in the side menu. */
    public record Counts(int dailyAnswersPending, int dailyComplaintsOpen, long submissionsPending, long reportsOpen,
                         long adventComplaintsOpen, long adventDoorsToReview, long adventChangeRequestsOpen) {}

    /**
     * The advent calendar, while it runs (active): today's and tomorrow's door and whether the game master has filled
     * them in. Door numbers are null on days without a door.
     */
    public record Advent(boolean active, Integer todayDoor, boolean todayReady, Integer tomorrowDoor, boolean tomorrowReady) {}

    /** One day of the daily quiz: how many played and their average score in percent. */
    public record DayStat(LocalDate date, int players, double averagePercent) {}
}
