package com.quizapp.model;

import jakarta.persistence.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * A user's own category board (the party game run from one screen): categories of questions worth 100-500, teams,
 * an optional final. Private to its owner. The whole board is stored as one JSON text - it is always saved and loaded
 * as a whole, and is a few kilobytes at most (see PartyBoardService for the limits). Keyed by user id with no foreign
 * key, like the other per-user tables; deleted with the account.
 */
@Entity
@Table(name = "party_boards", indexes = @Index(name = "idx_party_boards_owner", columnList = "owner_user_id"))
public class PartyBoard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "owner_user_id", nullable = false)
    private Long ownerUserId;

    @Column(nullable = false, length = 80)
    private String title;

    @Column(nullable = false, columnDefinition = "text")
    private String content;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    @Column(name = "updated_at", nullable = false)
    // whole milliseconds, so the version a client holds compares equal to what the database gives back
    private Instant updatedAt = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    public Long getId() { return id; }
    public Long getOwnerUserId() { return ownerUserId; }
    public void setOwnerUserId(Long ownerUserId) { this.ownerUserId = ownerUserId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
