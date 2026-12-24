package com.quizapp.repository;

import com.quizapp.model.LineupAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LineupAttemptRepository extends JpaRepository<LineupAttempt, Long> {
    Optional<LineupAttempt> findByLineup_IdAndUser_Email(Long lineupId, String email);
    List<LineupAttempt> findByLineup_IdInAndUser_Email(List<Long> lineupIds, String email);
    List<LineupAttempt> findByLineup_Id(Long lineupId);
    // Distinct players who started any board since the given moment (admin statistics).
    @org.springframework.data.jpa.repository.Query("SELECT DISTINCT a.user.id FROM LineupAttempt a WHERE a.createdAt >= :since")
    List<Long> findUserIdsActiveSince(java.time.Instant since);
    // For the weekly standings: every attempt on the boards that ran in the window (see WeeklyLineupSlot).
    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = {"user", "lineup", "solvedEntryIds"})
    List<LineupAttempt> findByLineup_IdIn(java.util.Collection<Long> lineupIds);
    // Has anyone played this board since it was put in a week's slot? That locks the week (WeeklyLineupScheduleService).
    boolean existsByLineup_IdAndCreatedAtGreaterThanEqual(Long lineupId, java.time.Instant since);
    long countByLineup_IdAndCreatedAtGreaterThanEqual(Long lineupId, java.time.Instant since);
    // For account export/deletion - every attempt this user has, across all lineups.
    List<LineupAttempt> findByUser_Email(String email);
}
