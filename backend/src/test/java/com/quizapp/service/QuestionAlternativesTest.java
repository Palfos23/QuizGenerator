package com.quizapp.service;

import com.quizapp.dto.DailyQuizPlayStateDto;
import com.quizapp.dto.DailyQuizResultDto;
import com.quizapp.dto.DailyQuizSubmitRequest;
import com.quizapp.dto.ImportResultDto;
import com.quizapp.dto.QuestionDto;
import com.quizapp.model.AppUser;
import com.quizapp.model.DailyQuizAnswerRule;
import com.quizapp.model.Language;
import com.quizapp.model.Question;
import com.quizapp.repository.AppUserRepository;
import com.quizapp.repository.DailyQuizAnswerRuleRepository;
import com.quizapp.repository.QuestionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// Accepted answers ("Andre svar som er riktige") on question-bank questions: stored as "correct" answer rules, graded by the daily quiz.
@SpringBootTest
class QuestionAlternativesTest {

    @Autowired private QuestionService questionService;
    @Autowired private QuestionImportService questionImportService;
    @Autowired private DailyQuizService dailyQuizService;
    @Autowired private QuestionRepository questionRepository;
    @Autowired private DailyQuizAnswerRuleRepository ruleRepository;
    @Autowired private AppUserRepository appUserRepository;

    private QuestionDto dto(String answer, List<String> alternatives) {
        QuestionDto dto = new QuestionDto();
        dto.setQuestionText("Alternativer " + System.nanoTime());
        dto.setCategory("General");
        dto.setDifficultyLevel(5);
        dto.setLanguage(Language.NO);
        dto.setAnswer(answer);
        dto.setAlternatives(alternatives);
        return dto;
    }

    private List<DailyQuizAnswerRule> rules(Long questionId) {
        return ruleRepository.findByQuestionIdIn(List.of(questionId));
    }

    @Test
    void alternativesAreSavedNormalisedAndDeduplicatedAndComeBackInTheAdminViews() {
        QuestionDto created = questionService.create(dto("Bergen", new ArrayList<>(List.of(" Bjørgvin! ", "BJØRGVIN", "", "Bergen by"))));

        assertThat(created.getAlternatives()).containsExactlyInAnyOrder("bjorgvin", "bergen by");
        assertThat(questionService.findById(created.getId()).getAlternatives()).containsExactlyInAnyOrder("bjorgvin", "bergen by");
        assertThat(questionService.findAll()).filteredOn(q -> q.getId().equals(created.getId()))
                .singleElement().satisfies(q -> assertThat(q.getAlternatives()).containsExactlyInAnyOrder("bjorgvin", "bergen by"));
        // a question without any gets an empty list, not null, so the editor knows they were loaded
        QuestionDto plain = questionService.create(dto("Oslo", null));
        assertThat(questionService.findById(plain.getId()).getAlternatives()).isEmpty();
    }

    @Test
    void updateReplacesTheListButLeavesItAloneWhenNoneIsSent() {
        QuestionDto q = questionService.create(dto("Trondheim", List.of("Nidaros", "Trondhjem")));

        QuestionDto edit = questionService.findById(q.getId());
        edit.setAlternatives(null); // e.g. a caller that never loaded them
        edit.setAnswer("Trondheim ");
        assertThat(questionService.update(q.getId(), edit).getAlternatives()).containsExactlyInAnyOrder("nidaros", "trondhjem");

        edit.setAlternatives(List.of("Nidaros", "Kaupangen"));
        assertThat(questionService.update(q.getId(), edit).getAlternatives()).containsExactlyInAnyOrder("nidaros", "kaupangen");

        edit.setAlternatives(List.of());
        assertThat(questionService.update(q.getId(), edit).getAlternatives()).isEmpty();
        assertThat(rules(q.getId())).isEmpty();
    }

    @Test
    void aRememberedWrongAnswerIsKeptUnlessItIsMadeAnAcceptedOne() {
        QuestionDto q = questionService.create(dto("Stavanger", null));
        DailyQuizAnswerRule wrong = new DailyQuizAnswerRule();
        wrong.setQuestionId(q.getId());
        wrong.setNormalizedText("sandnes");
        wrong.setCorrect(false);
        ruleRepository.save(wrong);
        DailyQuizAnswerRule alsoWrong = new DailyQuizAnswerRule();
        alsoWrong.setQuestionId(q.getId());
        alsoWrong.setNormalizedText("siddis");
        alsoWrong.setCorrect(false);
        ruleRepository.save(alsoWrong);

        QuestionDto edit = questionService.findById(q.getId());
        assertThat(edit.getAlternatives()).isEmpty(); // wrong answers aren't shown as accepted ones
        edit.setAlternatives(List.of("Siddis"));
        questionService.update(q.getId(), edit);

        assertThat(rules(q.getId())).extracting(DailyQuizAnswerRule::getNormalizedText, DailyQuizAnswerRule::isCorrect)
                .containsExactlyInAnyOrder(org.assertj.core.groups.Tuple.tuple("sandnes", false),
                        org.assertj.core.groups.Tuple.tuple("siddis", true));
    }

