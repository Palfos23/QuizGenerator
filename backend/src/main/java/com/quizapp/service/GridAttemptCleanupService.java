package com.quizapp.service;

import com.quizapp.model.WeeklyGridSlot;
import com.quizapp.repository.GridAttemptRepository;
import com.quizapp.repository.WeeklyGridSlotRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;

@Service
public class GridAttemptCleanupService {

    private static final Logger log = LoggerFactory.getLogger(GridAttemptCleanupService.class);

    // Attempts are kept for the newest 12 grids to have run as Ukens grid (WeeklyGridSlot, newest week first): the
    // 1 + 9 a player sees on the weekly grid page (GridPlayService.findActive() + findArchive()), plus
    // two more so the weekly standings can still name the winners of the last
    // WeeklyBoardStandingsService.PAST_WEEKS = 10 weeks.
    private static final int VISIBLE_GRID_COUNT = 12;

    private final WeeklyGridSlotRepository slotRepository;
    private final GridAttemptRepository gridAttemptRepository;

    public GridAttemptCleanupService(WeeklyGridSlotRepository slotRepository, GridAttemptRepository gridAttemptRepository) {
        this.slotRepository = slotRepository;
        this.gridAttemptRepository = gridAttemptRepository;
    }

    // Runs once a day - this is a weeks-scale concern, not an hours-scale one,
    // unlike RoomCleanupService's stale online rooms. Deletes attempt/score
    // data (not the grid itself - Grid Battle still needs the grid content) for
    // any grid that's fallen outside the 10 most recent, regardless of whether
    // that grid's attempts were completed or still in progress when it aged out.
    @Scheduled(fixedRate = 24L * 60 * 60 * 1000)
    @Transactional
    public void cleanup() {
        LocalDate today = LocalDate.now();
        // Which grid ran which week lives in WeeklyGridSlot (grids have no date of their own). A grid can run
        // more than once, so this counts distinct grids, newest week first - one that ran long ago but is back
        // this week is kept.
        Set<Long> kept = new LinkedHashSet<>();
        Set<Long> agedOut = new LinkedHashSet<>();
        for (WeeklyGridSlot slot : slotRepository.findByWeekStartDateLessThanEqualOrderByWeekStartDateDesc(today)) {
            Long gridId = slot.getGrid().getId();
            if (kept.contains(gridId)) continue;
            if (kept.size() < VISIBLE_GRID_COUNT) kept.add(gridId);
            else agedOut.add(gridId);
        }
        // Lined up for an upcoming week, but people may already have played it (or an older run of it) - leave
        // those alone too rather than wipe a board someone is in the middle of.
        slotRepository.findByWeekStartDateBetweenOrderByWeekStartDateAsc(today.plusDays(1), today.plusYears(5))
                .forEach(slot -> agedOut.remove(slot.getGrid().getId()));
        agedOut.removeAll(kept);
        if (agedOut.isEmpty()) {
            return; // nothing has aged out of the visible window yet
        }

        int totalAttemptsRemoved = 0;
        for (Long gridId : agedOut) {
            int attemptCount = gridAttemptRepository.findByGrid_Id(gridId).size();
            if (attemptCount == 0) continue; // already cleared on a previous run
            gridAttemptRepository.deleteSolvedEntriesByGridId(gridId);
            gridAttemptRepository.deleteOvertimeEntriesByGridId(gridId);
            gridAttemptRepository.deleteByGridId(gridId);
            totalAttemptsRemoved += attemptCount;
        }

        if (totalAttemptsRemoved > 0) {
            log.info("Grid attempt cleanup: removed {} attempt(s) across {} grid(s) older than the visible window",
                    totalAttemptsRemoved, agedOut.size());
        }
    }
}
