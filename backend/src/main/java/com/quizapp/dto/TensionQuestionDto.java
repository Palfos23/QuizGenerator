package com.quizapp.dto;

import com.quizapp.config.Translated;
import com.quizapp.model.ContentTranslation;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.time.Instant;
import java.util.List;

@Translated(type = ContentTranslation.TYPE_TENSION, fields = {"title", "source", "tiebreaker"})
public class TensionQuestionDto {

    private Long id;

    @NotBlank
    private String title;

    private Instant updatedAt;

    private String mainCategory;

    private String answersCategory;
    private boolean answersFromSubjects;
    private String answersSport;
    private String source;
    private String tiebreaker;

    private boolean canExpire;

    @NotEmpty
    @Valid
    private List<TensionAnswerEntryDto> safeAnswers;

    @Valid
    private List<TensionAnswerEntryDto> tensionAnswers;

    // The optional Norwegian lists (see TensionQuestion#safeAnswersNo). Only the admin editor sees these - what
    // players get has already been switched to the right lists for their language.
    private boolean sameInNorwegian;

    public boolean isSameInNorwegian() {
        return sameInNorwegian;
    }

    public void setSameInNorwegian(boolean sameInNorwegian) {
        this.sameInNorwegian = sameInNorwegian;
    }

    @Valid
    private List<TensionAnswerEntryDto> safeAnswersNo;

    @Valid
    private List<TensionAnswerEntryDto> tensionAnswersNo;

    public List<TensionAnswerEntryDto> getSafeAnswersNo() {
        return safeAnswersNo;
    }

    public void setSafeAnswersNo(List<TensionAnswerEntryDto> safeAnswersNo) {
        this.safeAnswersNo = safeAnswersNo;
    }

    public List<TensionAnswerEntryDto> getTensionAnswersNo() {
        return tensionAnswersNo;
    }

    public void setTensionAnswersNo(List<TensionAnswerEntryDto> tensionAnswersNo) {
        this.tensionAnswersNo = tensionAnswersNo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getMainCategory() {
        return mainCategory;
    }

    public void setMainCategory(String mainCategory) {
        this.mainCategory = mainCategory;
    }

    public String getAnswersCategory() {
        return answersCategory;
    }

    public void setAnswersCategory(String answersCategory) {
        this.answersCategory = answersCategory;
    }

    public boolean isAnswersFromSubjects() {
        return answersFromSubjects;
    }

    public void setAnswersFromSubjects(boolean answersFromSubjects) {
        this.answersFromSubjects = answersFromSubjects;
    }

    public String getAnswersSport() {
        return answersSport;
    }

    public void setAnswersSport(String answersSport) {
        this.answersSport = answersSport;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getTiebreaker() {
        return tiebreaker;
    }

    public void setTiebreaker(String tiebreaker) {
        this.tiebreaker = tiebreaker;
    }

    public boolean isCanExpire() {
        return canExpire;
    }

    public void setCanExpire(boolean canExpire) {
        this.canExpire = canExpire;
    }

    public List<TensionAnswerEntryDto> getSafeAnswers() {
        return safeAnswers;
    }

    public void setSafeAnswers(List<TensionAnswerEntryDto> safeAnswers) {
        this.safeAnswers = safeAnswers;
    }

    public List<TensionAnswerEntryDto> getTensionAnswers() {
        return tensionAnswers;
    }

    public void setTensionAnswers(List<TensionAnswerEntryDto> tensionAnswers) {
        this.tensionAnswers = tensionAnswers;
    }
}
