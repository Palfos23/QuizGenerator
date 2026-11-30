package com.quizapp.service;

import com.quizapp.dto.DailyQuizPlayStateDto;
import com.quizapp.dto.DailyQuizQuestionStatDto;
import com.quizapp.dto.DailyQuizResultDto;
import com.quizapp.dto.DailyQuizScoreboardDto;
import com.quizapp.dto.DailyQuizScoreboardEntryDto;
import com.quizapp.dto.DailyQuizSetSummaryDto;
import com.quizapp.dto.DailyQuizSubmitRequest;
import com.quizapp.exception.ResourceNotFoundException;
import com.quizapp.model.*;
import com.quizapp.repository.AppUserRepository;
import com.quizapp.repository.DailyQuizAnswerRepository;
import com.quizapp.repository.DailyQuizAnswerRuleRepository;
import com.quizapp.repository.DailyQuizComplaintRepository;
import com.quizapp.repository.DailyQuizExclusionRepository;
import com.quizapp.repository.DailyQuizAttemptRepository;
import com.quizapp.repository.DailyQuizQuestionUseRepository;
import com.quizapp.repository.DailyQuizSetRepository;
import com.quizapp.repository.QuestionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

// A pub-quiz-style solo mode: 15 random questions a day, free-text answers.
// Unlike Grid/Lineup (admin hand-curates each board), the day's question set
// is generated automatically the first time anyone asks for it - no admin
// authoring step. See GridPlayService's identical lazy-create-on-first-request
// philosophy for findOrCreateAttempt/isActive, and its
// findActive/findArchive/getScoreboard for the list+leaderboard conventions
// this class mirrors. A set that has reached MAX_AGE_DAYS is deleted by
// deleteOldSets below, same @Scheduled pattern as RoomCleanupService.
//
// This feature used to be "Weekly Quiz" (one set per calendar week) before
// switching to a daily cadence - see DailyQuizSet's class comment for why the
// underlying tables/columns are still named "weekly_quiz_*"/"week_start_date"
// even though every Java/API-facing name here says "daily".
@Service
public class DailyQuizService {

    static final int QUESTIONS_PER_DAY = 15;
    private static final String LOGO_CATEGORY = "Logo";
    // 0-based, so index 9 is the 10th question.
    private static final int YEAR_QUESTION_INDEX = 9;
    // A quiz is gone once it is this many days old: a quiz from 7 days ago (or older) is deleted, so
    // today and the 6 days before it are what's left - 7 quizzes in all. Its heavy data (every
    // player's per-question answers) is deleted with it; only the compact per-player result
    // records survive (see DailyQuizResult), which is what the weekly winner is worked out from.
    private static final int MAX_AGE_DAYS = 7;
    // A question that has appeared in a daily quiz stays out of the next ones for this many days. Longer
    // than MAX_AGE_DAYS, so it can't come from the stored quizzes alone - see DailyQuizQuestionUse.
    static final int NO_REPEAT_DAYS = 30;
    // How long the "question was used" log is kept: comfortably past NO_REPEAT_DAYS, then it's just clutter.
    private static final int QUESTION_USE_RETENTION_DAYS = 90;

    private static final Logger log = LoggerFactory.getLogger(DailyQuizService.class);

    private static final int MAX_ANSWER_LENGTH = 1000; // matches the answer_text column
    private static final com.fasterxml.jackson.databind.ObjectMapper DRAFT_MAPPER = new com.fasterxml.jackson.databind.ObjectMapper();

    private final DailyQuizSetRepository setRepository;
    private final DailyQuizAttemptRepository attemptRepository;
    private final DailyQuizAnswerRepository answerRepository;
    private final QuestionRepository questionRepository;
    private final AppUserRepository appUserRepository;
    private final AdminNotificationService adminNotificationService;
    private final DailyQuizResultService resultService;
    private final ExpertConfig expertConfig;
    private final DailyQuizQuestionUseRepository questionUseRepository;
    private final DailyQuizAnswerRuleRepository answerRuleRepository;
    private final DailyQuizComplaintRepository complaintRepository;
    private final DailyQuizExclusionRepository exclusionRepository;
    private final TopicalQuestionService topicalQuestionService;

    public DailyQuizService(DailyQuizSetRepository setRepository,
                             DailyQuizAttemptRepository attemptRepository,
                             DailyQuizAnswerRepository answerRepository,
                             QuestionRepository questionRepository,
                             AppUserRepository appUserRepository,
                             AdminNotificationService adminNotificationService,
                             DailyQuizResultService resultService,
                             ExpertConfig expertConfig,
                             DailyQuizQuestionUseRepository questionUseRepository,
                             DailyQuizAnswerRuleRepository answerRuleRepository,
                             DailyQuizComplaintRepository complaintRepository,
                             DailyQuizExclusionRepository exclusionRepository,
                             TopicalQuestionService topicalQuestionService) {
        this.setRepository = setRepository;
        this.attemptRepository = attemptRepository;
        this.answerRepository = answerRepository;
        this.questionRepository = questionRepository;
        this.appUserRepository = appUserRepository;
        this.adminNotificationService = adminNotificationService;
        this.resultService = resultService;
        this.expertConfig = expertConfig;
        this.questionUseRepository = questionUseRepository;
        this.answerRuleRepository = answerRuleRepository;
        this.complaintRepository = complaintRepository;
        this.exclusionRepository = exclusionRepository;
        this.topicalQuestionService = topicalQuestionService;
    }

