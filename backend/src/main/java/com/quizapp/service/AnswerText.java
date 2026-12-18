package com.quizapp.service;

import java.text.Normalizer;
import java.util.Locale;

/**
 * How free-text answers are compared (the daily quiz and the advent calendar share this): "  Ålesund!! ", "alesund" and
 * "ÅLESUND" are the same answer. ø and æ don't decompose into a letter plus an accent, so they are mapped by hand.
 */
public final class AnswerText {

    private AnswerText() {}

    public static String normalize(String s) {
        if (s == null) return "";
        String lower = s.toLowerCase(Locale.ROOT).replace("ø", "o").replace("æ", "ae");
        String decomposed = Normalizer.normalize(lower, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        return decomposed.replaceAll("[^\\p{L}\\p{N}]+", " ").trim();
    }

    /** "I don't know" written out - normalised, so "Vet ikke!" and "vet  ikke" are both here. */
    private static final java.util.Set<String> DONT_KNOW = java.util.Set.of(
            "vet ikke", "veit ikke", "vet ik", "vet itte", "aner ikke", "ane ikke", "ingen anelse", "ingen aning",
            "aner ingenting", "har ingen anelse", "pass", "idk", "dunno", "i dont know", "dont know", "no idea",
            "no clue", "ikke peiling", "null peiling", "ikke peil", "null peil");

    /**
     * Typed only so the box isn't empty: no letters or digits ("-", "?", "..."), one letter ("a", "x"), one letter over
     * and over ("aaa"), or "vet ikke" written out. Graded like a blank - wrong at once, never sent to the admin. Only asked
     * after the answer has been checked against the right answer and the remembered ones, so a question whose answer
     * really is "K" still takes "K". A digit is never a non-answer: "5" is a guess.
     */
    public static boolean isNonAnswer(String s) {
        String n = normalize(s);
        if (n.isEmpty()) return true;
        if (n.chars().anyMatch(Character::isDigit)) return false;
        String letters = n.replace(" ", "");
        if (letters.chars().distinct().count() == 1) return true;
        return DONT_KNOW.contains(n);
    }

    /**
     * What identifies "the same answer" when grouping and remembering decisions: the normalised text, or - for an answer
     * with no letters or digits at all ("???") - the lower-cased text itself, so even that can be grouped.
     */
    public static String key(String s) {
        String n = normalize(s);
        return n.isEmpty() ? (s == null ? "" : s.trim().toLowerCase(Locale.ROOT)) : n;
    }

    /**
     * Looks like a misspelling of the correct answer (one letter wrong, missing, extra or swapped - two for long answers),
     * rather than a different answer. Only a hint for the admin: nothing is graded from it. Both texts are normalised first.
     */
    public static boolean likelyTypo(String given, String correct) {
        String a = normalize(given);
        String b = normalize(correct);
        if (a.isEmpty() || b.isEmpty() || a.equals(b)) return false;
        int longest = Math.max(a.length(), b.length());
        if (longest < 5) return false; // short answers differ by one letter too easily ("Nils" / "Nina")
        int allowed = longest >= 10 ? 2 : 1;
        return distance(a, b) <= allowed;
    }

    /**
     * Looks like the same answer written another way: a typo of it ("Bjørn Dæhlie" / "Bjørn Dæhli"), or a shorter form
     * whose every word is in the longer one ("Dæhlie" / "Bjørn Dæhlie"). Only used to put spellings side by side for a
     * game master to judge together - nothing is graded from it.
     */
    public static boolean likelySame(String x, String y) {
        String a = normalize(x);
        String b = normalize(y);
        if (a.isEmpty() || b.isEmpty()) return false;
        if (a.equals(b) || likelyTypo(a, b)) return true;
        String[] wa = a.split(" ");
        String[] wb = b.split(" ");
        if (wa.length == wb.length) return false;
        String[] shorter = wa.length < wb.length ? wa : wb;
        String[] longer = wa.length < wb.length ? wb : wa;
        // "fc", "by", "de" alone say nothing: the shorter form needs a real word in it
        boolean hasRealWord = false;
        for (String w : shorter) hasRealWord |= w.length() >= 4;
        if (!hasRealWord) return false;
        for (String w : shorter) {
            boolean found = false;
            for (String v : longer) {
                if (v.equals(w) || likelyTypo(w, v)) { found = true; break; }
            }
            if (!found) return false;
        }
        return true;
    }

    /** Edit distance where swapping two neighbouring letters counts as one change (the commonest typo). */
    static int distance(String a, String b) {
        int[][] d = new int[a.length() + 1][b.length() + 1];
        for (int i = 0; i <= a.length(); i++) d[i][0] = i;
        for (int j = 0; j <= b.length(); j++) d[0][j] = j;
        for (int i = 1; i <= a.length(); i++) {
            for (int j = 1; j <= b.length(); j++) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                d[i][j] = Math.min(Math.min(d[i - 1][j] + 1, d[i][j - 1] + 1), d[i - 1][j - 1] + cost);
                if (i > 1 && j > 1 && a.charAt(i - 1) == b.charAt(j - 2) && a.charAt(i - 2) == b.charAt(j - 1)) {
                    d[i][j] = Math.min(d[i][j], d[i - 2][j - 2] + 1);
                }
            }
        }
        return d[a.length()][b.length()];
    }
}
