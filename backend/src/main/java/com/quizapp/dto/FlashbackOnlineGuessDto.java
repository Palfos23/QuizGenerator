package com.quizapp.dto;

// One guess made so far this round - visible to everyone as soon as it's
// submitted (the guessed year, not whether it's right - see
// FlashbackOnlineService for why no correctness signal leaks per-guess).
public class FlashbackOnlineGuessDto {
    private String name;
    private Integer year; // null: this player's time ran out on this hint (a pass)
    private int hintIndex;

    public FlashbackOnlineGuessDto(String name, Integer year, int hintIndex) {
        this.name = name;
        this.year = year;
        this.hintIndex = hintIndex;
    }

    public String getName() { return name; }
    public Integer getYear() { return year; }
    public int getHintIndex() { return hintIndex; }
}
