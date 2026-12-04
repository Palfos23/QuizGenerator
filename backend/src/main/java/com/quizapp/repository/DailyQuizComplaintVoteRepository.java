package com.quizapp.repository;

import com.quizapp.model.DailyQuizComplaintVote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface DailyQuizComplaintVoteRepository extends JpaRepository<DailyQuizComplaintVote, Long> {

    Optional<DailyQuizComplaintVote> findByComplaint_IdAndUserId(Long complaintId, Long userId);

    List<DailyQuizComplaintVote> findByComplaint_IdInAndUserId(Collection<Long> complaintIds, Long userId);

    /** rows of [complaintId, approve, count] */
    @Query("SELECT v.complaint.id, v.approve, COUNT(v) FROM DailyQuizComplaintVote v WHERE v.complaint.id IN :ids GROUP BY v.complaint.id, v.approve")
    List<Object[]> countByComplaintIds(@Param("ids") Collection<Long> ids);

    /** complaintId -> {yes, no} */
    default Map<Long, long[]> tallies(Collection<Long> complaintIds) {
        Map<Long, long[]> out = new HashMap<>();
        if (complaintIds == null || complaintIds.isEmpty()) return out;
        for (Object[] row : countByComplaintIds(complaintIds)) {
            long[] t = out.computeIfAbsent((Long) row[0], k -> new long[2]);
            t[Boolean.TRUE.equals(row[1]) ? 0 : 1] += ((Number) row[2]).longValue();
        }
        return out;
    }

    // Votes reference their complaint with a non-nullable FK - they go before the complaints do.
    @Modifying
    @Transactional
    @Query("DELETE FROM DailyQuizComplaintVote v WHERE v.complaint.id IN (SELECT c.id FROM DailyQuizComplaint c WHERE c.answer.attempt.id IN :attemptIds)")
    void deleteByAttemptIds(@Param("attemptIds") Collection<Long> attemptIds);

    @Modifying
    @Transactional
    void deleteByUserId(Long userId);
}
