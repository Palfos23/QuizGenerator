package com.quizapp.repository;

import com.quizapp.model.WeeklyGridSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface WeeklyGridSlotRepository extends JpaRepository<WeeklyGridSlot, Long> {

    Optional<WeeklyGridSlot> findByWeekStartDate(LocalDate weekStartDate);

    List<WeeklyGridSlot> findByWeekStartDateBetweenOrderByWeekStartDateAsc(LocalDate from, LocalDate to);

    // Played and current weeks, newest first - the archive, the standings and the attempt cleanup all read this.
    List<WeeklyGridSlot> findByWeekStartDateLessThanEqualOrderByWeekStartDateDesc(LocalDate date);

    List<WeeklyGridSlot> findByGrid_Id(Long gridId);

    /** Just the ids and weeks of every slot - all the random pick needs to know how often/recently each grid ran. */
    @Query("SELECT s.grid.id as gridId, s.weekStartDate as weekStartDate FROM WeeklyGridSlot s")
    List<SlotUse> findAllUses();

    // Shared with WeeklyLineupSlotRepository, where gridId is the Starting XI board's id.
    interface SlotUse {
        Long getGridId();
        LocalDate getWeekStartDate();
    }
}
