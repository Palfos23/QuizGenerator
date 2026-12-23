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
public class FiveOhOneOnlineService {

    // Random picks favour boards that have a version in the player\'s language (see config/LanguagePreference).
    @org.springframework.beans.factory.annotation.Autowired
    private com.quizapp.config.LanguagePreference languagePreference;

    // Exact same set as FiveOhOneGame.vue's IMPOSSIBLE_CHECKOUTS - the nine
    // scores that can't be hit with three darts, so they score zero here too.
    private static final Set<Integer> IMPOSSIBLE_CHECKOUTS = Set.of(163, 166, 169, 172, 173, 175, 176, 178, 179);

    private final GameRoomRepository gameRoomRepository;
    private final FiveOhOneRoomStateRepository roomStateRepository;
    private final FiveOhOneParticipantStateRepository participantStateRepository;
    private final FiveOhOneThrowRepository throwRepository;
    private final FiveOhOneCategoryRepository categoryRepository;
    private final FiveOhOneCategoryService categoryService;
    private final RoomService roomService;
    private final GamePlayEventService gamePlayEventService;
    private final TurnTimerService turnTimerService;

    /** The entry id of a throw that ran out of time (entry ids start at 1) - it claims no name. */
    static final Long NO_ENTRY_ID = 0L;

    public FiveOhOneOnlineService(GameRoomRepository gameRoomRepository,
                                   FiveOhOneRoomStateRepository roomStateRepository,
                                   FiveOhOneParticipantStateRepository participantStateRepository,
                                   FiveOhOneThrowRepository throwRepository,
                                   FiveOhOneCategoryRepository categoryRepository,
                                   FiveOhOneCategoryService categoryService,
                                   RoomService roomService,
                                   GamePlayEventService gamePlayEventService,
                                   TurnTimerService turnTimerService) {
        this.turnTimerService = turnTimerService;
        this.gameRoomRepository = gameRoomRepository;
        this.roomStateRepository = roomStateRepository;
        this.participantStateRepository = participantStateRepository;
        this.throwRepository = throwRepository;
        this.categoryRepository = categoryRepository;
        this.categoryService = categoryService;
        this.roomService = roomService;
        this.gamePlayEventService = gamePlayEventService;
    }

    /** Category is decided at room-creation time, before anyone else has joined. */
    @Transactional
    public void initializeCategory(GameRoom room, Long categoryId) {
        if (categoryId == null || !categoryRepository.existsById(categoryId)) {
            throw new IllegalArgumentException("Velg en kategori å spille.");
        }
        FiveOhOneRoomState state = new FiveOhOneRoomState();
        state.setRoom(room);
        state.setCategoryId(categoryId);
        roomStateRepository.save(state);
    }

    /** The room's current category - lets the lobby show what's about to be played. */
    @Transactional(readOnly = true)
    public FiveOhOneRoomCategoryDto getRoomCategory(GameRoom room, String requestingEmail) {
        roomService.requireParticipant(room, requestingEmail);
        return currentCategoryDto(room);
    }

    /**
     * Host-only, lobby only: swaps the room's category for a different random one -
     * for when the group has already played the current one. Locked once the game
     * starts, since 501 is a single continuous countdown with no clean point to
     * change category after that.
     */
    @Transactional
    public FiveOhOneRoomCategoryDto rerollCategory(GameRoom room, String requestingEmail) {
        if (!room.getHostEmail().equals(requestingEmail)) {
            throw new IllegalStateException("Bare verten kan endre kategorien.");
        }
        if (room.getStatus() != RoomStatus.WAITING) {
            throw new IllegalStateException("Spillet har allerede startet - kategorien kan ikke endres nå.");
        }
        FiveOhOneRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Fant ingen spilltilstand for dette rommet"));

        List<Long> candidates = categoryRepository.findAllIds().stream()
                .filter(id -> !id.equals(state.getCategoryId()))
                .collect(Collectors.toList());
        if (candidates.isEmpty()) {
            throw new IllegalStateException("Det finnes ingen annen kategori å bytte til.");
        }
        Collections.shuffle(candidates);
        candidates = languagePreference.preferTranslated(com.quizapp.model.ContentTranslation.TYPE_FIVEOHONE, candidates);
        state.setCategoryId(candidates.get(0));
        roomStateRepository.save(state);
        return currentCategoryDto(room);
    }

