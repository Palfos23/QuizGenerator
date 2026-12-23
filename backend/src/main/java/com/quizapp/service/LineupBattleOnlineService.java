package com.quizapp.service;

import com.quizapp.dto.LineupBattlePlayerStateDto;
import com.quizapp.dto.LineupBattleSlotDto;
import com.quizapp.dto.LineupBattleStateDto;
import com.quizapp.dto.LineupSummaryDto;
import com.quizapp.exception.ResourceNotFoundException;
import com.quizapp.model.*;
import com.quizapp.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

// Mirrors GridBattleOnlineService entry-for-entry - a Starting XI Battle
// session is structurally identical to a Grid Battle one (a room steps
// through 2-4 boards, turn rotates strictly between participants, each has
// their own lives, shared visibility once a slot is solved). The only real
// difference is what's being guessed: a Lineup's 11 formation slots instead
// of a Grid's tiles.
@Service
public class LineupBattleOnlineService {

    private static final String DEFAULT_KIT_COLOR = "#d92332";
    private static final String DEFAULT_GK_KIT_COLOR = "#f2c230";

    private final GameRoomRepository gameRoomRepository;
    private final LineupBattleRoomStateRepository roomStateRepository;
    private final LineupBattleParticipantStateRepository participantStateRepository;
    private final LineupBattleSolvedEntryRepository solvedEntryRepository;
    private final LineupRepository lineupRepository;
    private final LineupPlayService lineupPlayService;
    private final RoomService roomService;
    private final GamePlayEventService gamePlayEventService;
    private final TurnTimerService turnTimerService;

    public LineupBattleOnlineService(GameRoomRepository gameRoomRepository,
                                      LineupBattleRoomStateRepository roomStateRepository,
                                      LineupBattleParticipantStateRepository participantStateRepository,
                                      LineupBattleSolvedEntryRepository solvedEntryRepository,
                                      LineupRepository lineupRepository, LineupPlayService lineupPlayService,
                                      RoomService roomService, GamePlayEventService gamePlayEventService,
                                      TurnTimerService turnTimerService) {
        this.turnTimerService = turnTimerService;
        this.gameRoomRepository = gameRoomRepository;
        this.roomStateRepository = roomStateRepository;
        this.participantStateRepository = participantStateRepository;
        this.solvedEntryRepository = solvedEntryRepository;
        this.lineupRepository = lineupRepository;
        this.lineupPlayService = lineupPlayService;
        this.roomService = roomService;
        this.gamePlayEventService = gamePlayEventService;
    }

    /**
     * "Pick my own" decides the whole lineup sequence right here. "Random"
     * decides nothing yet - lineupIds starts empty and grows one entry per
     * round, as that round's starting player picks from 3 live-generated
     * choices - see GridBattleOnlineService.initializeGridSequence for the
     * full reasoning this mirrors.
     */
    @Transactional
    public void initializeLineupSequence(GameRoom room, List<Long> lineupIds, Integer randomCount) {
        LineupBattleRoomState state = new LineupBattleRoomState();
        state.setRoom(room);
        if (lineupIds != null && !lineupIds.isEmpty()) {
            if (lineupIds.size() < 2 || lineupIds.size() > 4) {
                throw new IllegalArgumentException("Velg 2-4 Starting XI-brett å spille.");
            }
            state.setLineupIds(lineupIds);
        } else {
            int count = (randomCount != null && randomCount >= 2 && randomCount <= 4) ? randomCount : 2;
            state.setLineupIds(new ArrayList<>());
            state.setRandomTotalCount(count);
        }
        roomStateRepository.save(state);
    }

    /** "Play again" (see RoomController#restart) - see
     *  GridBattleOnlineService#restartForReplay, same reasoning. */
    @Transactional
    public void restartForReplay(GameRoom room) {
        Integer previousCount = roomStateRepository.findByRoom_Id(room.getId())
                .map(s -> s.getLineupIds().isEmpty() ? s.getRandomTotalCount() : s.getLineupIds().size())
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
        initializeLineupSequence(room, null, previousCount);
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
        LineupBattleRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new IllegalStateException("Dette rommet er ikke satt opp ennå."));