    @Transactional
    public DailyQuizSet getOrCreateCurrentSet() {
        LocalDate today = LocalDate.now();
        return setRepository.findByQuizDate(today).orElseGet(() -> generateSet(today));
    }

    // Package-private (not private) so DailyQuizServiceTest can exercise
    // generation for an arbitrary day directly - calling it through
    // getOrCreateCurrentSet() would only ever hit "today", which every other
    // test in the class has already raced to create first. Needs its own
    // @Transactional for that direct-call path too (getQuestionIds() on the
    // "recently used" sets below is a lazy collection).
    @Transactional
    DailyQuizSet generateSet(LocalDate quizDate) {
        // Norwegian-only for now - revisit if a multi-language daily quiz is
        // ever wanted.
        // An admin can have ruled out some types for this day (see DailyQuizPreviewService) - those questions
        // are not candidates at all.
        List<DailyQuizExclusion> exclusions = exclusionRepository.findByQuizDate(quizDate);
        List<Question> candidates = new ArrayList<>(exclusions.isEmpty()
                ? questionRepository.findByLanguage(Language.NO)
                : questionRepository.findByLanguageWithLabels(Language.NO));
        candidates.removeIf(q -> exclusions.stream().anyMatch(e -> e.matches(q)));
        // Topical questions never come in at random - only from their queue, below.
        candidates.removeIf(Question::isTopical);

        Map<Long, LocalDate> lastUsed = lastUsedBefore(quizDate, null);
        Set<Long> recentlyUsed = lastUsed.keySet();

        // The quiz has two fixed "feature" slots, each filled by exactly ONE question from its own
        // category - never more, never fewer - with every other question drawn from outside both:
        //   position 1  : a Logo question (with a photo - the text alone is just "which airline?")
        //   position 10 : a Year question (several events from one year; answered with that year)
        Question logoQuestion = pickFeatureQuestion(candidates, lastUsed, DailyQuizService::isLogoQuestionWithPhoto);
        Question yearQuestion = pickFeatureQuestion(candidates, lastUsed, DailyQuizService::isYearQuestionWithYearAnswer);

        List<Question> others = candidates.stream()
                .filter(q -> !isLogoCategory(q) && !DailyQuizScoring.isYearQuestion(q))
                .collect(Collectors.toList());
        // Never-seen-lately questions first, in random order; only if there aren't enough of those does the
        // quiz dip into the 30-day window, taking the ones used longest ago (a repeat beats a short quiz).
        List<Question> fresh = others.stream().filter(q -> !recentlyUsed.contains(q.getId())).collect(Collectors.toList());
        Collections.shuffle(fresh);
        List<Question> stale = others.stream().filter(q -> recentlyUsed.contains(q.getId()))
                .sorted(Comparator.comparing((Question q) -> lastUsed.get(q.getId())))
                .collect(Collectors.toList());
        others = new ArrayList<>(fresh);
        others.addAll(stale);

        int featureCount = (logoQuestion != null ? 1 : 0) + (yearQuestion != null ? 1 : 0);
        // Waiting topical ("Aktuelt") questions go in first - the oldest few, in ordinary slots, unless the admin has
        // ruled out their type for the day - mixed in among the rest at random places.
        List<Question> topical = topicalQuestionService.queueFor(quizDate).stream()
                .filter(q -> !isLogoCategory(q) && !DailyQuizScoring.isYearQuestion(q))
                .filter(q -> exclusions.stream().noneMatch(e -> e.matches(q)))
                .limit(TopicalQuestionService.TOPICAL_PER_DAY)
                .collect(Collectors.toList());
        List<Question> ordinary = new ArrayList<>(topical);
        others.stream().limit(Math.max(0, QUESTIONS_PER_DAY - featureCount - topical.size())).forEach(ordinary::add);
        Collections.shuffle(ordinary);
        List<Long> questionIds = new ArrayList<>();
        if (logoQuestion != null) {
            questionIds.add(logoQuestion.getId());
        }
        ordinary.stream().map(Question::getId).forEach(questionIds::add);
        if (yearQuestion != null) {
            // Slot 10 (index 9) - or the end, if there somehow aren't enough questions to reach it.
            questionIds.add(Math.min(YEAR_QUESTION_INDEX, questionIds.size()), yearQuestion.getId());
        }

        DailyQuizSet set = new DailyQuizSet();
        set.setQuizDate(quizDate);
        set.setQuestionIds(questionIds);
        DailyQuizSet saved = setRepository.save(set);
        // Remember what was used, for the no-repeat window - the quiz itself is deleted after 7 days.
        questionUseRepository.deleteAll(questionUseRepository.findByQuizDate(quizDate));
        questionUseRepository.saveAll(questionIds.stream().map(id -> new DailyQuizQuestionUse(id, quizDate)).collect(Collectors.toList()));
        return saved;
    }

