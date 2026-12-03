package com.quizapp.service;

import com.quizapp.config.RequestLang;
import com.quizapp.dto.TensionCategoryNameDto;
import com.quizapp.model.TensionCategoryName;
import com.quizapp.repository.TensionCategoryNameRepository;
import com.quizapp.repository.TensionQuestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Norwegian/English display names for Tension main categories. The stored value (TensionQuestion.mainCategory)
 * never changes - filtering and excludes keep using it - only the label shown to players does.
 */
@Service
public class TensionCategoryNameService {

    /** Norwegian names for the categories the question bank started with, used until an admin saves their own. */
    static final Map<String, String> DEFAULT_NORWEGIAN = Map.ofEntries(
            Map.entry("football", "Fotball"),
            Map.entry("general knowledge", "Generelt"),
            Map.entry("geography", "Geografi"),
            Map.entry("history", "Historie"),
            Map.entry("literature", "Litteratur"),
            Map.entry("movies", "Film"),
            Map.entry("music", "Musikk"),
            Map.entry("sports", "Sport"),
            Map.entry("tv", "TV"),
            Map.entry("tv & movies", "TV og film"));

    private final TensionCategoryNameRepository repository;
    private final TensionQuestionRepository questionRepository;

    public TensionCategoryNameService(TensionCategoryNameRepository repository, TensionQuestionRepository questionRepository) {
        this.repository = repository;
        this.questionRepository = questionRepository;
    }

    /** Every category in use, with both names filled in (saved name, else default, else the value itself). */
    @Transactional(readOnly = true)
    public List<TensionCategoryNameDto> findAll() {
        Map<String, TensionCategoryName> saved = savedByKey();
        return questionRepository.findDistinctMainCategories().stream()
                .filter(v -> v != null && !v.isBlank())
                .map(v -> resolve(v, saved.get(key(v))))
                .toList();
    }

    /** value -> label in the language the request asked for. */
    @Transactional(readOnly = true)
    public Map<String, String> labels() {
        boolean english = RequestLang.isEnglish();
        Map<String, String> out = new LinkedHashMap<>();
        for (TensionCategoryNameDto dto : findAll()) {
            out.put(dto.value(), english ? dto.nameEn() : dto.nameNo());
        }
        return out;
    }

    @Transactional
    public List<TensionCategoryNameDto> save(List<TensionCategoryNameDto> names) {
        Map<String, TensionCategoryName> saved = savedByKey();
        for (TensionCategoryNameDto dto : names) {
            if (dto == null || dto.value() == null || dto.value().isBlank()) continue;
            String value = dto.value().trim();
            TensionCategoryName row = saved.get(key(value));
            if (row == null) {
                row = new TensionCategoryName();
                row.setValue(value);
            }
            row.setNameNo(clean(dto.nameNo()));
            row.setNameEn(clean(dto.nameEn()));
            repository.save(row);
            saved.put(key(value), row);
        }
        return findAll();
    }

    static TensionCategoryNameDto resolve(String value, TensionCategoryName row) {
        String no = row != null ? clean(row.getNameNo()) : null;
        String en = row != null ? clean(row.getNameEn()) : null;
        if (no == null) no = DEFAULT_NORWEGIAN.getOrDefault(key(value), value);
        if (en == null) en = value;
        return new TensionCategoryNameDto(value, no, en);
    }

    private Map<String, TensionCategoryName> savedByKey() {
        return repository.findAll().stream()
                .collect(Collectors.toMap(r -> key(r.getValue()), Function.identity(), (a, b) -> a, LinkedHashMap::new));
    }

    private static String key(String value) {
        return value == null ? "" : value.trim().toLowerCase();
    }

    private static String clean(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
