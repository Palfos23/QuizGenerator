package com.quizapp.repository;

import com.quizapp.model.GridAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GridAttemptRepository extends JpaRepository<GridAttempt, Long> {
    Optional<GridAttempt> findByGrid_IdAndUser_Email(Long gridId, String email);
    List<GridAttempt> findByGrid_IdInAndUser_Email(List<Long> gridIds, String email);
    List<GridAttempt> findByGrid_Id(Long gridId);
    // Distinct players who started any grid since the given moment (admin statistics).
    @org.springframework.data.jpa.repository.Query("SELECT DISTINCT a.user.id FROM GridAttempt a WHERE a.createdAt >= :since")
    List<Long> findUserIdsActiveSince(java.time.Instant since);
    // For the weekly standings: every attempt on the grids that ran in the window (see WeeklyGridSlot), with
    // what the standings need loaded up front (one query, not one per attempt).
    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = {"user", "grid", "solvedEntryIds", "overtimeSolvedEntryIds"})
    List<GridAttempt> findByGrid_IdIn(java.util.Collection<Long> gridIds);
    // Has anyone played this grid since it was put in a week's slot? That locks the week (WeeklyGridScheduleService).
    boolean existsByGrid_IdAndCreatedAtGreaterThanEqual(Long gridId, java.time.Instant since);
    long countByGrid_IdAndCreatedAtGreaterThanEqual(Long gridId, java.time.Instant since);
    // For account export/deletion - every attempt this user has, across all grids.
    List<GridAttempt> findByUser_Email(String email);

    // For the weekly-grid attempt cleanup job. Deliberately explicit, ordered
    // native deletes rather than loading and removing GridAttempt entities one
    // by one - the same reasoning as GridCandidateRepository's direct delete:
    // a straightforward DELETE ... WHERE has no ambiguity for Hibernate to get
    // wrong, and this can run over a large number of rows at once. Child tables
    // (an attempt's own solved/overtime entry sets) must go first to avoid a
    // foreign key violation, since they reference grid_attempts.id.
    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.transaction.annotation.Transactional
    @org.springframework.data.jpa.repository.Query(
            value = "DELETE FROM grid_attempt_solved_entries WHERE attempt_id IN (SELECT id FROM grid_attempts WHERE grid_id = :gridId)",
            nativeQuery = true)
    void deleteSolvedEntriesByGridId(Long gridId);

    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.transaction.annotation.Transactional
    @org.springframework.data.jpa.repository.Query(
            value = "DELETE FROM grid_attempt_overtime_entries WHERE attempt_id IN (SELECT id FROM grid_attempts WHERE grid_id = :gridId)",
            nativeQuery = true)
    void deleteOvertimeEntriesByGridId(Long gridId);

    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.transaction.annotation.Transactional
    @org.springframework.data.jpa.repository.Query("DELETE FROM GridAttempt a WHERE a.grid.id = :gridId")
    void deleteByGridId(Long gridId);
}
