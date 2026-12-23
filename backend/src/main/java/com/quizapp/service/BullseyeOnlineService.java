package com.quizapp.service;

import com.quizapp.dto.*;
import com.quizapp.exception.ResourceNotFoundException;
import com.quizapp.model.*;
import com.quizapp.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Online (separate-device) Bullseye. Structurally close to TensionOnlineService
 * (poll for state, submit-then-lazily-resolve-on-read, host advances), with two
 * real differences: the active participant pool shrinks by one every round
 * (someone's eliminated each time, so turn rotation and "has everyone answered"
 * both operate over the CURRENT active list, never the room's full participant
 * list), and the round sequence isn't picked until the room actually starts,
 * since its length depends on the final headcount (see startGame).
 *
 * Trust model: same as pass-and-play's BullseyeGame.vue - the full answer key
 * (every entry's real stat value) ships with the round the moment it starts,
 * not gated behind reveal. That's what lets the answer-picker's search work
 * immediately, and it's a deliberate, already-accepted trade-off for this game
 * (see BullseyeRoundStateDto/BullseyePlayService). What's NOT trusted to the
 * client is the actual scoring/elimination outcome - submitAnswer only ever
 * stores the raw guessed name, and getState resolves who's eliminated
 * server-side by matching every guess against the real entries itself.
 */
@Service
public class BullseyeOnlineService {

    // Random picks favour boards that have a version in the player\'s language (see config/LanguagePreference).
    @org.springframework.beans.factory.annotation.Autowired
    private com.quizapp.config.LanguagePreference languagePreference;

    private final GameRoomRepository gameRoomRepository;
    private final BullseyeRoomStateRepository roomStateRepository;
    private final BullseyeParticipantStateRepository participantStateRepository;
    private final BullseyeRoundAnswerRepository roundAnswerRepository;
    private final BullseyeQuestionRepository bullseyeQuestionRepository;
    private final BullseyePlayService bullseyePlayService;
    private final RoomService roomService;
    private final GamePlayEventService gamePlayEventService;

    private final SubjectNameService subjectNameService;
    private final TurnTimerService turnTimerService;

    public BullseyeOnlineService(GameRoomRepository gameRoomRepository,
                                  BullseyeRoomStateRepository roomStateRepository,
                                  BullseyeParticipantStateRepository participantStateRepository,
                                  BullseyeRoundAnswerRepository roundAnswerRepository,
                                  BullseyeQuestionRepository bullseyeQuestionRepository,
                                  BullseyePlayService bullseyePlayService,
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
        this.bullseyeQuestionRepository = bullseyeQuestionRepository;
        this.bullseyePlayService = bullseyePlayService;
        this.roomService = roomService;
        this.gamePlayEventService = gamePlayEventService;
    }

    /**
     * "Play again" (see RoomController#restart) - just tears down the
     * finished round's state; unlike every other online game, Bullseye has
     * no separate initialize-at-create step to re-run (its round count is
     * only known once the roster is final - see startGame's own comment), so
     * the very next call to startGame() picks a fresh question sequence from
     * scratch, same as it always does.
     */
    @Transactional
    public void restartForReplay(GameRoom room) {
        roomStateRepository.findByRoom_Id(room.getId()).ifPresent(state -> {
            roundAnswerRepository.deleteByRoomState_Id(state.getId());
            participantStateRepository.deleteByRoomState_Id(state.getId());
            roomStateRepository.delete(state);
        });
    }

    // Host-only removal of a stuck/disconnected participant (see
    // RoomController#kick) - see TensionOnlineService#kick for the full
    // reasoning on why no turn-order patchup is needed afterward.
    @Transactional
    public void kick(GameRoom room, Long participantId) {
        roundAnswerRepository.deleteByParticipant_Id(participantId);
        participantStateRepository.deleteByParticipant_Id(participantId);
        roomService.removeParticipant(room, participantId);
    }

    /**
     * Picks the room's variant at create time (see RoomController#create). The
     * points variant ("uten eliminasjon"): nobody is knocked out, there's one
     * round per player, and each round hands out placement points - 1 for the
     * closest guess, 2 for the next, and so on, with equal distances sharing the
     * better place (1, 2, 2, 4). Lowest total after the last round wins.
     */
    @Transactional
    public void setPointsMode(GameRoom room, boolean pointsMode) {
        room.setBullseyePointsMode(pointsMode);
        gameRoomRepository.save(room);
    }

    @Transactional
    public void startGame(GameRoom room, String requestingEmail) {
        if (!room.getHostEmail().equals(requestingEmail)) {
            throw new IllegalStateException("Bare verten kan starte spillet.");
        }
        int playerCount = room.getParticipants().size();
        if (playerCount < 2) {
            throw new IllegalStateException("Det trengs minst 2 spillere for å starte.");
        }

        // Exactly one elimination per round, so a game with N players always
        // needs N-1 rounds - only known now that the roster's actually final.
        // The points variant eliminates nobody and plays one round per player.
        int roundCount = room.isBullseyePointsMode() ? playerCount : playerCount - 1;
        List<Long> eligible = new ArrayList<>(bullseyeQuestionRepository.findBattleEligibleIds());
        if (eligible.size() < roundCount) {
            throw new IllegalStateException(
                    "Ikke nok Bullseye-spørsmål tilgjengelige for " + playerCount + " spillere ennå - be en administrator legge til flere.");
        }
        Collections.shuffle(eligible);
        eligible = languagePreference.preferTranslated(com.quizapp.model.ContentTranslation.TYPE_BULLSEYE, eligible);
        List<Long> questionIds = eligible.stream().limit(roundCount).collect(Collectors.toList());

        BullseyeRoomState state = new BullseyeRoomState();
        state.setRoom(room);
        state.setQuestionIds(questionIds);
        roomStateRepository.save(state);

        for (GameRoomParticipant p : room.getParticipants()) {
            BullseyeParticipantState ps = new BullseyeParticipantState();
            ps.setRoomState(state);
            ps.setParticipant(p);
            participantStateRepository.save(ps);
        }
        room.setStatus(RoomStatus.IN_PROGRESS);
        gameRoomRepository.save(room);
    }

    @Transactional
    public BullseyeOnlineStateDto getState(GameRoom room, String requestingEmail) {
        GameRoomParticipant me = roomService.requireParticipant(room, requestingEmail);
        roomService.touch(me);

        BullseyeOnlineStateDto dto = new BullseyeOnlineStateDto();
        dto.setRoomCode(room.getRoomCode());
        dto.setStatus(room.getStatus());
        dto.setYourParticipantId(me.getId());
        dto.setPointsMode(room.isBullseyePointsMode());

        if (room.getStatus() == RoomStatus.WAITING) {
            return dto;
        }

        BullseyeRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Fant ingen spilltilstand for dette rommet"));
        List<BullseyeParticipantState> participantStates = participantStateRepository.findByRoomState_Id(state.getId());

        dto.setTotalQuestions(state.getQuestionIds().size());
        dto.setCurrentQuestionIndex(state.getCurrentQuestionIndex());
        dto.setFinished(state.isFinished());

        if (state.isFinished()) {
            dto.setPlayers(toPlayerDtos(participantStates, Collections.emptySet()));
            return dto;
        }

        Long currentQuestionId = state.getQuestionIds().get(state.getCurrentQuestionIndex());
        BullseyeRoundStateDto question = bullseyePlayService.getMultiplayerStartState(currentQuestionId);
        dto.setQuestionId(currentQuestionId);
        dto.setSport(question.getSport());
        dto.setTargetValue(question.getTargetValue());
        dto.setStatLabel(question.getStatLabel());
        dto.setGroupDigits(question.isGroupDigits());
        dto.setQuestionUpdatedAt(question.getUpdatedAt());
        dto.setEntries(question.getEntries());

        List<BullseyeParticipantState> active = participantStates.stream()
                .filter(ps -> !ps.isEliminated())
                .collect(Collectors.toList());
        List<GameRoomParticipant> activeOrdered = active.stream()
                .map(BullseyeParticipantState::getParticipant)
                .sorted(Comparator.comparingInt(GameRoomParticipant::getJoinOrder))
                .collect(Collectors.toList());

        List<BullseyeRoundAnswer> roundAnswers = roundAnswerRepository.findByRoomState_IdOrderByIdAsc(state.getId());
        Set<Long> answeredIds = roundAnswers.stream().map(a -> a.getParticipant().getId()).collect(Collectors.toSet());
        dto.setPlayers(toPlayerDtos(participantStates, answeredIds));
        dto.setAnswersSoFar(roundAnswers.stream()
                .map(a -> new BullseyeOnlineAnswerDto(a.getParticipant().getDisplayName(), a.getGuessedName()))
                .collect(Collectors.toList()));

        boolean allAnswered = answeredIds.size() >= activeOrdered.size();
        dto.setRoundRevealed(allAnswered);

        if (!allAnswered) {
            int idx = state.getCurrentTurnParticipantIndex();
            GameRoomParticipant onTurn = null;
            for (int tries = 0; tries < activeOrdered.size(); tries++) {
                GameRoomParticipant candidate = activeOrdered.get(idx % activeOrdered.size());
                if (!answeredIds.contains(candidate.getId())) {
                    dto.setCurrentTurnParticipantId(candidate.getId());
                    onTurn = candidate;
                    break;
                }
                idx++;
            }
            if (onTurn != null) {
                String turnKey = "B:" + state.getId() + ":" + state.getCurrentQuestionIndex() + ":" + roundAnswers.size()
                        + ":" + onTurn.getId();
                TurnTimerService.Result timer = turnTimerService.check(room, turnKey);
                if (timer.expired()) {
                    // Time's up = no name at all: it matches no entry, so it counts as a value of 0 - the
                    // same as any name that isn't in the pool (usually far off; in elimination, likely out).
                    recordAnswer(state, onTurn, "");
                    BullseyeOnlineStateDto next = getState(room, requestingEmail);
                    next.setTurnTimedOut(true);
                    return next;
                }
                dto.setTurnTimer(timer.timer());
            }
            return dto;
        }

        // Everyone active has answered - resolve rankings/elimination against the
        // real entries. Recomputed on every poll once revealed (cheap, small
        // lists) so every device sees identical results without a race; only the
        // actual elimination write is guarded by roundResolved, below.
        Map<String, BullseyeEntryViewDto> entryByName = question.getEntries().stream()
                .collect(Collectors.toMap(e -> e.getAthleteName().toLowerCase(), e -> e, (a, b) -> a));

        List<Map.Entry<BullseyeRoundAnswer, Integer>> withDistance = new ArrayList<>();
        for (BullseyeRoundAnswer answer : roundAnswers) {
            BullseyeEntryViewDto matched = entryByName.get(answer.getGuessedName().trim().toLowerCase());
            int statValue = (matched != null && matched.getStatValue() != null) ? matched.getStatValue() : 0;
            withDistance.add(Map.entry(answer, Math.abs(statValue - question.getTargetValue())));
        }
        boolean pointsMode = room.isBullseyePointsMode();
        // Farthest first so the loser (index 0) and tie-break (earliest submission,
        // already guaranteed by findByRoomState_IdOrderByIdAsc's input order,
        // preserved by List.sort's stability) are both easy to read off.
        withDistance.sort((a, b) -> b.getValue() - a.getValue());
        // Nobody's eliminated in the points variant.
        BullseyeRoundAnswer eliminatedAnswer = pointsMode ? null : withDistance.get(0).getKey();
        Map<Long, Integer> placements = pointsMode ? sharedPlacements(withDistance) : Collections.emptyMap();

        // The reveal (BullseyeReveal.vue) numbers its rows 1, 2, 3... closest first,
        // same as pass-and-play - so the results go out in that order: by distance,
        // equal distances in submission order (roundAnswers' own order, kept by the
        // stable sort). Only the list's order changes; who's eliminated is still
        // read off withDistance (farthest first) above.
        List<Map.Entry<BullseyeRoundAnswer, Integer>> closestFirst = new ArrayList<>();
        for (BullseyeRoundAnswer answer : roundAnswers) {
            withDistance.stream().filter(e -> e.getKey() == answer).findFirst().ifPresent(closestFirst::add);
        }
        closestFirst.sort(Comparator.comparingInt(Map.Entry::getValue));

        List<BullseyeOnlineResultDto> results = new ArrayList<>();
        for (Map.Entry<BullseyeRoundAnswer, Integer> entry : closestFirst) {
            BullseyeRoundAnswer answer = entry.getKey();
            BullseyeEntryViewDto matched = entryByName.get(answer.getGuessedName().trim().toLowerCase());
            int statValue = (matched != null && matched.getStatValue() != null) ? matched.getStatValue() : 0;
            BullseyeOnlineResultDto result = new BullseyeOnlineResultDto(
                    answer.getParticipant().getId(), answer.getParticipant().getDisplayName(), answer.getGuessedName(),
                    statValue, entry.getValue(), answer == eliminatedAnswer);
            if (pointsMode) result.setPlacement(placements.get(answer.getParticipant().getId()));
            results.add(result);
        }
        dto.setRoundResults(results);
        dto.setBullseyeAnswers(computeTruth(question, roundAnswers));

        if (!state.isRoundResolved() && pointsMode) {
            for (BullseyeParticipantState ps : participantStates) {
                Integer placement = placements.get(ps.getParticipant().getId());
                if (placement == null) continue;
                ps.setPoints(ps.getPoints() + placement);
                participantStateRepository.save(ps);
            }
            state.setRoundResolved(true);
            roomStateRepository.save(state);
            dto.setPlayers(toPlayerDtos(participantStateRepository.findByRoomState_Id(state.getId()), answeredIds));
        } else if (!state.isRoundResolved()) {
            BullseyeParticipantState eliminatedState = participantStates.stream()
                    .filter(ps -> ps.getParticipant().getId().equals(eliminatedAnswer.getParticipant().getId()))
                    .findFirst().orElse(null);
            if (eliminatedState != null) {
                eliminatedState.setEliminated(true);
                eliminatedState.setEliminatedAtRound(state.getCurrentQuestionIndex() + 1);
                participantStateRepository.save(eliminatedState);
            }
            state.setRoundResolved(true);
            roomStateRepository.save(state);
            dto.setPlayers(toPlayerDtos(participantStateRepository.findByRoomState_Id(state.getId()), answeredIds));
        }

        return dto;
    }

    @Transactional
    public BullseyeOnlineStateDto submitAnswer(GameRoom room, String requestingEmail, String guessedName) {
        GameRoomParticipant me = roomService.requireParticipant(room, requestingEmail);
        BullseyeOnlineStateDto currentView = getState(room, requestingEmail);

        if (currentView.isFinished()) throw new IllegalStateException("Dette spillet er allerede ferdig.");
        if (currentView.isRoundRevealed()) throw new IllegalStateException("Denne runden er allerede ferdig.");
        if (!me.getId().equals(currentView.getCurrentTurnParticipantId())) {
            throw new IllegalStateException("Det er ikke din tur.");
        }

        // a Norwegian subject name counts as the subject itself - stored as the English name every entry uses
        String trimmed = subjectNameService.toBaseName(guessedName.trim()).trim();
        boolean duplicate = currentView.getAnswersSoFar().stream()
                .anyMatch(a -> a.getGuessedName().equalsIgnoreCase(trimmed));
        if (duplicate) {
            throw new IllegalStateException("Noen har allerede gjettet det navnet denne runden.");
        }

        BullseyeRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Fant ingen spilltilstand for dette rommet"));

        recordAnswer(state, me, trimmed);
        return getState(room, requestingEmail);
    }

    // One player's guess for this round, and the turn passed on. An empty name is a turn that ran out of
    // time (see getState).
    private void recordAnswer(BullseyeRoomState state, GameRoomParticipant who, String guessedName) {
        BullseyeRoundAnswer answer = new BullseyeRoundAnswer();
        answer.setRoomState(state);
        answer.setParticipant(who);
        answer.setGuessedName(guessedName);
        roundAnswerRepository.save(answer);

        List<BullseyeParticipantState> active = participantStateRepository.findByRoomState_Id(state.getId()).stream()
                .filter(ps -> !ps.isEliminated())
                .collect(Collectors.toList());
        int activeCount = active.size();
        state.setCurrentTurnParticipantIndex(state.getCurrentTurnParticipantIndex() + 1 < activeCount
                ? state.getCurrentTurnParticipantIndex() + 1 : 0);
        roomStateRepository.save(state);
    }

    @Transactional
    public BullseyeOnlineStateDto nextRound(GameRoom room, String requestingEmail) {
        if (!room.getHostEmail().equals(requestingEmail)) {
            throw new IllegalStateException("Bare verten kan gå videre til neste runde.");
        }
        BullseyeOnlineStateDto current = getState(room, requestingEmail);
        if (!current.isRoundRevealed()) {
            throw new IllegalStateException("Ikke alle har svart ennå.");
        }

        BullseyeRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Fant ingen spilltilstand for dette rommet"));

        roundAnswerRepository.deleteByRoomState_Id(state.getId());
        state.setRoundResolved(false);

        if (state.getCurrentQuestionIndex() + 1 >= state.getQuestionIds().size()) {
            state.setFinished(true);
            room.setStatus(RoomStatus.FINISHED);
            gameRoomRepository.save(room);
            gamePlayEventService.record(BattleGameType.BULLSEYE);
        } else {
            state.setCurrentQuestionIndex(state.getCurrentQuestionIndex() + 1);
            // Rotate who starts each round among whoever's still active, same
            // "roundIndex % activeCount" convention BullseyeGame.vue's
            // rotatedActivePlayers already uses for pass-and-play.
            long activeCount = participantStateRepository.findByRoomState_Id(state.getId()).stream()
                    .filter(ps -> !ps.isEliminated()).count();
            state.setCurrentTurnParticipantIndex(activeCount == 0 ? 0 : (int) (state.getCurrentQuestionIndex() % activeCount));
        }
        roomStateRepository.save(state);
        return getState(room, requestingEmail);
    }

    /**
     * Points variant: participantId -> this round's placement, which is also the
     * points it scores. Shared places for equal distances, the next distinct one
     * skipping ahead (standard competition ranking: 1, 2, 2, 4) - so a tie never
     * costs either player anything compared with an outright win of that place,
     * and the order people answered in plays no part.
     */
    static Map<Long, Integer> sharedPlacements(List<Map.Entry<BullseyeRoundAnswer, Integer>> withDistance) {
        List<Map.Entry<BullseyeRoundAnswer, Integer>> closestFirst = new ArrayList<>(withDistance);
        closestFirst.sort(Comparator.comparingInt(Map.Entry::getValue));
        Map<Long, Integer> out = new HashMap<>();
        int place = 0;
        for (int i = 0; i < closestFirst.size(); i++) {
            if (i == 0 || !closestFirst.get(i).getValue().equals(closestFirst.get(i - 1).getValue())) {
                place = i + 1;
            }
            out.put(closestFirst.get(i).getKey().getParticipant().getId(), place);
        }
        return out;
    }

    // The actual best possible answer(s) in the whole pool, annotated with who
    // (if anyone) guessed each one - mirrors BullseyeGame.vue's
    // bullseyeAnswersWithFoundState computed value, just built server-side here.
    private List<BullseyeOnlineTruthDto> computeTruth(BullseyeRoundStateDto question, List<BullseyeRoundAnswer> roundAnswers) {
        List<BullseyeEntryViewDto> valued = question.getEntries().stream()
                .filter(e -> e.getStatValue() != null)
                .collect(Collectors.toList());
        if (valued.isEmpty()) return Collections.emptyList();

        int minDistance = valued.stream()
                .mapToInt(e -> Math.abs(e.getStatValue() - question.getTargetValue()))
                .min().orElse(0);

        List<BullseyeOnlineTruthDto> out = new ArrayList<>();
        for (BullseyeEntryViewDto e : valued) {
            if (Math.abs(e.getStatValue() - question.getTargetValue()) != minDistance) continue;
            String foundBy = roundAnswers.stream()
                    .filter(a -> a.getGuessedName().trim().equalsIgnoreCase(e.getAthleteName()))
                    .map(a -> a.getParticipant().getDisplayName())
                    .findFirst().orElse(null);
            out.add(new BullseyeOnlineTruthDto(e.getAthleteId(), e.getAthleteName(), e.getStatValue(), foundBy));
        }
        return out;
    }

    /**
     * Host-only: replaces this round's question with a different random one - for
     * when the group has already played it. Only allowed while the round is
     * untouched (nobody's answered yet), since swapping later would silently throw
     * answers away. A question already used in this game is never picked.
     */
    @Transactional
    public BullseyeOnlineStateDto rerollQuestion(GameRoom room, String requestingEmail) {
        if (!room.getHostEmail().equals(requestingEmail)) {
            throw new IllegalStateException("Bare verten kan bytte spørsmålet.");
        }
        BullseyeRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Fant ingen spilltilstand for dette rommet"));
        if (room.getStatus() != RoomStatus.IN_PROGRESS || state.isFinished()) {
            throw new IllegalStateException("Det er ingen runde i gang å bytte.");
        }
        if (state.isRoundResolved() || !roundAnswerRepository.findByRoomState_IdOrderByIdAsc(state.getId()).isEmpty()) {
            throw new IllegalStateException("Det er for sent å bytte - noen har allerede svart denne runden.");
        }

        List<Long> candidates = new ArrayList<>(bullseyeQuestionRepository.findBattleEligibleIds());
        candidates.removeAll(state.getQuestionIds());
        if (candidates.isEmpty()) {
            throw new IllegalStateException("Ingen andre spørsmål igjen å bytte til.");
        }
        Collections.shuffle(candidates);
        candidates = languagePreference.preferTranslated(com.quizapp.model.ContentTranslation.TYPE_BULLSEYE, candidates);
        state.getQuestionIds().set(state.getCurrentQuestionIndex(), candidates.get(0));
        roomStateRepository.save(state);
        return getState(room, requestingEmail);
    }

    private List<BullseyeOnlinePlayerDto> toPlayerDtos(List<BullseyeParticipantState> states, Set<Long> answeredIds) {
        return states.stream().map(ps -> new BullseyeOnlinePlayerDto(
                ps.getParticipant().getId(), ps.getParticipant().getDisplayName(), ps.getParticipant().getColor(),
                roomService.isConnected(ps.getParticipant()), answeredIds.contains(ps.getParticipant().getId()),
                ps.isEliminated(), ps.getEliminatedAtRound(), ps.getPoints()
        )).collect(Collectors.toList());
    }
}
