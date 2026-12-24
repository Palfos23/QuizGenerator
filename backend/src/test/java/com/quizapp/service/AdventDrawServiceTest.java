package com.quizapp.service;

import com.quizapp.model.AdventDay;
import com.quizapp.model.AdventDraw;
import com.quizapp.model.AdventEntry;
import com.quizapp.repository.AdventDayRepository;
import com.quizapp.repository.AdventDrawRepository;
import com.quizapp.repository.AdventEntryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.SimpleTransactionStatus;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

// The extra prize: one random participant, drawn once the last door has closed (by the real date) and never redrawn.
class AdventDrawServiceTest {

    private final AdventDrawRepository draws = mock(AdventDrawRepository.class);
    private final AdventDayRepository days = mock(AdventDayRepository.class);
    private final AdventEntryRepository entries = mock(AdventEntryRepository.class);
    private final PlatformTransactionManager tx = mock(PlatformTransactionManager.class);

    private AdventDrawService service(String isoInstant) {
        when(tx.getTransaction(any())).thenReturn(new SimpleTransactionStatus());
        AdventClock clock = new AdventClock(Clock.fixed(Instant.parse(isoInstant), ZoneOffset.UTC));
        return new AdventDrawService(draws, days, entries, clock, tx, new Random(7));
    }

    private void players(Long... userIds) {
        AdventDay day = mock(AdventDay.class);
        when(day.getId()).thenReturn(1L);
        when(days.findBySeasonYearOrderByDayNumberAsc(2026)).thenReturn(List.of(day));
        List<AdventEntry> list = java.util.Arrays.stream(userIds).map(id -> {
            AdventEntry e = mock(AdventEntry.class);
            when(e.getUserId()).thenReturn(id);
            return e;
        }).toList();
        when(entries.findByDayIdIn(any())).thenReturn(list);
        when(draws.saveAndFlush(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void nothingIsDrawnWhileTheLastDoorIsStillOpen() {
        players(1L, 2L, 3L);
        when(draws.findById(2026)).thenReturn(Optional.empty());
        assertThat(service("2026-12-24T20:00:00Z").winner(2026, Set::of)).isEmpty(); // 21:00 in Oslo on Christmas Eve
        verify(draws, never()).saveAndFlush(any());
    }

    @Test
    void onePlayerIsDrawnAmongEveryoneWhoAnsweredAndKept() {
        players(1L, 2L, 2L, 3L); // someone who answered two doors is in the draw once
        when(draws.findById(2026)).thenReturn(Optional.empty());
        AdventDraw drawn = service("2026-12-25T08:00:00Z").winner(2026, Set::of).orElseThrow();
        assertThat(drawn.getUserId()).isIn(1L, 2L, 3L);
        assertThat(drawn.getParticipants()).isEqualTo(3);
        verify(draws).saveAndFlush(any());

        when(draws.findById(2026)).thenReturn(Optional.of(drawn));
        assertThat(service("2026-12-26T08:00:00Z").winner(2026, Set::of)).contains(drawn);
        verify(draws, times(1)).saveAndFlush(any()); // never redrawn
    }

    @Test
    void noParticipantsMeansNoDraw() {
        players();
        when(draws.findById(2026)).thenReturn(Optional.empty());
        assertThat(service("2026-12-27T08:00:00Z").winner(2026, Set::of)).isEmpty();
        verify(draws, never()).saveAndFlush(any());
    }

    @Test
    void theTopThreeAreLeftOut() {
        players(1L, 2L, 3L, 4L);
        when(draws.findById(2026)).thenReturn(Optional.empty());
        AdventDraw drawn = service("2026-12-25T08:00:00Z").winner(2026, () -> Set.of(1L, 2L, 3L)).orElseThrow();
        assertThat(drawn.getUserId()).isEqualTo(4L);
        assertThat(drawn.getParticipants()).isEqualTo(1);
    }

    @Test
    void onlyThePodiumLeftMeansNoDraw() {
        players(1L, 2L);
        when(draws.findById(2026)).thenReturn(Optional.empty());
        assertThat(service("2026-12-25T08:00:00Z").winner(2026, () -> Set.of(1L, 2L))).isEmpty();
    }

    @Test
    void thePodiumIsEveryonePlacedFirstToThirdTiesIncluded() {
        assertThat(AdventService.podium(java.util.Map.of(1L, 500, 2L, 400, 3L, 400, 4L, 400, 5L, 300))).containsExactlyInAnyOrder(1L, 2L, 3L, 4L);
        assertThat(AdventService.podium(java.util.Map.of(1L, 500, 2L, 450, 3L, 300, 4L, 200))).containsExactlyInAnyOrder(1L, 2L, 3L);
        assertThat(AdventService.podium(java.util.Map.of(1L, 10))).containsExactly(1L);
        assertThat(AdventService.podium(java.util.Map.of())).isEmpty();
    }

    @Test
    void drawingAgainLeavesOutThePodiumAndEveryEarlierWinner() {
        players(1L, 2L, 3L, 4L, 5L);
        when(draws.save(any())).thenAnswer(inv -> inv.getArgument(0));
        AdventDraw current = new AdventDraw(2026, 4L, 2);
        when(draws.findById(2026)).thenReturn(Optional.of(current));
        AdventDrawService svc = service("2026-12-25T08:00:00Z");

        AdventDraw again = svc.redraw(2026, () -> Set.of(1L, 2L, 3L)).orElseThrow();
        assertThat(again.getUserId()).isEqualTo(5L);
        assertThat(again.getPreviousWinnerIds()).containsExactly(4L);
        assertThat(again.getParticipants()).isEqualTo(1);

        // nobody left: the podium, 4 and 5 are all out
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> svc.redraw(2026, () -> Set.of(1L, 2L, 3L)))
                .isInstanceOf(IllegalStateException.class);
        assertThat(current.getUserId()).isEqualTo(5L);
    }
}
