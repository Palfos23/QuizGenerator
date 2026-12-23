package com.quizapp.service;

import com.quizapp.dto.*;
import com.quizapp.exception.ResourceNotFoundException;
import com.quizapp.model.*;
import com.quizapp.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class TensionOnlineService {

    private final GameRoomRepository gameRoomRepository;
    private final TensionRoomStateRepository roomStateRepository;
    private final TensionParticipantStateRepository participantStateRepository;
    private final TensionRoundAnswerRepository roundAnswerRepository;
    private final TensionQuestionService tensionQuestionService;
    private final RoomService roomService;
    private final GamePlayEventService gamePlayEventService;

    private final SubjectNameService subjectNameService;
    private final TurnTimerService turnTimerService;

    public TensionOnlineService(GameRoomRepository gameRoomRepository,
                                 TensionRoomStateRepository roomStateRepository,
                                 TensionParticipantStateRepository participantStateRepository,
                                 TensionRoundAnswerRepository roundAnswerRepository,
                                 TensionQuestionService tensionQuestionService,
                                 RoomService roomService,
                                 GamePlayEventService gamePlayEventService,
                                 SubjectNameService subjectNameService,
                                 TurnTimerService turnTimerService) {
        this.subjectNameService = subjectNameService;
        this.turnTimerService = turnTimerService;
        this.gameRoomRepository = gameRoomRepository;
        this.roomStateRepository = roomStateRepository;
        this.participantStateRepository = participantStateRepository;
        this.roundAnswerRepository = roundAnswerRepository;
        this.tensionQuestionService = tensionQuestionService;
        this.roomService = roomService;
        this.gamePlayEventService = gamePlayEventService;
    }

    @Transactional
    public void initializeQuestionSequence(GameRoom room, Integer numQuestions, String category, List<String> excludeCategories) {
        initializeQuestionSequence(room, numQuestions, category, excludeCategories,
                com.quizapp.config.RequestLang.isEnglish() ? "en" : "no");
    }

    /** lang = the room's language ("no"/"en"): it picks which questions can be drawn and which answer lists they use. */
    private void initializeQuestionSequence(GameRoom room, Integer numQuestions, String category, List<String> excludeCategories,
                                            String lang) {
        int count = (numQuestions != null && numQuestions >= 2 && numQuestions <= 10) ? numQuestions : 5;
        boolean norwegian = "no".equals(lang);
        List<TensionQuestionDto> questions = tensionQuestionService.getRandom(count, category, excludeCategories, norwegian);
        if (questions.size() < 2) {
            throw new IllegalArgumentException(norwegian
                    ? "Ikke nok Tension-spørsmål med norsk svarliste for den kategorien ennå."
                    : "Not enough Tension questions available for that category yet.");
        }
        TensionRoomState state = new TensionRoomState();
        state.setRoom(room);
        state.setQuestionIds(questions.stream().map(TensionQuestionDto::getId).collect(Collectors.toList()));
        state.setCategoryFilter(category != null && !category.isBlank() ? category : null);
        state.setLang(lang);
        state.setExcludedCategories(excludeCategories == null ? new ArrayList<>() : new ArrayList<>(excludeCategories));
        roomStateRepository.save(state);
    }

    /**
     * Host-only: replaces this round's question with a different random one - for
     * when the group has already played it. Draws from the same category filter the
     * room was created with, and never picks a question already in this game. Only
     * allowed while the round is untouched (nobody's answered yet), since swapping
     * later would silently throw answers away.
     */
    @Transactional
    public TensionOnlineStateDto rerollQuestion(GameRoom room, String requestingEmail) {
        if (!room.getHostEmail().equals(requestingEmail)) {
            throw new IllegalStateException("Bare verten kan bytte spørsmålet.");
        }
        TensionRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Fant ingen spilltilstand for dette rommet"));
        if (room.getStatus() != RoomStatus.IN_PROGRESS || state.isFinished()) {
            throw new IllegalStateException("Det er ingen runde i gang å bytte.");
        }
        if (state.isRoundScored() || !roundAnswerRepository.findByRoomState_IdOrderByIdAsc(state.getId()).isEmpty()) {
            throw new IllegalStateException("Det er for sent å bytte - noen har allerede svart denne runden.");
        }

        List<TensionQuestionDto> fresh = tensionQuestionService.getRoundChoices(
                1, state.getCategoryFilter(), state.getExcludedCategories(), new ArrayList<>(state.getQuestionIds()),
                "no".equals(state.getLang()));
        if (fresh.isEmpty()) {
            throw new IllegalStateException("Ingen andre spørsmål igjen å bytte til.");
        }
        state.getQuestionIds().set(state.getCurrentQuestionIndex(), fresh.get(0).getId());
        roomStateRepository.save(state);
        return getState(room, requestingEmail);
    }

    /**
     * "Play again" (see RoomController#restart) - tears down the finished
     * round's state and immediately re-initializes a fresh one of the same
     * size, so the room is ready to go straight back into the lobby without
     * asking the host to re-answer "how many questions". Always freshly
     * randomized across the whole pool, not the original category/
     * exclude-category choice - that filter is never persisted anywhere past
     * initializeQuestionSequence itself, so there's nothing left to replay it
     * from.
     *
     * The explicit flush() between the two halves matters: Hibernate's
     * default flush order is inserts-then-updates-then-deletes, regardless of
     * what order the Java code actually called them in, so without forcing
     * the delete of the old TensionRoomState to hit the database first,
     * initializeQuestionSequence's insert of the new one (same room_id,
     * unique-constrained) would be flushed at commit time *before* the
     * delete and fail with a duplicate-key violation - confirmed live, not
     * hypothetical.
     */
    @Transactional
    public void restartForReplay(GameRoom room) {
        Integer previousCount = roomStateRepository.findByRoom_Id(room.getId())
                .map(s -> s.getQuestionIds().size())
                .orElse(null);
        String previousLang = roomStateRepository.findByRoom_Id(room.getId()).map(TensionRoomState::getLang).orElse(null);
        roomStateRepository.findByRoom_Id(room.getId()).ifPresent(state -> {
            roundAnswerRepository.deleteByRoomState_Id(state.getId());
            participantStateRepository.deleteByRoomState_Id(state.getId());
            roomStateRepository.delete(state);
        });
        roomStateRepository.flush();
        // the replay keeps the language the room was made in, whoever pressed "play again"
        initializeQuestionSequence(room, previousCount, null, null,
                previousLang != null ? previousLang : (com.quizapp.config.RequestLang.isEnglish() ? "en" : "no"));
    }

    // Host-only removal of a stuck/disconnected participant (see
    // RoomController#kick) - tears down just THAT participant's own rows
    // first (their round answers, their participant state), same FK-ordering
    // reasoning as restartForReplay/RoomCleanupService, then removes them
    // from the room. No turn-index surgery needed afterward: getState()
    // above already recomputes "whose turn" fresh from the live
    // room.getParticipants() list every call and skips anyone who's already
    // answered, so a kicked player's turn resolves to the next real player
    // automatically the moment they're gone.
    @Transactional
    public void kick(GameRoom room, Long participantId) {
        roundAnswerRepository.deleteByParticipant_Id(participantId);
        participantStateRepository.deleteByParticipant_Id(participantId);
        roomService.removeParticipant(room, participantId);
    }

    @Transactional
    public void startGame(GameRoom room, String requestingEmail) {
        if (!room.getHostEmail().equals(requestingEmail)) {
            throw new IllegalStateException("Bare verten kan starte spillet.");
        }
        if (room.getParticipants().size() < 2) {
            throw new IllegalStateException("Det trengs minst 2 spillere for å starte.");
        }
        TensionRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new IllegalStateException("Dette rommet er ikke satt opp ennå."));

        for (GameRoomParticipant p : room.getParticipants()) {
            TensionParticipantState ps = new TensionParticipantState();
            ps.setRoomState(state);
            ps.setParticipant(p);
            participantStateRepository.save(ps);
        }
        room.setStatus(RoomStatus.IN_PROGRESS);
        gameRoomRepository.save(room);
    }

    @Transactional
    public TensionOnlineStateDto getState(GameRoom room, String requestingEmail) {
        GameRoomParticipant me = roomService.requireParticipant(room, requestingEmail);
        roomService.touch(me);

        TensionOnlineStateDto dto = new TensionOnlineStateDto();
        dto.setRoomCode(room.getRoomCode());
        dto.setStatus(room.getStatus());
        dto.setYourParticipantId(me.getId());

        if (room.getStatus() == RoomStatus.WAITING) {
            return dto;
        }

        TensionRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Fant ingen spilltilstand for dette rommet"));
        List<TensionParticipantState> participantStates = participantStateRepository.findByRoomState_Id(state.getId());

        dto.setTotalQuestions(state.getQuestionIds().size());
        dto.setCurrentQuestionIndex(state.getCurrentQuestionIndex());
        dto.setFinished(state.isFinished());

        if (state.isFinished()) {
            dto.setPlayers(toPlayerDtos(participantStates, Collections.emptySet()));
            return dto;
        }

        Long currentQuestionId = state.getQuestionIds().get(state.getCurrentQuestionIndex());
        // the room's language picks the answer lists, so every player in it plays against the same ones
        TensionQuestionDto question = tensionQuestionService.getForPlay(currentQuestionId, "no".equals(state.getLang()));
        dto.setQuestionId(currentQuestionId);
        dto.setQuestionTitle(question.getTitle());
        dto.setQuestionUpdatedAt(question.getUpdatedAt());
        dto.setAnswersCategory(question.getAnswersCategory());
        dto.setAnswersFromSubjects(question.isAnswersFromSubjects());
        dto.setAnswersSport(question.getAnswersSport());
        dto.setSource(question.getSource());
        dto.setTiebreaker(question.getTiebreaker());
        dto.setTensionAnswerCount(question.getTensionAnswers().size());

        List<TensionRoundAnswer> roundAnswers = roundAnswerRepository.findByRoomState_IdOrderByIdAsc(state.getId());
        Set<Long> answeredIds = roundAnswers.stream().map(a -> a.getParticipant().getId()).collect(Collectors.toSet());
        dto.setPlayers(toPlayerDtos(participantStates, answeredIds));
        dto.setAnswersSoFar(roundAnswers.stream()
                .map(a -> new TensionAnsweredSoFarDto(a.getParticipant().getDisplayName(), a.getAnswerText()))
                .collect(Collectors.toList()));

        boolean allAnswered = answeredIds.size() >= participantStates.size();
        dto.setRoundRevealed(allAnswered);

        if (!allAnswered) {
            List<GameRoomParticipant> ordered = room.getParticipants();
            int idx = state.getCurrentTurnParticipantIndex();
            GameRoomParticipant onTurn = null;
            for (int tries = 0; tries < ordered.size(); tries++) {
                GameRoomParticipant candidate = ordered.get(idx % ordered.size());
                if (!answeredIds.contains(candidate.getId())) {
                    dto.setCurrentTurnParticipantId(candidate.getId());
                    onTurn = candidate;
                    break;
                }
                idx++;
            }
            if (onTurn != null) {
                // a new key for every answer given, so each turn gets its own deadline
                String turnKey = "T:" + state.getId() + ":" + state.getCurrentQuestionIndex() + ":" + roundAnswers.size()
                        + ":" + onTurn.getId();
                TurnTimerService.Result timer = turnTimerService.check(room, turnKey);
                if (timer.expired()) {
                    // Time's up = an empty answer: it matches nothing on the list, so it scores -3 at the
                    // reveal - the same as an answer that isn't on the list at all.
                    recordAnswer(room, state, onTurn, "");
                    TensionOnlineStateDto next = getState(room, requestingEmail);
                    next.setTurnTimedOut(true);
                    return next;
                }
                dto.setTurnTimer(timer.timer());
            }
        }

        if (allAnswered) {
            dto.setSafeAnswers(question.getSafeAnswers());
            dto.setTensionAnswers(question.getTensionAnswers());

            List<TensionRoundResultDto> results = new ArrayList<>();
            Map<String, TensionAnswerEntryDto> safeByText = byText(question.getSafeAnswers());
            Map<String, TensionAnswerEntryDto> tensionByText = byText(question.getTensionAnswers());

            Map<Long, Integer> scoreByParticipant = new HashMap<>();
            for (TensionRoundAnswer ra : roundAnswers) {
                String needle = ra.getAnswerText().trim().toLowerCase();
                // an answer written with a subject's Norwegian name counts as its English one
                if (!safeByText.containsKey(needle) && !tensionByText.containsKey(needle)) {
                    needle = subjectNameService.toBaseName(ra.getAnswerText().trim()).trim().toLowerCase();
                }
                int score;
                boolean matchedTension = false;
                if (safeByText.containsKey(needle)) {
                    score = safeByText.get(needle).getRank();
                } else if (tensionByText.containsKey(needle)) {
                    score = -5;
                    matchedTension = true;
                } else {
                    score = -3;
                }
                scoreByParticipant.put(ra.getParticipant().getId(), score);
                results.add(new TensionRoundResultDto(ra.getParticipant().getId(), ra.getParticipant().getDisplayName(),
                        ra.getAnswerText(), score, matchedTension));
            }
            dto.setRoundResults(results);

            if (!state.isRoundScored()) {
                for (TensionParticipantState ps : participantStates) {
                    Integer delta = scoreByParticipant.get(ps.getParticipant().getId());
                    if (delta != null) {
                        ps.setTotalScore(ps.getTotalScore() + delta);
                        participantStateRepository.save(ps);
                    }
                }
                state.setRoundScored(true);
                roomStateRepository.save(state);
                // reflect the just-applied totals in this same response
                dto.setPlayers(toPlayerDtos(participantStateRepository.findByRoomState_Id(state.getId()), answeredIds));
            }
        }

        return dto;
    }

    @Transactional
    public TensionOnlineStateDto submitAnswer(GameRoom room, String requestingEmail, String answerText) {
        GameRoomParticipant me = roomService.requireParticipant(room, requestingEmail);
        TensionOnlineStateDto currentView = getState(room, requestingEmail);

        if (currentView.isFinished()) throw new IllegalStateException("Dette spillet er allerede ferdig.");
        if (currentView.isRoundRevealed()) throw new IllegalStateException("Denne runden er allerede ferdig.");
        if (!me.getId().equals(currentView.getCurrentTurnParticipantId())) {
            throw new IllegalStateException("Det er ikke din tur.");
        }

        String trimmed = answerText.trim();
        boolean duplicate = currentView.getAnswersSoFar().stream()
                .anyMatch(a -> a.getAnswerText().equalsIgnoreCase(trimmed)
                        || subjectNameService.toBaseName(a.getAnswerText()).trim().equalsIgnoreCase(subjectNameService.toBaseName(trimmed).trim()));
        if (duplicate) {
            throw new IllegalStateException("Det svaret er allerede brukt av en annen spiller denne runden.");
        }

        TensionRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Fant ingen spilltilstand for dette rommet"));

        recordAnswer(room, state, me, trimmed);
        return getState(room, requestingEmail);
    }

    // One player's answer for this round, and the turn passed to the next seat. An empty text is a turn
    // that ran out of time (see getState).
    private void recordAnswer(GameRoom room, TensionRoomState state, GameRoomParticipant who, String text) {
        TensionRoundAnswer answer = new TensionRoundAnswer();
        answer.setRoomState(state);
        answer.setParticipant(who);
        answer.setAnswerText(text);
        roundAnswerRepository.save(answer);

        List<GameRoomParticipant> ordered = room.getParticipants();
        int myIndex = ordered.indexOf(who);
        state.setCurrentTurnParticipantIndex((myIndex + 1) % ordered.size());
        roomStateRepository.save(state);
    }

    @Transactional
    public TensionOnlineStateDto nextQuestion(GameRoom room, String requestingEmail) {
        if (!room.getHostEmail().equals(requestingEmail)) {
            throw new IllegalStateException("Bare verten kan gå videre til neste spørsmål.");
        }
        TensionOnlineStateDto current = getState(room, requestingEmail);
        if (!current.isRoundRevealed()) {
            throw new IllegalStateException("Ikke alle har svart ennå.");
        }

        TensionRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Fant ingen spilltilstand for dette rommet"));

        roundAnswerRepository.deleteByRoomState_Id(state.getId());
        state.setRoundScored(false);

        if (state.getCurrentQuestionIndex() + 1 >= state.getQuestionIds().size()) {
            state.setFinished(true);
            room.setStatus(RoomStatus.FINISHED);
            gameRoomRepository.save(room);
            gamePlayEventService.record(BattleGameType.TENSION);
        } else {
            state.setCurrentQuestionIndex(state.getCurrentQuestionIndex() + 1);
            state.setCurrentTurnParticipantIndex(state.getCurrentQuestionIndex() % room.getParticipants().size());
        }
        roomStateRepository.save(state);
        return getState(room, requestingEmail);
    }

    // Answers looked up by their text, and also by the subject's English name - a Norwegian list may hold
    // "Østerrike" or "Austria", and a player may have written either.
    private Map<String, TensionAnswerEntryDto> byText(List<TensionAnswerEntryDto> answers) {
        Map<String, TensionAnswerEntryDto> map = new HashMap<>();
        for (TensionAnswerEntryDto a : answers) map.putIfAbsent(a.getText().trim().toLowerCase(), a);
        for (TensionAnswerEntryDto a : answers) {
            map.putIfAbsent(subjectNameService.toBaseName(a.getText().trim()).trim().toLowerCase(), a);
        }
        return map;
    }

    private List<TensionOnlinePlayerDto> toPlayerDtos(List<TensionParticipantState> states, Set<Long> answeredIds) {
        return states.stream().map(ps -> new TensionOnlinePlayerDto(
                ps.getParticipant().getId(), ps.getParticipant().getDisplayName(), ps.getParticipant().getColor(),
                roomService.isConnected(ps.getParticipant()), answeredIds.contains(ps.getParticipant().getId()),
                ps.getTotalScore()
        )).collect(Collectors.toList());
    }
}
