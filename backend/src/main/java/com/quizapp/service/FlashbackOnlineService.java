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
 * Online (separate-device) Flashback. Everyone active always guesses every
 * round (no elimination, unlike Bullseye) - and unlike Tension/Imposter/Grid
 * Battle/Starting XI Battle, there's no turn order at all: anyone can submit
 * their guess for the current hint whenever they like, in any order. A hint's
 * guessing pass simply waits until every participant has answered it (see
 * getState's answeredIds/allAnswered), the same "everyone answers, then
 * reveal" shape Tension uses for a question, just without serializing who
 * goes first. The one real wrinkle: a hint's guessing pass doesn't always end
 * the round the way a Tension/Bullseye round always does once everyone's
 * answered - if nobody's exact and hints remain, it silently advances to the
 * next hint instead (see getState's loop) and only actually "reveals" once
 * someone's exact or the last hint's been reached, mirroring
 * FlashbackGame.vue's pass-and-play advanceTurn exactly.
 *
 * Trust model: unlike Bullseye, the target year is genuinely withheld from
 * every client until the round resolves - there's no autocomplete/search
 * that would need it early the way Bullseye's answer-picker does, so there's
 * no reason to trade that secrecy away for online play the way Bullseye does.
 */
@Service
public class FlashbackOnlineService {

    // Random picks favour boards that have a version in the player\'s language (see config/LanguagePreference).
    @org.springframework.beans.factory.annotation.Autowired
    private com.quizapp.config.LanguagePreference languagePreference;

    private static final int DEFAULT_ROUNDS = 5;
    private static final int MIN_ROUNDS = 1;
    private static final int MAX_ROUNDS = 10;

    private final GameRoomRepository gameRoomRepository;
    private final FlashbackRoomStateRepository roomStateRepository;
    private final FlashbackParticipantStateRepository participantStateRepository;
    private final FlashbackRoundGuessRepository roundGuessRepository;
    private final FlashbackYearRepository flashbackYearRepository;
    private final RoomService roomService;
    private final GamePlayEventService gamePlayEventService;

    private final TurnTimerService turnTimerService;

    public FlashbackOnlineService(GameRoomRepository gameRoomRepository,
                                   FlashbackRoomStateRepository roomStateRepository,
                                   FlashbackParticipantStateRepository participantStateRepository,
                                   FlashbackRoundGuessRepository roundGuessRepository,
                                   FlashbackYearRepository flashbackYearRepository,
                                   RoomService roomService,
                                   GamePlayEventService gamePlayEventService,
                                   TurnTimerService turnTimerService) {
        this.turnTimerService = turnTimerService;
        this.gameRoomRepository = gameRoomRepository;
        this.roomStateRepository = roomStateRepository;
        this.participantStateRepository = participantStateRepository;
        this.roundGuessRepository = roundGuessRepository;
        this.flashbackYearRepository = flashbackYearRepository;
        this.roomService = roomService;
        this.gamePlayEventService = gamePlayEventService;
    }

    @Transactional
    public void initializeYearSequence(GameRoom room, Integer numRounds) {
        int count = (numRounds != null && numRounds >= MIN_ROUNDS && numRounds <= MAX_ROUNDS) ? numRounds : DEFAULT_ROUNDS;
        List<Long> eligible = new ArrayList<>(flashbackYearRepository.findEligibleIds());
        if (eligible.size() < count) {
            throw new IllegalArgumentException("Ikke nok Flashback-år tilgjengelige ennå - be en administrator legge til flere.");
        }
        Collections.shuffle(eligible);
        eligible = languagePreference.preferTranslated(com.quizapp.model.ContentTranslation.TYPE_FLASHBACK, eligible);
        FlashbackRoomState state = new FlashbackRoomState();
        state.setRoom(room);
        state.setYearIds(eligible.stream().limit(count).collect(Collectors.toList()));
        roomStateRepository.save(state);
    }

    /** "Play again" (see RoomController#restart) - see
     *  TensionOnlineService#restartForReplay, same reasoning. */
    @Transactional
    public void restartForReplay(GameRoom room) {
        Integer previousCount = roomStateRepository.findByRoom_Id(room.getId())
                .map(s -> s.getYearIds().size())
                .orElse(null);
        roomStateRepository.findByRoom_Id(room.getId()).ifPresent(state -> {
            roundGuessRepository.deleteByRoomState_Id(state.getId());
            participantStateRepository.deleteByRoomState_Id(state.getId());
            roomStateRepository.delete(state);
        });
        // See TensionOnlineService#restartForReplay's comment on why this
        // flush isn't optional - without it the insert below (same room_id,
        // unique-constrained) flushes before the delete above and fails.
        roomStateRepository.flush();
        initializeYearSequence(room, previousCount);
    }

    // Host-only removal of a stuck/disconnected participant (see
    // RoomController#kick) - see TensionOnlineService#kick for the full
    // reasoning on why no turn-order patchup is needed afterward.
    @Transactional
    public void kick(GameRoom room, Long participantId) {
        roundGuessRepository.deleteByParticipant_Id(participantId);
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
        FlashbackRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new IllegalStateException("Dette rommet er ikke satt opp ennå."));

        for (GameRoomParticipant p : room.getParticipants()) {
            FlashbackParticipantState ps = new FlashbackParticipantState();
            ps.setRoomState(state);
            ps.setParticipant(p);
            participantStateRepository.save(ps);
        }
        room.setStatus(RoomStatus.IN_PROGRESS);
        gameRoomRepository.save(room);
    }

    @Transactional
    public FlashbackOnlineStateDto getState(GameRoom room, String requestingEmail) {
        GameRoomParticipant me = roomService.requireParticipant(room, requestingEmail);
        roomService.touch(me);

        FlashbackOnlineStateDto dto = new FlashbackOnlineStateDto();
        dto.setRoomCode(room.getRoomCode());
        dto.setStatus(room.getStatus());
        dto.setYourParticipantId(me.getId());

        if (room.getStatus() == RoomStatus.WAITING) {
            return dto;
        }

        FlashbackRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Fant ingen spilltilstand for dette rommet"));
        List<FlashbackParticipantState> participantStates = participantStateRepository.findByRoomState_Id(state.getId());

        dto.setTotalRounds(state.getYearIds().size());
        dto.setCurrentRoundIndex(state.getCurrentRoundIndex());
        dto.setFinished(state.isFinished());

        if (state.isFinished()) {
            dto.setPlayers(toPlayerDtos(participantStates, Set.of()));
            return dto;
        }

        FlashbackYear year = flashbackYearRepository.findById(state.getYearIds().get(state.getCurrentRoundIndex()))
                .orElseThrow(() -> new ResourceNotFoundException("Fant ikke år for denne runden"));
        List<String> allHints = year.getHints();
        dto.setYearId(year.getId());

        int participantCount = room.getParticipants().size();

        // A hint's guessing pass can resolve into "everyone answered, but
        // nobody's exact and hints remain" - that's not a reveal, just a
        // silent move to the next hint (see class comment), so this loops
        // rather than returning after a single pass.
        while (true) {
            dto.setHintIndex(state.getCurrentHintIndex());
            dto.setVisibleHints(allHints.subList(0, state.getCurrentHintIndex() + 1));

            List<FlashbackRoundGuess> allGuessesThisRound = roundGuessRepository.findByRoomState_IdOrderByIdAsc(state.getId());

            List<FlashbackRoundGuess> thisHintGuesses = allGuessesThisRound.stream()
                    .filter(g -> g.getHintIndex() == state.getCurrentHintIndex())
                    .collect(Collectors.toList());
            Set<Long> answeredIds = thisHintGuesses.stream().map(g -> g.getParticipant().getId()).collect(Collectors.toSet());
            boolean allAnswered = answeredIds.size() >= participantCount;

            if (!allAnswered) {
                // Everyone guesses at the same time here, so the timer runs per hint: when it runs out,
                // whoever hasn't guessed yet passes (a guess that can never be closest), and the hint
                // resolves like any other once everyone's in.
                String turnKey = "F:" + state.getId() + ":" + state.getCurrentRoundIndex() + ":" + state.getCurrentHintIndex();
                TurnTimerService.Result timer = turnTimerService.check(room, turnKey);
                if (timer.expired()) {
                    for (GameRoomParticipant p : room.getParticipants()) {
                        if (answeredIds.contains(p.getId())) continue;
                        FlashbackRoundGuess pass = new FlashbackRoundGuess();
                        pass.setRoomState(state);
                        pass.setParticipant(p);
                        pass.setGuessedYear(0);
                        pass.setHintIndex(state.getCurrentHintIndex());
                        pass.setPassed(true);
                        roundGuessRepository.save(pass);
                    }
                    FlashbackOnlineStateDto next = getState(room, requestingEmail);
                    next.setTurnTimedOut(true);
                    return next;
                }
                dto.setTurnTimer(timer.timer());
                dto.setRoundRevealed(false);
                // Only earlier hints' guesses are exposed here - the current
                // hint's guesses stay hidden from everyone (including a
                // player who's already submitted seeing someone else's)
                // until the whole table has answered it, same instant it
                // actually "reveals" below. submitGuess's own duplicate-year
                // check already only looks at hintIndex < currentHintIndex
                // for exactly this reason, so nothing else needs to change.
                dto.setGuesses(allGuessesThisRound.stream()
                        .filter(g -> g.getHintIndex() < state.getCurrentHintIndex())
                        .map(g -> new FlashbackOnlineGuessDto(g.getParticipant().getDisplayName(), g.isPassed() ? null : g.getGuessedYear(), g.getHintIndex()))
                        .collect(Collectors.toList()));
                dto.setPlayers(toPlayerDtos(participantStates, answeredIds));
                return dto;
            }

            // Everyone's answered the current hint - safe to reveal it
            // alongside every earlier hint's guesses.
            dto.setGuesses(allGuessesThisRound.stream()
                    .map(g -> new FlashbackOnlineGuessDto(g.getParticipant().getDisplayName(), g.isPassed() ? null : g.getGuessedYear(), g.getHintIndex()))
                    .collect(Collectors.toList()));

            Map<Long, Integer> distanceByParticipant = new HashMap<>();
            for (FlashbackRoundGuess g : thisHintGuesses) {
                if (g.isPassed()) continue; // ran out of time - can't be closest
                distanceByParticipant.put(g.getParticipant().getId(), Math.abs(g.getGuessedYear() - year.getYear()));
            }
            // everyone passed on this hint: nobody is closest - the next hint, or a round with no winner
            int minDistance = distanceByParticipant.isEmpty() ? Integer.MAX_VALUE : Collections.min(distanceByParticipant.values());

            if (minDistance > 0 && state.getCurrentHintIndex() < allHints.size() - 1) {
                // Nobody nailed it and there's more to reveal - move on, no
                // scoring yet. The next loop iteration re-checks against the
                // new (empty) set of guesses for the new hint.
                state.setCurrentHintIndex(state.getCurrentHintIndex() + 1);
                roomStateRepository.save(state);
                continue;
            }

            // Resolved - either an exact match, or the last hint's exhausted
            // with nobody exact, either way the round ends here. Ties (at
            // either distance 0 or the nonzero minimum) all share the point.
            List<String> winnerNames = thisHintGuesses.stream()
                    .filter(g -> !g.isPassed() && distanceByParticipant.get(g.getParticipant().getId()) == minDistance)
                    .map(g -> g.getParticipant().getDisplayName())
                    .distinct()
                    .collect(Collectors.toList());
            int points = allHints.size() - state.getCurrentHintIndex();

            dto.setRoundRevealed(true);
            dto.setYear(year.getYear());
            dto.setRoundWinners(winnerNames);
            dto.setPointsAwarded(points);
            dto.setWasExactMatch(minDistance == 0);

            if (!state.isRoundResolved()) {
                Set<String> winnerSet = new HashSet<>(winnerNames);
                for (FlashbackParticipantState ps : participantStates) {
                    if (winnerSet.contains(ps.getParticipant().getDisplayName())) {
                        ps.setTotalScore(ps.getTotalScore() + points);
                        participantStateRepository.save(ps);
                    }
                }
                state.setRoundResolved(true);
                roomStateRepository.save(state);
                participantStates = participantStateRepository.findByRoomState_Id(state.getId());
            }
            dto.setPlayers(toPlayerDtos(participantStates, Set.of()));
            return dto;
        }
    }

    @Transactional
    public FlashbackOnlineStateDto submitGuess(GameRoom room, String requestingEmail, int guessedYear) {
        GameRoomParticipant me = roomService.requireParticipant(room, requestingEmail);
        FlashbackOnlineStateDto currentView = getState(room, requestingEmail);

        if (currentView.isFinished()) throw new IllegalStateException("Dette spillet er allerede ferdig.");
        if (currentView.isRoundRevealed()) throw new IllegalStateException("Denne runden er allerede ferdig.");

        FlashbackRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Fant ingen spilltilstand for dette rommet"));

        // No turn order any more - anyone can guess whenever they like. The
        // one thing still worth guarding against is the same person
        // submitting twice for the current hint (turn order used to prevent
        // this as a side effect; now it needs its own explicit check).
        if (roundGuessRepository.existsByRoomState_IdAndHintIndexAndParticipant_Id(state.getId(), state.getCurrentHintIndex(), me.getId())) {
            throw new IllegalStateException("Du har allerede svart på dette hintet - vent på de andre.");
        }

        // Only a year from an earlier, already-resolved hint is blocked as a
        // duplicate - a guess on the hint still in progress is never blocked,
        // since nothing's provably wrong yet until everyone's answered it
        // (that's exactly what lets two players legitimately tie). Same rule
        // as FlashbackGame.vue's pass-and-play submitCurrentGuess.
        boolean duplicate = currentView.getGuesses().stream()
                .anyMatch(g -> g.getYear() != null && g.getYear() == guessedYear && g.getHintIndex() < currentView.getHintIndex());
        if (duplicate) {
            throw new IllegalStateException("Det året er allerede gjettet på et tidligere hint denne runden.");
        }

        FlashbackRoundGuess guess = new FlashbackRoundGuess();
        guess.setRoomState(state);
        guess.setParticipant(me);
        guess.setGuessedYear(guessedYear);
        guess.setHintIndex(state.getCurrentHintIndex());
        roundGuessRepository.save(guess);

        return getState(room, requestingEmail);
    }

    @Transactional
    public FlashbackOnlineStateDto nextRound(GameRoom room, String requestingEmail) {
        if (!room.getHostEmail().equals(requestingEmail)) {
            throw new IllegalStateException("Bare verten kan gå videre til neste runde.");
        }
        FlashbackOnlineStateDto current = getState(room, requestingEmail);
        if (!current.isRoundRevealed()) {
            throw new IllegalStateException("Denne runden er ikke ferdig ennå.");
        }

        FlashbackRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Fant ingen spilltilstand for dette rommet"));

        roundGuessRepository.deleteByRoomState_Id(state.getId());
        state.setRoundResolved(false);
        state.setCurrentHintIndex(0);

        if (state.getCurrentRoundIndex() + 1 >= state.getYearIds().size()) {
            state.setFinished(true);
            room.setStatus(RoomStatus.FINISHED);
            gameRoomRepository.save(room);
            gamePlayEventService.record(BattleGameType.FLASHBACK);
        } else {
            state.setCurrentRoundIndex(state.getCurrentRoundIndex() + 1);
        }
        roomStateRepository.save(state);
        return getState(room, requestingEmail);
    }

    /**
     * Host-only: replaces this round's year with a different random one - for when
     * the group has already seen the current clues. Only allowed while the round is
     * untouched (first hint showing, nobody's guessed), since swapping later would
     * silently throw guesses away. A year already used in this game is never picked.
     */
    @Transactional
    public FlashbackOnlineStateDto rerollYear(GameRoom room, String requestingEmail) {
        if (!room.getHostEmail().equals(requestingEmail)) {
            throw new IllegalStateException("Bare verten kan bytte året.");
        }
        FlashbackRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Fant ingen spilltilstand for dette rommet"));
        if (room.getStatus() != RoomStatus.IN_PROGRESS || state.isFinished()) {
            throw new IllegalStateException("Det er ingen runde i gang å bytte.");
        }
        if (state.isRoundResolved() || state.getCurrentHintIndex() > 0
                || !roundGuessRepository.findByRoomState_IdOrderByIdAsc(state.getId()).isEmpty()) {
            throw new IllegalStateException("Det er for sent å bytte - noen har allerede gjettet denne runden.");
        }

        List<Long> candidates = new ArrayList<>(flashbackYearRepository.findEligibleIds());
        candidates.removeAll(state.getYearIds());
        if (candidates.isEmpty()) {
            throw new IllegalStateException("Ingen andre år igjen å bytte til.");
        }
        Collections.shuffle(candidates);
        candidates = languagePreference.preferTranslated(com.quizapp.model.ContentTranslation.TYPE_FLASHBACK, candidates);
        state.getYearIds().set(state.getCurrentRoundIndex(), candidates.get(0));
        roomStateRepository.save(state);
        return getState(room, requestingEmail);
    }

    private List<FlashbackOnlinePlayerDto> toPlayerDtos(List<FlashbackParticipantState> states, Set<Long> answeredCurrentHintIds) {
        return states.stream().map(ps -> new FlashbackOnlinePlayerDto(
                ps.getParticipant().getId(), ps.getParticipant().getDisplayName(), ps.getParticipant().getColor(),
                roomService.isConnected(ps.getParticipant()), ps.getTotalScore(),
                answeredCurrentHintIds.contains(ps.getParticipant().getId())
        )).collect(Collectors.toList());
    }
}
