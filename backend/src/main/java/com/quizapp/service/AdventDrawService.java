package com.quizapp.service;

import com.quizapp.model.AdventDay;
import com.quizapp.model.AdventDraw;
import com.quizapp.model.AdventEntry;
import com.quizapp.repository.AdventDayRepository;
import com.quizapp.repository.AdventDrawRepository;
import com.quizapp.repository.AdventEntryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.function.Supplier;

/**
 * The extra prize in the rules: "one random participant wins 1 Flax ticket". Everyone who sent in an answer to at least
 * one door that season takes part - except the top three, who have prizes already (ties for third included). The draw happens the first
 * time anyone looks after the last door has closed - by the real date, never a test date, so trying the calendar out
 * can't draw early - and is stored, so it is the same for everybody and never redrawn.
 */
@Service
public class AdventDrawService {

    private static final Logger log = LoggerFactory.getLogger(AdventDrawService.class);

    private final AdventDrawRepository draws;
    private final AdventDayRepository days;
    private final AdventEntryRepository entries;
    private final AdventClock clock;
    private final TransactionTemplate newTransaction;
    private final Random random;

    @org.springframework.beans.factory.annotation.Autowired
    public AdventDrawService(AdventDrawRepository draws, AdventDayRepository days, AdventEntryRepository entries,
                             AdventClock clock, PlatformTransactionManager transactions) {
        this(draws, days, entries, clock, transactions, new SecureRandom());
    }

    AdventDrawService(AdventDrawRepository draws, AdventDayRepository days, AdventEntryRepository entries,
                      AdventClock clock, PlatformTransactionManager transactions, Random random) {
        this.draws = draws;
        this.days = days;
        this.entries = entries;
        this.clock = clock;
        this.newTransaction = new TransactionTemplate(transactions);
        this.newTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        this.random = random;
    }

    /**
     * The season's winner - drawn now if the season is over and nobody has been drawn yet. Empty before that.
     * podium: the players left out (asked only when a draw is actually made).
     */
    public Optional<AdventDraw> winner(int year, Supplier<Set<Long>> podium) {
        Optional<AdventDraw> existing = draws.findById(year);
        if (existing.isPresent()) return existing;
        LocalDate realToday = clock.realToday();
        if (!realToday.isAfter(AdventService.doorDate(year, AdventService.DOORS))) return Optional.empty();

        List<Long> dayIds = days.findBySeasonYearOrderByDayNumberAsc(year).stream().map(AdventDay::getId).toList();
        Set<Long> left = podium.get();
        List<Long> players = dayIds.isEmpty() ? List.of()
                : entries.findByDayIdIn(dayIds).stream().map(AdventEntry::getUserId).distinct()
                        .filter(id -> !left.contains(id)).sorted().toList();
        if (players.isEmpty()) return Optional.empty();

        Long picked = players.get(random.nextInt(players.size()));
        try {
            // its own transaction: callers are read-only, and two first visitors at once must not both draw
            AdventDraw saved = newTransaction.execute(tx -> draws.saveAndFlush(new AdventDraw(year, picked, players.size())));
            log.info("Advent {}: drew user {} among {} participants", year, picked, players.size());
            return Optional.ofNullable(saved);
        } catch (DataIntegrityViolationException e) {
            return draws.findById(year); // someone else drew a moment ago - theirs stands
        }
    }
}
