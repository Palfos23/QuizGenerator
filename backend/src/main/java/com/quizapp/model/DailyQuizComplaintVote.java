package com.quizapp.model;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * Another player's view on a daily quiz complaint: should this answer have counted? Only a hint for the admin - the
 * admin still decides. One per player and complaint; deleted with the complaint (and so with the quiz after 7 days).
 * The voter is kept by user id only, like DailyQuizResult, so deleting an account just deletes its votes.
 */
@Entity
@Table(name = "daily_quiz_complaint_votes",
        uniqueConstraints = @UniqueConstraint(name = "uq_dq_complaint_vote", columnNames = {"complaint_id", "user_id"}))
public class DailyQuizComplaintVote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "complaint_id", nullable = false)
    private DailyQuizComplaint complaint;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    /** true = the answer should count */
    @Column(nullable = false)
    private boolean approve;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public DailyQuizComplaint getComplaint() { return complaint; }
    public void setComplaint(DailyQuizComplaint complaint) { this.complaint = complaint; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public boolean isApprove() { return approve; }
    public void setApprove(boolean approve) { this.approve = approve; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
