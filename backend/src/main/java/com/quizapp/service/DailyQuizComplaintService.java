package com.quizapp.service;

import com.quizapp.dto.DailyQuizComplaintVoteDto;
import com.quizapp.dto.DailyQuizPlayStateDto;
import com.quizapp.dto.DailyQuizReviewDto;
import com.quizapp.exception.ResourceNotFoundException;
import com.quizapp.model.DailyQuizAnswer;
import com.quizapp.model.DailyQuizAnswerVerdict;
import com.quizapp.model.DailyQuizAttempt;
import com.quizapp.model.DailyQuizAttemptStatus;
import com.quizapp.model.DailyQuizComplaint;
import com.quizapp.model.DailyQuizComplaintVote;
import com.quizapp.model.DailyQuizDecisionSource;
import com.quizapp.repository.DailyQuizAnswerRepository;
import com.quizapp.repository.DailyQuizAttemptRepository;
import com.quizapp.repository.DailyQuizComplaintRepository;
import com.quizapp.repository.DailyQuizComplaintVoteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * "Be om ny vurdering": a player who thinks one of their wrong answers should have counted can ask for another look, once
 * their quiz is graded. A few per quiz, one per answer, and only while the quiz still exists (7 days). The admin sees the
 * queue, accepts (the answer becomes correct, the score and the weekly standings follow - and the answer can be accepted
 * for everyone who wrote it, now and next time) or turns it down with a short note the player can read.
 */
@Service
public class DailyQuizComplaintService {

    static final int MAX_COMPLAINTS_PER_ATTEMPT = 3;
    static final int MAX_COMMENT_LENGTH = 300;
    static final int MAX_NOTE_LENGTH = 300;

    private final DailyQuizComplaintRepository complaintRepository;
    private final DailyQuizAnswerRepository answerRepository;
    private final DailyQuizAttemptRepository attemptRepository;
    private final DailyQuizService dailyQuizService;
    private final DailyQuizReviewService reviewService;
    private final AdminNotificationService adminNotificationService;
    private final DailyQuizComplaintVoteRepository voteRepository;

    public DailyQuizComplaintService(DailyQuizComplaintRepository complaintRepository, DailyQuizAnswerRepository answerRepository,
                                     DailyQuizAttemptRepository attemptRepository, DailyQuizService dailyQuizService,
                                     DailyQuizReviewService reviewService, AdminNotificationService adminNotificationService,
                                     DailyQuizComplaintVoteRepository voteRepository) {
        this.voteRepository = voteRepository;
        this.complaintRepository = complaintRepository;
        this.answerRepository = answerRepository;
        this.attemptRepository = attemptRepository;
        this.dailyQuizService = dailyQuizService;
        this.reviewService = reviewService;
        this.adminNotificationService = adminNotificationService;
    }

    /** What can be complained about: a wrong answer to an ordinary question. Year questions are plain arithmetic, a blank has nothing to judge. */
    static boolean isComplainable(DailyQuizAnswer answer) {
        return answer.getVerdict() == DailyQuizAnswerVerdict.INCORRECT
                && answer.getAnswerText() != null && !answer.getAnswerText().isBlank()
                && !DailyQuizScoring.isScoredAsYear(answer.getQuestion());
    }

    // ------------------------------------------------------------------ player

    @Transactional
    public DailyQuizPlayStateDto complain(Long setId, Long answerId, String userEmail, String rawComment) {
        DailyQuizAnswer answer = answerRepository.findById(answerId)
                .filter(a -> a.getAttempt().getUser().getEmail().equals(userEmail))
                .filter(a -> a.getAttempt().getSet().getId().equals(setId))
                .filter(a -> !DailyQuizService.isExpired(a.getAttempt().getSet().getQuizDate()))
                .orElseThrow(() -> new ResourceNotFoundException("Fant ikke svaret."));
        DailyQuizAttempt attempt = answer.getAttempt();
        if (attempt.getStatus() != DailyQuizAttemptStatus.GRADED) {
            throw new IllegalStateException("Du kan be om ny vurdering når quizen din er ferdig rettet.");
        }
        if (answer.getVerdict() == DailyQuizAnswerVerdict.CORRECT) {
            throw new IllegalStateException("Dette svaret er allerede regnet som riktig.");
        }
        if (!isComplainable(answer)) {
            throw new IllegalStateException("Dette svaret kan du ikke be om ny vurdering av.");
        }
        if (complaintRepository.findByAnswer_Id(answerId).isPresent()) {
            throw new IllegalStateException("Du har allerede bedt om ny vurdering av dette svaret.");
        }
        if (complaintRepository.countByAnswer_Attempt_Id(attempt.getId()) >= MAX_COMPLAINTS_PER_ATTEMPT) {
            throw new IllegalStateException("Du har brukt opp de " + MAX_COMPLAINTS_PER_ATTEMPT + " klagene du har på denne quizen.");
        }
        String comment = rawComment == null ? "" : rawComment.strip();
        if (comment.length() > MAX_COMMENT_LENGTH) {
            throw new IllegalArgumentException("Kommentaren kan ikke være lengre enn " + MAX_COMMENT_LENGTH + " tegn.");
        }
        DailyQuizComplaint complaint = new DailyQuizComplaint();
        complaint.setAnswer(answer);
        complaint.setComment(comment.isEmpty() ? null : comment);
        complaintRepository.save(complaint);
        adminNotificationService.notifyAdmin("Ny klage på dagens quiz",
                attempt.getUser().getName() + " ber om ny vurdering av et svar.", "/admin/daily-quiz-answers?tab=complaints");
        return dailyQuizService.getPlayState(setId, userEmail);
    }

