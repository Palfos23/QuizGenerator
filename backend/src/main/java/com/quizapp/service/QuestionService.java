package com.quizapp.service;

import com.quizapp.config.RequestLang;
import com.quizapp.dto.QuestionDto;
import com.quizapp.exception.ResourceNotFoundException;
import com.quizapp.model.Question;
import com.quizapp.model.QuestionLabel;
import com.quizapp.repository.QuestionLabelRepository;
import com.quizapp.repository.QuestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final QuestionLabelRepository questionLabelRepository;
    private final AnswerAlternativesService alternativesService;

    public QuestionService(QuestionRepository questionRepository, QuestionLabelRepository questionLabelRepository,
                           AnswerAlternativesService alternativesService) {
        this.questionRepository = questionRepository;
        this.questionLabelRepository = questionLabelRepository;
        this.alternativesService = alternativesService;
    }

    /** The whole bank for the admin list, each question with its accepted answers. */
    @Transactional(readOnly = true)
    public List<QuestionDto> findAll() {
        Map<Long, List<String>> alternatives = alternativesService.all();
        return questionRepository.findAllWithLabels().stream()
                .map(q -> withAlternatives(QuestionMapper.toDto(q), alternatives))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public QuestionDto findById(Long id) {
        Question question = questionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fant ikke spørsmål med id " + id));
        return withAlternatives(QuestionMapper.toDto(question), alternativesService.forQuestions(List.of(id)));
    }

    private static QuestionDto withAlternatives(QuestionDto dto, Map<Long, List<String>> alternatives) {
        dto.setAlternatives(alternatives.getOrDefault(dto.getId(), List.of()));
        return dto;
    }

    @Transactional(readOnly = true)
    public List<String> findAllCategories() {
        return dedupeCategoryCounts(questionRepository.countByCategory());
    }

    /**
     * Gives a category a new name on every question in the bank (all languages). Choosing a name that already
     * exists merges the two. Quiz templates and saved quizzes keep their own copies and are left as they are.
     * Returns how many questions were changed.
     */
    @Transactional
    public int renameCategory(String from, String to) {
        String oldName = from == null ? "" : from.trim();
        String newName = to == null ? "" : to.trim();
        if (oldName.isEmpty()) throw new IllegalArgumentException(RequestLang.t("Velg en kategori.", "Choose a category."));
        if (newName.isEmpty()) throw new IllegalArgumentException(RequestLang.t("Det nye navnet kan ikke være tomt.", "The new name can't be empty."));
        if (newName.length() > 255) throw new IllegalArgumentException(RequestLang.t("Navnet er for langt (maks 255 tegn).", "The name is too long (max 255 characters)."));
        int changed = questionRepository.renameCategory(oldName, newName);
        if (changed == 0) throw new ResourceNotFoundException(RequestLang.t("Fant ingen spørsmål i kategorien «" + oldName + "».", "No questions found in the category \"" + oldName + "\"."));
        return changed;
    }

    @Transactional(readOnly = true)
    public List<String> findCategoriesForLanguage(com.quizapp.model.Language language) {
        return dedupeCategoryCounts(questionRepository.countByCategoryForLanguage(language));
    }

    /**
     * Category is free text on each question, not a managed lookup table (unlike
     * Grid/Tension categories), so the same category can end up saved under different
     * casing or with stray whitespace over time - e.g. "Geography", "geography ",
     * "GEOGRAPHY". A plain distinct() would show those as separate entries in the
     * category picker, so this groups case- and whitespace-insensitively and keeps one
     * representative spelling per group: whichever exact spelling the most questions
     * actually use, ties broken alphabetically so the pick is deterministic. Mirrors
     * QuestionRepository.findCandidates, which already matches categories via
     * LOWER(q.category) = LOWER(:category) for the same reason.
     */
    // (The rule above, applied to per-spelling counts the database has already worked out.)
    private static List<String> dedupeCategoryCounts(List<QuestionRepository.CategoryCount> counts) {
        Map<String, Map<String, Long>> byLowercase = new java.util.HashMap<>();
        for (QuestionRepository.CategoryCount row : counts) {
            if (row.getCategory() == null || row.getCategory().isBlank()) continue;
            String trimmed = row.getCategory().trim();
            byLowercase.computeIfAbsent(trimmed.toLowerCase(), k -> new java.util.HashMap<>())
                    .merge(trimmed, row.getTotal(), Long::sum);
        }
        return byLowercase.values().stream()
                .map(variants -> variants.entrySet().stream()
                        .min(Comparator.<Map.Entry<String, Long>>comparingLong(e -> -e.getValue())
                                .thenComparing(Map.Entry::getKey))
                        .map(Map.Entry::getKey)
                        .orElseThrow())
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .collect(Collectors.toList());
    }

    /**
     * Lets any logged-in user (not just admins) search the bank by text to hand-pick
     * specific questions into a quiz, rather than only drawing a random batch. Capped
     * at 30 results since this backs a live-typing search box, not a management table.
     */
    @Transactional(readOnly = true)
    public List<QuestionDto> searchForUser(com.quizapp.model.Language language, String term, String category,
                                            List<Long> labelIds) {
        String needle = term == null ? "" : term.trim().toLowerCase();
        String wantedCategory = category == null ? "" : category.trim().toLowerCase();
        java.util.Set<Long> wantedLabels = (labelIds == null || labelIds.isEmpty())
                ? java.util.Collections.emptySet() : Set.copyOf(labelIds);

        return questionRepository.findByLanguageWithLabels(language).stream()
                .filter(q -> !q.isTopical()) // topical questions are for the daily quiz only
                .filter(q -> wantedCategory.isEmpty() || q.getCategory().trim().toLowerCase().equals(wantedCategory))
                .filter(q -> needle.isEmpty()
                        || q.getQuestionText().toLowerCase().contains(needle)
                        || q.getCategory().toLowerCase().contains(needle)
                        || q.getAnswer().toLowerCase().contains(needle))
                .filter(q -> wantedLabels.isEmpty()
                        || q.getLabels().stream().map(com.quizapp.model.QuestionLabel::getId).anyMatch(wantedLabels::contains))
                .limit(30)
                .map(QuestionMapper::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Coverage breakdown per category/language combination - lets an admin spot thin
     * spots (e.g. "French Sports only has 2 questions") at a glance instead of finding
     * out when a quiz generation comes up short.
     */
    @Transactional(readOnly = true)
    public List<com.quizapp.dto.CategoryStatDto> getStats() {
        List<Question> all = questionRepository.findAll();

        Map<String, List<Question>> grouped = all.stream()
                .collect(Collectors.groupingBy(q -> q.getCategory() + "\u0000" + q.getLanguage()));

        return grouped.values().stream()
                .map(group -> {
                    Question first = group.get(0);
                    int min = group.stream().mapToInt(Question::getDifficultyLevel).min().orElse(0);
                    int max = group.stream().mapToInt(Question::getDifficultyLevel).max().orElse(0);
                    return new com.quizapp.dto.CategoryStatDto(
                            first.getCategory(), first.getLanguage(), group.size(), min, max);
                })
                .sorted(Comparator.comparing(com.quizapp.dto.CategoryStatDto::getCount)
                        .thenComparing(com.quizapp.dto.CategoryStatDto::getCategory))
                .collect(Collectors.toList());
    }

    @Transactional
    public QuestionDto create(QuestionDto dto) {
        Question question = QuestionMapper.toEntity(dto);
        question.setLabels(resolveLabels(dto.getLabelIds()));
        Question saved = questionRepository.save(question);
        if (dto.getAlternatives() != null) alternativesService.save(saved.getId(), dto.getAlternatives());
        return withAlternatives(QuestionMapper.toDto(saved), alternativesService.forQuestions(List.of(saved.getId())));
    }

    @Transactional
    public QuestionDto update(Long id, QuestionDto dto) {
        Question existing = questionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fant ikke spørsmål med id " + id));

        existing.setQuestionText(dto.getQuestionText());
        existing.setCategory(dto.getCategory());
        existing.setDifficultyLevel(dto.getDifficultyLevel());
        existing.setLanguage(dto.getLanguage());
        existing.setAnswer(dto.getAnswer());
        existing.setCouldChange(dto.isCouldChange());
        existing.setPhotoUrl(dto.getPhotoUrl());
        existing.setLabels(resolveLabels(dto.getLabelIds()));
        if (dto.getTopical() != null) {
            existing.setTopical(dto.getTopical());
            existing.setTopicalUntil(dto.getTopical() ? dto.getTopicalUntil() : null);
        }

        Question saved = questionRepository.save(existing);
        if (dto.getAlternatives() != null) alternativesService.save(saved.getId(), dto.getAlternatives());
        return withAlternatives(QuestionMapper.toDto(saved), alternativesService.forQuestions(List.of(saved.getId())));
    }

    @Transactional
    public void delete(Long id) {
        if (!questionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Fant ikke spørsmål med id " + id);
        }
        questionRepository.deleteById(id);
        alternativesService.deleteFor(id);
    }

    /**
     * Lets an admin populate an empty (or nearly empty) bank with a small set of sample
     * questions across all five languages, so there's something to generate a quiz from
     * immediately instead of facing a blank table. Safe to call more than once - it just
     * adds another copy of the sample set, so it's intended for a genuinely empty bank.
     */
    @Transactional
    public com.quizapp.dto.StarterPackResultDto addStarterPack() {
        List<Question> starterPack = com.quizapp.config.SampleQuestions.build();
        questionRepository.saveAll(starterPack);
        return new com.quizapp.dto.StarterPackResultDto(starterPack.size());
    }

    private Set<QuestionLabel> resolveLabels(List<Long> labelIds) {
        if (labelIds == null || labelIds.isEmpty()) {
            return java.util.Collections.emptySet();
        }
        List<QuestionLabel> found = questionLabelRepository.findAllById(labelIds);
        if (found.size() != Set.copyOf(labelIds).size()) {
            List<Long> foundIds = found.stream().map(QuestionLabel::getId).collect(Collectors.toList());
            List<Long> missing = labelIds.stream().filter(id -> !foundIds.contains(id)).collect(Collectors.toList());
            throw new IllegalArgumentException("Fant ikke etikett med id(er) " + missing);
        }
        return Set.copyOf(found);
    }
}