    @Test
    void anAnswerLongerThanARuleCanHoldIsRefused() {
        String tooLong = "a".repeat(DailyQuizAnswerRule.MAX_TEXT_LENGTH + 1);
        assertThatThrownBy(() -> questionService.create(dto("Kort", List.of("ok", tooLong))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(String.valueOf(DailyQuizAnswerRule.MAX_TEXT_LENGTH));
        // exactly at the limit is fine
        QuestionDto ok = questionService.create(dto("Kort", List.of("b".repeat(DailyQuizAnswerRule.MAX_TEXT_LENGTH))));
        assertThat(ok.getAlternatives()).hasSize(1);
    }

    @Test
    void deletingTheQuestionForgetsItsRules() {
        QuestionDto q = questionService.create(dto("Tromsø", List.of("Romsa")));
        questionService.delete(q.getId());
        assertThat(rules(q.getId())).isEmpty();
    }

    @Test
    void csvImportReadsAlternativesSeparatedByBars() {
        String tag = "csv-" + System.nanoTime();
        String csv = "question,category,difficulty,language,answer,alternatives\n"
                + "\"Hovedstad i Italia? " + tag + "\",Geografi,2,NO,Roma,Rome | Rom\n"
                + "\"Uten alternativer " + tag + "\",Geografi,2,NO,Paris,\n"
                + "\"For langt " + tag + "\",Geografi,2,NO,X," + "y".repeat(DailyQuizAnswerRule.MAX_TEXT_LENGTH + 1) + "\n";
        ImportResultDto result = questionImportService.importCsv(
                new MockMultipartFile("file", "q.csv", "text/csv", csv.getBytes(StandardCharsets.UTF_8)));

        assertThat(result.getImported()).isEqualTo(2);
        assertThat(result.getSkipped()).isEqualTo(1);
        Question italy = questionRepository.findAll().stream()
                .filter(q -> q.getQuestionText().equals("Hovedstad i Italia? " + tag)).findFirst().orElseThrow();
        assertThat(questionService.findById(italy.getId()).getAlternatives()).containsExactlyInAnyOrder("rome", "rom");
    }

    @Test
    void theDailyQuizAcceptsAnAlternativeHoweverItIsWritten() {
        // a bank big enough that a daily quiz can be made from it
        for (int i = 0; i < 20; i++) questionService.create(dto("Svar" + i, null));
        String email = "alt-" + System.nanoTime() + "@example.com";
        AppUser user = new AppUser();
        user.setEmail(email);
        user.setName("Alt Player " + System.nanoTime());
        appUserRepository.save(user);

        Long setId = dailyQuizService.getOrCreateCurrentSet().getId();
        DailyQuizPlayStateDto play = dailyQuizService.getPlayState(setId, email);
        // the quiz may come from the shared test bank: pick one that isn't graded by year distance
        DailyQuizPlayStateDto.QuestionDto first = play.getQuestions().stream()
                .filter(q -> !DailyQuizScoring.isYearQuestion(questionRepository.findById(q.getQuestionId()).orElseThrow()))
                .findFirst().orElseThrow();
        QuestionDto edit = questionService.findById(first.getQuestionId());
        edit.setAlternatives(List.of("Ålesund"));
        questionService.update(edit.getId(), edit);

        DailyQuizSubmitRequest request = new DailyQuizSubmitRequest();
        List<DailyQuizSubmitRequest.AnswerSubmission> answers = new ArrayList<>();
        for (DailyQuizPlayStateDto.QuestionDto q : play.getQuestions()) {
            DailyQuizSubmitRequest.AnswerSubmission a = new DailyQuizSubmitRequest.AnswerSubmission();
            a.setQuestionId(q.getQuestionId());
            a.setAnswerText(q.getQuestionId().equals(first.getQuestionId()) ? "  ALESUND!! " : "");
            answers.add(a);
        }
        request.setAnswers(answers);

        DailyQuizPlayStateDto result = dailyQuizService.submitAnswers(setId, email, request);

        assertThat(result.getAttemptStatus()).isEqualTo("GRADED");
        DailyQuizResultDto.AnswerResultDto graded = result.getResult().getAnswers().stream()
                .filter(a -> a.getQuestionText().equals(first.getText())).findFirst().orElseThrow();
        assertThat(graded.getVerdict()).isEqualTo("CORRECT");
        assertThat(result.getResult().getScore()).isEqualTo(1);
    }
}
