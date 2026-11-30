package com.quizapp.repository;

import com.quizapp.model.DailyQuizSet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DailyQuizSetRepository extends JpaRepository<DailyQuizSet, Long> {
    Optional<DailyQuizSet> findByQuizDate(LocalDate quizDate);

    // Repeat-avoidance when generating a new day's set - see DailyQuizService.
    List<DailyQuizSet> findByQuizDateAfter(LocalDate cutoff);

    // Past days for the archive list, most recent first - only those still within the retention
    // window (strictly after `oldest`, strictly before today).
    List<DailyQuizSet> findByQuizDateAfterAndQuizDateBeforeOrderByQuizDateDesc(LocalDate oldest, LocalDate today);

    // For the retention cleanup job - every quiz that has reached the maximum age.
    List<DailyQuizSet> findByQuizDateLessThanEqual(LocalDate cutoff);

    // Which daily quiz (by date) each of these questions is in - a topical question is used once, so this is how the
    // queue knows which ones are spent. Rows of [question id, quiz date].
    @org.springframework.data.jpa.repository.Query("SELECT i, s.quizDate FROM DailyQuizSet s JOIN s.questionIds i WHERE i IN :ids")
    List<Object[]> findQuizDatesForQuestions(@org.springframework.data.repository.query.Param("ids") java.util.Collection<Long> ids);
}