        for (GameRoomParticipant p : room.getParticipants()) {
            LineupBattleParticipantState ps = new LineupBattleParticipantState();
            ps.setRoomState(state);
            ps.setParticipant(p);
            participantStateRepository.save(ps);
        }
        room.setStatus(RoomStatus.IN_PROGRESS);
        gameRoomRepository.save(room);
    }

    @Transactional
    public LineupBattleStateDto getState(GameRoom room, String requestingEmail) {
        GameRoomParticipant me = roomService.requireParticipant(room, requestingEmail);
        roomService.touch(me);

        LineupBattleStateDto dto = new LineupBattleStateDto();
        dto.setRoomCode(room.getRoomCode());
        dto.setStatus(room.getStatus());
        dto.setYourParticipantId(me.getId());

        if (room.getStatus() == RoomStatus.WAITING) {
            return dto;
        }

        LineupBattleRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Fant ingen spilltilstand for dette rommet"));
        List<LineupBattleParticipantState> participantStates = participantStateRepository.findByRoomState_Id(state.getId());

        dto.setTotalLineups(state.getRandomTotalCount() != null ? state.getRandomTotalCount() : state.getLineupIds().size());
        dto.setCurrentLineupIndex(state.getCurrentLineupIndex());
        dto.setFinished(state.isFinished());

        if (state.isFinished()) {
            dto.setPlayers(toPlayerDtos(participantStates, Collections.emptySet()));
            return dto;
        }

        // "Random" mode: this round's board hasn't been picked yet - offer 3
        // choices to whoever starts this round instead of anything else about
        // the round, which doesn't exist until they pick.
        if (state.getRandomTotalCount() != null && state.getLineupIds().size() <= state.getCurrentLineupIndex()) {
            ensurePendingChoices(state);
            dto.setPlayers(toPlayerDtos(participantStates, Collections.emptySet()));
            dto.setAwaitingLineupChoice(true);
            dto.setLineupChoices(resolveChoiceSummaries(state.getPendingChoiceIds()));
            List<GameRoomParticipant> ordered = room.getParticipants();
            dto.setPickerParticipantId(ordered.get(state.getCurrentLineupIndex() % ordered.size()).getId());
            return dto;
        }

        Long currentLineupId = state.getLineupIds().get(state.getCurrentLineupIndex());
        Lineup lineup = lineupRepository.findById(currentLineupId)
                .orElseThrow(() -> new ResourceNotFoundException("Starting XI-brettet finnes ikke lenger"));
        dto.setCurrentLineupId(currentLineupId);
        dto.setLineupTitle(lineup.getTitle());
        dto.setLineupCompetition(lineup.getCompetition());
        dto.setLineupUpdatedAt(lineup.getUpdatedAt());
        dto.setTeamName(lineup.getTeamName());
        dto.setTeamCrestUrl(lineup.getTeamCrestUrl());
        dto.setOpponentName(lineup.getOpponentName());
        dto.setOpponentCrestUrl(lineup.getOpponentCrestUrl());
        dto.setScoreFor(lineup.getScoreFor());
        dto.setScoreAgainst(lineup.getScoreAgainst());
        dto.setFormation(lineup.getFormation());
        dto.setMaxStrikes(lineup.getMaxStrikes());
        dto.setKitColor(lineup.getKitColor() != null ? lineup.getKitColor() : DEFAULT_KIT_COLOR);
        dto.setGoalkeeperKitColor(lineup.getGoalkeeperKitColor() != null ? lineup.getGoalkeeperKitColor() : DEFAULT_GK_KIT_COLOR);

        List<LineupBattleSolvedEntry> solved = solvedEntryRepository.findByRoomState_Id(state.getId());
        Map<Long, LineupBattleSolvedEntry> solvedByEntryId = solved.stream()
                .collect(Collectors.toMap(LineupBattleSolvedEntry::getLineupEntryId, s -> s));

        Set<Long> eliminatedIds = participantStates.stream()
                .filter(ps -> ps.getLivesUsedThisLineup() >= lineup.getMaxStrikes())
                .map(ps -> ps.getParticipant().getId())
                .collect(Collectors.toSet());
        dto.setPlayers(toPlayerDtos(participantStates, eliminatedIds));

        boolean allSolved = solved.size() >= lineup.getEntries().size();
        boolean allEliminated = eliminatedIds.size() >= participantStates.size();
        dto.setLineupComplete(allSolved || allEliminated);

        // Once everyone's out of lives, reveal every remaining shirt - matching
        // solo Starting XI's "give up" behavior.
        boolean revealAll = allEliminated;

        dto.setSlots(lineup.getEntries().stream()
                .sorted(Comparator.comparingInt(LineupEntry::getSlotIndex))
                .map(e -> {
                    LineupBattleSolvedEntry s = solvedByEntryId.get(e.getId());
                    boolean isSolved = s != null;
                    boolean visible = isSolved || revealAll;
                    return new LineupBattleSlotDto(e.getId(), e.getSlotIndex(), e.getShirtNumber(), e.isCaptain(),
                            isSolved, visible ? e.getAthlete().getName() : null,
                            visible ? e.getAthlete().getPhotoUrl() : null,
                            isSolved ? s.getSolvedBy().getDisplayName() : null);
                })
                .collect(Collectors.toList()));

        if (!dto.isLineupComplete()) {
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
                // a new key after every guess or skip (a found player or a life used), so each turn gets its own deadline
                int livesUsed = participantStates.stream().mapToInt(LineupBattleParticipantState::getLivesUsedThisLineup).sum();
                String turnKey = "L:" + state.getId() + ":" + state.getCurrentLineupIndex() + ":" + solved.size() + ":" + livesUsed
                        + ":" + onTurn.getId();
                TurnTimerService.Result timer = turnTimerService.check(room, turnKey);
                if (timer.expired()) {
                    // Time's up = a miss, exactly like skipping: the player loses a life and the turn moves on.
                    recordSkip(room, state, onTurn);
                    LineupBattleStateDto next = getState(room, requestingEmail);
                    next.setTurnTimedOut(true);
                    return next;
                }
                dto.setTurnTimer(timer.timer());
            }
        }
        return dto;
    }

    @Transactional
    public LineupBattleStateDto guess(GameRoom room, String requestingEmail, Long athleteId) {
        GameRoomParticipant me = roomService.requireParticipant(room, requestingEmail);
        LineupBattleStateDto currentView = getState(room, requestingEmail);

        if (currentView.isFinished()) throw new IllegalStateException("Dette spillet er allerede ferdig.");
        if (currentView.isLineupComplete()) throw new IllegalStateException("Dette brettet er allerede ferdig.");
        if (!me.getId().equals(currentView.getCurrentTurnParticipantId())) {
            throw new IllegalStateException("Det er ikke din tur.");
        }

        LineupBattleRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Fant ingen spilltilstand for dette rommet"));
        Long currentLineupId = state.getLineupIds().get(state.getCurrentLineupIndex());
        Lineup lineup = lineupRepository.findById(currentLineupId)
                .orElseThrow(() -> new ResourceNotFoundException("Starting XI-brettet finnes ikke lenger"));

        Set<Long> solvedEntryIds = solvedEntryRepository.findByRoomState_Id(state.getId()).stream()
                .map(LineupBattleSolvedEntry::getLineupEntryId).collect(Collectors.toSet());

        LineupEntry matched = lineup.getEntries().stream()
                .filter(e -> !solvedEntryIds.contains(e.getId()) && e.getAthlete().getId().equals(athleteId))
                .findFirst().orElse(null);

        LineupBattleParticipantState myState = participantStateRepository
                .findByRoomState_IdAndParticipant_Id(state.getId(), me.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Fant ingen fremgang for deg i dette rommet"));

        if (matched != null) {
            LineupBattleSolvedEntry se = new LineupBattleSolvedEntry();
            se.setRoomState(state);
            se.setLineupEntryId(matched.getId());
            se.setSolvedBy(me);
            solvedEntryRepository.save(se);
            myState.setTotalScore(myState.getTotalScore() + 1);
        } else {
            myState.setLivesUsedThisLineup(myState.getLivesUsedThisLineup() + 1);
        }
        participantStateRepository.save(myState);

        List<GameRoomParticipant> ordered = room.getParticipants();
        int myIndex = ordered.indexOf(me);
        state.setCurrentTurnParticipantIndex((myIndex + 1) % ordered.size());
        roomStateRepository.save(state);

        return getState(room, requestingEmail);
    }

    @Transactional
    public LineupBattleStateDto skip(GameRoom room, String requestingEmail) {
        GameRoomParticipant me = roomService.requireParticipant(room, requestingEmail);
        LineupBattleStateDto currentView = getState(room, requestingEmail);

        if (currentView.isFinished()) throw new IllegalStateException("Dette spillet er allerede ferdig.");
        if (currentView.isLineupComplete()) throw new IllegalStateException("Dette brettet er allerede ferdig.");
        if (!me.getId().equals(currentView.getCurrentTurnParticipantId())) {
            throw new IllegalStateException("Det er ikke din tur.");
        }

        LineupBattleRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Fant ingen spilltilstand for dette rommet"));

        recordSkip(room, state, me);
        return getState(room, requestingEmail);
    }

    // A skipped turn (by hand, or the per-turn timer running out - see getState).
    private void recordSkip(GameRoom room, LineupBattleRoomState state, GameRoomParticipant who) {
        LineupBattleParticipantState theirState = participantStateRepository
                .findByRoomState_IdAndParticipant_Id(state.getId(), who.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Fant ingen fremgang for deg i dette rommet"));

        // Same cost as a wrong guess - passing isn't a free way to stall.
        theirState.setLivesUsedThisLineup(theirState.getLivesUsedThisLineup() + 1);
        participantStateRepository.save(theirState);

        List<GameRoomParticipant> ordered = room.getParticipants();
        int myIndex = ordered.indexOf(who);
        state.setCurrentTurnParticipantIndex((myIndex + 1) % ordered.size());
        roomStateRepository.save(state);
    }

    @Transactional
    public LineupBattleStateDto advanceToNextLineup(GameRoom room, String requestingEmail) {
        if (!room.getHostEmail().equals(requestingEmail)) {
            throw new IllegalStateException("Bare verten kan gå videre til neste brett.");
        }
        LineupBattleStateDto current = getState(room, requestingEmail);
        if (!current.isLineupComplete()) {
            throw new IllegalStateException("Dette brettet er ikke ferdig ennå.");
        }

        LineupBattleRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Fant ingen spilltilstand for dette rommet"));

        solvedEntryRepository.deleteByRoomState_Id(state.getId());
        for (LineupBattleParticipantState ps : participantStateRepository.findByRoomState_Id(state.getId())) {
            ps.setLivesUsedThisLineup(0);
            participantStateRepository.save(ps);
        }

        // "Random" mode's lineupIds only holds what's been chosen so far, not the
        // whole planned game - randomTotalCount is the real round count there.
        int totalLineups = state.getRandomTotalCount() != null ? state.getRandomTotalCount() : state.getLineupIds().size();
        if (state.getCurrentLineupIndex() + 1 >= totalLineups) {
            state.setFinished(true);
            room.setStatus(RoomStatus.FINISHED);
            gameRoomRepository.save(room);
            gamePlayEventService.record(BattleGameType.STARTING_XI_BATTLE);
        } else {
            state.setCurrentLineupIndex(state.getCurrentLineupIndex() + 1);
            state.setCurrentTurnParticipantIndex(state.getCurrentLineupIndex() % room.getParticipants().size());
        }
        roomStateRepository.save(state);
        return getState(room, requestingEmail);
    }

    /**
     * "Random" mode only: the current round's starting player picks one of the
     * 3 live-generated choices getState() offered - mirrors
     * GridBattleOnlineService.chooseGrid.
     */
    @Transactional
    public LineupBattleStateDto chooseLineup(GameRoom room, String requestingEmail, Long lineupId) {
        GameRoomParticipant me = roomService.requireParticipant(room, requestingEmail);
        LineupBattleRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Fant ingen spilltilstand for dette rommet"));

        if (state.getRandomTotalCount() == null) {
            throw new IllegalStateException("Dette rommet bruker ikke tilfeldig brettvalg.");
        }
        if (state.getLineupIds().size() > state.getCurrentLineupIndex()) {
            throw new IllegalStateException("Et brett er allerede valgt for denne runden.");
        }
        List<GameRoomParticipant> ordered = room.getParticipants();
        GameRoomParticipant picker = ordered.get(state.getCurrentLineupIndex() % ordered.size());
        if (!me.getId().equals(picker.getId())) {
            throw new IllegalStateException("Det er ikke din tur til å velge.");
        }
        if (!state.getPendingChoiceIds().contains(lineupId)) {
            throw new IllegalArgumentException("Det var ikke ett av de tilbudte valgene.");
        }

        state.getLineupIds().add(lineupId);
        state.setPendingChoiceIds(new HashSet<>());
        state.setCurrentTurnParticipantIndex(state.getCurrentLineupIndex() % ordered.size());
        roomStateRepository.save(state);

        return getState(room, requestingEmail);
    }

    /**
     * "Random" mode only: the picker asks for 3 different boards instead of the
     * ones currently offered - mirrors GridBattleOnlineService.rerollChoices
     * (picker-only, only before a board's been committed, current options excluded).
     */
    @Transactional
    public LineupBattleStateDto rerollChoices(GameRoom room, String requestingEmail) {
        GameRoomParticipant me = roomService.requireParticipant(room, requestingEmail);
        LineupBattleRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Fant ingen spilltilstand for dette rommet"));

        if (state.getRandomTotalCount() == null) {
            throw new IllegalStateException("Dette rommet bruker ikke tilfeldig brettvalg.");
        }
        if (state.getLineupIds().size() > state.getCurrentLineupIndex()) {
            throw new IllegalStateException("Et brett er allerede valgt for denne runden.");
        }
        List<GameRoomParticipant> ordered = room.getParticipants();
        GameRoomParticipant picker = ordered.get(state.getCurrentLineupIndex() % ordered.size());
        if (!me.getId().equals(picker.getId())) {
            throw new IllegalStateException("Det er ikke din tur til å velge.");
        }

        List<Long> exclude = new ArrayList<>(state.getLineupIds());
        exclude.addAll(state.getPendingChoiceIds());
        List<LineupSummaryDto> fresh = lineupPlayService.getBattleRoundChoices(3, exclude);
        if (fresh.isEmpty()) {
            throw new IllegalStateException("Ingen andre brett igjen å vise.");
        }
        state.setPendingChoiceIds(fresh.stream().map(LineupSummaryDto::getId).collect(Collectors.toSet()));
        roomStateRepository.save(state);
        return getState(room, requestingEmail);
    }

    private void ensurePendingChoices(LineupBattleRoomState state) {
        if (!state.getPendingChoiceIds().isEmpty()) return;
        List<LineupSummaryDto> choices = lineupPlayService.getBattleRoundChoices(3, new ArrayList<>(state.getLineupIds()));
        state.setPendingChoiceIds(choices.stream().map(LineupSummaryDto::getId).collect(Collectors.toSet()));
        roomStateRepository.save(state);
    }

    private List<LineupSummaryDto> resolveChoiceSummaries(Set<Long> ids) {
        if (ids.isEmpty()) return Collections.emptyList();
        return lineupRepository.findAllById(ids).stream()
                .map(l -> new LineupSummaryDto(l.getId(), l.getTitle(), l.getCompetition(), l.getTeamName(),
                        l.getOpponentName(), l.getScoreFor(), l.getScoreAgainst(), l.getMatchDate(),
                        l.getWeekStartDate(), l.getFormation()))
                .collect(Collectors.toList());
    }

    private List<LineupBattlePlayerStateDto> toPlayerDtos(List<LineupBattleParticipantState> states, Set<Long> eliminatedIds) {
        return states.stream().map(ps -> new LineupBattlePlayerStateDto(
                ps.getParticipant().getId(), ps.getParticipant().getDisplayName(), ps.getParticipant().getColor(),
                roomService.isConnected(ps.getParticipant()), ps.getLivesUsedThisLineup(),
                eliminatedIds.contains(ps.getParticipant().getId()), ps.getTotalScore()
        )).collect(Collectors.toList());
    }
}
