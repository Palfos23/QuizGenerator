package com.quizapp.dto;

import java.time.LocalDate;
import java.util.List;

/** The shapes the advent calendar (player side and admin side) sends and receives. */
public final class AdventDto {

    private AdventDto() {}

    // ---------------------------------------------------------------- the calendar page

    /** One door in the grid. type/points/matches are only there once they're meant to be known. */
    /** joker: you used one of your jokers on this door - only ever true on your own doors. */
    public record DoorDto(int day, LocalDate date, String status, boolean entered, String type, Integer points, Integer matches,
                          boolean joker) {}

    /**
     * phase: BEFORE (coming soon) | RUNNING | FINISHED. doors: empty before the start. Door status: LOCKED (opens
     * later) | OPEN (today's) | CLOSED (over, results out) | EMPTY (the game master never filled this one in).
     */
    public record StateDto(String phase, int year, LocalDate startDate, int daysUntilStart, Integer todayDay,
                           boolean player, List<DoorDto> doors, int jokersLeft, int jokersTotal, int totalPoints,
                           Integer rank, int streak, int bestStreak, boolean showName,
                           boolean wrappedAvailable, LocalDate simulatedDate) {}

    // ---------------------------------------------------------------- one door

    public record EntryDto(List<String> answers, boolean risky, boolean jokerUsed) {}

    /** What happened to one hidden answer: how many of the players matched it. */
    public record HiddenAnswerDto(String text, int matchedPlayers, int matchedPercent, boolean wildcard) {}

    /**
     * One of the answers players wrote most often. matchedIndex = the hidden answer it counted as, or null. Every spelling
     * that counted as the same hidden answer is one row under the game master's spelling, so the percent is the same as
     * on the hidden answer; spellings then lists how the players actually wrote it (empty when they all wrote it the game
     * master's way, and always on answers that didn't count).
     */
    public record CrowdAnswerDto(String text, int count, int percent, Integer matchedIndex, List<SpellingDto> spellings) {}

    /** One way of writing an answer and how many players wrote it like that. */
    public record SpellingDto(String text, int count) {}

    /**
     * One player's result on a closed door. answerMatches: per answer they wrote, the hidden answer it matched (or -1).
     * answerFits: on upside-down doors, whether each answer fits the category (null on every other kind of door).
     */
    public record ResultDto(List<Integer> answerMatches, List<Boolean> answerFits, int matches, boolean wildcardHit, int basePoints, int jokerBonus,
                            int points) {}

    public record DayDetailDto(int day, LocalDate date, String status, String category, String type, boolean finale,
                               EntryDto entry, int jokersLeft, boolean jokerAllowed,
                               ResultDto result, List<HiddenAnswerDto> hidden, int entrants, int gamemasterPoints,
                               boolean provisional, List<CrowdAnswerDto> crowd,
                               ComplaintDto complaint, boolean canComplain,
                               ChangeRequestDto changeRequest, boolean canEdit) {}

    /**
     * A player's complaint about how one of their answers was read. answerIndex: which of their four answers.
     * suggestedIndex: the hidden answer it should count as, -2 = "fits the category" (upside-down doors), null = see the
     * comment. status: OPEN | ACCEPTED | REJECTED; adminNote is the game master's reply when turned down.
     */
    public record ComplaintDto(int answerIndex, String text, Integer suggestedIndex, String comment, String status, String adminNote) {}

    public record ComplaintRequest(int answerIndex, Integer suggestedIndex, String comment) {}

    public record EntryRequest(List<String> answers, boolean risky, boolean useJoker) {}

    /**
     * A player's request to change answers already sent in on today's door. status: OPEN | ACCEPTED | REJECTED; used =
     * the player has sent in again after a yes. canEdit on the door says whether they may send in again right now.
     */
    public record ChangeRequestDto(String reason, String status, boolean used, String adminNote) {}

    /** confirmation must be AdventService.CHANGE_PHRASE, word for word. */
    public record ChangeRequestRequest(String reason, String confirmation) {}

    public record ProfileRequest(boolean showName) {}

    // ---------------------------------------------------------------- leaderboard and wrapped

    public record StandingDto(int rank, String name, int points, boolean you) {}

    public record LeaderboardDto(List<StandingDto> players, int gamemasterPoints, int playedDays, Integer yourRank,
                                 int participants, boolean showName, DrawDto draw) {}

    /**
     * The random participant who won the extra prize, once the season is over (null before). name is null when they
     * chose not to be shown on the leaderboard - unless it is the asker. participants: how many were in the draw.
     */
    public record DrawDto(String name, boolean you, int participants) {}

    public record BestDayDto(int day, String category, int points) {}

