package com.quizapp.dto;

import com.quizapp.config.Translated;
import com.quizapp.model.ContentTranslation;

import java.time.Instant;

@Translated(type = ContentTranslation.TYPE_TENSION, fields = {"title", "source"})
public class TensionQuestionSummaryDto {
    private Long id;
    private String title;
    private String mainCategory;
    private String answersCategory;
    private String source;
    private long safeCount;
    private long tensionCount;
    private boolean canExpire;
    private boolean hasNorwegianAnswers;
    private boolean sameInNorwegian;
    private Instant updatedAt;

    public TensionQuestionSummaryDto(Long id, String title, String mainCategory, String answersCategory,
                                      String source, long safeCount, long tensionCount, boolean canExpire,
                                      Instant updatedAt, boolean hasNorwegianAnswers, boolean sameInNorwegian) {
        this.hasNorwegianAnswers = hasNorwegianAnswers;
        this.sameInNorwegian = sameInNorwegian;
        this.id = id;
        this.title = title;
        this.mainCategory = mainCategory;
        this.answersCategory = answersCategory;
        this.source = source;
        this.safeCount = safeCount;
        this.tensionCount = tensionCount;
        this.canExpire = canExpire;
        this.updatedAt = updatedAt;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getMainCategory() { return mainCategory; }
    public String getAnswersCategory() { return answersCategory; }
    public String getSource() { return source; }
    public long getSafeCount() { return safeCount; }
    public long getTensionCount() { return tensionCount; }
    public boolean isCanExpire() { return canExpire; }
    public boolean isHasNorwegianAnswers() { return hasNorwegianAnswers; }
    public boolean isSameInNorwegian() { return sameInNorwegian; }
    public Instant getUpdatedAt() { return updatedAt; }
}
