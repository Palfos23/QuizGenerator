package com.quizapp.dto;

import com.quizapp.model.Language;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class QuestionDto {

    private Long id;

    @NotBlank
    private String questionText;

    @NotBlank
    private String category;

    @NotNull
    @Min(1)
    @Max(10)
    private Integer difficultyLevel;

    @NotNull
    private Language language;

    @NotBlank
    private String answer;

    private boolean couldChange = false;

    // Optional hosted image URL - null for most questions.
    private String photoUrl;

    // Topical ("Aktuelt") - daily quiz only. Boxed: null on save means "leave as it is".
    private Boolean topical;
    private java.time.LocalDate topicalUntil;

    // Other answers the daily quiz accepts (normalised). Only filled in for the admin question bank;
    // null on save means "leave them as they are".
    @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
    private java.util.List<String> alternatives;

    // labelIds is what the admin form sends when saving; labelNames is what
    // display views (QuestionCard, quiz generator) read to show the actual
    // tag text - both populated on read, only labelIds used on write.
    private java.util.List<Long> labelIds = new java.util.ArrayList<>();
    private java.util.List<String> labelNames = new java.util.ArrayList<>();

    public QuestionDto() {
    }

    public java.util.List<String> getAlternatives() {
        return alternatives;
    }

    public void setAlternatives(java.util.List<String> alternatives) {
        this.alternatives = alternatives;
    }

    public Boolean getTopical() {
        return topical;
    }

    public void setTopical(Boolean topical) {
        this.topical = topical;
    }

    public java.time.LocalDate getTopicalUntil() {
        return topicalUntil;
    }

    public void setTopicalUntil(java.time.LocalDate topicalUntil) {
        this.topicalUntil = topicalUntil;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Integer getDifficultyLevel() {
        return difficultyLevel;
    }

    public void setDifficultyLevel(Integer difficultyLevel) {
        this.difficultyLevel = difficultyLevel;
    }

    public Language getLanguage() {
        return language;
    }

    public void setLanguage(Language language) {
        this.language = language;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public boolean isCouldChange() {
        return couldChange;
    }

    public void setCouldChange(boolean couldChange) {
        this.couldChange = couldChange;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

    public java.util.List<Long> getLabelIds() {
        return labelIds;
    }

    public void setLabelIds(java.util.List<Long> labelIds) {
        this.labelIds = labelIds;
    }

    public java.util.List<String> getLabelNames() {
        return labelNames;
    }

    public void setLabelNames(java.util.List<String> labelNames) {
        this.labelNames = labelNames;
    }
}
