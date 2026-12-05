package com.quizapp.service;

import com.quizapp.dto.TopicalQuestionDto;
import com.quizapp.exception.ResourceNotFoundException;
import com.quizapp.model.DailyQuizAnswerRule;
import com.quizapp.model.Language;
import com.quizapp.model.Question;
import com.quizapp.repository.DailyQuizAnswerRuleRepository;
import com.quizapp.repository.DailyQuizSetRepository;
import com.quizapp.repository.QuestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Topical ("Aktuelt") questions: about something that just happened, so they only make sense for a short while.
 * They live in the normal question bank with a flag, but only the daily quiz ever uses them - quiz generation, the
 * question search, templates and downloads skip them - and each one only once, on a day up to and including its
 * "until" date. Waiting ones form a queue: a new daily quiz takes up to TOPICAL_PER_DAY of them, oldest first; an
 * admin can also write one straight into tomorrow's quiz (DailyQuizPreviewService#writeIntoSlot).
 */
@Service
public class TopicalQuestionService {

    /** How many waiting topical questions a new daily quiz takes, at most. */
    public static final int TOPICAL_PER_DAY = 2;
    /** Default shelf life: a week from tomorrow (tomorrow being the first quiz it can go into). */
    static final int DEFAULT_DAYS = 7;
    private static final int DEFAULT_DIFFICULTY = 5;

    private final QuestionRepository questionRepository;
    private final DailyQuizSetRepository setRepository;
    private final DailyQuizAnswerRuleRepository ruleRepository;

    public TopicalQuestionService(QuestionRepository questionRepository, DailyQuizSetRepository setRepository,
                                  DailyQuizAnswerRuleRepository ruleRepository) {
        this.questionRepository = questionRepository;
        this.setRepository = setRepository;
        this.ruleRepository = ruleRepository;
    }

    /** The day (if any) each of these questions is in a daily quiz. */
    @Transactional(readOnly = true)
    public Map<Long, LocalDate> usedOn(Collection<Long> ids) {
        Map<Long, LocalDate> out = new HashMap<>();
        if (ids.isEmpty()) return out;
        for (Object[] row : setRepository.findQuizDatesForQuestions(ids)) {
            out.merge((Long) row[0], (LocalDate) row[1], (a, b) -> a.isBefore(b) ? a : b);
        }
        return out;
    }

    /** Still usable on `date`: not past its last day. */
    static boolean inDate(Question q, LocalDate date) {
        return q.getTopicalUntil() == null || !q.getTopicalUntil().isBefore(date);
    }

    /** The waiting topical questions that can go into the quiz for `date`, oldest first. */
    @Transactional(readOnly = true)
    public List<Question> queueFor(LocalDate date) {
        List<Question> topical = questionRepository.findTopical().stream()
                .filter(q -> q.getLanguage() == Language.NO)
                .filter(q -> inDate(q, date))
                .collect(Collectors.toList());
        Set<Long> used = usedOn(topical.stream().map(Question::getId).collect(Collectors.toList())).keySet();
        return topical.stream()
                .filter(q -> !used.contains(q.getId()))
                .sorted(Comparator.comparing(Question::getId))
                .collect(Collectors.toList());
    }

    /** Every topical question for the admin list: waiting ones first (soonest to expire on top), then the rest, newest first. */
    @Transactional(readOnly = true)
    public List<TopicalQuestionDto.Item> list() {
        List<Question> all = questionRepository.findTopical();
        List<Long> ids = all.stream().map(Question::getId).collect(Collectors.toList());
        Map<Long, LocalDate> used = usedOn(ids);
        Map<Long, List<String>> alternatives = alternatives(ids);
        LocalDate firstDay = DailyQuizPreviewService.previewDate();
        return all.stream()
                .map(q -> toItem(q, used.get(q.getId()), alternatives.getOrDefault(q.getId(), List.of()), firstDay))
                .sorted(Comparator.comparing((TopicalQuestionDto.Item i) -> !i.status().equals("QUEUED"))
                        .thenComparing(i -> i.status().equals("QUEUED") ? sortDate(i.until()) : LocalDate.MIN)
                        .thenComparing(TopicalQuestionDto.Item::id, Comparator.reverseOrder()))
                .collect(Collectors.toList());
    }

    private static LocalDate sortDate(LocalDate d) {
        return d == null ? LocalDate.MAX : d;
    }

