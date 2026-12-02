package com.quizapp.repository;

import com.quizapp.model.AdventAnswerLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface AdventAnswerLinkRepository extends JpaRepository<AdventAnswerLink, Long> {

    List<AdventAnswerLink> findByDayId(Long dayId);

    Optional<AdventAnswerLink> findByDayIdAndNormalizedText(Long dayId, String normalizedText);

    @Modifying
    @Transactional
    void deleteByDayIdIn(Collection<Long> dayIds);
}
