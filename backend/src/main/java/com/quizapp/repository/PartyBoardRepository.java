package com.quizapp.repository;

import com.quizapp.model.PartyBoard;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PartyBoardRepository extends JpaRepository<PartyBoard, Long> {
    List<PartyBoard> findByOwnerUserIdOrderByUpdatedAtDesc(Long ownerUserId);
    Optional<PartyBoard> findByIdAndOwnerUserId(Long id, Long ownerUserId);
    long countByOwnerUserId(Long ownerUserId);
    void deleteByOwnerUserId(Long ownerUserId);
}
