package com.quizapp.model;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * A player saying one of their answers on a closed advent door was read wrong ("Burde dette telle?"). One per player
 * per door, and only while the game master hasn't approved the door. The game master answers it in the review: accepting
 * stores a correction for the spelling (so everyone who wrote it gets the points), turning it down sends a short note
 * back. Every complaint about the same spelling is answered together.
 *
 * Keyed by user id with no foreign key, like AdventEntry; AccountService removes a person's rows with their account.
 */
@Entity
@Table(name = "advent_complaints",
        uniqueConstraints = @UniqueConstraint(name = "uq_advent_complaints_day_user", columnNames = {"advent_day_id", "user_id"}))
public class AdventComplaint {

    public enum Status { OPEN, ACCEPTED, REJECTED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "advent_day_id", nullable = false)
    private Long dayId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    // Which of the player's four answers (0-3), and the answer as they wrote it.
    @Column(name = "answer_position", nullable = false)
    private int answerPosition;

    @Column(name = "answer_text", nullable = false, length = 100)
    private String text;

    @Column(name = "normalized_text", nullable = false, length = 200)
    private String normalizedText;

    // What the player thinks it should count as: a hidden answer (0-3), "fits the category" (-2) on upside-down doors,
    // or null when they only explain it in the comment.
    @Column(name = "suggested_index")
    private Integer suggestedIndex;

    @Column(length = 300)
    private String comment;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status = Status.OPEN;

    // What the game master wrote back when turning it down (shown to the player).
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
    public int getAnswerPosition() { return answerPosition; }
    public void setAnswerPosition(int answerPosition) { this.answerPosition = answerPosition; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public String getNormalizedText() { return normalizedText; }
    public void setNormalizedText(String normalizedText) { this.normalizedText = normalizedText; }
    public Integer getSuggestedIndex() { return suggestedIndex; }
    public void setSuggestedIndex(Integer suggestedIndex) { this.suggestedIndex = suggestedIndex; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public String getAdminNote() { return adminNote; }
    public void setAdminNote(String adminNote) { this.adminNote = adminNote; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(Instant resolvedAt) { this.resolvedAt = resolvedAt; }
}
