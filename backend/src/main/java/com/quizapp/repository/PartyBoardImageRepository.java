package com.quizapp.repository;

import com.quizapp.model.PartyBoardImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface PartyBoardImageRepository extends JpaRepository<PartyBoardImage, Long> {
    long countByOwnerUserId(Long ownerUserId);
    long countByOwnerUserIdAndCreatedAtAfter(Long ownerUserId, Instant after);
    List<PartyBoardImage> findByOwnerUserId(Long ownerUserId);
    List<PartyBoardImage> findByCreatedAtBefore(Instant before);
}