    private FiveOhOneRoomCategoryDto currentCategoryDto(GameRoom room) {
        FiveOhOneRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Fant ingen spilltilstand for dette rommet"));
        String title = categoryRepository.findTitleById(state.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Den kategorien finnes ikke lenger."));
        return new FiveOhOneRoomCategoryDto(state.getCategoryId(), title);
    }

    /**
     * "Play again" (see RoomController#restart) - tears down the finished
     * round's state and re-initializes with the same category (there's no
     * "count" to replay here the way the multi-round games have - 501 is one
     * continuous countdown per category, so reusing the same one is the
     * closest thing to a rematch, not a random re-roll of something the
     * player explicitly chose).
     */
    @Transactional
    public void restartForReplay(GameRoom room) {
        Long previousCategoryId = roomStateRepository.findByRoom_Id(room.getId())
                .map(FiveOhOneRoomState::getCategoryId)
                .orElse(null);
        roomStateRepository.findByRoom_Id(room.getId()).ifPresent(state -> {
            throwRepository.deleteByRoomState_Id(state.getId());
            participantStateRepository.deleteByRoomState_Id(state.getId());
            roomStateRepository.delete(state);
        });
        // See TensionOnlineService#restartForReplay's comment on why this
        // flush isn't optional - without it the insert below (same room_id,
        // unique-constrained) flushes before the delete above and fails.
        roomStateRepository.flush();
        initializeCategory(room, previousCategoryId);
    }

    // Host-only removal of a stuck/disconnected participant (see
    // RoomController#kick). Unlike every other online game, 501 is strictly
    // 1v1 - startGame itself refuses anything but exactly 2 players - so
    // kicking either one doesn't leave a "continue with who's left" case to
    // handle the way the others do; it just ends the game, same as if it had
    // been played out, so the remaining player's screen naturally shows
    // "finished" on its next poll instead of waiting forever on an opponent
    // who's never coming back.
    @Transactional
    public void kick(GameRoom room, Long participantId) {
        roomStateRepository.findByRoom_Id(room.getId()).ifPresent(state -> {
            throwRepository.deleteByThrownBy_Id(participantId);
            state.setFinished(true);
            roomStateRepository.save(state);
        });
        participantStateRepository.deleteByParticipant_Id(participantId);
        room.setStatus(RoomStatus.FINISHED);
        gameRoomRepository.save(room);
        roomService.removeParticipant(room, participantId);
    }

    @Transactional
    public void startGame(GameRoom room, String requestingEmail) {
        if (!room.getHostEmail().equals(requestingEmail)) {
            throw new IllegalStateException("Bare verten kan starte spillet.");
        }
        if (room.getParticipants().size() != 2) {
            throw new IllegalStateException("501 trenger nøyaktig 2 spillere for å starte.");
        }
        FiveOhOneRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new IllegalStateException("Dette rommet er ikke satt opp ennå."));

        for (GameRoomParticipant p : room.getParticipants()) {
            FiveOhOneParticipantState ps = new FiveOhOneParticipantState();
            ps.setRoomState(state);
            ps.setParticipant(p);
            participantStateRepository.save(ps);
        }
        room.setStatus(RoomStatus.IN_PROGRESS);
        gameRoomRepository.save(room);
    }

    private int effectiveScore(int rawValue) {
        if (rawValue > 180) return 0;
        if (IMPOSSIBLE_CHECKOUTS.contains(rawValue)) return 0;
        return rawValue;
    }

    // A pool-only entry (see FiveOhOneCategoryService#getEffectiveEntries)
    // carries a null value - resolves to 0, same as Bullseye's frontend
    // treats a null statValue for an unlisted subject.
    private int rawValueOf(FiveOhOneEntryDto entry) {
        return entry.getValue() != null ? entry.getValue() : 0;
    }

