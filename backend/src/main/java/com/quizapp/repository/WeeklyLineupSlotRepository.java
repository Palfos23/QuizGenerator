package com.quizapp.repository;

import com.quizapp.model.WeeklyLineupSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Mirrors WeeklyGridSlotRepository, for Starting XI. */
public interface WeeklyLineupSlotRepository extends JpaRepository<WeeklyLineupSlot, Long> {

    Optional<WeeklyLineupSlot> findByWeekStartDate(LocalDate weekStartDate);

    List<WeeklyLineupSlot> findByWeekStartDateBetweenOrderByWeekStartDateAsc(LocalDate from, LocalDate to);

    // Played and current weeks, newest first - the archive, the solo board list and the standings read this.
    List<WeeklyLineupSlot> findByWeekStartDateLessThanEqualOrderByWeekStartDateDesc(LocalDate date);

    List<WeeklyLineupSlot> findByLineup_Id(Long lineupId);

    /** Just the ids and weeks of every slot - all the random pick needs to know how often/recently each board ran. */
    @Query("SELECT s.lineup.id as gridId, s.weekStartDate as weekStartDate FROM WeeklyLineupSlot s")
    List<WeeklyGridSlotRepository.SlotUse> findAllUses();
}
