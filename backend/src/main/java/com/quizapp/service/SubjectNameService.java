package com.quizapp.service;

import com.quizapp.model.Athlete;
import com.quizapp.repository.AthleteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Norwegian names for subjects. A subject's {@code name} is the English one (and what every board, answer and
 * stored guess refers to); {@code nameNo} is set only where Norwegian differs - a film's Norwegian title, a
 * country. The server keeps working on the English names throughout: the app swaps in the Norwegian ones when it
 * shows them (it fetches {@link #pairs()} once per page load), and a Norwegian name typed or picked as an answer
 * is turned back into the English one with {@link #toBaseName(String)} before it is compared or stored.
 */
@Service
public class SubjectNameService {

    public record NamePair(String name, String nameNo) {}

    /** How many suggestions a player's search in a game returns - the list under the box scrolls. */
    public static final int SEARCH_LIMIT = 20;

    private static final long TTL_MS = 5 * 60 * 1000;
    private static final java.util.concurrent.atomic.AtomicLong VERSION = new java.util.concurrent.atomic.AtomicLong();

    private final AthleteRepository athleteRepository;
    private volatile List<NamePair> cached;
    private volatile Map<String, String> toBase;
    private volatile long loadedAt;
    private volatile long loadedVersion = -1;

    public SubjectNameService(AthleteRepository athleteRepository) {
        this.athleteRepository = athleteRepository;
    }

    /** Called after any change to a subject, so the next read loads the names again. */
    public static void invalidate() {
        VERSION.incrementAndGet();
    }

    /** Every subject whose Norwegian name differs from its English one. */
    @Transactional(readOnly = true)
    public List<NamePair> pairs() {
        load();
        return cached;
    }

    /** The English name for a Norwegian one (any case); anything else comes back unchanged. */
    @Transactional(readOnly = true)
    public String toBaseName(String text) {
        if (text == null) return null;
        load();
        String base = toBase.get(text.trim().toLowerCase(Locale.ROOT));
        return base != null ? base : text;
    }

    private synchronized void load() {
        long version = VERSION.get();
        if (cached != null && loadedVersion == version && System.currentTimeMillis() - loadedAt < TTL_MS) return;
        List<NamePair> pairs = new ArrayList<>();
        Map<String, String> back = new HashMap<>();
        for (Athlete a : athleteRepository.findByNameNoIsNotNull()) {
            String no = a.getNameNo().trim();
            if (no.isEmpty() || no.equals(a.getName())) continue;
            pairs.add(new NamePair(a.getName(), no));
            back.putIfAbsent(no.toLowerCase(Locale.ROOT), a.getName());
        }
        cached = Collections.unmodifiableList(pairs);
        toBase = back;
        loadedAt = System.currentTimeMillis();
        loadedVersion = version;
    }

    /** A Norwegian name as stored: trimmed, and null when blank or the same as the English name. */
    public static String cleanNorwegianName(String nameNo, String name) {
        if (nameNo == null) return null;
        String clean = nameNo.trim();
        if (clean.isEmpty() || (name != null && clean.equals(name.trim()))) return null;
        return clean;
    }

    /** Whether either of the subject's names contains the (already lower-cased) search term. */
    public static boolean nameContains(Athlete a, String lowerTerm) {
        return a.getName().toLowerCase().contains(lowerTerm)
                || (a.getNameNo() != null && a.getNameNo().toLowerCase().contains(lowerTerm));
    }

    /** Lower is a better match: an exact name first, then one starting with the term, then the rest. */
    public static int matchRank(Athlete a, String lowerTerm) {
        int rank = rankOf(a.getName(), lowerTerm);
        return a.getNameNo() == null ? rank : Math.min(rank, rankOf(a.getNameNo(), lowerTerm));
    }

    private static int rankOf(String name, String lowerTerm) {
        String lower = name.toLowerCase();
        if (lower.equals(lowerTerm)) return 0;
        if (lower.startsWith(lowerTerm)) return 1;
        return 2;
    }
}
