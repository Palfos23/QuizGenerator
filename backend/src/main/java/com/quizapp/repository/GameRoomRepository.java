package com.quizapp.repository;

import com.quizapp.model.GameRoom;
import com.quizapp.model.RoomStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface GameRoomRepository extends JpaRepository<GameRoom, Long> {
    Optional<GameRoom> findByRoomCode(String roomCode);
    List<GameRoom> findByStatusAndCreatedAtBefore(RoomStatus status, Instant cutoff);

    // ---- the per-turn timer (see TurnTimerService) - plain targeted updates, never an entity save

    /** Starts a deadline for turnKey, unless that turn already has one. 1 = this call started it. */
    @Modifying(flushAutomatically = true)
    @Query(value = "UPDATE game_rooms SET turn_key = :turnKey, turn_deadline_ms = :deadline "
            + "WHERE id = :id AND (turn_key IS NULL OR turn_key <> :turnKey)", nativeQuery = true)
    int startTurnTimer(@Param("id") Long id, @Param("turnKey") String turnKey, @Param("deadline") long deadline);

    /** The deadline of turnKey, or null if the room's running turn is a different one. */
    @Query(value = "SELECT turn_deadline_ms FROM game_rooms WHERE id = :id AND turn_key = :turnKey", nativeQuery = true)
    Long findTurnDeadline(@Param("id") Long id, @Param("turnKey") String turnKey);

    /**
     * Claims an expired turn so exactly one request resolves it: 1 only for the request whose update
     * flipped the key (a second device polling at the same moment waits on the row lock, then matches
     * nothing). Rolled back with the rest of the transaction if resolving the turn fails.
     */
    @Modifying(flushAutomatically = true)
    @Query(value = "UPDATE game_rooms SET turn_key = :doneKey "
            + "WHERE id = :id AND turn_key = :turnKey AND turn_deadline_ms <= :now", nativeQuery = true)
    int claimExpiredTurn(@Param("id") Long id, @Param("turnKey") String turnKey, @Param("doneKey") String doneKey,
                         @Param("now") long now);
}
