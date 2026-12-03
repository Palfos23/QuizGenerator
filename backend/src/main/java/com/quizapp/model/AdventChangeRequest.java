package com.quizapp.model;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * A player asking to change answers they already sent in on today's advent door. Sent-in answers are final, so this
 * goes to the game master with a reason (and the confession sentence typed word for word, see AdventService). If the
 * game master says yes, the player may send the door in once more - "used" is set when they do. One per player per door.
 *
 * Keyed by user id with no foreign key, like AdventEntry; AccountService removes a person's rows with their account.
 */
@Entity
@Table(name = "advent_change_requests",
        uniqueConstraints = @UniqueConstraint(name = "uq_advent_change_requests_day_user", columnNames = {"advent_day_id", "user_id"}))
public class AdventChangeRequest {

    public enum Status { OPEN, ACCEPTED, REJECTED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "advent_day_id", nullable = false)
    private Long dayId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false, length = 500)
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status = Status.OPEN;

    // Set once the player has sent in their new answers after a yes - the yes is good for one change only.
    @Column(nullable = false, columnDefinition = "boolean not null default false")
    private boolean used = false;

    // What the game master wrote back (shown to the player).
    @Column(name = "admin_note", length = 300)
    private String adminNote;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "resolved_at")
    private Instant resolvedAt;

    public Long getId() { return id; }
    public Long getDayId() { return dayId; }
    public void setDayId(Long dayId) { this.dayId = dayId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public boolean isUsed() { return used; }
    public void setUsed(boolean used) { this.used = used; }
    public String getAdminNote() { return adminNote; }
    public void setAdminNote(String adminNote) { this.adminNote = adminNote; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(Instant resolvedAt) { this.resolvedAt = resolvedAt; }
}