    // ------------------------------------------------------------------ votes

    /**
     * The other complaints on a quiz, for a player who has handed it in: "should this answer count?". Never their own,
     * and never one about an answer they wrote themselves (they would be voting for their own points). Counts stay
     * hidden until they've voted, can't vote, or the admin has decided.
     */
    @Transactional(readOnly = true)
    public List<DailyQuizComplaintVoteDto> votesFor(Long setId, String userEmail) {
        DailyQuizAttempt mine = requireHandedIn(setId, userEmail);
        Long userId = mine.getUser().getId();
        List<DailyQuizComplaint> others = complaintRepository.findByAnswer_Attempt_Set_Id(setId).stream()
                .filter(c -> !c.getAnswer().getAttempt().getId().equals(mine.getId()))
                .toList();
        if (others.isEmpty()) return List.of();
        List<Long> ids = others.stream().map(DailyQuizComplaint::getId).toList();
        Map<Long, long[]> tallies = voteRepository.tallies(ids);
        Map<Long, Boolean> myVotes = voteRepository.findByComplaint_IdInAndUserId(ids, userId).stream()
                .collect(Collectors.toMap(v -> v.getComplaint().getId(), DailyQuizComplaintVote::isApprove));
        // my own answer per question, to spot a complaint about the same answer I gave
        Map<Long, String> myKeys = answerRepository.findByAttempt_IdOrderByIdAsc(mine.getId()).stream()
                .collect(Collectors.toMap(a -> a.getQuestion().getId(), a -> AnswerText.key(a.getAnswerText()), (a, b) -> a));
        List<Long> order = mine.getSet().getQuestionIds();
        return others.stream()
                .map(c -> toVoteDto(c, order, myKeys, myVotes.get(c.getId()), tallies.get(c.getId())))
                .sorted(Comparator.comparingInt(DailyQuizComplaintVoteDto::questionNumber).thenComparing(DailyQuizComplaintVoteDto::complaintId))
                .toList();
    }

    /** approve null takes the vote back. Answers with the whole list again, now with this complaint's counts. */
    @Transactional
    public List<DailyQuizComplaintVoteDto> vote(Long complaintId, String userEmail, Boolean approve) {
        DailyQuizComplaint complaint = complaintRepository.findById(complaintId)
                .filter(c -> !DailyQuizService.isExpired(c.getAnswer().getAttempt().getSet().getQuizDate()))
                .orElseThrow(() -> new ResourceNotFoundException("Fant ikke klagen."));
        Long setId = complaint.getAnswer().getAttempt().getSet().getId();
        DailyQuizAttempt mine = requireHandedIn(setId, userEmail);
        if (complaint.getAnswer().getAttempt().getId().equals(mine.getId())) {
            throw new IllegalStateException("Du kan ikke stemme på din egen klage.");
        }
        if (complaint.getStatus() != DailyQuizComplaint.Status.OPEN) {
            throw new IllegalStateException("Denne klagen er allerede avgjort.");
        }
        if (wroteSameAnswer(mine, complaint)) {
            throw new IllegalStateException("Du kan ikke stemme på et svar du selv skrev.");
        }
        Long userId = mine.getUser().getId();
        DailyQuizComplaintVote existing = voteRepository.findByComplaint_IdAndUserId(complaintId, userId).orElse(null);
        if (approve == null) {
            if (existing != null) voteRepository.delete(existing);
        } else {
            DailyQuizComplaintVote v = existing != null ? existing : new DailyQuizComplaintVote();
            v.setComplaint(complaint);
            v.setUserId(userId);
            v.setApprove(approve);
            voteRepository.save(v);
        }
        voteRepository.flush();
        return votesFor(setId, userEmail);
    }

    private DailyQuizAttempt requireHandedIn(Long setId, String userEmail) {
        DailyQuizAttempt mine = attemptRepository.findBySet_IdAndUser_Email(setId, userEmail)
                .filter(a -> !DailyQuizService.isExpired(a.getSet().getQuizDate()))
                .orElseThrow(() -> new IllegalStateException("Lever quizen først, så kan du se hva andre har klaget på."));
        if (mine.getStatus() == DailyQuizAttemptStatus.IN_PROGRESS) {
            throw new IllegalStateException("Lever quizen først, så kan du se hva andre har klaget på.");
        }
        return mine;
    }

