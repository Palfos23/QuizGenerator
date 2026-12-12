package com.quizapp.service.push;

import com.quizapp.dto.DailyQuizPlayStateDto;
import com.quizapp.dto.DailyQuizSubmitRequest;
import com.quizapp.dto.PushDeviceRequest;
import com.quizapp.dto.PushDeviceSettingsDto;
import com.quizapp.model.AppUser;
import com.quizapp.model.Language;
import com.quizapp.model.Question;
import com.quizapp.repository.AppUserRepository;
import com.quizapp.repository.PushDeviceRepository;
import com.quizapp.repository.QuestionRepository;
import com.quizapp.service.DailyQuizReviewService;
import com.quizapp.service.DailyQuizService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Import(PushNotificationServiceTest.FakeSenderConfig.class)
class PushNotificationServiceTest {

    record Sent(String token, PushMessage message) {}

    /** Stands in for Apple: records what would have been sent; tokens starting with "dead" are reported gone. */
    static class FakeSender implements PushSender {
        final List<Sent> sent = new CopyOnWriteArrayList<>();
        @Override public boolean isConfigured() { return true; }
        @Override public Result send(String token, PushMessage message) {
            sent.add(new Sent(token, message));
            return token.startsWith("dead") ? Result.UNREGISTERED : Result.SENT;
        }
    }

    @TestConfiguration
    static class FakeSenderConfig {
        @Bean @Primary FakeSender fakeSender() { return new FakeSender(); }
    }

    @Autowired private PushNotificationService pushService;
    @Autowired private FakeSender sender;
    @Autowired private PushDeviceRepository deviceRepository;
    @Autowired private AppUserRepository userRepository;
    @Autowired private QuestionRepository questionRepository;
    @Autowired private DailyQuizService dailyQuizService;
    @Autowired private DailyQuizReviewService reviewService;

    @BeforeEach
    void reset() {
        deviceRepository.deleteAll();
        sender.sent.clear();
    }

    private AppUser newUser() {
        String suffix = String.valueOf(System.nanoTime());
        AppUser user = new AppUser();
        user.setEmail("push-" + suffix + "@example.com");
        user.setName("Push Player " + suffix);
        return userRepository.save(user);
    }

    private static PushDeviceRequest request(String token, Boolean daily, Boolean graded) {
        PushDeviceRequest r = new PushDeviceRequest();
        r.setToken(token);
        r.setDailyReminder(daily);
        r.setQuizGraded(graded);
        return r;
    }

    /** The background sender thread delivers shortly after - wait for it rather than sleep a fixed time. */
    private List<Sent> awaitSent(int count) throws InterruptedException {
        for (int i = 0; i < 100 && sender.sent.size() < count; i++) Thread.sleep(50);
        Thread.sleep(100); // and give anything extra (that shouldn't be there) a moment to show up
        return List.copyOf(sender.sent);
    }

    @Test
    void newDeviceGetsBothNotificationsAndReRegisteringKeepsThePlayersChoices() {
        AppUser user = newUser();
        assertThat(pushService.register(user.getEmail(), request("tok1", null, null)))
                .isEqualTo(new PushDeviceSettingsDto(true, true));
        pushService.register(user.getEmail(), request("tok1", false, null));
        // the app re-registers its token on every start, without settings - the choice must survive that
        assertThat(pushService.register(user.getEmail(), request("tok1", null, null)))
                .isEqualTo(new PushDeviceSettingsDto(false, true));
        assertThat(deviceRepository.findAll()).hasSize(1);
    }

    @Test
    void aPhoneMovesToWhoeverSignsInOnItAndSignOutOnlyRemovesYourOwn() {
        AppUser first = newUser();
        AppUser second = newUser();
        pushService.register(first.getEmail(), request("shared", null, null));
        pushService.register(second.getEmail(), request("shared", null, null));
        assertThat(deviceRepository.findByToken("shared").orElseThrow().getUserId()).isEqualTo(second.getId());

        pushService.unregister(first.getEmail(), "shared"); // not theirs any more
        assertThat(deviceRepository.findByToken("shared")).isPresent();
        pushService.unregister(second.getEmail(), "shared");
        assertThat(deviceRepository.findByToken("shared")).isEmpty();
    }