    public record WrappedDto(int year, int totalPoints, Integer rank, int participants, int daysPlayed, int daysTotal,
                             BestDayDto bestDay, int bestStreak, int syncPercent, int matchesTotal, int jokersUsed,
                             int jokerBonusPoints, int risksTaken, int risksWon, int wildcardHits, int perfectDays,
                             int gamemasterPoints, List<StandingDto> podium, DrawDto draw) {}

    // ---------------------------------------------------------------- admin

    public record AdminDayRowDto(int day, LocalDate date, boolean ready, String category, String type, long entries,
                                 boolean approved, boolean closed, long openComplaints) {}

    public record AdminSeasonDto(int year, LocalDate today, List<AdminDayRowDto> days, AdminDrawDto draw) {}

    /** For the game master, who hands out the prize: the drawn winner's real name and e-mail, hidden or not. */
    public record AdminDrawDto(String name, String email, int participants, List<String> previous) {}

    public record AdminDayDto(int day, LocalDate date, String category, String type, List<String> answers,
                              Integer wildcardIndex, long entries, boolean approved, boolean closed, boolean locked,
                              List<String> validAnswers) {}

    public record AdminDayRequest(String category, String type, List<String> answers, Integer wildcardIndex,
                                  List<String> validAnswers) {}

    /**
     * One distinct thing players wrote on a door and how it is currently read. matchedIndex: the hidden answer it counts as
     * (or -1). fits: whether it fits the category (only means something on upside-down doors). decision: the game master's
     * stored correction (-1 not a match, -2 fits the category, 0-3 a hidden answer), null when read automatically.
     * group: the normalised text of the answer it looks like the same answer as (itself when it leads a group or stands
     * alone) - so "Dæhlie" and "Bjørn Dæhli" are listed under "Bjørn Dæhlie". looksLike: the hidden answer it looks like
     * a misspelling of when it isn't counted as one (null otherwise). manualGroup: the game master placed it in its group
     * (or on its own) by hand, rather than it being grouped automatically.
     */
    public record ReviewAnswerDto(String text, String normalized, int count, int matchedIndex, boolean fits, Integer decision,
                                  String group, Integer looksLike, boolean manualGroup) {}

    public record ReviewDto(int day, String category, String type, List<String> hidden, int entrants, boolean approved,
                            boolean closed, int gamemasterPoints, List<ReviewAnswerDto> answers, List<ReviewPlayerDto> players,
                            List<AdminComplaintDto> complaints) {}

    /** A player's complaint, for the game master. normalized ties it to the spelling in the per-answer list. */
    public record AdminComplaintDto(long id, String player, String text, String normalized, Integer suggestedIndex, String comment,
                                    String status, String adminNote, java.time.Instant createdAt) {}

    /** answerIndex: what to count the spelling as (null = what the player suggested). */
    public record ComplaintAcceptRequest(Integer answerIndex) {}

    public record ComplaintRejectRequest(String note) {}

    /**
     * A request to change sent-in answers, for the game master: who, which door, what they sent in, why. doorOpen: the
     * door still takes answers today - once it closes, a yes is no use any more.
     */
    public record AdminChangeRequestDto(long id, int day, String category, String player, List<String> answers, boolean risky,
                                        boolean jokerUsed, String reason, String status, boolean used, String adminNote,
                                        boolean doorOpen, java.time.Instant createdAt) {}

    public record ChangeRequestDecision(String note) {}

    /**
     * One player's entry, for the game master: who, when, the four answers and which hidden answer each was read as
     * (-1 = none), and the points it gives now.
     */
    /** fits: on upside-down doors, whether each answer fits the category (null on every other kind of door). */
    public record ReviewPlayerDto(String name, java.time.Instant submittedAt, List<String> answers, List<Integer> matches,
                                  List<Boolean> fits, boolean risky, boolean jokerUsed, int points) {}

    /**
     * Read this text as hidden answer answerIndex (0-3), as no match (-1), on upside-down doors as "fits the category" (-2),
     * or - null - as the automatic reading again.
     */
    public record DecisionRequest(String text, Integer answerIndex) {}

    public record ApproveRequest(boolean approved) {}

    /**
     * Put the answer text in the group of the answer groupWith (any of its spellings or members), or - groupWith equal
     * to text - on its own, or - groupWith null - back to the automatic grouping.
     */
    public record GroupRequest(String text, String groupWith) {}

    /** The game master's test mode: a pretend date (for a few hours) and whether the test data may be wiped. */
    public record TestModeDto(boolean active, LocalDate date, java.time.Instant until, LocalDate realToday, boolean canReset) {}

    /** date null = back to the real date. */
    public record TestDateRequest(LocalDate date) {}
}
