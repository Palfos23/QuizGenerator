package com.quizapp.dto;

/** What this phone gets notified about. */
public record PushDeviceSettingsDto(boolean dailyReminder, boolean quizGraded) {
}