    private boolean wroteSameAnswer(DailyQuizAttempt mine, DailyQuizComplaint complaint) {
        Long questionId = complaint.getAnswer().getQuestion().getId();
        String key = AnswerText.key(complaint.getAnswer().getAnswerText());
        return answerRepository.findByAttempt_IdOrderByIdAsc(mine.getId()).stream()
                .anyMatch(a -> a.getQuestion().getId().equals(questionId) && AnswerText.key(a.getAnswerText()).equals(key));
    }

    private DailyQuizComplaintVoteDto toVoteDto(DailyQuizComplaint c, List<Long> order, Map<Long, String> myKeys, Boolean myVote, long[] tally) {
        DailyQuizAnswer a = c.getAnswer();
        Long questionId = a.getQuestion().getId();
        boolean open = c.getStatus() == DailyQuizComplaint.Status.OPEN;
        boolean sameAsMine = Objects.equals(myKeys.get(questionId), AnswerText.key(a.getAnswerText()));
        boolean canVote = open && !sameAsMine;
        String reason = !open ? null : sameAsMine ? "SAME_ANSWER" : null;
        boolean showCounts = myVote != null || !canVote;
        long yes = tally == null ? 0 : tally[0];
        long no = tally == null ? 0 : tally[1];
        int number = order.indexOf(questionId) + 1;
        return new DailyQuizComplaintVoteDto(c.getId(), number, a.getQuestion().getQuestionText(), a.getAnswerText(),
                a.getQuestion().getAnswer(), c.getComment(), c.getStatus().name(), myVote, canVote, reason,
                showCounts ? yes : null, showCounts ? no : null);
    }

    // ------------------------------------------------------------------ admin

    @Transactional(readOnly = true)
    public List<DailyQuizReviewDto.Complaint> listOpen() {
        List<DailyQuizComplaint> open = complaintRepository.findByStatusOrderByCreatedAtAsc(DailyQuizComplaint.Status.OPEN).stream()
                .filter(c -> !DailyQuizService.isExpired(c.getAnswer().getAttempt().getSet().getQuizDate()))
                .toList();
        Map<Long, long[]> tallies = voteRepository.tallies(open.stream().map(DailyQuizComplaint::getId).toList());
        return open.stream()
                .map(c -> {
                    long[] t = tallies.getOrDefault(c.getId(), new long[2]);
                    DailyQuizAnswer a = c.getAnswer();
                    return new DailyQuizReviewDto.Complaint(c.getId(), c.getCreatedAt(), a.getAttempt().getUser().getName(),
                            a.getAttempt().getSet().getQuizDate(), a.getQuestion().getId(), a.getQuestion().getQuestionText(),
                            a.getQuestion().getAnswer(), a.getAnswerText(), c.getComment(),
                            a.getDecidedBy() == null ? null : a.getDecidedBy().name(), t[0], t[1]);
                })
                .collect(Collectors.toList());
    }

    private DailyQuizComplaint requireOpen(Long id) {
        DailyQuizComplaint c = complaintRepository.findById(id)
                .filter(found -> !DailyQuizService.isExpired(found.getAnswer().getAttempt().getSet().getQuizDate()))
                .orElseThrow(() -> new ResourceNotFoundException("Fant ikke klagen."));
        if (c.getStatus() != DailyQuizComplaint.Status.OPEN) {
            throw new IllegalStateException("Denne klagen er allerede avgjort.");
        }
        return c;
    }

    /** The answer counts. rememberForEveryone also accepts it for everyone else who wrote it, and for next time. Returns answers changed. */
    @Transactional
    public int accept(Long id, boolean rememberForEveryone) {
        DailyQuizComplaint complaint = requireOpen(id);
        DailyQuizAnswer answer = complaint.getAnswer();
        int changed;
        if (rememberForEveryone) {
            changed = reviewService.decideGroup(answer.getQuestion().getId(), answer.getAnswerText(), true, true);
        } else {
            boolean did = reviewService.setVerdict(answer, true, DailyQuizDecisionSource.COMPLAINT);
            if (did) reviewService.afterDecision(answer.getAttempt());
            changed = did ? 1 : 0;
        }
        finish(complaint, DailyQuizComplaint.Status.ACCEPTED, null);
        return changed;
    }

    @Transactional
    public void reject(Long id, String rawNote) {
        DailyQuizComplaint complaint = requireOpen(id);
        String note = rawNote == null ? "" : rawNote.strip();
        if (note.length() > MAX_NOTE_LENGTH) throw new IllegalArgumentException("Notatet kan ikke være lengre enn " + MAX_NOTE_LENGTH + " tegn.");
        finish(complaint, DailyQuizComplaint.Status.REJECTED, note.isEmpty() ? null : note);
    }

    // the outcome is something the player should look at, whichever way it went
    private void finish(DailyQuizComplaint complaint, DailyQuizComplaint.Status status, String note) {
        DailyQuizComplaint fresh = complaintRepository.findById(complaint.getId()).orElse(complaint);
        fresh.setStatus(status);
        fresh.setAdminNote(note);
        fresh.setResolvedAt(Instant.now());
        complaintRepository.save(fresh);
        DailyQuizAttempt attempt = fresh.getAnswer().getAttempt();
        attempt.setReviewResultUnseen(true);
        attemptRepository.save(attempt);
    }
}
