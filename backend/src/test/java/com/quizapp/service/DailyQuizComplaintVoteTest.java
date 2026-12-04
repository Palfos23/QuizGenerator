package com.quizapp.service;

import com.quizapp.dto.DailyQuizComplaintVoteDto;
import com.quizapp.dto.DailyQuizSubmitRequest;
import com.quizapp.model.*;
import com.quizapp.repository.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// Other players vote on daily quiz complaints ("should this answer count?") - a hint for the admin, never a decision.
// Builds and removes its own data - the other daily quiz tests share this database.
@SpringBootTest
class DailyQuizComplaintVoteTest {

    @Autowired private DailyQuizService dailyQuizService;
    @Autowired private DailyQuizReviewService reviewService;
    @Autowired private DailyQuizComplaintService complaintService;
    @Autowired private AccountService accountService;
    @Autowired private DailyQuizSetRepository setRepository;
    @Autowired private DailyQuizAttemptRepository attemptRepository;
    @Autowired private DailyQuizAnswerRepository answerRepository;
    @Autowired private DailyQuizResultRepository resultRepository;
    @Autowired private DailyQuizComplaintRepository complaintRepository;
    @Autowired private DailyQuizComplaintVoteRepository voteRepository;
    @Autowired private DailyQuizAnswerRuleRepository ruleRepository;
    @Autowired private QuestionRepository questionRepository;
    @Autowired private AppUserRepository appUserRepository;

    private static final AtomicInteger DAY_COUNTER = new AtomicInteger(500);
    private final List<AppUser> users = new ArrayList<>();
    private final List<Question> questions = new ArrayList<>();
    private final List<DailyQuizSet> sets = new ArrayList<>();

    @AfterEach
    void cleanUp() {
        List<Long> setIds = sets.stream().map(DailyQuizSet::getId).toList();
        if (!setIds.isEmpty()) {
            List<DailyQuizAttempt> attempts = attemptRepository.findBySet_IdIn(setIds);
            List<Long> attemptIds = attempts.stream().map(DailyQuizAttempt::getId).toList();
            if (!attemptIds.isEmpty()) {
                voteRepository.deleteByAttemptIds(attemptIds);
                complaintRepository.deleteByAnswer_Attempt_IdIn(attemptIds);
                answerRepository.deleteByAttempt_IdIn(attemptIds);
            }
            attemptRepository.deleteAll(attempts);
            setRepository.deleteAll(sets.stream().filter(s -> setRepository.existsById(s.getId())).toList());
        }
        ruleRepository.deleteAll(ruleRepository.findByQuestionIdIn(questions.stream().map(Question::getId).toList()));
        users.forEach(u -> { voteRepository.deleteByUserId(u.getId()); resultRepository.deleteByUserId(u.getId()); });
        questionRepository.deleteAll(questions.stream().filter(q -> questionRepository.existsById(q.getId())).toList());
        users.forEach(u -> { if (appUserRepository.existsById(u.getId())) appUserRepository.deleteById(u.getId()); });
        sets.clear();
        questions.clear();
        users.clear();
    }

    private AppUser user(String stem) {
        String suffix = String.valueOf(System.nanoTime());
        AppUser u = new AppUser();
        u.setEmail("votes-" + suffix + "@example.com");
        u.setName(stem + " " + suffix);
        u = appUserRepository.save(u);
        users.add(u);
        return u;
    }

    private Question question(String answer) {
        Question q = new Question();
        q.setQuestionText("Q " + System.nanoTime());
        q.setCategory("General");
        q.setDifficultyLevel(5);
        q.setLanguage(Language.NO);
        q.setAnswer(answer);
        q = questionRepository.save(q);
        questions.add(q);
        return q;
    }

    private DailyQuizSet set(Question... qs) {
        DailyQuizSet set = new DailyQuizSet();
        set.setQuizDate(LocalDate.now().plusYears(50).plusDays(DAY_COUNTER.incrementAndGet()));
        set.setQuestionIds(java.util.Arrays.stream(qs).map(Question::getId).toList());
        set = setRepository.save(set);
        sets.add(set);
        return set;
    }

    private void submit(DailyQuizSet set, AppUser user, String... answers) {
        DailyQuizSubmitRequest request = new DailyQuizSubmitRequest();
        List<DailyQuizSubmitRequest.AnswerSubmission> list = new ArrayList<>();
        for (int i = 0; i < answers.length; i++) {
            DailyQuizSubmitRequest.AnswerSubmission a = new DailyQuizSubmitRequest.AnswerSubmission();
            a.setQuestionId(set.getQuestionIds().get(i));
            a.setAnswerText(answers[i]);
            list.add(a);
        }
        request.setAnswers(list);
        dailyQuizService.submitAnswers(set.getId(), user.getEmail(), request);
    }

    private DailyQuizAnswer answerOf(DailyQuizSet set, AppUser user, int index) {
        DailyQuizAttempt attempt = attemptRepository.findBySet_IdAndUser_Email(set.getId(), user.getEmail()).orElseThrow();
        return answerRepository.findByAttempt_IdOrderByIdAsc(attempt.getId()).get(index);
    }

    /** Anna complains about "Stavangr"; returns the complaint id. */
    private Long complaintBy(DailyQuizSet set, Question q, AppUser who, String text) {
        reviewService.decideGroup(q.getId(), text, false, false);
        DailyQuizAnswer answer = answerOf(set, who, 0);
        complaintService.complain(set.getId(), answer.getId(), who.getEmail(), "Bare en skrivefeil");
        return complaintRepository.findByAnswer_Id(answer.getId()).orElseThrow().getId();
    }

