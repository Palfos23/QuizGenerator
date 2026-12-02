package com.quizapp.model;

import jakarta.persistence.*;

/**
 * The game master's own grouping of player answers on one door, for when the automatic grouping gets it wrong: "Gygrid"
 * belongs with "Hagrid" even though the spellings look nothing alike, or "United" should NOT sit under "Manchester United".
 * Both texts are normalised (see AdventScoring.normalize). leader = the answer whose group it joins; leader equal to the
 * text itself = it stands on its own. No row = grouped automatically. Grouping only changes how the answers are listed
 * for the game master - what counts is still set with AdventAlias.
 */
@Entity
@Table(name = "advent_answer_links",
        uniqueConstraints = @UniqueConstraint(name = "uq_advent_answer_links_day_text", columnNames = {"advent_day_id", "normalized_text"}))
public class AdventAnswerLink {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "advent_day_id", nullable = false)
    private Long dayId;

    @Column(name = "normalized_text", nullable = false, length = 200)
    private String normalizedText;

    @Column(name = "leader", nullable = false, length = 200)
    private String leader;

    public Long getId() { return id; }
    public Long getDayId() { return dayId; }
    public void setDayId(Long dayId) { this.dayId = dayId; }
    public String getNormalizedText() { return normalizedText; }
    public void setNormalizedText(String normalizedText) { this.normalizedText = normalizedText; }
    public String getLeader() { return leader; }
    public void setLeader(String leader) { this.leader = leader; }
}
