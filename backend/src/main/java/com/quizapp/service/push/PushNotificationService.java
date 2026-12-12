package com.quizapp.service.push;

import com.quizapp.dto.PushDeviceRequest;
import com.quizapp.dto.PushDeviceSettingsDto;
import com.quizapp.exception.ResourceNotFoundException;
import com.quizapp.model.AppUser;
import com.quizapp.model.DailyQuizAttemptStatus;
import com.quizapp.model.DailyQuizSet;
import com.quizapp.model.PushDevice;
import com.quizapp.repository.AppUserRepository;
import com.quizapp.repository.DailyQuizAttemptRepository;
import com.quizapp.repository.PushDeviceRepository;
import com.quizapp.service.DailyQuizService;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * Push notifications for the iOS app: which phones get what, and the two things worth a notification -
 * today's quiz being ready (each morning, only to players who haven't handed it in yet) and an admin having
 * finished marking someone's answers.
 *
 * Sending happens on one background thread: a marking session can finish dozens of attempts in one click, and
 * the admin shouldn't wait for Apple. A dead token reported back by Apple is deleted on the spot.
 */
@Service
public class PushNotificationService {

    private static final Logger log = LoggerFactory.getLogger(PushNotificationService.class);
    private static final int MAX_TOKEN_LENGTH = 200;

    private final PushDeviceRepository deviceRepository;
    private final AppUserRepository userRepository;
    private final DailyQuizAttemptRepository attemptRepository;
    private final DailyQuizService dailyQuizService;
    private final PushSender sender;
    private final ExecutorService executor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "push-sender");
        t.setDaemon(true);
        return t;
    });

    public PushNotificationService(PushDeviceRepository deviceRepository,
                                   AppUserRepository userRepository,
                                   DailyQuizAttemptRepository attemptRepository,
                                   DailyQuizService dailyQuizService,
                                   PushSender sender) {
        this.deviceRepository = deviceRepository;
        this.userRepository = userRepository;
        this.attemptRepository = attemptRepository;
        this.dailyQuizService = dailyQuizService;
        this.sender = sender;
    }

    @PreDestroy
    void shutdown() {
        executor.shutdown();
    }

    // ------------------------------------------------------------------ devices

    /** Registers this phone for the signed-in player (taking it over from whoever had it before) and returns its settings. */
    @Transactional
    public PushDeviceSettingsDto register(String email, PushDeviceRequest request) {
        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Fant ikke brukeren."));
        String token = cleanToken(request.getToken());
        PushDevice device = deviceRepository.findByToken(token).orElseGet(() -> {
            PushDevice d = new PushDevice();
            d.setToken(token);
            return d;
        });
        device.setUserId(user.getId());
        device.setLang("en".equals(request.getLang()) ? "en" : "no");
        if (request.getDailyReminder() != null) device.setDailyReminder(request.getDailyReminder());
        if (request.getQuizGraded() != null) device.setQuizGraded(request.getQuizGraded());
        device.setUpdatedAt(Instant.now());
        deviceRepository.save(device);
        return new PushDeviceSettingsDto(device.isDailyReminder(), device.isQuizGraded());
    }

    /** On sign-out: this phone stops getting the player's notifications. Only their own device can be removed. */
    @Transactional
    public void unregister(String email, String rawToken) {
        String token = cleanToken(rawToken);
        userRepository.findByEmail(email).ifPresent(user ->
                deviceRepository.findByToken(token)
                        .filter(d -> d.getUserId().equals(user.getId()))
                        .ifPresent(deviceRepository::delete));
    }

    private static String cleanToken(String token) {
        String t = token == null ? "" : token.trim();
        if (t.isEmpty() || t.length() > MAX_TOKEN_LENGTH || !t.matches("[A-Za-z0-9_:\\-]+")) {
            throw new IllegalArgumentException("Ugyldig enhetstoken.");
        }
        return t;
    }

    // ------------------------------------------------------------------ today's quiz is ready

    /**
     * Today's quiz, to everyone who wants the reminder and hasn't already handed today's quiz in - run each morning
     * by DailyReminderJob. Returns how many devices it went to.
     */
    @Transactional
    public int sendDailyRemindersNow() {
        if (!sender.isConfigured()) return 0;
        DailyQuizSet set = dailyQuizService.getOrCreateCurrentSet();
        Set<Long> handedIn = attemptRepository.findBySet_Id(set.getId()).stream()
                .filter(a -> a.getStatus() != DailyQuizAttemptStatus.IN_PROGRESS)
                .map(a -> a.getUser().getId())
                .collect(Collectors.toSet());
        List<PushDevice> devices = deviceRepository.findByDailyReminderTrue().stream()
                .filter(d -> !handedIn.contains(d.getUserId()))
                .toList();
        int questionCount = set.getQuestionIds().size();
        String collapseId = "daily-" + set.getQuizDate();
        for (PushDevice device : devices) {
            PushMessage message = "en".equals(device.getLang())
                    ? new PushMessage("Today's quiz is ready", questionCount + " new questions are waiting for you.",
                            "/daily-quiz/today", "daily-quiz", collapseId)
                    : new PushMessage("Dagens quiz er klar", questionCount + " nye spørsmål venter på deg.",
                            "/daily-quiz/today", "daily-quiz", collapseId);
            sendLater(device.getToken(), message);
        }
        return devices.size();
    }

    // ------------------------------------------------------------------ your quiz has been marked

    /** Fired by DailyQuizReviewService - after the marking is saved, so a notification never runs ahead of the data. */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onDailyQuizGraded(DailyQuizGradedEvent event) {
        if (!sender.isConfigured()) return;
        for (PushDevice device : deviceRepository.findByUserIdAndQuizGradedTrue(event.userId())) {
            sendLater(device.getToken(), gradedMessage(event, device.getLang(), LocalDate.now()));
        }
    }

    static PushMessage gradedMessage(DailyQuizGradedEvent event, String lang, LocalDate today) {
        boolean en = "en".equals(lang);
        boolean isToday = event.quizDate().equals(today);
        String title = en ? "Your quiz has been marked" : "Quizen din er rettet";
        String body;
        if (en) {
            String which = isToday ? "today's quiz"
                    : "the quiz from " + event.quizDate().format(DateTimeFormatter.ofPattern("d MMMM", Locale.ENGLISH));
            body = "You got " + event.score() + " of " + event.maxScore() + " points on " + which + ".";
        } else {
            String which = isToday ? "dagens quiz"
                    : "quizen fra " + event.quizDate().format(DateTimeFormatter.ofPattern("d. MMMM", Locale.forLanguageTag("nb")));
            body = "Du fikk " + event.score() + " av " + event.maxScore() + " poeng på " + which + ".";
        }
        return new PushMessage(title, body, "/daily-quiz/" + event.setId(), "daily-quiz", "graded-" + event.setId());
    }

    // ------------------------------------------------------------------ sending

    private void sendLater(String token, PushMessage message) {
        executor.execute(() -> {
            PushSender.Result result = sender.send(token, message);
            if (result == PushSender.Result.UNREGISTERED) {
                try {
                    deviceRepository.deleteByToken(token);
                } catch (Exception e) {
                    log.warn("Could not remove a dead push token: {}", e.toString());
                }
            }
        });
    }
}
