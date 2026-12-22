package com.quizapp.repository;

import com.quizapp.model.TensionQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface TensionQuestionRepository extends JpaRepository<TensionQuestion, Long> {

    boolean existsByAnswersSport(String answersSport);

    // For cascading a Subjects category rename - see GridCategoryService#update.
    @Modifying
    @Transactional
    @Query("UPDATE TensionQuestion q SET q.answersSport = :newName WHERE q.answersSport = :oldName")
    int renameAnswersSport(String oldName, String newName);

    List<TensionQuestion> findByMainCategoryIgnoreCase(String mainCategory);

    @Query("SELECT DISTINCT q.mainCategory FROM TensionQuestion q " +
           "WHERE q.mainCategory IS NOT NULL AND q.mainCategory <> '' ORDER BY q.mainCategory")
    List<String> findDistinctMainCategories();

    // In Norwegian only questions with their own Norwegian answer list are played (see TensionQuestion#safeAnswersNo).
    @Query("SELECT DISTINCT q.mainCategory FROM TensionQuestion q " +
           "WHERE q.mainCategory IS NOT NULL AND q.mainCategory <> '' " +
           "AND (q.sameInNorwegian = true OR EXISTS (SELECT a FROM TensionAnswerEntry a WHERE a.question = q AND a.lang = 'no')) " +
           "ORDER BY q.mainCategory")
    List<String> findDistinctMainCategoriesWithNorwegianAnswers();

    @Query("SELECT DISTINCT a.question.id FROM TensionAnswerEntry a WHERE a.lang = 'no'")
    List<Long> findIdsWithNorwegianAnswers();

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query("UPDATE TensionQuestion q SET q.sameInNorwegian = :value WHERE q.id IN :ids")
    int setSameInNorwegian(@org.springframework.data.repository.query.Param("ids") java.util.Collection<Long> ids,
                           @org.springframework.data.repository.query.Param("value") boolean value);

    @Query("SELECT q.id FROM TensionQuestion q WHERE q.sameInNorwegian = true")
    List<Long> findIdsSameInNorwegian();

    // ID-only queries for random selection - selecting just the ID column never
    // touches the answer collections, so this stays cheap regardless of how many
    // questions exist, unlike loading full entities just to pick a few at random.
    @Query("SELECT q.id FROM TensionQuestion q")
    List<Long> findAllIds();

    @Query("SELECT q.id FROM TensionQuestion q WHERE lower(q.mainCategory) = lower(:category)")
    List<Long> findIdsByMainCategoryIgnoreCase(String category);

    // For "all categories except these" - used when a game excludes a few
    // categories (e.g. no football) rather than narrowing to just one.
    @Query("SELECT q.id FROM TensionQuestion q WHERE q.mainCategory IS NULL OR lower(q.mainCategory) NOT IN :excludedLower")
    List<Long> findIdsByMainCategoryNotIn(List<String> excludedLower);

    // For the admin list specifically - counts are computed in the query itself,
    // so listing every question never has to load (or lazily trigger a query
    // for) any question's actual answer entries just to show how many there are.
    @Query("SELECT q.id as id, q.title as title, q.mainCategory as mainCategory, " +
           "q.answersCategory as answersCategory, q.source as source, " +
           "(SELECT COUNT(a) FROM TensionAnswerEntry a WHERE a.question = q AND a.tension = false AND a.lang IS NULL) as safeCount, " +
           "(SELECT COUNT(a) FROM TensionAnswerEntry a WHERE a.question = q AND a.tension = true AND a.lang IS NULL) as tensionCount, " +
           "(SELECT COUNT(a) FROM TensionAnswerEntry a WHERE a.question = q AND a.lang = 'no') as norwegianCount, " +
           "q.canExpire as canExpire, q.updatedAt as updatedAt, q.sameInNorwegian as sameInNorwegian " +
           "FROM TensionQuestion q")
    List<TensionQuestionSummaryProjection> findAllSummaries();
}