    @Transactional
    public FiveOhOneOnlineStateDto getState(GameRoom room, String requestingEmail) {
        GameRoomParticipant me = roomService.requireParticipant(room, requestingEmail);
        roomService.touch(me);

        FiveOhOneOnlineStateDto dto = new FiveOhOneOnlineStateDto();
        dto.setRoomCode(room.getRoomCode());
        dto.setStatus(room.getStatus());
        dto.setYourParticipantId(me.getId());

        if (room.getStatus() == RoomStatus.WAITING) {
            return dto;
        }

        FiveOhOneRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Fant ingen spilltilstand for dette rommet"));
        List<FiveOhOneParticipantState> participantStates = participantStateRepository.findByRoomState_Id(state.getId());

        List<GameRoomParticipant> connected = room.getParticipants();
        dto.setPlayers(participantStates.stream()
                .map(ps -> new FiveOhOneOnlinePlayerStateDto(
                        ps.getParticipant().getId(),
                        ps.getParticipant().getDisplayName(),
                        ps.getParticipant().getColor(),
                        connected.contains(ps.getParticipant()),
                        ps.getTotal()))
                .collect(Collectors.toList()));

        dto.setFinished(state.isFinished());
        dto.setWindowReacherParticipantId(state.getWindowReacherParticipantId());
        dto.setWinnerParticipantId(state.getWinnerParticipantId());

        FiveOhOneCategory category = categoryRepository.findById(state.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Kategorien finnes ikke lenger"));
        dto.setCategoryId(category.getId());
        dto.setCategoryTitle(category.getTitle());
        dto.setCategoryDescription(category.getDescription());
        dto.setCategoryUpdatedAt(category.getUpdatedAt());

        List<FiveOhOneThrow> allThrows = throwRepository.findByRoomState_IdOrderByIdAsc(state.getId());
        Set<Long> usedEntryIds = allThrows.stream().map(FiveOhOneThrow::getEntryId)
                .filter(id -> !NO_ENTRY_ID.equals(id)).collect(Collectors.toSet());
        dto.setUsedEntryIds(new ArrayList<>(usedEntryIds));
        dto.setThrowHistory(allThrows.stream()
                .map(t -> new FiveOhOneThrowDto(t.getThrownBy().getDisplayName(), t.getEntryName(), t.getRawValue(),
                        t.getScore(), t.isBust(), t.getResultingTotal()))
                .collect(Collectors.toList()));

        if (!state.isFinished()) {
            List<GameRoomParticipant> ordered = room.getParticipants();
            int idx = state.getCurrentTurnParticipantIndex() % ordered.size();
            Long currentTurnId = ordered.get(idx).getId();
            dto.setCurrentTurnParticipantId(currentTurnId);

            String turnKey = "5:" + state.getId() + ":" + allThrows.size() + ":" + currentTurnId;
            TurnTimerService.Result timer = turnTimerService.check(room, turnKey);
            if (timer.expired()) {
                // Time's up = a throw that misses the board: worth 0, claims no name, and the turn passes
                // on - with the same window rules as any other throw.
                applyThrow(room, state, ordered.get(idx), NO_ENTRY_ID, "", 0);
                FiveOhOneOnlineStateDto next = getState(room, requestingEmail);
                next.setTurnTimedOut(true);
                return next;
            }
            dto.setTurnTimer(timer.timer());

            // Best-available-score / checkout-count are only meaningful for
            // whoever's turn it currently is - same as the pass-and-play version.
            int currentTotal = participantStates.stream()
                    .filter(ps -> ps.getParticipant().getId().equals(currentTurnId))
                    .findFirst().map(FiveOhOneParticipantState::getTotal).orElse(501);
            // The full guessable set, not just this category's own authored
            // entries - includes the rest of the sport's roster when
            // entireCategoryPool is on, each resolving to 0 (see
            // FiveOhOneCategoryService#getEffectiveEntries).
            List<FiveOhOneEntryDto> unused = categoryService.getEffectiveEntries(category).stream()
                    .filter(e -> !usedEntryIds.contains(e.getId()))
                    .collect(Collectors.toList());

            if (currentTotal > 180) {
                dto.setBestAvailableScore(unused.isEmpty() ? 0 :
                        unused.stream().mapToInt(e -> effectiveScore(rawValueOf(e))).max().orElse(0));
            } else {
                long count = unused.stream()
                        .filter(e -> {
                            int resulting = currentTotal - effectiveScore(rawValueOf(e));
                            return resulting >= -10 && resulting <= 0;
                        })
                        .count();
                dto.setCheckoutCount((int) count);
            }
        }
        return dto;
    }

    // Ends the game: the round's own state AND the room itself. The room's FINISHED status is what the host's
    // "Play again" (RoomController#restart) checks for - 501 used to mark only the round finished, so the
    // winner screen showed but "Play again" was rejected with "This room hasn't finished yet".
    void finishGame(GameRoom room, FiveOhOneRoomState state) {
        state.setFinished(true);
        roomStateRepository.save(state);
        room.setStatus(RoomStatus.FINISHED);
        gameRoomRepository.save(room);
        gamePlayEventService.record(BattleGameType.FIVE_O_ONE);
    }

    @Transactional
    public FiveOhOneOnlineStateDto throwEntry(GameRoom room, String requestingEmail, Long entryId) {
        GameRoomParticipant me = roomService.requireParticipant(room, requestingEmail);
        FiveOhOneOnlineStateDto currentView = getState(room, requestingEmail);

        if (currentView.isFinished()) throw new IllegalStateException("Dette spillet er allerede ferdig.");
        if (!me.getId().equals(currentView.getCurrentTurnParticipantId())) {
            throw new IllegalStateException("Det er ikke din tur.");
        }
        if (currentView.getUsedEntryIds().contains(entryId)) {
            throw new IllegalStateException("Det navnet er allerede kastet.");
        }

        FiveOhOneRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Fant ingen spilltilstand for dette rommet"));
        FiveOhOneCategory category = categoryRepository.findById(state.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Kategorien finnes ikke lenger"));
        // Resolves against the same pool-expanded list the player searched
        // against (see FiveOhOneCategoryService#getEffectiveEntries) - a bare
        // subject pick (negative id, no explicit entry) is just as valid a
        // throw as an authored one once entireCategoryPool is on.
        FiveOhOneEntryDto entry = categoryService.getEffectiveEntries(category).stream()
                .filter(e -> e.getId().equals(entryId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Fant ikke oppføring med id " + entryId));

        applyThrow(room, state, me, entryId, entry.getName(), rawValueOf(entry));
        return getState(room, requestingEmail);
    }

    // One throw by `who` - scored, bust-checked, the 0..-10 window rules applied - and the turn passed on
    // (or the game finished). A turn that ran out of time is a throw of NO_ENTRY_ID worth 0 (see getState).
    private void applyThrow(GameRoom room, FiveOhOneRoomState state, GameRoomParticipant me, Long entryId,
                            String entryName, int rawValue) {
        FiveOhOneParticipantState myState = participantStateRepository
                .findByRoomState_IdAndParticipant_Id(state.getId(), me.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Fant ingen fremgang for deg i dette rommet"));

        int score = effectiveScore(rawValue);
        int previousTotal = myState.getTotal();
        int candidateTotal = previousTotal - score;
        boolean bust = candidateTotal < -10;
        int resultingTotal = bust ? previousTotal : candidateTotal;

        if (!bust) {
            myState.setTotal(candidateTotal);
            participantStateRepository.save(myState);
        }

        FiveOhOneThrow throwRecord = new FiveOhOneThrow();
        throwRecord.setRoomState(state);
        throwRecord.setThrownBy(me);
        throwRecord.setEntryId(entryId);
        throwRecord.setEntryName(entryName);
        throwRecord.setRawValue(rawValue);
        throwRecord.setScore(score);
        throwRecord.setBust(bust);
        throwRecord.setResultingTotal(resultingTotal);
        throwRepository.save(throwRecord);

        boolean landedInWindow = !bust && candidateTotal >= -10 && candidateTotal <= 0;
        Long windowReacherId = state.getWindowReacherParticipantId();

        if (windowReacherId != null && !windowReacherId.equals(me.getId())) {
            // this was the opponent's one response turn after someone reached the window
            if (landedInWindow) {
                FiveOhOneParticipantState otherState = participantStateRepository
                        .findByRoomState_IdAndParticipant_Id(state.getId(), windowReacherId)
                        .orElseThrow(() -> new ResourceNotFoundException("Fant ingen fremgang for den andre spilleren"));
                // closer to zero wins; a genuine tie favors whoever reached the window first
                state.setWinnerParticipantId(Math.abs(candidateTotal) <= Math.abs(otherState.getTotal())
                        ? me.getId() : windowReacherId);
            } else {
                state.setWinnerParticipantId(windowReacherId);
            }
            finishGame(room, state);
            return;
        }

        if (landedInWindow && windowReacherId == null) {
            state.setWindowReacherParticipantId(me.getId());
            List<GameRoomParticipant> ordered = room.getParticipants();
            if (ordered.size() == 2 && me.getId().equals(ordered.get(1).getId())) {
                // the second-starting player reached the window first - the first-starting
                // player doesn't get a response turn, the game ends right here
                state.setWinnerParticipantId(me.getId());
                finishGame(room, state);
                return;
            }
            // the first-starting player reached it - the second-starting player still
            // gets their natural next turn to respond, handled by the branch above
        }

        List<GameRoomParticipant> ordered = room.getParticipants();
        int myIndex = ordered.indexOf(me);
        state.setCurrentTurnParticipantIndex((myIndex + 1) % ordered.size());
        roomStateRepository.save(state);
    }
}