    @Transactional
    public TopicalQuestionDto.Item create(TopicalQuestionDto.Request request) {
        Question q = new Question();
        q.setLanguage(Language.NO);
        q.setTopical(true);
        q.setCouldChange(true);
        apply(q, request);
        q = questionRepository.save(q);
        saveAlternatives(q.getId(), request.alternatives());
        return item(q);
    }

    /** Creates one and returns the entity (for writing it straight into tomorrow's quiz). */
    @Transactional
    public Question createEntity(TopicalQuestionDto.Request request) {
        Long id = create(request).id();
        return questionRepository.findById(id).orElseThrow();
    }

    @Transactional
    public TopicalQuestionDto.Item update(Long id, TopicalQuestionDto.Request request) {
        Question q = require(id);
        apply(q, request);
        q = questionRepository.save(q);
        saveAlternatives(q.getId(), request.alternatives());
        return item(q);
    }

    /** Deletes a topical question that hasn't been in any daily quiz - one that has stays, so that quiz still works. */
    @Transactional
    public void delete(Long id) {
        Question q = require(id);
        if (usedOn(List.of(id)).containsKey(id)) {
            throw new IllegalArgumentException("Spørsmålet er brukt i en daglig quiz og kan ikke slettes. Bytt det ut i morgendagens quiz først hvis det er der.");
        }
        ruleRepository.deleteAll(ruleRepository.findByQuestionIdIn(List.of(id)));
        questionRepository.delete(q);
    }

    // ---- internals ----

    private Question require(Long id) {
        Question q = questionRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Fant ikke spørsmål med id " + id));
        if (!q.isTopical()) throw new IllegalArgumentException("Det spørsmålet er ikke et aktuelt spørsmål.");
        return q;
    }

    private static void apply(Question q, TopicalQuestionDto.Request r) {
        String text = trim(r.text());
        String answer = trim(r.answer());
        String category = trim(r.category());
        if (text.isEmpty()) throw new IllegalArgumentException("Skriv spørsmålet.");
        if (answer.isEmpty()) throw new IllegalArgumentException("Skriv svaret.");
        if (category.isEmpty()) throw new IllegalArgumentException("Velg en kategori.");
        int difficulty = r.difficulty() == null ? DEFAULT_DIFFICULTY : r.difficulty();
        if (difficulty < 1 || difficulty > 10) throw new IllegalArgumentException("Vanskelighetsgraden må være mellom 1 og 10.");
        LocalDate until = r.until() != null ? r.until() : DailyQuizPreviewService.previewDate().plusDays(DEFAULT_DAYS - 1);
        q.setQuestionText(text);
        q.setAnswer(answer);
        q.setCategory(category);
        q.setDifficultyLevel(difficulty);
        q.setPhotoUrl(trim(r.photoUrl()).isEmpty() ? null : trim(r.photoUrl()));
        q.setTopicalUntil(until);
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }

    /** Other answers that count as right: stored as remembered "correct" answer rules, like the review page does. */
    private void saveAlternatives(Long questionId, List<String> alternatives) {
        Set<String> wanted = (alternatives == null ? List.<String>of() : alternatives).stream()
                .map(AnswerText::key).filter(k -> !k.isEmpty() && k.length() <= DailyQuizAnswerRule.MAX_TEXT_LENGTH)
                .collect(Collectors.toCollection(LinkedHashSet::new));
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

    private Map<Long, List<String>> alternatives(Collection<Long> ids) {
        if (ids.isEmpty()) return Map.of();
        return ruleRepository.findByQuestionIdIn(ids).stream().filter(DailyQuizAnswerRule::isCorrect)
                .collect(Collectors.groupingBy(DailyQuizAnswerRule::getQuestionId,
                        Collectors.mapping(DailyQuizAnswerRule::getNormalizedText, Collectors.toList())));
    }

    private TopicalQuestionDto.Item item(Question q) {
        return toItem(q, usedOn(List.of(q.getId())).get(q.getId()), alternatives(List.of(q.getId())).getOrDefault(q.getId(), List.of()),
                DailyQuizPreviewService.previewDate());
    }

    private static TopicalQuestionDto.Item toItem(Question q, LocalDate usedOn, List<String> alternatives, LocalDate firstDay) {
        String status = usedOn != null ? "USED" : inDate(q, firstDay) ? "QUEUED" : "EXPIRED";
        return new TopicalQuestionDto.Item(q.getId(), q.getQuestionText(), q.getAnswer(), q.getCategory(), q.getDifficultyLevel(),
                q.getPhotoUrl(), q.getTopicalUntil(), usedOn, status, alternatives);
    }
}