    // When each question last appeared: from the durable log (covers the whole no-repeat window) plus the
    // quizzes still in storage (which also covers days from before the log existed). `ignoreSetDate` leaves
    // out one day's own quiz - used when re-drawing questions for a day that already has a quiz.
    Map<Long, LocalDate> lastUsedBefore(LocalDate quizDate, LocalDate ignoreSetDate) {
        Map<Long, LocalDate> lastUsed = new HashMap<>();
        LocalDate windowStart = quizDate.minusDays(NO_REPEAT_DAYS);
        questionUseRepository.findByQuizDateAfterAndQuizDateLessThanEqual(windowStart, quizDate).stream()
                .filter(u -> !u.getQuizDate().equals(ignoreSetDate))
                .forEach(u -> lastUsed.merge(u.getQuestionId(), u.getQuizDate(), (a, b) -> a.isAfter(b) ? a : b));
        setRepository.findByQuizDateAfter(quizDate.minusDays(MAX_AGE_DAYS)).stream()
                .filter(st -> !st.getQuizDate().equals(ignoreSetDate))
                .forEach(st -> st.getQuestionIds().forEach(id -> lastUsed.merge(id, st.getQuizDate(), (a, b) -> a.isAfter(b) ? a : b)));
        return lastUsed;
    }

    // A random question matching `eligible` that hasn't been used within the no-repeat window. If every
    // eligible one HAS been used (the logo/year pools are small), the one used longest ago is taken - a
    // repeat beats a quiz with that slot missing. Null only if nothing eligible exists at all.
    private static Question pickFeatureQuestion(List<Question> candidates, Map<Long, LocalDate> lastUsed,
                                                java.util.function.Predicate<Question> eligible) {
        List<Question> pool = candidates.stream().filter(eligible).collect(Collectors.toList());
        List<Question> fresh = pool.stream().filter(q -> !lastUsed.containsKey(q.getId())).collect(Collectors.toList());
        if (!fresh.isEmpty()) {
            return fresh.get(new Random().nextInt(fresh.size()));
        }
        return pool.stream().min(Comparator.comparing((Question q) -> lastUsed.get(q.getId()))).orElse(null);
    }

    // A Year question needs a stored answer that actually contains a year - otherwise it couldn't be
    // scored, so it's not eligible to be the daily one (it's still kept out of the ordinary slots).
    static boolean isYearQuestionWithYearAnswer(Question q) {
        return DailyQuizScoring.isYearQuestion(q) && DailyQuizScoring.parseYear(q.getAnswer()) != null;
    }

    static boolean isLogoCategory(Question q) {
        return q.getCategory() != null && LOGO_CATEGORY.equalsIgnoreCase(q.getCategory().trim());
    }

    static boolean isLogoQuestionWithPhoto(Question q) {
        return isLogoCategory(q) && q.getPhotoUrl() != null && !q.getPhotoUrl().isBlank();
    }

    /** The newest quiz date that's already too old to keep: a quiz from this day (or earlier) is expired. */
    static LocalDate expiryCutoff() {
        return LocalDate.now().minusDays(MAX_AGE_DAYS);
    }

    // How far ahead a quiz can exist before its day: only an admin previewing tomorrow's creates one early, so
    // a week is generous. (Anything further out isn't something the app makes - it's only ever test data.)
    private static final int EARLY_QUIZ_HORIZON_DAYS = 7;

    /** True for a quiz that has been created ahead of its day (see DailyQuizPreviewService) and so can't be opened yet. */
    public static boolean isNotYetOpen(LocalDate quizDate) {
        LocalDate today = LocalDate.now();
        return quizDate.isAfter(today) && !quizDate.isAfter(today.plusDays(EARLY_QUIZ_HORIZON_DAYS));
    }

    /** True once a quiz is MAX_AGE_DAYS old - it's hidden from everyone from that moment, even before the cleanup job below gets round to deleting it. */
    public static boolean isExpired(LocalDate quizDate) {
        return !quizDate.isAfter(expiryCutoff());
    }

    // Runs hourly, same cadence as RoomCleanupService - deletes every quiz that has reached
    // MAX_AGE_DAYS (with its attempts and answers), and prunes the compact result records that are
    // much older still. The result records are NOT deleted with the quiz: they're what the weekly
    // winner is calculated from, and a week's first day is exactly this old when the week ends.
    @Scheduled(fixedRate = 60 * 60 * 1000)
    @Transactional
    public void deleteOldSets() {
        resultService.pruneOld(LocalDate.now());
        questionUseRepository.deleteByQuizDateBefore(LocalDate.now().minusDays(QUESTION_USE_RETENTION_DAYS));
        exclusionRepository.deleteByQuizDateBefore(LocalDate.now().minusDays(1));

        List<DailyQuizSet> stale = setRepository.findByQuizDateLessThanEqual(expiryCutoff());
        if (stale.isEmpty()) {
            return;
        }
        List<Long> setIds = stale.stream().map(DailyQuizSet::getId).collect(Collectors.toList());
        List<DailyQuizAttempt> attempts = attemptRepository.findBySet_IdIn(setIds);
        List<Long> attemptIds = attempts.stream().map(DailyQuizAttempt::getId).collect(Collectors.toList());

        // Children before parents: answers -> attempts -> sets.
        if (!attemptIds.isEmpty()) {
            complaintRepository.deleteByAnswer_Attempt_IdIn(attemptIds); // they reference the answers
            answerRepository.deleteByAttempt_IdIn(attemptIds);
        }
        attemptRepository.deleteAll(attempts);
        setRepository.deleteAll(stale);
        log.info("Daily quiz cleanup: removed {} quiz(zes) that reached {} days old", stale.size(), MAX_AGE_DAYS);
    }

