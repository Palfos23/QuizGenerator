package com.quizapp.repository;

import com.quizapp.model.AdventComplaint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface AdventComplaintRepository extends JpaRepository<AdventComplaint, Long> {

    List<AdventComplaint> findByDayId(Long dayId);

    List<AdventComplaint> findByDayIdIn(Collection<Long> dayIds);

    Optional<AdventComplaint> findByDayIdAndUserId(Long dayId, Long userId);

    List<AdventComplaint> findByDayIdAndNormalizedTextAndStatus(Long dayId, String normalizedText, AdventComplaint.Status status);

    @Modifying
    @Transactional
    void deleteByUserId(Long userId);

    @Modifying
    @Transactional
    void deleteByDayIdIn(Collection<Long> dayIds);
}
