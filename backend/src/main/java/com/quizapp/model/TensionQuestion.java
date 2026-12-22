package com.quizapp.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.annotations.SQLRestriction;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tension_questions")
public class TensionQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, length = 500)
    private String title;

    // Free text, e.g. "Geography", "Sport" - used to filter which questions a game draws from.
    @Column(name = "main_category")
    private String mainCategory;

    // Name of the TensionCategory whose word list powers the answer-box autocomplete
    // for this question - a broader suggestion pool, not necessarily all correct answers.
    // Only read when answersFromSubjects is false.
    @Column(name = "answers_category")
    private String answersCategory;

    // When true, the answer-box autocomplete is powered by Subjects (athletes)
    // in answersSport instead of a TensionAnswerCategory's word list - lets a
    // question reuse the already-large shared athlete pool (e.g. "name a
    // Premier League footballer") instead of needing a hand-curated Tension
    // category just for that. Defaults to false so every existing question
    // keeps using its TensionCategory exactly as before.
    @Column(name = "answers_from_subjects", nullable = false, columnDefinition = "boolean default false")
    private boolean answersFromSubjects = false;

    public boolean isAnswersFromSubjects() {
        return answersFromSubjects;
    }

    public void setAnswersFromSubjects(boolean answersFromSubjects) {
        this.answersFromSubjects = answersFromSubjects;
    }

    // The Athlete "sport" category to draw answers from - only read when
    // answersFromSubjects is true.
    @Column(name = "answers_sport")
    private String answersSport;

    public String getAnswersSport() {
        return answersSport;
    }

    public void setAnswersSport(String answersSport) {
        this.answersSport = answersSport;
    }

    // Where the underlying data/ranking came from (e.g. "Lionpopulation.com") -
    // shown to players so they can see the source behind a question's answers.
    @Column(name = "source", length = 300)
    private String source;

    // Optional freeform note on how to break a tie for this question (e.g.
    // "if tied, the country founded first wins") - shown to players alongside
    // the title, same as source, so a room can resolve a tie without needing
    // to guess a house rule.
    @Column(name = "tiebreaker", length = 500)
    private String tiebreaker;

    // Same purpose as Grid.updatedAt - see that field for the full reasoning.
    @Column(name = "updated_at")
    private Instant updatedAt;

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    // Flags a question whose ranking is time-sensitive (e.g. "current all-time
    // top scorer") so it surfaces on the admin "Can expire" Insights page for
    // periodic review - same purpose as Question.couldChange.
    @Column(name = "can_expire", nullable = false, columnDefinition = "boolean default false")
    private boolean canExpire = false;

    public boolean isCanExpire() {
        return canExpire;
    }

    public void setCanExpire(boolean canExpire) {
        this.canExpire = canExpire;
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

    // The safe list - correct answers ranked 1..10. Position 10 (the least obvious
    // still-safe answer) is worth the most; position 1 is worth the least.
    // Lazy - loading every question's answers eagerly made any bulk query (the
    // admin list, random-question fetching) load the entire answer table too.
    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @SQLRestriction("tension = false and lang is null")
    private List<TensionAnswerEntry> safeAnswers = new ArrayList<>();

    // The tension list - answers ranked just past the safe cutoff. Guessing one of
    // these costs a flat -5, regardless of its own rank.
    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @SQLRestriction("tension = true and lang is null")
    private List<TensionAnswerEntry> tensionAnswers = new ArrayList<>();

    // Optional Norwegian version of both lists - used instead of the main ones when the game is played in Norwegian,
    // for questions where the spelling changes the answer (alphabetical order, "starts with A"...). Empty = the main
    // lists are used in every language, as before.
    // Marked by an admin: the answers are the same in Norwegian (the names are just swapped in), so the question
    // needs no Norwegian list of its own. In Norwegian only questions with a Norwegian list or this mark are drawn.
    // The default keeps the ALTER safe on a table that already has rows.
    @Column(name = "same_in_norwegian", nullable = false, columnDefinition = "boolean default false")
    private boolean sameInNorwegian = false;

    public boolean isSameInNorwegian() {
        return sameInNorwegian;
    }

    public void setSameInNorwegian(boolean sameInNorwegian) {
        this.sameInNorwegian = sameInNorwegian;
    }

    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @SQLRestriction("tension = false and lang = 'no'")
    private List<TensionAnswerEntry> safeAnswersNo = new ArrayList<>();

    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @SQLRestriction("tension = true and lang = 'no'")
    private List<TensionAnswerEntry> tensionAnswersNo = new ArrayList<>();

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

    public List<TensionAnswerEntry> getSafeAnswers() {
        return safeAnswers;
    }

    public void setSafeAnswers(List<TensionAnswerEntry> safeAnswers) {
        this.safeAnswers.clear();
        if (safeAnswers != null) {
            for (TensionAnswerEntry e : safeAnswers) {
                e.setQuestion(this);
                e.setTension(false);
                e.setLang(null);
                this.safeAnswers.add(e);
            }
        }
    }

    public List<TensionAnswerEntry> getTensionAnswers() {
        return tensionAnswers;
    }

    public void setTensionAnswers(List<TensionAnswerEntry> tensionAnswers) {
        this.tensionAnswers.clear();
        if (tensionAnswers != null) {
            for (TensionAnswerEntry e : tensionAnswers) {
                e.setQuestion(this);
                e.setTension(true);
                e.setLang(null);
                this.tensionAnswers.add(e);
            }
        }
    }

    public List<TensionAnswerEntry> getSafeAnswersNo() {
        return safeAnswersNo;
    }

    public void setSafeAnswersNo(List<TensionAnswerEntry> entries) {
        this.safeAnswersNo.clear();
        if (entries != null) {
            for (TensionAnswerEntry e : entries) {
                e.setQuestion(this);
                e.setTension(false);
                e.setLang("no");
                this.safeAnswersNo.add(e);
            }
        }
    }

    public List<TensionAnswerEntry> getTensionAnswersNo() {
        return tensionAnswersNo;
    }

    public void setTensionAnswersNo(List<TensionAnswerEntry> entries) {
        this.tensionAnswersNo.clear();
        if (entries != null) {
            for (TensionAnswerEntry e : entries) {
                e.setQuestion(this);
                e.setTension(true);
                e.setLang("no");
                this.tensionAnswersNo.add(e);
            }
        }
    }
}