    // Always exactly one entry (today's set, lazily created) - unlike Grid,
    // where several different boards can be active at once, Daily Quiz only
    // ever has one set per day. Still returned as a list so the list-page
    // frontend can treat it the same way as Grid's active/archive split.
    @Transactional
    public List<DailyQuizSetSummaryDto> findActive(String userEmail) {
        DailyQuizSet current = getOrCreateCurrentSet();
        return toSummaries(List.of(current), userEmail);
    }

    @Transactional(readOnly = true)
    public List<DailyQuizSetSummaryDto> findArchive(String userEmail) {
        // Bounded below as well as above: a quiz that's reached MAX_AGE_DAYS must disappear at once,
        // not whenever the hourly cleanup next runs.
        List<DailyQuizSet> pastSets = setRepository.findByQuizDateAfterAndQuizDateBeforeOrderByQuizDateDesc(
                expiryCutoff(), LocalDate.now());
        return toSummaries(pastSets, userEmail);
    }

    private List<DailyQuizSetSummaryDto> toSummaries(List<DailyQuizSet> sets, String userEmail) {
        List<Long> setIds = sets.stream().map(DailyQuizSet::getId).collect(Collectors.toList());
        Map<Long, DailyQuizAttempt> attemptBySetId = setIds.isEmpty()
                ? Map.of()
                : attemptRepository.findBySet_IdInAndUser_Email(setIds, userEmail).stream()
                        .collect(Collectors.toMap(a -> a.getSet().getId(), a -> a));

        // One lookup for every question across all these sets, to work out each set's max score
        // (a Year question is worth 2, so "number of questions" is no longer the max).
        List<Long> allQuestionIds = sets.stream().flatMap(set -> set.getQuestionIds().stream()).distinct().collect(Collectors.toList());
        Map<Long, Question> questionsById = allQuestionIds.isEmpty()
                ? Map.of()
                : questionRepository.findAllById(allQuestionIds).stream().collect(Collectors.toMap(Question::getId, q -> q));

        return sets.stream().map(set -> {
            DailyQuizAttempt attempt = attemptBySetId.get(set.getId());
            String status = attempt == null ? "NOT_STARTED" : attempt.getStatus().name();
            Integer score = attempt != null && attempt.getStatus() == DailyQuizAttemptStatus.GRADED ? attempt.getScore() : null;
            int maxScore = set.getQuestionIds().stream()
                    .map(questionsById::get)
                    .filter(java.util.Objects::nonNull)
                    .mapToInt(DailyQuizScoring::maxPoints)
                    .sum();
            return new DailyQuizSetSummaryDto(set.getId(), set.getQuizDate(), set.getQuestionIds().size(), maxScore, status, score);
        }).collect(Collectors.toList());
    }

    @Transactional
    public DailyQuizPlayStateDto getPlayState(Long setId, String userEmail) {
        DailyQuizSet set = requireSet(setId);
        DailyQuizAttempt attempt = findOrCreateAttempt(set, userEmail);
        // Opening a quiz whose result is ready is seeing it - no need to also pop up about it.
        if (attempt.isReviewResultUnseen() && attempt.getStatus() == DailyQuizAttemptStatus.GRADED) {
            attempt.setReviewResultUnseen(false);
            attemptRepository.save(attempt);
        }
        return toPlayStateDto(set, attempt);
    }

