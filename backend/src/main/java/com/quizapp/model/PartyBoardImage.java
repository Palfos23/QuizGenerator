package com.quizapp.model;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * A picture a user uploaded for one of their category boards. Kept so uploads can be capped per user and the files
 * removed again once no board of theirs uses them (see PartyBoardImageService). Keyed by user id, no foreign key.
 */
@Entity
@Table(name = "party_board_images", indexes = @Index(name = "idx_party_board_images_owner", columnList = "owner_user_id"))
public class PartyBoardImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "owner_user_id", nullable = false)
    private Long ownerUserId;

    @Column(nullable = false, length = 500)
    private String url;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public Long getOwnerUserId() { return ownerUserId; }
    public void setOwnerUserId(Long ownerUserId) { this.ownerUserId = ownerUserId; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
