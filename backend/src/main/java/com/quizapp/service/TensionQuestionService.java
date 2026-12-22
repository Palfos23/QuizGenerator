package com.quizapp.service;

import com.quizapp.dto.TensionAnswerEntryDto;
import com.quizapp.dto.TensionQuestionDto;
import com.quizapp.exception.ResourceNotFoundException;
import com.quizapp.model.TensionAnswerEntry;
import com.quizapp.model.TensionQuestion;
import com.quizapp.repository.AthleteRepository;
import com.quizapp.repository.TensionQuestionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class TensionQuestionService {

    // Random picks favour boards that have a version in the player\'s language (see config/LanguagePreference).
    @org.springframework.beans.factory.annotation.Autowired
    private com.quizapp.config.LanguagePreference languagePreference;

    private static final Logger log = LoggerFactory.getLogger(TensionQuestionService.class);

    private final TensionQuestionRepository questionRepository;
    private final AthleteRepository athleteRepository;

    public TensionQuestionService(TensionQuestionRepository questionRepository, AthleteRepository athleteRepository) {
        this.questionRepository = questionRepository;
        this.athleteRepository = athleteRepository;
    }

    @Transactional(readOnly = true)
    public List<com.quizapp.dto.TensionQuestionSummaryDto> findAll() {
        return questionRepository.findAllSummaries().stream()
                .map(p -> new com.quizapp.dto.TensionQuestionSummaryDto(
                        p.getId(), p.getTitle(), p.getMainCategory(), p.getAnswersCategory(),
                        p.getSource(), p.getSafeCount(), p.getTensionCount(), Boolean.TRUE.equals(p.getCanExpire()),
                        p.getUpdatedAt(), p.getNorwegianCount() != null && p.getNorwegianCount() > 0,
                        Boolean.TRUE.equals(p.getSameInNorwegian())))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public TensionQuestionDto getOne(Long id) {
        TensionQuestion q = questionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fant ikke Tension-spørsmål med id " + id));
        return toDto(q);
    }

    /**
     * A question as a game plays it: the Norwegian answer lists replace the main ones when the game is in Norwegian
     * and the question has them. Online rooms pass the room's language; everything else goes by the request.
     */
    @Transactional(readOnly = true)
    public TensionQuestionDto getForPlay(Long id, boolean norwegian) {
        TensionQuestion q = questionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fant ikke Tension-spørsmål med id " + id));
        return toPlayDto(q, norwegian);
    }

    static TensionQuestionDto toPlayDto(TensionQuestion q, boolean norwegian) {
        TensionQuestionDto dto = toDto(q);
        if (norwegian && dto.getSafeAnswersNo() != null && !dto.getSafeAnswersNo().isEmpty()) {
            dto.setSafeAnswers(dto.getSafeAnswersNo());
            dto.setTensionAnswers(dto.getTensionAnswersNo());
        }
        dto.setSafeAnswersNo(null);
        dto.setTensionAnswersNo(null);
        return dto;
    }

    /** Whether the current request plays in Norwegian - then only questions with a Norwegian answer list are drawn. */
    public static boolean norwegianRequest() {
        return !com.quizapp.config.RequestLang.isEnglish();
    }

    @Transactional(readOnly = true)
    public List<TensionQuestionDto> getRandom(int count, String mainCategory, List<String> excludeCategories) {
        return getRandom(count, mainCategory, excludeCategories, norwegianRequest());
    }

    @Transactional(readOnly = true)
    public List<TensionQuestionDto> getRandom(int count, String mainCategory, List<String> excludeCategories, boolean norwegian) {
        return loadRandomSubset(candidateIds(mainCategory, excludeCategories, norwegian), count, norwegian);
    }

    // For the "pick your question" round-start screen: a small pool of
    // candidates for this specific round, excluding whatever's already been
    // played this game so a repeat never gets offered.
    @Transactional(readOnly = true)
    public List<TensionQuestionDto> getRoundChoices(int count, String mainCategory, List<String> excludeCategories, List<Long> excludeIds) {
        return getRoundChoices(count, mainCategory, excludeCategories, excludeIds, norwegianRequest());
    }

    @Transactional(readOnly = true)
    public List<TensionQuestionDto> getRoundChoices(int count, String mainCategory, List<String> excludeCategories,
                                                    List<Long> excludeIds, boolean norwegian) {
        List<Long> ids = candidateIds(mainCategory, excludeCategories, norwegian);
        List<Long> available = ids.stream()
                .filter(id -> excludeIds == null || !excludeIds.contains(id))
                .collect(Collectors.toList());
        return loadRandomSubset(available, count, norwegian);
    }

    // A specific category (if set) takes priority - excluding categories only
    // makes sense for the "draw from everything" case, not "just this one".
    // In Norwegian, only questions with their own Norwegian answer list, or marked as the same in Norwegian, are candidates.
    private List<Long> candidateIds(String mainCategory, List<String> excludeCategories, boolean norwegian) {
        List<Long> ids = candidateIds(mainCategory, excludeCategories);
        if (!norwegian) return ids;
        java.util.Set<Long> withNorwegian = new java.util.HashSet<>(questionRepository.findIdsWithNorwegianAnswers());
        withNorwegian.addAll(questionRepository.findIdsSameInNorwegian());
        return ids.stream().filter(withNorwegian::contains).collect(Collectors.toList());
    }

    private List<Long> candidateIds(String mainCategory, List<String> excludeCategories) {
        if (mainCategory != null && !mainCategory.isBlank()) {
            return questionRepository.findIdsByMainCategoryIgnoreCase(mainCategory);
        }
        if (excludeCategories != null && !excludeCategories.isEmpty()) {
            List<String> excludedLower = excludeCategories.stream()
                    .map(String::toLowerCase)
                    .collect(Collectors.toList());
            return questionRepository.findIdsByMainCategoryNotIn(excludedLower);
        }
        return questionRepository.findAllIds();
    }

    // Shuffling and sampling at the ID level is cheap regardless of how many
    // questions exist in the category - only the small sampled subset actually
    // gets its full entity (and answer lists) loaded.
    private List<TensionQuestionDto> loadRandomSubset(List<Long> ids, int count, boolean norwegian) {
        List<Long> shuffled = new ArrayList<>(ids);
        Collections.shuffle(shuffled);
        shuffled = languagePreference.preferTranslated(com.quizapp.model.ContentTranslation.TYPE_TENSION, shuffled);
        List<Long> sampled = shuffled.stream().limit(count).collect(Collectors.toList());
        return questionRepository.findAllById(sampled).stream()
                .map(q -> toPlayDto(q, norwegian))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<String> getDistinctMainCategories() {
        return norwegianRequest()
                ? questionRepository.findDistinctMainCategoriesWithNorwegianAnswers()
                : questionRepository.findDistinctMainCategories();
    }

    // Powers the answer-box autocomplete for a question whose answersFromSubjects
    // is true - the player-facing equivalent of TensionCategoryService.getOptions,
    // just sourced from Subjects (athletes) in a sport instead of a hand-curated
    // TensionCategory word list.
    // Cached for a short while per sport: every player in a room asks for this same list the
    // instant a round starts, and it's reference data that barely ever changes - so a room of
    // N players is one database read instead of N. Short enough that a newly added athlete
    // shows up within a couple of minutes.
    private static final long SUBJECT_OPTIONS_TTL_MS = 2 * 60 * 1000;
    private record CachedOptions(List<String> names, long loadedAt) { }
    private final Map<String, CachedOptions> subjectOptionsCache = new ConcurrentHashMap<>();

    @Transactional(readOnly = true)
    public List<String> getSubjectOptions(String sport) {
        String requested = sport == null ? "" : sport.trim();
        String cacheKey = requested.toLowerCase();
        CachedOptions cached = subjectOptionsCache.get(cacheKey);
        if (cached != null && System.currentTimeMillis() - cached.loadedAt() < SUBJECT_OPTIONS_TTL_MS) {
            return cached.names();
        }

        long startedAt = System.currentTimeMillis();
        List<String> names = athleteRepository.findNamesBySport(requested);
        boolean usedLooseMatch = false;
        if (names.isEmpty()) {
            names = athleteRepository.findNamesBySportLoose(requested);
            usedLooseMatch = !names.isEmpty();
        }
        long tookMs = System.currentTimeMillis() - startedAt;

        if (names.isEmpty()) {
            // The answer box would be silently suggestion-less - name what WAS asked for and
            // what actually exists, which is almost always enough to spot a mismatch.
            log.warn("Tension subject-options: NO athletes found for sport '{}' (took {} ms). Known sports: {}",
                    requested, tookMs, athleteRepository.findDistinctSports());
            // Deliberately not cached: an empty result should be re-checked on the next request.
            return names;
        }
        if (usedLooseMatch) {
            log.warn("Tension subject-options: sport '{}' only matched ignoring case/whitespace - a question or "
                    + "category is storing a slightly different name than the athletes use. Served {} names anyway.",
                    requested, names.size());
        } else {
            log.info("Tension subject-options: sport '{}' -> {} names in {} ms", requested, names.size(), tookMs);
        }
        subjectOptionsCache.put(cacheKey, new CachedOptions(names, System.currentTimeMillis()));
        return names;
    }

    @Transactional
    public TensionQuestionDto create(TensionQuestionDto dto) {
        TensionQuestion q = new TensionQuestion();
        applyDto(q, dto);
        return toDto(questionRepository.save(q));
    }

    @Transactional
    public TensionQuestionDto update(Long id, TensionQuestionDto dto) {
        TensionQuestion q = questionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fant ikke Tension-spørsmål med id " + id));
        applyDto(q, dto);
        return toDto(questionRepository.save(q));
    }

    /** Marks (or unmarks) many questions at once as "the same in Norwegian". Returns how many were changed. */
    @Transactional
    public int setSameInNorwegian(List<Long> ids, boolean value) {
        if (ids == null || ids.isEmpty()) return 0;
        return questionRepository.setSameInNorwegian(ids, value);
    }

    @Transactional
    public void delete(Long id) {
        if (!questionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Fant ikke Tension-spørsmål med id " + id);
        }
        questionRepository.deleteById(id);
    }

    private void applyDto(TensionQuestion q, TensionQuestionDto dto) {
        q.setTitle(dto.getTitle());
        q.setMainCategory(dto.getMainCategory());
        q.setAnswersCategory(dto.getAnswersCategory());
        q.setAnswersFromSubjects(dto.isAnswersFromSubjects());
        q.setAnswersSport(dto.getAnswersSport());
        q.setSource(dto.getSource());
        q.setTiebreaker(dto.getTiebreaker());
        q.setCanExpire(dto.isCanExpire());
        q.setSameInNorwegian(dto.isSameInNorwegian());
        q.setSafeAnswers(toEntryEntities(dto.getSafeAnswers()));
        q.setTensionAnswers(toEntryEntities(dto.getTensionAnswers()));
        // Both Norwegian lists missing = an older client that doesn't know about them: leave them as they are.
        if (dto.getSafeAnswersNo() != null || dto.getTensionAnswersNo() != null) {
            List<TensionAnswerEntryDto> safeNo = dto.getSafeAnswersNo() == null ? List.of() : dto.getSafeAnswersNo();
            List<TensionAnswerEntryDto> tensionNo = dto.getTensionAnswersNo() == null ? List.of() : dto.getTensionAnswersNo();
            if (safeNo.isEmpty() && !tensionNo.isEmpty()) {
                throw new IllegalArgumentException(com.quizapp.config.RequestLang.t(
                        "Den norske svarlisten trenger minst ett trygt svar.",
                        "The Norwegian answer list needs at least one safe answer."));
            }
            q.setSafeAnswersNo(toEntryEntities(safeNo));
            q.setTensionAnswersNo(toEntryEntities(tensionNo));
        }
        q.setUpdatedAt(java.time.Instant.now());
    }

    private List<TensionAnswerEntry> toEntryEntities(List<TensionAnswerEntryDto> dtos) {
        if (dtos == null) return new ArrayList<>();
        return dtos.stream().map(d -> {
            TensionAnswerEntry e = new TensionAnswerEntry();
            e.setRank(d.getRank());
            e.setText(d.getText());
            return e;
        }).collect(Collectors.toList());
    }

    static TensionQuestionDto toDto(TensionQuestion q) {
        TensionQuestionDto dto = new TensionQuestionDto();
        dto.setId(q.getId());
        dto.setTitle(q.getTitle());
        dto.setUpdatedAt(q.getUpdatedAt());
        dto.setMainCategory(q.getMainCategory());
        dto.setAnswersCategory(q.getAnswersCategory());
        dto.setAnswersFromSubjects(q.isAnswersFromSubjects());
        dto.setAnswersSport(q.getAnswersSport());
        dto.setSource(q.getSource());
        dto.setTiebreaker(q.getTiebreaker());
        dto.setCanExpire(q.isCanExpire());
        dto.setSameInNorwegian(q.isSameInNorwegian());
        dto.setSafeAnswers(q.getSafeAnswers().stream()
                .sorted((a, b) -> a.getRank() - b.getRank())
                .map(TensionQuestionService::toEntryDto)
                .collect(Collectors.toList()));
        dto.setTensionAnswers(q.getTensionAnswers().stream()
                .sorted((a, b) -> a.getRank() - b.getRank())
                .map(TensionQuestionService::toEntryDto)
                .collect(Collectors.toList()));
        dto.setSafeAnswersNo(q.getSafeAnswersNo().stream()
                .sorted((a, b) -> a.getRank() - b.getRank())
                .map(TensionQuestionService::toEntryDto)
                .collect(Collectors.toList()));
        dto.setTensionAnswersNo(q.getTensionAnswersNo().stream()
                .sorted((a, b) -> a.getRank() - b.getRank())
                .map(TensionQuestionService::toEntryDto)
                .collect(Collectors.toList()));
        return dto;
    }

    private static TensionAnswerEntryDto toEntryDto(TensionAnswerEntry e) {
        TensionAnswerEntryDto dto = new TensionAnswerEntryDto();
        dto.setId(e.getId());
        dto.setRank(e.getRank());
        dto.setText(e.getText());
        return dto;
    }
}
