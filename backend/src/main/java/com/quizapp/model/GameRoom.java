package com.quizapp.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "game_rooms")
public class GameRoom {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, unique = true, length = 8)
    private String roomCode;

    // columnDefinition is set explicitly so Hibernate creates a plain varchar
    // column instead of its default (a CHECK constraint baked from whatever
    // RoomGameType constants exist at the moment this table is first
    // created). ddl-auto=update never widens an existing CHECK constraint
    // when a new game type is added later - that bit it once already (see
    // the migration note for the 2026-08 fix required on the existing
    // production table). A plain varchar column sidesteps the problem for
    // every environment created from here on.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "varchar(40)")
    private RoomGameType gameType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RoomStatus status = RoomStatus.WAITING;

    @Column(nullable = false)
    private String hostEmail;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    // Bullseye only: true = "points" variant (no eliminations, one round per
    // player, placement points each round, fewest points wins); false = the
    // classic one-out-per-round game. Lives on the room rather than on
    // BullseyeRoomState because that state is only created at start (and torn
    // down by "play again"), while the host picks the variant at create time.
    @Column(name = "bullseye_points_mode", nullable = false, columnDefinition = "boolean not null default false")
    private boolean bullseyePointsMode = false;

    public boolean isBullseyePointsMode() {
        return bullseyePointsMode;
    }

    public void setBullseyePointsMode(boolean bullseyePointsMode) {
        this.bullseyePointsMode = bullseyePointsMode;
    }

    // The optional per-turn timer the host picked at create time: 0/null = off, otherwise 15, 30 or 60
    // seconds. Lives on the room (like bullseyePointsMode) so it survives "play again", which tears the
    // game's own room state down and builds a new one.
    @Column(name = "turn_seconds")
    private Integer turnSeconds;

    public int getTurnSeconds() {
        return turnSeconds == null ? 0 : turnSeconds;
    }

    public void setTurnSeconds(Integer turnSeconds) {
        this.turnSeconds = turnSeconds;
    }

    // The running turn's identity and deadline (epoch ms), owned by TurnTimerService. Only ever written
    // with its own targeted UPDATE statements - never by saving this entity (insertable/updatable =
    // false) - so a save of a room loaded a moment earlier can't put an old deadline back, and two
    // devices polling at the same moment can't both resolve the same expired turn. Mapped here only so
    // ddl-auto creates the (nullable) columns.
    @Column(name = "turn_key", length = 120, insertable = false, updatable = false)
    private String turnKey;

    @Column(name = "turn_deadline_ms", insertable = false, updatable = false)
    private Long turnDeadlineMs;

    @OneToMany(mappedBy = "room", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("joinOrder ASC")
    private List<GameRoomParticipant> participants = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRoomCode() {
        return roomCode;
    }

    public void setRoomCode(String roomCode) {
        this.roomCode = roomCode;
    }

    public RoomGameType getGameType() {
        return gameType;
    }

    public void setGameType(RoomGameType gameType) {
        this.gameType = gameType;
    }

    public RoomStatus getStatus() {
        return status;
    }

    public void setStatus(RoomStatus status) {
        this.status = status;
    }

    public String getHostEmail() {
        return hostEmail;
    }

    public void setHostEmail(String hostEmail) {
        this.hostEmail = hostEmail;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public List<GameRoomParticipant> getParticipants() {
        return participants;
    }
}
