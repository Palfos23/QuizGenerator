package com.quizapp.dto;

/**
 * Registers (or updates) this phone for push notifications. The two settings are optional: left out, a new
 * device gets both turned on and a known one keeps what it had - so the app can re-register its token on every
 * start without touching the player's choices.
 */
public class PushDeviceRequest {
    private String token;
    private String lang;
    private Boolean dailyReminder;
    private Boolean quizGraded;

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public String getLang() { return lang; }
    public void setLang(String lang) { this.lang = lang; }
    public Boolean getDailyReminder() { return dailyReminder; }
    public void setDailyReminder(Boolean dailyReminder) { this.dailyReminder = dailyReminder; }
    public Boolean getQuizGraded() { return quizGraded; }
    public void setQuizGraded(Boolean quizGraded) { this.quizGraded = quizGraded; }
}
