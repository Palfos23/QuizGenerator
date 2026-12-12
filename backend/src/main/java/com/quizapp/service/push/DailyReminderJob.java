package com.quizapp.service.push;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * "Today's quiz is ready", each morning at 09:00 Norwegian time by default (quiz.push.daily-reminder-cron).
 * Its own bean so the call goes through PushNotificationService's transaction. Single Render instance, so it
 * runs exactly once a day.
 */
@Component
public class DailyReminderJob {

    private static final Logger log = LoggerFactory.getLogger(DailyReminderJob.class);

    private final PushNotificationService pushService;

    public DailyReminderJob(PushNotificationService pushService) {
        this.pushService = pushService;
    }

    @Scheduled(cron = "${quiz.push.daily-reminder-cron:0 0 9 * * *}", zone = "Europe/Oslo")
    public void run() {
        int sent = pushService.sendDailyRemindersNow();
        if (sent > 0) log.info("Daily quiz reminder sent to {} device(s)", sent);
    }
}