    // Results an admin has finished reviewing that this player hasn't looked at yet (newest first).
    // Quizzes that have since expired are left out - there's nothing to open any more.
    @Transactional(readOnly = true)
    public List<com.quizapp.dto.DailyQuizReviewNotificationDto> getReviewNotifications(String userEmail) {
        return attemptRepository.findByUser_EmailAndReviewResultUnseenTrue(userEmail).stream()
                .filter(a -> a.getStatus() == DailyQuizAttemptStatus.GRADED)
                .filter(a -> !isExpired(a.getSet().getQuizDate()))
                .sorted((a, b) -> b.getSet().getQuizDate().compareTo(a.getSet().getQuizDate()))
                .map(a -> {
                    int maxScore = answerRepository.findByAttempt_IdOrderByIdAsc(a.getId()).stream()
                            .mapToInt(ans -> DailyQuizScoring.maxPoints(ans.getQuestion())).sum();
                    return new com.quizapp.dto.DailyQuizReviewNotificationDto(a.getSet().getId(), a.getSet().getQuizDate(), a.getScore(), maxScore);
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public void dismissReviewNotification(Long setId, String userEmail) {
        attemptRepository.findBySet_IdAndUser_Email(setId, userEmail).ifPresent(a -> {
            if (a.isReviewResultUnseen()) {
                a.setReviewResultUnseen(false);
                attemptRepository.save(a);
            }
        });
    }

    private DailyQuizSet requireSet(Long setId) {
        return setRepository.findById(setId)
                .filter(set -> !isExpired(set.getQuizDate())) // expired = gone, even if the cleanup job hasn't deleted it yet
                .filter(set -> !isNotYetOpen(set.getQuizDate())) // tomorrow's quiz may exist already (admin preview) - but isn't playable, or even visible, until its day
                .orElseThrow(() -> new ResourceNotFoundException("Fant ikke daglig quiz med id " + setId));
    }

    private DailyQuizPlayStateDto toPlayStateDto(DailyQuizSet set, DailyQuizAttempt attempt) {
        DailyQuizPlayStateDto dto = new DailyQuizPlayStateDto();
        dto.setSetId(set.getId());
        dto.setQuizDate(set.getQuizDate());
        dto.setAttemptStatus(attempt.getStatus().name());

        if (attempt.getStatus() == DailyQuizAttemptStatus.IN_PROGRESS) {
            dto.setQuestions(questionDtos(set));
            dto.setDraftAnswers(readDraft(attempt));
        } else {
            // SUBMITTED or GRADED - your own answers are always visible, even
            // while some are still "Under review" (score itself stays hidden
            // until nothing is left pending - see buildAnswersView).
            dto.setResult(buildAnswersView(attempt));
        }
        return dto;
    }

    // The questions of a set, in order, as a player sees them - never with the answer.
    private List<DailyQuizPlayStateDto.QuestionDto> questionDtos(DailyQuizSet set) {
        List<Question> questions = questionRepository.findAllById(set.getQuestionIds());
        Map<Long, Question> byId = questions.stream().collect(Collectors.toMap(Question::getId, q -> q));
        List<DailyQuizPlayStateDto.QuestionDto> questionDtos = new ArrayList<>();
        for (int i = 0; i < set.getQuestionIds().size(); i++) {
            Question q = byId.get(set.getQuestionIds().get(i));
            if (q != null) {
                questionDtos.add(new DailyQuizPlayStateDto.QuestionDto(i + 1, q.getId(), q.getQuestionText(), q.getPhotoUrl(), DailyQuizScoring.isScoredAsYear(q)));
            }
        }
        return questionDtos;
    }

    /**
     * Today's questions for a visitor who hasn't signed in: the questions and nothing else. No attempt is
     * created and nothing is graded - answers are only ever checked through submitAnswers, which needs an
     * account, so the correct answers stay as protected as they are for a signed-in player.
     */
    @Transactional
    public DailyQuizPlayStateDto getTodayForVisitor() {
        DailyQuizSet set = getOrCreateCurrentSet();
        DailyQuizPlayStateDto dto = new DailyQuizPlayStateDto();
        dto.setSetId(set.getId());
        dto.setQuizDate(set.getQuizDate());
        dto.setAttemptStatus(DailyQuizAttemptStatus.IN_PROGRESS.name());
        dto.setQuestions(questionDtos(set));
        dto.setDraftAnswers(Map.of());
        return dto;
    }

    // Fewer answers than this and a percentage would be noise (one player = 0% or 100%), so none is shown.
    static final int MIN_ANSWERS_FOR_STATS = 3;

    /**
     * How each question of a day went for the players: the share of the available points they earned.
     * The expert is left out (they're the benchmark, not a player), as are answers still waiting for an
     * admin, and a question with fewer than MIN_ANSWERS_FOR_STATS answers gets no entry. Worked out live
     * from the day's answers - they are deleted with the quiz after 7 days, which is as long as it's shown.
     */
    @Transactional(readOnly = true)
    public Map<Long, DailyQuizQuestionStatDto> questionStats(Long setId) {
        List<Long> attemptIds = attemptRepository.findBySet_Id(setId).stream()
                .filter(a -> a.getStatus() != DailyQuizAttemptStatus.IN_PROGRESS)
                .filter(a -> !expertConfig.isExpert(a.getUser().getId()))
                .map(DailyQuizAttempt::getId)
                .collect(Collectors.toList());
        if (attemptIds.isEmpty()) return Map.of();

        Map<Long, List<DailyQuizAnswer>> byQuestion = answerRepository.findByAttempt_IdIn(attemptIds).stream()
                .filter(a -> a.getVerdict() != DailyQuizAnswerVerdict.PENDING)
                .collect(Collectors.groupingBy(a -> a.getQuestion().getId()));

        Map<Long, DailyQuizQuestionStatDto> out = new java.util.HashMap<>();
        byQuestion.forEach((questionId, answers) -> {
            if (answers.size() < MIN_ANSWERS_FOR_STATS) return;
            // A wrong answer earns 0 whatever its stored points are (the field only says what CORRECT is worth).
            long earned = answers.stream().filter(a -> a.getVerdict() == DailyQuizAnswerVerdict.CORRECT).mapToLong(DailyQuizAnswer::getPoints).sum();
            long available = answers.stream().mapToLong(a -> DailyQuizScoring.maxPoints(a.getQuestion())).sum();
            int percent = available == 0 ? 0 : (int) Math.round(100.0 * earned / available);
            out.put(questionId, new DailyQuizQuestionStatDto(questionId, Math.min(100, percent), answers.size()));
        });
        return out;
    }

    // What a player sees after submitting. Until EVERY answer has been decided (status GRADED) they only
    // get their own answers back: no verdicts, no correct answers, no points, no per-question percentages.
    // Otherwise someone waiting on a review could read the correct answers (and pass them on to players
    // who haven't played yet), or work the pending ones out by elimination. Withheld here on the server -
    // not just hidden by the page - and every row reads PENDING in that state.
    private DailyQuizResultDto buildAnswersView(DailyQuizAttempt attempt) {
        boolean graded = attempt.getStatus() == DailyQuizAttemptStatus.GRADED;
        Map<Long, DailyQuizQuestionStatDto> stats = graded ? questionStats(attempt.getSet().getId()) : Map.of();
        List<DailyQuizAnswer> answers = answerRepository.findByAttempt_IdOrderByIdAsc(attempt.getId());
        DailyQuizResultDto result = new DailyQuizResultDto();
        result.setScore(graded ? attempt.getScore() : null);
        // How many answers still wait for an admin - the real count, not "all of them".
        result.setPendingCount((int) answers.stream().filter(a -> a.getVerdict() == DailyQuizAnswerVerdict.PENDING).count());
        // Not simply "number of answers": the Year question is worth up to 2.
        result.setMaxScore(answers.stream().mapToInt(a -> DailyQuizScoring.maxPoints(a.getQuestion())).sum());
        Map<Long, DailyQuizComplaint> complaints = graded
                ? complaintRepository.findByAnswer_Attempt_Id(attempt.getId()).stream().collect(Collectors.toMap(c -> c.getAnswer().getId(), c -> c))
                : Map.of();
        int complaintsLeft = graded ? Math.max(0, DailyQuizComplaintService.MAX_COMPLAINTS_PER_ATTEMPT - complaints.size()) : 0;
        result.setComplaintsLeft(complaintsLeft);
        List<DailyQuizResultDto.AnswerResultDto> rows = new ArrayList<>();
        for (int i = 0; i < answers.size(); i++) {
            DailyQuizAnswer a = answers.get(i);
            boolean hidden = !graded; // the whole attempt is still under review
            Integer pointsAwarded = hidden ? null : (a.getVerdict() == DailyQuizAnswerVerdict.CORRECT ? a.getPoints() : 0);
            DailyQuizResultDto.AnswerResultDto row = new DailyQuizResultDto.AnswerResultDto(
                    i + 1, a.getQuestion().getQuestionText(), a.getAnswerText(),
                    hidden ? null : a.getQuestion().getAnswer(),
                    hidden ? DailyQuizAnswerVerdict.PENDING.name() : a.getVerdict().name(),
                    a.getQuestion().getPhotoUrl(),
                    DailyQuizScoring.isScoredAsYear(a.getQuestion()), pointsAwarded);
            DailyQuizQuestionStatDto stat = stats.get(a.getQuestion().getId());
            if (stat != null) {
                row.setPercentCorrect(stat.getPercentCorrect());
                row.setPlayersCounted(stat.getPlayers());
            }
            if (graded) {
                row.setAnswerId(a.getId());
                DailyQuizComplaint complaint = complaints.get(a.getId());
                if (complaint != null) {
                    row.setComplaintStatus(complaint.getStatus().name());
                    row.setComplaintNote(complaint.getAdminNote());
                }
                row.setCanComplain(complaint == null && complaintsLeft > 0 && DailyQuizComplaintService.isComplainable(a));
            }
            rows.add(row);
        }
        result.setAnswers(rows);
        if (graded && !expertConfig.isExpert(attempt.getUser().getId())) {
            result.setExpert(expertScoreFor(attempt.getSet().getId()));
        }
        return result;
    }

    // The expert's finished score for a day (their name, points and the most points available), or null if
    // there is no expert or they haven't been graded for it.
    private DailyQuizScoreboardDto.ExpertScore expertScoreFor(Long setId) {
        return attemptRepository.findBySet_Id(setId).stream()
                .filter(a -> a.getStatus() == DailyQuizAttemptStatus.GRADED && expertConfig.isExpert(a.getUser().getId()))
                .findFirst()
                .map(a -> new DailyQuizScoreboardDto.ExpertScore(a.getScore(),
                        answerRepository.findByAttempt_IdOrderByIdAsc(a.getId()).stream()
                                .mapToInt(ans -> DailyQuizScoring.maxPoints(ans.getQuestion())).sum()))
                .orElse(null);
    }

    @Transactional
    public DailyQuizPlayStateDto submitAnswers(Long setId, String userEmail, DailyQuizSubmitRequest request) {
        DailyQuizSet set = requireSet(setId);
        DailyQuizAttempt attempt = findOrCreateAttempt(set, userEmail);
        if (attempt.getStatus() != DailyQuizAttemptStatus.IN_PROGRESS) {
            throw new IllegalStateException("Du har allerede sendt inn denne quizen.");
        }

        List<Question> questions = questionRepository.findAllById(set.getQuestionIds());
        Map<Long, Question> byId = questions.stream().collect(Collectors.toMap(Question::getId, q -> q));
        Map<Long, String> submittedByQuestionId = (request.getAnswers() == null ? List.<DailyQuizSubmitRequest.AnswerSubmission>of() : request.getAnswers())
                .stream()
                .collect(Collectors.toMap(DailyQuizSubmitRequest.AnswerSubmission::getQuestionId,
                        a -> a.getAnswerText() == null ? "" : a.getAnswerText(), (a, b) -> a));

        // answers the admin has asked to remember: question id -> normalised answer -> right or wrong
        Map<Long, Map<String, Boolean>> rules = new java.util.HashMap<>();
        answerRuleRepository.findByQuestionIdIn(set.getQuestionIds()).forEach(r ->
                rules.computeIfAbsent(r.getQuestionId(), k -> new java.util.HashMap<>()).put(r.getNormalizedText(), r.isCorrect()));

        int pendingCount = 0;
        for (Long questionId : set.getQuestionIds()) {
            Question question = byId.get(questionId);
            if (question == null) continue; // question deleted since the set was generated - skip rather than fail the whole submission
            String raw = submittedByQuestionId.getOrDefault(questionId, "");
            String trimmed = raw.trim();

            DailyQuizAnswer answer = new DailyQuizAnswer();
            answer.setAttempt(attempt);
            answer.setQuestion(question);
            answer.setAnswerText(trimmed);
            if (trimmed.isEmpty()) {
                answer.setVerdict(DailyQuizAnswerVerdict.INCORRECT);
                answer.setPoints(0);
            } else if (DailyQuizScoring.isScoredAsYear(question)) {
                // Graded by how close the year is (2 / 1 / 0) - purely arithmetic, so it never
                // goes to an admin and never sits in PENDING.
                int points = DailyQuizScoring.yearPoints(trimmed, question.getAnswer());
                answer.setVerdict(points > 0 ? DailyQuizAnswerVerdict.CORRECT : DailyQuizAnswerVerdict.INCORRECT);
                answer.setPoints(points);
            } else if (trimmed.equalsIgnoreCase(question.getAnswer().trim())) {
                answer.setVerdict(DailyQuizAnswerVerdict.CORRECT);
                answer.setDecidedBy(DailyQuizDecisionSource.EXACT);
            } else if (AnswerText.normalize(trimmed).equals(AnswerText.normalize(question.getAnswer())) && !AnswerText.normalize(trimmed).isEmpty()) {
                // "alesund" for "Ålesund", "oslo." for "Oslo": the same answer, only written differently
                answer.setVerdict(DailyQuizAnswerVerdict.CORRECT);
                answer.setDecidedBy(DailyQuizDecisionSource.NORMALIZED);
            } else if (rules.getOrDefault(questionId, Map.of()).containsKey(AnswerText.key(trimmed))) {
                // somebody has already decided exactly this answer to this question
                boolean correct = rules.get(questionId).get(AnswerText.key(trimmed));
                answer.setVerdict(correct ? DailyQuizAnswerVerdict.CORRECT : DailyQuizAnswerVerdict.INCORRECT);
                answer.setDecidedBy(DailyQuizDecisionSource.RULE);
            } else {
                answer.setVerdict(DailyQuizAnswerVerdict.PENDING);
                pendingCount++;
            }
            answerRepository.save(answer);
        }

        attempt.setSubmittedAt(java.time.Instant.now());
        attempt.setDraftAnswers(null);
        if (pendingCount > 0) {
            attempt.setStatus(DailyQuizAttemptStatus.SUBMITTED);
            adminNotificationService.notifyAdmin(
                    "Dagens quiz trenger gjennomgang",
                    attempt.getUser().getName() + " har levert dagens quiz - "
                            + pendingCount + " svar" + "" + " til gjennomgang.",
                    "/admin/daily-quiz-review");
        } else {
            gradeAttempt(attempt);
        }
        attemptRepository.save(attempt);

        return getPlayState(setId, userEmail);
    }

    // "Save for later": keeps what the player has typed so far, server-side so it follows them to
    // another device. Nothing is graded and nothing reaches the admin queue - that only happens on
    // submit. Only answers to this quiz's own questions are kept, and blanks are dropped.
    @Transactional
    public void saveDraft(Long setId, String userEmail, DailyQuizSubmitRequest request) {
        DailyQuizSet set = requireSet(setId);
        DailyQuizAttempt attempt = findOrCreateAttempt(set, userEmail);
        if (attempt.getStatus() != DailyQuizAttemptStatus.IN_PROGRESS) {
            throw new IllegalStateException("Du har allerede sendt inn denne quizen.");
        }
        Set<Long> allowed = Set.copyOf(set.getQuestionIds());
        Map<Long, String> draft = new LinkedHashMap<>();
        if (request.getAnswers() != null) {
            for (DailyQuizSubmitRequest.AnswerSubmission a : request.getAnswers()) {
                if (a.getQuestionId() == null || !allowed.contains(a.getQuestionId()) || a.getAnswerText() == null) continue;
                String text = a.getAnswerText().strip();
                if (text.isEmpty()) continue;
                draft.put(a.getQuestionId(), text.length() > MAX_ANSWER_LENGTH ? text.substring(0, MAX_ANSWER_LENGTH) : text);
            }
        }
        try {
            attempt.setDraftAnswers(draft.isEmpty() ? null : DRAFT_MAPPER.writeValueAsString(draft));
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            throw new IllegalStateException("Kunne ikke lagre svarene dine.", e);
        }
        attemptRepository.save(attempt);
    }

    private Map<Long, String> readDraft(DailyQuizAttempt attempt) {
        if (attempt.getDraftAnswers() == null || attempt.getDraftAnswers().isBlank()) return Map.of();
        try {
            return DRAFT_MAPPER.readValue(attempt.getDraftAnswers(), new com.fasterxml.jackson.core.type.TypeReference<LinkedHashMap<Long, String>>() {});
        } catch (java.io.IOException e) {
            log.warn("Unreadable daily quiz draft on attempt {} - ignoring it", attempt.getId(), e);
            return Map.of();
        }
    }

    // Called both right after submit (when nothing needs review) and by
    // DailyQuizReviewService.resolve (once the last pending answer for this
    // attempt is resolved).
    void gradeAttempt(DailyQuizAttempt attempt) {
        // Sum of points, not a head-count: a CORRECT Year answer can be worth 2.
        long score = answerRepository.sumPointsByAttemptAndVerdict(attempt.getId(), DailyQuizAnswerVerdict.CORRECT);
        attempt.setScore((int) score);
        attempt.setStatus(DailyQuizAttemptStatus.GRADED);
        // Also keep the compact record the weekly standings use - it outlives this quiz.
        resultService.record(attempt);
    }

    @Transactional
    public void setLeaderboardPreference(Long setId, String userEmail, boolean includeOnLeaderboard) {
        DailyQuizAttempt attempt = attemptRepository.findBySet_IdAndUser_Email(setId, userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Fant ikke forsøk for denne daglige quizen."));
        attempt.setIncludeOnLeaderboard(includeOnLeaderboard);
        attemptRepository.save(attempt);
        resultService.setIncludeOnLeaderboard(attempt, includeOnLeaderboard);
    }

    @Transactional(readOnly = true)
    public DailyQuizScoreboardDto getScoreboard(Long setId, String requestingUserEmail) {
        requireSet(setId); // 404s if the set doesn't exist at all

        List<DailyQuizAttempt> allGraded = attemptRepository.findBySet_Id(setId).stream()
                .filter(a -> a.getStatus() == DailyQuizAttemptStatus.GRADED)
                .collect(Collectors.toList());
        // The expert is the benchmark, not a competitor: kept out of the ranking and the average, shown on their own.
        DailyQuizAttempt expertAttempt = allGraded.stream()
                .filter(a -> expertConfig.isExpert(a.getUser().getId())).findFirst().orElse(null);
        List<DailyQuizAttempt> gradedAttempts = allGraded.stream()
                .filter(a -> !expertConfig.isExpert(a.getUser().getId()))
                .collect(Collectors.toList());

        // Each attempt's max points (a Year question is worth 2, so it isn't just "number of answers"),
        // from one query for all of them rather than one per leaderboard row.
        List<Long> attemptIds = allGraded.stream().map(DailyQuizAttempt::getId).collect(Collectors.toList());
        Map<Long, Integer> maxByAttemptId = attemptIds.isEmpty()
                ? Map.of()
                : answerRepository.findByAttempt_IdIn(attemptIds).stream()
                        .collect(Collectors.groupingBy(a -> a.getAttempt().getId(),
                                Collectors.summingInt(a -> DailyQuizScoring.maxPoints(a.getQuestion()))));

        List<DailyQuizScoreboardEntryDto> entries = gradedAttempts.stream()
                // Opted-out players still count toward the average (just a number,
                // doesn't reveal who they are) but are excluded from the visible
                // ranked list - except your own row, which you can always see.
                .filter(a -> a.isIncludeOnLeaderboard() || a.getUser().getEmail().equals(requestingUserEmail))
                .map(a -> new DailyQuizScoreboardEntryDto(
                        a.getUser().getName(), a.getScore(),
                        maxByAttemptId.getOrDefault(a.getId(), QUESTIONS_PER_DAY),
                        a.getUser().getEmail().equals(requestingUserEmail)))
                .sorted((a, b) -> b.getScore() - a.getScore())
                .collect(Collectors.toList());

        double averageScore = gradedAttempts.isEmpty() ? 0
                : gradedAttempts.stream().mapToInt(DailyQuizAttempt::getScore).average().orElse(0);
        int maxScore = allGraded.isEmpty() ? QUESTIONS_PER_DAY
                : maxByAttemptId.getOrDefault(allGraded.get(0).getId(), QUESTIONS_PER_DAY);

        DailyQuizScoreboardDto dto = new DailyQuizScoreboardDto(entries, averageScore, maxScore);
        if (expertAttempt != null) {
            dto.setExpert(new DailyQuizScoreboardDto.ExpertScore(expertAttempt.getScore(),
                    maxByAttemptId.getOrDefault(expertAttempt.getId(), QUESTIONS_PER_DAY)));
        }
        gradedAttempts.stream()
                .filter(a -> a.getUser().getEmail().equals(requestingUserEmail))
                .findFirst()
                .ifPresent(a -> dto.setYourLeaderboardPreference(a.isIncludeOnLeaderboard()));
        return dto;
    }

    private DailyQuizAttempt findOrCreateAttempt(DailyQuizSet set, String userEmail) {
        return attemptRepository.findBySet_IdAndUser_Email(set.getId(), userEmail)
                .orElseGet(() -> {
                    AppUser owner = appUserRepository.findByEmail(userEmail)
                            .orElseThrow(() -> new ResourceNotFoundException("Fant ikke konto for " + userEmail));
                    DailyQuizAttempt fresh = new DailyQuizAttempt();
                    fresh.setSet(set);
                    fresh.setUser(owner);
                    return attemptRepository.save(fresh);
                });
    }
}
