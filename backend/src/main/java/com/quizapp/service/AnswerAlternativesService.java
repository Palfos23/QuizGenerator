package com.quizapp.service;

import com.quizapp.model.DailyQuizAnswerRule;
import com.quizapp.repository.DailyQuizAnswerRuleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Other answers that count as right for a question in the daily quiz ("Andre svar som er riktige"). They are stored as
 * remembered "correct" answer rules - the same rows the review page writes with "Husk valget" - so the daily quiz grades
 * them straight away (DailyQuizService#submitAnswers). Used by both topical questions and the question bank.
 */
@Service
public class AnswerAlternativesService {

    private final DailyQuizAnswerRuleRepository ruleRepository;

    public AnswerAlternativesService(DailyQuizAnswerRuleRepository ruleRepository) {
        this.ruleRepository = ruleRepository;
    }

    /**
     * The normalised, de-duplicated keys of these answers (blank lines dropped). An answer longer than the rule column
     * can hold is refused rather than silently dropped.
     */
    static Set<String> keys(List<String> alternatives) {
        Set<String> out = new LinkedHashSet<>();
        for (String raw : alternatives == null ? List.<String>of() : alternatives) {
            String key = AnswerText.key(raw);
            if (key.isEmpty()) continue;
            if (key.length() > DailyQuizAnswerRule.MAX_TEXT_LENGTH) {
                throw new IllegalArgumentException("Et akseptert svar kan være maks " + DailyQuizAnswerRule.MAX_TEXT_LENGTH
                        + " tegn: «" + raw.trim().substring(0, Math.min(40, raw.trim().length())) + "…»");
            }
            out.add(key);
        }
        return out;
    }

    /**
     * Makes exactly these the question's accepted answers: "correct" rules not in the list go, new ones are added, and a
     * remembered "wrong" rule for one of them is turned into a "correct" one. Remembered "wrong" answers are left alone.
     */
    @Transactional
    public void save(Long questionId, List<String> alternatives) {
        Set<String> wanted = keys(alternatives);
        List<DailyQuizAnswerRule> existing = ruleRepository.findByQuestionIdIn(List.of(questionId));
        ruleRepository.deleteAll(existing.stream().filter(r -> r.isCorrect() && !wanted.contains(r.getNormalizedText())).collect(Collectors.toList()));
        Set<String> have = existing.stream().filter(DailyQuizAnswerRule::isCorrect).map(DailyQuizAnswerRule::getNormalizedText).collect(Collectors.toSet());
        for (String key : wanted) {
            if (have.contains(key)) continue;
            DailyQuizAnswerRule rule = existing.stream().filter(r -> r.getNormalizedText().equals(key)).findFirst().orElseGet(DailyQuizAnswerRule::new);
            rule.setQuestionId(questionId);
            rule.setNormalizedText(key);
            rule.setCorrect(true);
            ruleRepository.save(rule);
        }
    }

    /** Each question's accepted answers (normalised), for the questions that have any. */
    @Transactional(readOnly = true)
    public Map<Long, List<String>> forQuestions(Collection<Long> ids) {
        if (ids.isEmpty()) return Map.of();
        return ruleRepository.findByQuestionIdIn(ids).stream().filter(DailyQuizAnswerRule::isCorrect)
                .collect(Collectors.groupingBy(DailyQuizAnswerRule::getQuestionId,
                        Collectors.mapping(DailyQuizAnswerRule::getNormalizedText, Collectors.toList())));
    }

    /** Every question's accepted answers - for the admin question list, which shows the whole bank. */
    @Transactional(readOnly = true)
    public Map<Long, List<String>> all() {
        return ruleRepository.findAll().stream().filter(DailyQuizAnswerRule::isCorrect)
                .collect(Collectors.groupingBy(DailyQuizAnswerRule::getQuestionId,
                        Collectors.mapping(DailyQuizAnswerRule::getNormalizedText, Collectors.toList())));
    }

    /** Forgets every remembered answer (right and wrong) for a question that is being deleted. */
    @Transactional
    public void deleteFor(Long questionId) {
        ruleRepository.deleteAll(ruleRepository.findByQuestionIdIn(List.of(questionId)));
    }
}