    @Test
    void otherPlayersSeeTheComplaintAndTheCountsOnlyAfterVoting() {
        Question q = question("Stavanger");
        DailyQuizSet set = set(q);
        AppUser anna = user("Anna"), bo = user("Bo"), cato = user("Cato");
        submit(set, anna, "Stavangr");
        submit(set, bo, "Bergen");
        submit(set, cato, "Stavanger");
        reviewService.decideGroup(q.getId(), "Bergen", false, false);
        Long id = complaintBy(set, q, anna, "Stavangr");

        assertThat(complaintService.votesFor(set.getId(), anna.getEmail())).isEmpty(); // never your own
        DailyQuizComplaintVoteDto before = complaintService.votesFor(set.getId(), bo.getEmail()).get(0);
        assertThat(before.complaintId()).isEqualTo(id);
        assertThat(before.playerAnswer()).isEqualTo("Stavangr");
        assertThat(before.correctAnswer()).isEqualTo("Stavanger");
        assertThat(before.comment()).isEqualTo("Bare en skrivefeil");
        assertThat(before.canVote()).isTrue();
        assertThat(before.yes()).isNull(); // hidden until you've voted

        complaintService.vote(id, cato.getEmail(), true);
        DailyQuizComplaintVoteDto after = complaintService.vote(id, bo.getEmail(), false).get(0);
        assertThat(after.myVote()).isFalse();
        assertThat(after.yes()).isEqualTo(1);
        assertThat(after.no()).isEqualTo(1);

        // change your mind, then take it back
        assertThat(complaintService.vote(id, bo.getEmail(), true).get(0).yes()).isEqualTo(2);
        DailyQuizComplaintVoteDto withdrawn = complaintService.vote(id, bo.getEmail(), null).get(0);
        assertThat(withdrawn.myVote()).isNull();
        assertThat(withdrawn.yes()).isNull();

        // the complainer sees the tally under their own answer, and the admin in the queue
        assertThat(dailyQuizService.getPlayState(set.getId(), anna.getEmail()).getResult().getAnswers().get(0).getComplaintVotesYes()).isEqualTo(1);
        assertThat(complaintService.listOpen()).filteredOn(c -> c.id().equals(id)).singleElement()
                .satisfies(c -> { assertThat(c.votesYes()).isEqualTo(1); assertThat(c.votesNo()).isZero(); });
    }

    @Test
    void youCannotVoteOnYourOwnComplaintOnAnAnswerYouWroteOrBeforeHandingIn() {
        Question q = question("Stavanger");
        DailyQuizSet set = set(q);
        AppUser anna = user("Anna"), same = user("Samme"), late = user("Sen");
        submit(set, anna, "Stavangr");
        submit(set, same, "stavangr");
        Long id = complaintBy(set, q, anna, "Stavangr");

        assertThatThrownBy(() -> complaintService.vote(id, anna.getEmail(), true)).hasMessageContaining("egen klage");
        DailyQuizComplaintVoteDto seen = complaintService.votesFor(set.getId(), same.getEmail()).get(0);
        assertThat(seen.canVote()).isFalse();
        assertThat(seen.cannotVoteReason()).isEqualTo("SAME_ANSWER");
        assertThat(seen.yes()).isZero(); // nothing to wait for - the counts show
        assertThatThrownBy(() -> complaintService.vote(id, same.getEmail(), true)).hasMessageContaining("selv skrev");
        assertThatThrownBy(() -> complaintService.votesFor(set.getId(), late.getEmail())).hasMessageContaining("Lever quizen");
        assertThatThrownBy(() -> complaintService.vote(id, late.getEmail(), true)).hasMessageContaining("Lever quizen");
    }

    @Test
    void aDecidedComplaintIsLockedAndVotesGoWithTheQuizAndTheAccount() {
        Question q = question("Stavanger");
        DailyQuizSet set = set(q);
        AppUser anna = user("Anna"), bo = user("Bo"), cato = user("Cato");
        submit(set, anna, "Stavangr");
        submit(set, bo, "Bergen");
        submit(set, cato, "Oslo");
        reviewService.decideGroup(q.getId(), "Bergen", false, false);
        reviewService.decideGroup(q.getId(), "Oslo", false, false);
        Long id = complaintBy(set, q, anna, "Stavangr");
        complaintService.vote(id, bo.getEmail(), true);
        complaintService.vote(id, cato.getEmail(), true);

        complaintService.reject(id, null);
        assertThatThrownBy(() -> complaintService.vote(id, bo.getEmail(), false)).hasMessageContaining("avgjort");
        DailyQuizComplaintVoteDto locked = complaintService.votesFor(set.getId(), bo.getEmail()).get(0);
        assertThat(locked.status()).isEqualTo("REJECTED");
        assertThat(locked.canVote()).isFalse();
        assertThat(locked.yes()).isEqualTo(2);

        // a voter deletes their account: their vote goes, the complaint stays
        accountService.deleteAccount(cato.getEmail(), null);
        assertThat(voteRepository.tallies(List.of(id)).get(id)[0]).isEqualTo(1);
        // the complainer deletes theirs: the complaint goes, and the votes on it first
        accountService.deleteAccount(anna.getEmail(), null);
        assertThat(complaintRepository.existsById(id)).isFalse();
        assertThat(voteRepository.tallies(List.of(id))).isEmpty();

        // and the old-quiz cleanup clears votes before complaints
        AppUser dan = user("Dan");
        submit(set, dan, "Trondheim");
        Long id2 = complaintBy(set, q, dan, "Trondheim");
        complaintService.vote(id2, bo.getEmail(), true);
        set.setQuizDate(LocalDate.now().minusDays(8));
        setRepository.save(set);
        dailyQuizService.deleteOldSets();
        assertThat(complaintRepository.existsById(id2)).isFalse();
        assertThat(voteRepository.tallies(List.of(id2))).isEmpty();
    }
}
