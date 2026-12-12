package com.quizapp.model;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * One phone that may receive push notifications (the iOS app), signed in as one player.
 *
 * The token is the one Apple handed that app install: it's unique, so when someone else signs in on the
 * same phone the row simply moves to them. Signing out removes it (see PushNotificationService#unregister),
 * and so does Apple reporting the token dead. Keyed by user id with no foreign key, like DailyQuizResult;
 * AccountService deletes a person's rows with their account.
 */
@Entity
@Table(name = "push_devices", indexes = @Index(name = "idx_push_devices_user", columnList = "user_id"))
public class PushDevice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 200)
    private String token;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    /** Only "ios" so far. */
    @Column(nullable = false, length = 10)
    private String platform = "ios";

    /** The app's language when it last registered ("no" or "en") - the notifications are written in it. */
    @Column(nullable = false, length = 5)
    private String lang = "no";

    /** "Today's quiz is ready" each morning (only while they haven't handed it in yet). */
    @Column(name = "daily_reminder", nullable = false)
    private boolean dailyReminder = true;

    /** "Your quiz has been marked" when an admin finishes reviewing their answers. */
    @Column(name = "quiz_graded", nullable = false)
    private boolean quizGraded = true;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    public Long getId() { return id; }
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getPlatform() { return platform; }
    public void setPlatform(String platform) { this.platform = platform; }
    public String getLang() { return lang; }
    public void setLang(String lang) { this.lang = lang; }
    public boolean isDailyReminder() { return dailyReminder; }
    public void setDailyReminder(boolean dailyReminder) { this.dailyReminder = dailyReminder; }
    public boolean isQuizGraded() { return quizGraded; }
    public void setQuizGraded(boolean quizGraded) { this.quizGraded = quizGraded; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
