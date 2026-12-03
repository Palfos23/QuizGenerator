package com.quizapp.model;

import jakarta.persistence.*;

/**
 * Display names for a Tension main category. TensionQuestion.mainCategory stays the plain value that
 * filtering uses (e.g. "Football"); this row only says what to show for it in Norwegian and English.
 * No row (or a blank name) falls back to TensionCategoryNameService's built-in defaults, then the value itself.
 */
@Entity
@Table(name = "tension_category_names")
public class TensionCategoryName {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** the category exactly as stored on the questions */
    @Column(name = "category_value", nullable = false, unique = true)
    private String value;

    @Column(name = "name_no")
    private String nameNo;

    @Column(name = "name_en")
    private String nameEn;

    public Long getId() { return id; }
    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }
    public String getNameNo() { return nameNo; }
    public void setNameNo(String nameNo) { this.nameNo = nameNo; }
    public String getNameEn() { return nameEn; }
    public void setNameEn(String nameEn) { this.nameEn = nameEn; }
}
