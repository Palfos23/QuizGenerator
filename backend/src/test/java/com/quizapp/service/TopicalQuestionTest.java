package com.quizapp.service;

import com.quizapp.dto.TopicalQuestionDto;
import com.quizapp.model.DailyQuizSet;
import com.quizapp.model.Language;
import com.quizapp.model.Question;
import com.quizapp.repository.QuestionRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// Topical ("Aktuelt") questions: daily quiz only, each used once, from a queue, up to their last day.
@SpringBootTest
class TopicalQuestionTest {

    @Autowired private TopicalQuestionService topicalQuestionService;
    @Autowired private DailyQuizService dailyQuizService;
    @Autowired private QuestionService questionService;
    @Autowired private QuestionRepository questionRepository;

    private final List<Long> created = new ArrayList<>();

    // Other tests generate daily quizzes for far-future days too - leave no topical question waiting for them.
    @AfterEach
    void expireWhatWasMade() {
        for (Long id : created) {
            questionRepository.findById(id).ifPresent(q -> {
                q.setTopicalUntil(LocalDate.of(2000, 1, 1));
                questionRepository.save(q);
            });
        }
    }

    private Question topical(String category, LocalDate until) {
        String tag = "aktuelt-" + System.nanoTime();
        TopicalQuestionDto.Item item = topicalQuestionService.create(new TopicalQuestionDto.Request(
                "Hva skjedde forrige uke? " + tag, "Svar " + tag, category, 4, null, until, List.of("alternativ " + tag)));
        created.add(item.id());
        return questionRepository.findById(item.id()).orElseThrow();
    }

    @Test
    void topicalQuestionsStayOutOfQuizGenerationAndTheQuestionSearch() {
        String category = "AktueltTest" + System.nanoTime();
        Question q = topical(category, LocalDate.now().plusYears(200));

        assertThat(questionRepository.findCandidates(Language.NO, 1, 10, category)).as("quiz generation").isEmpty();
        assertThat(questionService.searchForUser(Language.NO, q.getQuestionText(), null, null)).as("question search").isEmpty();
        assertThat(questionService.findById(q.getId()).getTopical()).isTrue();
    }

    @Test
    void aNewDailyQuizTakesWaitingTopicalQuestionsOnceAndNotAfterTheirLastDay() {
        LocalDate day = LocalDate.now().plusYears(150);
        String category = "AktueltTest" + System.nanoTime();
        Question first = topical(category, day.plusDays(10));
        Question second = topical(category, day.plusDays(10));
        Question third = topical(category, day.plusDays(10));
        Question expired = topical(category, day.minusDays(1));

        DailyQuizSet set = dailyQuizService.generateSet(day);
        assertThat(set.getQuestionIds()).as("the two oldest waiting ones")
                .contains(first.getId(), second.getId())
                .doesNotContain(third.getId(), expired.getId());

        DailyQuizSet next = dailyQuizService.generateSet(day.plusDays(1));
        assertThat(next.getQuestionIds()).as("used ones aren't used again; the third gets its turn")
                .contains(third.getId())
                .doesNotContain(first.getId(), second.getId(), expired.getId());

        assertThat(topicalQuestionService.queueFor(day.plusDays(2))).extracting(Question::getId)
                .doesNotContain(first.getId(), second.getId(), third.getId(), expired.getId());
        assertThatThrownBy(() -> topicalQuestionService.delete(first.getId()))
                .as("a used one stays, so its quiz still works").isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void anUnusedTopicalQuestionCanBeEditedAndDeleted() {
        Question q = topical("AktueltTest" + System.nanoTime(), LocalDate.now().plusYears(200));
        TopicalQuestionDto.Item edited = topicalQuestionService.update(q.getId(), new TopicalQuestionDto.Request(
                "Nytt spørsmål", "Nytt svar", "Sport", 6, null, LocalDate.now().plusYears(201), List.of("a", "b")));
        assertThat(edited.text()).isEqualTo("Nytt spørsmål");
        assertThat(edited.status()).isEqualTo("QUEUED");
        assertThat(edited.alternatives()).containsExactlyInAnyOrder("a", "b");

        topicalQuestionService.delete(q.getId());
        assertThat(questionRepository.findById(q.getId())).isEmpty();
    }
}
