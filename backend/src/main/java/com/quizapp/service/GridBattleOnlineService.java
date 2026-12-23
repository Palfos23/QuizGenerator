package com.quizapp.service;

import com.quizapp.dto.GridBattleEntryDto;
import com.quizapp.dto.GridBattlePlayerStateDto;
import com.quizapp.dto.GridBattleStateDto;
import com.quizapp.dto.GridSummaryDto;
import com.quizapp.exception.ResourceNotFoundException;
import com.quizapp.model.*;
import com.quizapp.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class GridBattleOnlineService {

    private final GameRoomRepository gameRoomRepository;
    private final GridBattleRoomStateRepository roomStateRepository;
    private final GridBattleParticipantStateRepository participantStateRepository;
    private final GridBattleSolvedEntryRepository solvedEntryRepository;
    private final GridRepository gridRepository;
    private final GridPlayService gridPlayService;
    private final RoomService roomService;
    private final GamePlayEventService gamePlayEventService;
    private final TurnTimerService turnTimerService;

    public GridBattleOnlineService(GameRoomRepository gameRoomRepository,
                                    GridBattleRoomStateRepository roomStateRepository,
                                    GridBattleParticipantStateRepository participantStateRepository,
                                    GridBattleSolvedEntryRepository solvedEntryRepository,
                                    GridRepository gridRepository,
                                    GridPlayService gridPlayService,
                                    RoomService roomService,
                                    GamePlayEventService gamePlayEventService,
                                    TurnTimerService turnTimerService) {
        this.turnTimerService = turnTimerService;
        this.gameRoomRepository = gameRoomRepository;
        this.roomStateRepository = roomStateRepository;
        this.participantStateRepository = participantStateRepository;
        this.solvedEntryRepository = solvedEntryRepository;
        this.gridRepository = gridRepository;
        this.gridPlayService = gridPlayService;
        this.roomService = roomService;
        this.gamePlayEventService = gamePlayEventService;
    }

    /**
     * "Pick my own" decides the whole grid sequence right here, before anyone else
     * has joined. "Random" decides nothing yet - gridIds starts empty and grows one
     * entry per round, as that round's starting player picks from 3 live-generated
     * choices (see ensurePendingChoices/chooseGrid) - same "whoever starts, picks"
     * idea as Tension's round-choice screen, just live instead of pass-and-play.
     */
    @Transactional
    public void initializeGridSequence(GameRoom room, List<Long> gridIds, Integer randomCount) {
        GridBattleRoomState state = new GridBattleRoomState();
        state.setRoom(room);
        if (gridIds != null && !gridIds.isEmpty()) {
            if (gridIds.size() < 2 || gridIds.size() > 4) {
                throw new IllegalArgumentException("Velg 2-4 grids å spille.");
            }
            state.setGridIds(gridIds);
        } else {
            int count = (randomCount != null && randomCount >= 2 && randomCount <= 4) ? randomCount : 2;
            state.setGridIds(new ArrayList<>());
            state.setRandomTotalCount(count);
        }
        roomStateRepository.save(state);
    }

    /**
     * "Play again" (see RoomController#restart) - tears down the finished
     * round's state and picks a fresh set of the same size, freshly
     * randomized regardless of whether the original was a manual pick or
     * already random (a rematch offering the exact same grids back isn't
     * much of a rematch).
     */
    @Transactional
    public void restartForReplay(GameRoom room) {
        Integer previousCount = roomStateRepository.findByRoom_Id(room.getId())
                .map(s -> s.getGridIds().isEmpty() ? s.getRandomTotalCount() : s.getGridIds().size())
                .orElse(null);
        roomStateRepository.findByRoom_Id(room.getId()).ifPresent(state -> {
            solvedEntryRepository.deleteByRoomState_Id(state.getId());
            participantStateRepository.deleteByRoomState_Id(state.getId());
            roomStateRepository.delete(state);
        });
        // See TensionOnlineService#restartForReplay's comment on why this
        // flush isn't optional - without it the insert below (same room_id,
        // unique-constrained) flushes before the delete above and fails.
        roomStateRepository.flush();
        initializeGridSequence(room, null, previousCount);
    }

    // Host-only removal of a stuck/disconnected participant (see
    // RoomController#kick) - see TensionOnlineService#kick for the full
    // reasoning on why no turn-order patchup is needed afterward.
    @Transactional
    public void kick(GameRoom room, Long participantId) {
        solvedEntryRepository.deleteBySolvedBy_Id(participantId);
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
        GridBattleRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new IllegalStateException("Dette rommet er ikke satt opp ennå."));

        for (GameRoomParticipant p : room.getParticipants()) {
            GridBattleParticipantState ps = new GridBattleParticipantState();
            ps.setRoomState(state);
            ps.setParticipant(p);
            participantStateRepository.save(ps);
        }
        room.setStatus(RoomStatus.IN_PROGRESS);
        gameRoomRepository.save(room);
    }

    @Transactional
    public GridBattleStateDto getState(GameRoom room, String requestingEmail) {
        GameRoomParticipant me = roomService.requireParticipant(room, requestingEmail);
        roomService.touch(me);

        GridBattleStateDto dto = new GridBattleStateDto();
        dto.setRoomCode(room.getRoomCode());
        dto.setStatus(room.getStatus());
        dto.setYourParticipantId(me.getId());

        if (room.getStatus() == RoomStatus.WAITING) {
            return dto;
        }

        GridBattleRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Fant ingen spilltilstand for dette rommet"));
        List<GridBattleParticipantState> participantStates = participantStateRepository.findByRoomState_Id(state.getId());

        dto.setTotalGrids(state.getRandomTotalCount() != null ? state.getRandomTotalCount() : state.getGridIds().size());
        dto.setCurrentGridIndex(state.getCurrentGridIndex());
        dto.setFinished(state.isFinished());

        if (state.isFinished()) {
            dto.setPlayers(toPlayerDtos(participantStates, Collections.emptySet()));
            return dto;
        }

        // "Random" mode: this round's grid hasn't been picked yet - offer 3 choices
        // to whoever starts this round (same rotation formula used everywhere else
        // in this class to decide who starts a given round) instead of anything
        // else about the round, which doesn't exist until they pick.
        if (state.getRandomTotalCount() != null && state.getGridIds().size() <= state.getCurrentGridIndex()) {
            ensurePendingChoices(state);
            dto.setPlayers(toPlayerDtos(participantStates, Collections.emptySet()));
            dto.setAwaitingGridChoice(true);
            dto.setGridChoices(resolveChoiceSummaries(state.getPendingChoiceIds()));
            List<GameRoomParticipant> ordered = room.getParticipants();
            dto.setPickerParticipantId(ordered.get(state.getCurrentGridIndex() % ordered.size()).getId());
            return dto;
        }

        Long currentGridId = state.getGridIds().get(state.getCurrentGridIndex());
        Grid grid = gridRepository.findById(currentGridId)
                .orElseThrow(() -> new ResourceNotFoundException("Gridet finnes ikke lenger"));
        dto.setCurrentGridId(currentGridId);
        dto.setGridTitle(grid.getTitle());
        dto.setGridTheme(grid.getTheme());
        dto.setGridUpdatedAt(grid.getUpdatedAt());
        dto.setMaxStrikes(grid.getMaxStrikes());
        dto.setFitImages(grid.isFitImages());

        List<GridBattleSolvedEntry> solved = solvedEntryRepository.findByRoomState_Id(state.getId());
        Map<Long, GridBattleSolvedEntry> solvedByEntryId = solved.stream()
                .collect(Collectors.toMap(GridBattleSolvedEntry::getGridEntryId, s -> s));

        Set<Long> eliminatedIds = participantStates.stream()
                .filter(ps -> ps.getLivesUsedThisGrid() >= grid.getMaxStrikes())
                .map(ps -> ps.getParticipant().getId())
                .collect(Collectors.toSet());
        dto.setPlayers(toPlayerDtos(participantStates, eliminatedIds));

        boolean allSolved = solved.size() >= grid.getEntries().size();
        boolean allEliminated = eliminatedIds.size() >= participantStates.size();
        dto.setGridComplete(allSolved || allEliminated);

        // Once everyone's out of lives, reveal every remaining tile - matching the
        // single-player Weekly Grid's "reveal" behavior - rather than leaving unsolved
        // answers hidden forever with no way to see what they were.
        boolean revealAll = allEliminated;

        dto.setEntries(grid.getEntries().stream()
                .sorted(entrySortOrderForOnline(grid))
                // Tie-broken by id - entries is a Set with no guaranteed iteration
                // order, so without this, tiles with the same hint value (e.g. two
                // players tied on goals) had no defined relative order and could
                // visibly swap position between polls despite nothing having
                // actually changed.
                .map(e -> {
                    GridBattleSolvedEntry s = solvedByEntryId.get(e.getId());
                    boolean isSolved = s != null;
                    boolean visible = isSolved || revealAll;
                    boolean photoVisible = visible || (e.isShowLogo() && e.isUseOwnPhotoAsLogo())
                            || (!grid.isRanked() && logoUrl(e) == null); // same rule as GridPlayService.photoIsTheClue
                    return new GridBattleEntryDto(e.getId(), e.getHintLabel(), e.getHintValue(), isSolved,
                            visible ? e.getAthlete().getName() : null,
                            photoVisible ? resolvedPhotoUrl(e) : null,
                            logoUrl(e), hintColor(e),
                            isSolved ? s.getSolvedBy().getDisplayName() : null);
                })
                .collect(Collectors.toList()));

        if (!dto.isGridComplete()) {
            List<GameRoomParticipant> ordered = room.getParticipants();
            int idx = state.getCurrentTurnParticipantIndex();
            GameRoomParticipant onTurn = null;
            for (int tries = 0; tries < ordered.size(); tries++) {
                GameRoomParticipant candidate = ordered.get(idx % ordered.size());
                if (!eliminatedIds.contains(candidate.getId())) {
                    dto.setCurrentTurnParticipantId(candidate.getId());
                    onTurn = candidate;
                    break;
                }
                idx++;
            }
            if (onTurn != null) {
                // a new key after every guess or skip (a solved tile or a life used), so each turn gets its own deadline
                int livesUsed = participantStates.stream().mapToInt(GridBattleParticipantState::getLivesUsedThisGrid).sum();
                String turnKey = "G:" + state.getId() + ":" + state.getCurrentGridIndex() + ":" + solved.size() + ":" + livesUsed
                        + ":" + onTurn.getId();
                TurnTimerService.Result timer = turnTimerService.check(room, turnKey);
                if (timer.expired()) {
                    // Time's up = a miss, exactly like skipping: the player loses a life and the turn moves on.
                    recordSkip(room, state, onTurn);
                    GridBattleStateDto next = getState(room, requestingEmail);
                    next.setTurnTimedOut(true);
                    return next;
                }
                dto.setTurnTimer(timer.timer());
            }
        }
        return dto;
    }

    @Transactional
    public GridBattleStateDto guess(GameRoom room, String requestingEmail, Long athleteId) {
        GameRoomParticipant me = roomService.requireParticipant(room, requestingEmail);
        GridBattleStateDto currentView = getState(room, requestingEmail);

        if (currentView.isFinished()) throw new IllegalStateException("Dette spillet er allerede ferdig.");
        if (currentView.isGridComplete()) throw new IllegalStateException("Dette gridet er allerede ferdig.");
        if (!me.getId().equals(currentView.getCurrentTurnParticipantId())) {
            throw new IllegalStateException("Det er ikke din tur.");
        }

        GridBattleRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Fant ingen spilltilstand for dette rommet"));
        Long currentGridId = state.getGridIds().get(state.getCurrentGridIndex());
        Grid grid = gridRepository.findById(currentGridId)
                .orElseThrow(() -> new ResourceNotFoundException("Gridet finnes ikke lenger"));

        Set<Long> solvedEntryIds = solvedEntryRepository.findByRoomState_Id(state.getId()).stream()
                .map(GridBattleSolvedEntry::getGridEntryId).collect(Collectors.toSet());

        GridEntry matched = grid.getEntries().stream()
                .filter(e -> !solvedEntryIds.contains(e.getId()) && e.getAthlete().getId().equals(athleteId))
                .findFirst().orElse(null);

        GridBattleParticipantState myState = participantStateRepository
                .findByRoomState_IdAndParticipant_Id(state.getId(), me.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Fant ingen fremgang for deg i dette rommet"));

        if (matched != null) {
            GridBattleSolvedEntry se = new GridBattleSolvedEntry();
            se.setRoomState(state);
            se.setGridEntryId(matched.getId());
            se.setSolvedBy(me);
            solvedEntryRepository.save(se);
            myState.setTotalScore(myState.getTotalScore() + 1);
        } else {
            myState.setLivesUsedThisGrid(myState.getLivesUsedThisGrid() + 1);
        }
        participantStateRepository.save(myState);

        List<GameRoomParticipant> ordered = room.getParticipants();
        int myIndex = ordered.indexOf(me);
        state.setCurrentTurnParticipantIndex((myIndex + 1) % ordered.size());
        roomStateRepository.save(state);

        return getState(room, requestingEmail);
    }

    @Transactional
    public GridBattleStateDto skip(GameRoom room, String requestingEmail) {
        GameRoomParticipant me = roomService.requireParticipant(room, requestingEmail);
        GridBattleStateDto currentView = getState(room, requestingEmail);

        if (currentView.isFinished()) throw new IllegalStateException("Dette spillet er allerede ferdig.");
        if (currentView.isGridComplete()) throw new IllegalStateException("Dette gridet er allerede ferdig.");
        if (!me.getId().equals(currentView.getCurrentTurnParticipantId())) {
            throw new IllegalStateException("Det er ikke din tur.");
        }

        GridBattleRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Fant ingen spilltilstand for dette rommet"));

        recordSkip(room, state, me);
        return getState(room, requestingEmail);
    }

    // A skipped turn (by hand, or the per-turn timer running out - see getState).
    private void recordSkip(GameRoom room, GridBattleRoomState state, GameRoomParticipant who) {
        GridBattleParticipantState theirState = participantStateRepository
                .findByRoomState_IdAndParticipant_Id(state.getId(), who.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Fant ingen fremgang for deg i dette rommet"));

        // Same cost as a wrong guess - passing isn't a free way to stall for time
        // to think without the same strike a bad guess would cost.
        theirState.setLivesUsedThisGrid(theirState.getLivesUsedThisGrid() + 1);
        participantStateRepository.save(theirState);

        List<GameRoomParticipant> ordered = room.getParticipants();
        int myIndex = ordered.indexOf(who);
        state.setCurrentTurnParticipantIndex((myIndex + 1) % ordered.size());
        roomStateRepository.save(state);
    }

    @Transactional
    public GridBattleStateDto advanceToNextGrid(GameRoom room, String requestingEmail) {
        if (!room.getHostEmail().equals(requestingEmail)) {
            throw new IllegalStateException("Bare verten kan gå videre til neste grid.");
        }
        GridBattleStateDto current = getState(room, requestingEmail);
        if (!current.isGridComplete()) {
            throw new IllegalStateException("Dette gridet er ikke ferdig ennå.");
        }

        GridBattleRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Fant ingen spilltilstand for dette rommet"));

        solvedEntryRepository.deleteByRoomState_Id(state.getId());
        for (GridBattleParticipantState ps : participantStateRepository.findByRoomState_Id(state.getId())) {
            ps.setLivesUsedThisGrid(0);
            participantStateRepository.save(ps);
        }

        // "Random" mode's gridIds only holds what's been chosen so far, not the
        // whole planned game - randomTotalCount is the real round count there.
        int totalGrids = state.getRandomTotalCount() != null ? state.getRandomTotalCount() : state.getGridIds().size();
        if (state.getCurrentGridIndex() + 1 >= totalGrids) {
            state.setFinished(true);
            room.setStatus(RoomStatus.FINISHED);
            gameRoomRepository.save(room);
            gamePlayEventService.record(BattleGameType.GRID_BATTLE);
        } else {
            state.setCurrentGridIndex(state.getCurrentGridIndex() + 1);
            // rotate who starts each grid, same convention as Tension between questions
            state.setCurrentTurnParticipantIndex(state.getCurrentGridIndex() % room.getParticipants().size());
        }
        roomStateRepository.save(state);
        return getState(room, requestingEmail);
    }

    /**
     * "Random" mode only: the current round's starting player picks one of the 3
     * live-generated choices getState() offered. Validates it's actually their
     * turn and that gridId was really one of the offered options, then commits it
     * as this round's grid - mirroring Tension's chooseQuestion, just server-side
     * and turn-gated since this is a shared live room rather than one pass-and-play
     * screen.
     */
    @Transactional
    public GridBattleStateDto chooseGrid(GameRoom room, String requestingEmail, Long gridId) {
        GameRoomParticipant me = roomService.requireParticipant(room, requestingEmail);
        GridBattleRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Fant ingen spilltilstand for dette rommet"));

        if (state.getRandomTotalCount() == null) {
            throw new IllegalStateException("Dette rommet bruker ikke tilfeldig gridvalg.");
        }
        if (state.getGridIds().size() > state.getCurrentGridIndex()) {
            throw new IllegalStateException("Et grid er allerede valgt for denne runden.");
        }
        List<GameRoomParticipant> ordered = room.getParticipants();
        GameRoomParticipant picker = ordered.get(state.getCurrentGridIndex() % ordered.size());
        if (!me.getId().equals(picker.getId())) {
            throw new IllegalStateException("Det er ikke din tur til å velge.");
        }
        if (!state.getPendingChoiceIds().contains(gridId)) {
            throw new IllegalArgumentException("Det var ikke ett av de tilbudte valgene.");
        }

        state.getGridIds().add(gridId);
        state.setPendingChoiceIds(new HashSet<>());
        // The rotation formula already pointed at this same participant to pick -
        // this just confirms them as the one who also plays first, now that a
        // grid actually exists.
        state.setCurrentTurnParticipantIndex(state.getCurrentGridIndex() % ordered.size());
        roomStateRepository.save(state);

        return getState(room, requestingEmail);
    }

    /**
     * "Random" mode only: the picker asks for 3 different grids instead of the ones
     * currently offered (e.g. the group has already played them). Same gating as
     * chooseGrid - picker-only, and only while no grid's been committed yet - and the
     * ones on offer now are excluded so they can't come straight back. If the pool has
     * nothing else left, the current choices stay and the caller gets an error.
     */
    @Transactional
    public GridBattleStateDto rerollChoices(GameRoom room, String requestingEmail) {
        GameRoomParticipant me = roomService.requireParticipant(room, requestingEmail);
        GridBattleRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Fant ingen spilltilstand for dette rommet"));

        if (state.getRandomTotalCount() == null) {
            throw new IllegalStateException("Dette rommet bruker ikke tilfeldig gridvalg.");
        }
        if (state.getGridIds().size() > state.getCurrentGridIndex()) {
            throw new IllegalStateException("Et grid er allerede valgt for denne runden.");
        }
        List<GameRoomParticipant> ordered = room.getParticipants();
        GameRoomParticipant picker = ordered.get(state.getCurrentGridIndex() % ordered.size());
        if (!me.getId().equals(picker.getId())) {
            throw new IllegalStateException("Det er ikke din tur til å velge.");
        }

        List<Long> exclude = new ArrayList<>(state.getGridIds());
        exclude.addAll(state.getPendingChoiceIds());
        List<GridSummaryDto> fresh = gridPlayService.getBattleRoundChoices(3, exclude);
        if (fresh.isEmpty()) {
            throw new IllegalStateException("Ingen andre grids igjen å vise.");
        }
        state.setPendingChoiceIds(fresh.stream().map(GridSummaryDto::getId).collect(Collectors.toSet()));
        roomStateRepository.save(state);
        return getState(room, requestingEmail);
    }

    // Generates this round's 3 candidates the first time they're needed, then
    // leaves them alone on every subsequent poll until chooseGrid() clears them -
    // otherwise every poll would silently reshuffle the options out from under
    // whoever's deciding.
    private void ensurePendingChoices(GridBattleRoomState state) {
        if (!state.getPendingChoiceIds().isEmpty()) return;
        List<GridSummaryDto> choices = gridPlayService.getBattleRoundChoices(3, new ArrayList<>(state.getGridIds()));
        state.setPendingChoiceIds(choices.stream().map(GridSummaryDto::getId).collect(Collectors.toSet()));
        roomStateRepository.save(state);
    }

    private List<GridSummaryDto> resolveChoiceSummaries(Set<Long> ids) {
        if (ids.isEmpty()) return Collections.emptyList();
        return gridRepository.findAllById(ids).stream()
                .map(g -> new GridSummaryDto(g.getId(), g.getTitle(), g.getSport(), null,
                        g.getEntries().size(), null, null))
                .collect(Collectors.toList());
    }

    private List<GridBattlePlayerStateDto> toPlayerDtos(List<GridBattleParticipantState> states, Set<Long> eliminatedIds) {
        return states.stream().map(ps -> new GridBattlePlayerStateDto(
                ps.getParticipant().getId(), ps.getParticipant().getDisplayName(), ps.getParticipant().getColor(),
                roomService.isConnected(ps.getParticipant()), ps.getLivesUsedThisGrid(),
                eliminatedIds.contains(ps.getParticipant().getId()), ps.getTotalScore()
        )).collect(Collectors.toList());
    }

    private String hintColor(GridEntry entry) {
        return entry.getClub() != null ? entry.getClub().getColor() : null;
    }

    private String logoUrl(GridEntry entry) {
        if (!entry.isShowLogo()) return null;
        if (entry.isUseOwnPhotoAsLogo()) return resolvedPhotoUrl(entry);
        return entry.getClub() != null ? entry.getClub().getLogoUrl() : null;
    }

    private String resolvedPhotoUrl(GridEntry entry) {
        return entry.getSelectedPhoto() != null ? entry.getSelectedPhoto().getPhotoUrl() : entry.getAthlete().getPhotoUrl();
    }

    private java.util.Comparator<GridEntry> entrySortOrderForOnline(Grid grid) {
        if (!grid.isRanked()) {
            return java.util.Comparator.comparingInt(GridEntry::getOrderIndex).thenComparing(GridEntry::getId);
        }
        java.util.Comparator<GridEntry> byValue = grid.isSortAscending()
                ? java.util.Comparator.comparingInt(GridEntry::getHintValue)
                : java.util.Comparator.comparingInt(GridEntry::getHintValue).reversed();
        return byValue.thenComparing(GridEntry::getId);
    }
}