    @Test
    void rejectsSomethingThatIsNotAToken() {
        AppUser user = newUser();
        assertThatThrownBy(() -> pushService.register(user.getEmail(), request("not a token!", null, null)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> pushService.register(user.getEmail(), request("", null, null)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void morningReminderSkipsPlayersWhoAlreadyHandedInAndThoseWhoTurnedItOff() throws Exception {
        seedQuestions(20);
        AppUser waiting = newUser();
        AppUser done = newUser();
        AppUser optedOut = newUser();
        pushService.register(waiting.getEmail(), request("waiting", null, null));
        pushService.register(done.getEmail(), request("done", null, null));
        pushService.register(optedOut.getEmail(), request("optedout", false, null));
        Long setId = dailyQuizService.getOrCreateCurrentSet().getId();
        submitWrongAnswers(done, setId);

        assertThat(pushService.sendDailyRemindersNow()).isEqualTo(1);
        List<Sent> sent = awaitSent(1);
        assertThat(sent).extracting(Sent::token).containsExactly("waiting");
        assertThat(sent.get(0).message().title()).isEqualTo("Dagens quiz er klar");
        assertThat(sent.get(0).message().path()).isEqualTo("/daily-quiz/today");
    }

    @Test
    void playerIsNotifiedOnceWhenAnAdminFinishesMarkingAndInTheirLanguage() throws Exception {
        seedQuestions(20);
        AppUser user = newUser();
        PushDeviceRequest english = request("graded-phone", null, null);
        english.setLang("en");
        pushService.register(user.getEmail(), english);
        Long setId = dailyQuizService.getOrCreateCurrentSet().getId();
        Long attemptId = submitWrongAnswers(user, setId);
        var answers = reviewService.getAttemptDetail(attemptId).getAnswers();

        for (int i = 0; i < answers.size() - 1; i++) reviewService.resolve(answers.get(i).getAnswerId(), true);
        assertThat(awaitSent(0)).isEmpty(); // still answers waiting - nothing final to tell yet

        reviewService.resolve(answers.get(answers.size() - 1).getAnswerId(), false);
        List<Sent> sent = awaitSent(1);
        assertThat(sent).hasSize(1);
        assertThat(sent.get(0).message().title()).isEqualTo("Your quiz has been marked");
        assertThat(sent.get(0).message().body()).isEqualTo("You got 14 of 15 points on today's quiz.");
        assertThat(sent.get(0).message().path()).isEqualTo("/daily-quiz/" + setId);

        // changing a decision afterwards moves the score but doesn't notify again
        reviewService.resolve(answers.get(0).getAnswerId(), false);
        assertThat(awaitSent(2)).hasSize(1);
    }

    @Test
    void aTokenAppleReportsDeadIsForgotten() throws Exception {
        AppUser user = newUser();
        pushService.register(user.getEmail(), request("dead-token", null, null));
        pushService.onDailyQuizGraded(new DailyQuizGradedEvent(user.getId(), 1L, LocalDate.now(), 3, 15));
        awaitSent(1);
        for (int i = 0; i < 40 && deviceRepository.findByToken("dead-token").isPresent(); i++) Thread.sleep(50);
        assertThat(deviceRepository.findByToken("dead-token")).isEmpty();
    }

    @Test
    void gradedMessageNamesTheDayWhenItIsNotToday() {
        LocalDate today = LocalDate.of(2026, 12, 12);
        var event = new DailyQuizGradedEvent(1L, 7L, LocalDate.of(2026, 12, 10), 9, 15);
        assertThat(PushNotificationService.gradedMessage(event, "no", today).body())
                .isEqualTo("Du fikk 9 av 15 poeng på quizen fra 10. desember.");
        assertThat(PushNotificationService.gradedMessage(event, "en", today).body())
                .isEqualTo("You got 9 of 15 points on the quiz from 10 December.");
    }

    private void seedQuestions(int count) {
        for (int i = 0; i < count; i++) {
            Question q = new Question();
            q.setQuestionText("Push question " + System.nanoTime() + "-" + i);
            q.setCategory("General");
            q.setDifficultyLevel(5);
            q.setLanguage(Language.NO);
            q.setAnswer("Answer" + i);
            questionRepository.save(q);
        }
    }

    private Long submitWrongAnswers(AppUser user, Long setId) {
        DailyQuizPlayStateDto play = dailyQuizService.getPlayState(setId, user.getEmail());
        DailyQuizSubmitRequest request = new DailyQuizSubmitRequest();
        List<DailyQuizSubmitRequest.AnswerSubmission> answers = new ArrayList<>();
        for (DailyQuizPlayStateDto.QuestionDto q : play.getQuestions()) {
            DailyQuizSubmitRequest.AnswerSubmission a = new DailyQuizSubmitRequest.AnswerSubmission();
            a.setQuestionId(q.getQuestionId());
            a.setAnswerText("not the answer");
            answers.add(a);
        }
        request.setAnswers(answers);
        dailyQuizService.submitAnswers(setId, user.getEmail(), request);
        return reviewService.listPendingAttempts().stream()
                .filter(p -> p.getPlayerName().equals(user.getName())).findFirst().orElseThrow().getAttemptId();
    }
}
