package com.quizapp.service;

import com.quizapp.dto.ImposterGridSummaryDto;
import com.quizapp.dto.ImposterOnlinePlayerStateDto;
import com.quizapp.dto.ImposterOnlineRevealDto;
import com.quizapp.dto.ImposterOnlineStateDto;
import com.quizapp.dto.ImposterOnlineTileDto;
import com.quizapp.exception.ResourceNotFoundException;
import com.quizapp.model.*;
import com.quizapp.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ImposterOnlineService {

    private final GameRoomRepository gameRoomRepository;
    private final ImposterRoomStateRepository roomStateRepository;
    private final ImposterParticipantStateRepository participantStateRepository;
    private final ImposterFlippedTileRepository flippedTileRepository;
    private final ImposterGridRepository imposterGridRepository;
    private final ImposterTileRepository imposterTileRepository;
    private final ImposterGridPlayService imposterGridPlayService;
    private final RoomService roomService;
    private final GamePlayEventService gamePlayEventService;
    private final TurnTimerService turnTimerService;

    public ImposterOnlineService(GameRoomRepository gameRoomRepository,
                                  ImposterRoomStateRepository roomStateRepository,
                                  ImposterParticipantStateRepository participantStateRepository,
                                  ImposterFlippedTileRepository flippedTileRepository,
                                  ImposterGridRepository imposterGridRepository,
                                  ImposterTileRepository imposterTileRepository,
                                  ImposterGridPlayService imposterGridPlayService,
                                  RoomService roomService,
                                  GamePlayEventService gamePlayEventService,
                                  TurnTimerService turnTimerService) {
        this.turnTimerService = turnTimerService;
        this.gameRoomRepository = gameRoomRepository;
        this.roomStateRepository = roomStateRepository;
        this.participantStateRepository = participantStateRepository;
        this.flippedTileRepository = flippedTileRepository;
        this.imposterGridRepository = imposterGridRepository;
        this.imposterTileRepository = imposterTileRepository;
        this.imposterGridPlayService = imposterGridPlayService;
        this.roomService = roomService;
        this.gamePlayEventService = gamePlayEventService;
    }

    /**
     * "Pick my own" decides the whole board sequence right here. "Random"
     * decides nothing yet - gridIds starts empty and grows one entry per
     * round, as that round's starting player picks from 3 live-generated
     * choices - see GridBattleOnlineService.initializeGridSequence for the
     * full reasoning this mirrors.
     */
    @Transactional
    public void initializeImposterSequence(GameRoom room, List<Long> gridIds, Integer randomCount) {
        initializeImposterSequence(room, gridIds, randomCount, false);
    }

    public void initializeImposterSequence(GameRoom room, List<Long> gridIds, Integer randomCount, boolean showImposterCount) {
        ImposterRoomState state = new ImposterRoomState();
        state.setRoom(room);
        state.setShowImposterCount(showImposterCount);
        if (gridIds != null && !gridIds.isEmpty()) {
            if (gridIds.size() < 2 || gridIds.size() > 4) {
                throw new IllegalArgumentException("Velg 2-4 brett å spille.");
            }
            state.setGridIds(gridIds);
        } else {
            int count = (randomCount != null && randomCount >= 2 && randomCount <= 4) ? randomCount : 2;
            state.setGridIds(new ArrayList<>());
            state.setRandomTotalCount(count);
        }
        roomStateRepository.save(state);
    }

    /** "Play again" (see RoomController#restart) - see
     *  GridBattleOnlineService#restartForReplay, same reasoning. */
    @Transactional
    public void restartForReplay(GameRoom room) {
        Integer previousCount = roomStateRepository.findByRoom_Id(room.getId())
                .map(s -> s.getGridIds().isEmpty() ? s.getRandomTotalCount() : s.getGridIds().size())
                .orElse(null);
        boolean previousShowCount = roomStateRepository.findByRoom_Id(room.getId())
                .map(ImposterRoomState::isShowImposterCount).orElse(false);
        roomStateRepository.findByRoom_Id(room.getId()).ifPresent(state -> {
            flippedTileRepository.deleteByRoomState_Id(state.getId());
            participantStateRepository.deleteByRoomState_Id(state.getId());
            roomStateRepository.delete(state);
        });
        // See TensionOnlineService#restartForReplay's comment on why this
        // flush isn't optional - without it the insert below (same room_id,
        // unique-constrained) flushes before the delete above and fails.
        roomStateRepository.flush();
        initializeImposterSequence(room, null, previousCount, previousShowCount);
    }

    // Host-only removal of a stuck/disconnected participant (see
    // RoomController#kick) - see TensionOnlineService#kick for the full
    // reasoning on why no turn-order patchup is needed afterward.
    @Transactional
    public void kick(GameRoom room, Long participantId) {
        flippedTileRepository.deleteByFlippedBy_Id(participantId);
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
        ImposterRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new IllegalStateException("Dette rommet er ikke satt opp ennå."));

        for (GameRoomParticipant p : room.getParticipants()) {
            ImposterParticipantState ps = new ImposterParticipantState();
            ps.setRoomState(state);
            ps.setParticipant(p);
            participantStateRepository.save(ps);
        }
        room.setStatus(RoomStatus.IN_PROGRESS);
        gameRoomRepository.save(room);
    }

    @Transactional
    public ImposterOnlineStateDto getState(GameRoom room, String requestingEmail) {
        GameRoomParticipant me = roomService.requireParticipant(room, requestingEmail);
        roomService.touch(me);

        ImposterOnlineStateDto dto = new ImposterOnlineStateDto();
        dto.setRoomCode(room.getRoomCode());
        dto.setStatus(room.getStatus());
        dto.setYourParticipantId(me.getId());

        if (room.getStatus() == RoomStatus.WAITING) {
            return dto;
        }

        ImposterRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Fant ingen spilltilstand for dette rommet"));
        List<ImposterParticipantState> participantStates = participantStateRepository.findByRoomState_Id(state.getId());

        dto.setTotalGrids(state.getRandomTotalCount() != null ? state.getRandomTotalCount() : state.getGridIds().size());
        dto.setCurrentGridIndex(state.getCurrentGridIndex());
        dto.setFinished(state.isFinished());
        dto.setShowImposterCount(state.isShowImposterCount());

        List<GameRoomParticipant> connectedIds = room.getParticipants();
        dto.setPlayers(participantStates.stream()
                .map(ps -> new ImposterOnlinePlayerStateDto(
                        ps.getParticipant().getId(),
                        ps.getParticipant().getDisplayName(),
                        ps.getParticipant().getColor(),
                        connectedIds.contains(ps.getParticipant()),
                        ps.getTotalScore()))
                .collect(Collectors.toList()));

        if (state.isFinished()) {
            return dto;
        }

        // "Random" mode: this round's board hasn't been picked yet - offer 3
        // choices to whoever starts this round instead of anything else about
        // the round, which doesn't exist until they pick.
        if (state.getRandomTotalCount() != null && state.getGridIds().size() <= state.getCurrentGridIndex()) {
            ensurePendingChoices(state);
            dto.setAwaitingGridChoice(true);
            dto.setGridChoices(resolveChoiceSummaries(state.getPendingChoiceIds()));
            List<GameRoomParticipant> ordered = room.getParticipants();
            dto.setPickerParticipantId(ordered.get(state.getCurrentGridIndex() % ordered.size()).getId());
            return dto;
        }

        Long currentGridId = state.getGridIds().get(state.getCurrentGridIndex());
        ImposterGrid grid = imposterGridRepository.findById(currentGridId)
                .orElseThrow(() -> new ResourceNotFoundException("Imposter-brettet finnes ikke lenger"));
        dto.setCurrentGridId(currentGridId);
        dto.setGridTitle(grid.getTitle());
        dto.setGridDescription(grid.getDescription());
        dto.setGridUpdatedAt(grid.getUpdatedAt());
        dto.setDisplayMode(grid.getDisplayMode().name());
        dto.setFitImages(grid.isFitImages());

        List<ImposterFlippedTile> flips = flippedTileRepository.findByRoomState_Id(state.getId());
        Map<Long, ImposterFlippedTile> flipByTileId = flips.stream()
                .collect(Collectors.toMap(ImposterFlippedTile::getTileId, f -> f));

        List<ImposterTile> tiles = grid.getTiles().stream()
                .sorted((a, b) -> Integer.compare(a.getOrderIndex(), b.getOrderIndex()))
                .collect(Collectors.toList());
        dto.setImposterCount((int) tiles.stream().filter(ImposterTile::isImposter).count());

        dto.setTiles(tiles.stream()
                .map(t -> {
                    ImposterFlippedTile flip = flipByTileId.get(t.getId());
                    boolean flipped = flip != null;
                    return new ImposterOnlineTileDto(
                            t.getId(),
                            t.getAthlete().getName(),
                            flipped ? revealPhotoUrl(t) : resolvedPhotoUrl(t),
                            t.getClub() != null ? t.getClub().getLogoUrl() : null,
                            flipped,
                            flipped ? t.isImposter() : null,
                            flipped ? flip.getFlippedBy().getDisplayName() : null);
                })
                .collect(Collectors.toList()));

        int fitsFound = (int) tiles.stream()
                .filter(t -> flipByTileId.containsKey(t.getId()) && !t.isImposter())
                .count();
        int totalFits = tiles.size() - dto.getImposterCount();
        boolean allFlipped = flips.size() >= tiles.size();
        boolean onlyImpostersRemain = fitsFound == totalFits;
        dto.setBoardComplete(allFlipped || onlyImpostersRemain);

        if (!dto.isBoardComplete()) {
            Long onTurnId = resolveCurrentTurnParticipantId(state, room.getParticipants());
            dto.setCurrentTurnParticipantId(onTurnId);
            GameRoomParticipant onTurn = room.getParticipants().stream()
                    .filter(p -> p.getId().equals(onTurnId)).findFirst().orElse(null);
            if (onTurn != null) {
                String turnKey = "I:" + state.getId() + ":" + state.getCurrentGridIndex() + ":" + flips.size() + ":" + onTurnId;
                TurnTimerService.Result timer = turnTimerService.check(room, turnKey);
                if (timer.expired()) {
                    // Time's up = the turn can't just be skipped (not flipping is the safe move in this
                    // game), so a random tile that's still face down is flipped for that player -
                    // imposter or not, it counts as theirs.
                    List<ImposterTile> faceDown = tiles.stream()
                            .filter(t -> !flipByTileId.containsKey(t.getId()))
                            .collect(Collectors.toList());
                    if (!faceDown.isEmpty()) {
                        ImposterTile pick = faceDown.get(java.util.concurrent.ThreadLocalRandom.current().nextInt(faceDown.size()));
                        recordFlip(room, state, onTurn, pick);
                        ImposterOnlineStateDto next = getState(room, requestingEmail);
                        next.setTurnTimedOut(true);
                        return next;
                    }
                }
                dto.setTurnTimer(timer.timer());
            }
        }
        return dto;
    }

    // currentTurnParticipantId is stored as an actual participant id, not a
    // raw list position, precisely so a kick elsewhere in the room can't
    // silently retarget whose turn this resolves to. The only edge case is
    // the held id itself being gone (that exact participant was the one
    // kicked, mid-turn) - falls back to whoever's first in the room now
    // rather than getting the game stuck with no valid turn at all.
    private Long resolveCurrentTurnParticipantId(ImposterRoomState state, List<GameRoomParticipant> ordered) {
        Long storedId = state.getCurrentTurnParticipantId();
        if (storedId != null && ordered.stream().anyMatch(p -> p.getId().equals(storedId))) {
            return storedId;
        }
        return ordered.isEmpty() ? null : ordered.get(0).getId();
    }

    // Same idea as ImposterGridPlayService.resolvedPhotoUrl - a tile-specific
    // photo choice if one was made, otherwise the athlete's own primary photo.
    private String resolvedPhotoUrl(ImposterTile t) {
        return t.getSelectedPhoto() != null ? t.getSelectedPhoto().getPhotoUrl() : t.getAthlete().getPhotoUrl();
    }

    // Same idea as ImposterGridPlayService.revealPhotoUrl - a dedicated reveal
    // photo for the outcome if the admin set one, otherwise whatever was
    // already showing before the flip.
    private String revealPhotoUrl(ImposterTile t) {
        if (t.isImposter()) {
            if (t.isRevealImposterUseDefaultPhoto()) return t.getAthlete().getPhotoUrl();
            if (t.getRevealImposterPhoto() != null) return t.getRevealImposterPhoto().getPhotoUrl();
        } else {
            if (t.isRevealCorrectUseDefaultPhoto()) return t.getAthlete().getPhotoUrl();
            if (t.getRevealCorrectPhoto() != null) return t.getRevealCorrectPhoto().getPhotoUrl();
        }
        return resolvedPhotoUrl(t);
    }

    @Transactional
    public ImposterOnlineStateDto flip(GameRoom room, String requestingEmail, Long tileId) {
        GameRoomParticipant me = roomService.requireParticipant(room, requestingEmail);
        ImposterOnlineStateDto currentView = getState(room, requestingEmail);

        if (currentView.isFinished()) throw new IllegalStateException("Dette spillet er allerede ferdig.");
        if (currentView.isBoardComplete()) throw new IllegalStateException("Dette brettet er allerede ferdig.");
        if (!me.getId().equals(currentView.getCurrentTurnParticipantId())) {
            throw new IllegalStateException("Det er ikke din tur.");
        }

        ImposterRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Fant ingen spilltilstand for dette rommet"));

        boolean alreadyFlipped = flippedTileRepository.findByRoomState_Id(state.getId()).stream()
                .anyMatch(f -> f.getTileId().equals(tileId));
        if (alreadyFlipped) {
            throw new IllegalStateException("Den ruten er allerede snudd.");
        }

        ImposterTile tile = imposterTileRepository.findById(tileId)
                .orElseThrow(() -> new ResourceNotFoundException("Fant ikke rute med id " + tileId));

        recordFlip(room, state, me, tile);
        return getState(room, requestingEmail);
    }

    // A tile turned by `who` (by hand, or for them when their time ran out - see getState): an imposter
    // counts against them, and the turn passes to the next seat.
    private void recordFlip(GameRoom room, ImposterRoomState state, GameRoomParticipant who, ImposterTile tile) {
        ImposterFlippedTile flip = new ImposterFlippedTile();
        flip.setRoomState(state);
        flip.setTileId(tile.getId());
        flip.setFlippedBy(who);
        flippedTileRepository.save(flip);

        if (tile.isImposter()) {
            ImposterParticipantState theirState = participantStateRepository
                    .findByRoomState_IdAndParticipant_Id(state.getId(), who.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Fant ingen fremgang for deg i dette rommet"));
            theirState.setTotalScore(theirState.getTotalScore() + 1);
            participantStateRepository.save(theirState);
        }

        List<GameRoomParticipant> ordered = room.getParticipants();
        int myIndex = ordered.indexOf(who);
        state.setCurrentTurnParticipantId(ordered.get((myIndex + 1) % ordered.size()).getId());
        roomStateRepository.save(state);
    }

    @Transactional(readOnly = true)
    public List<ImposterOnlineRevealDto> getReveal(GameRoom room, String requestingEmail) {
        roomService.requireParticipant(room, requestingEmail);
        ImposterOnlineStateDto currentView = getState(room, requestingEmail);
        if (!currentView.isBoardComplete()) {
            throw new IllegalStateException("Dette brettet er ikke ferdig ennå.");
        }

        ImposterRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Fant ingen spilltilstand for dette rommet"));
        Long currentGridId = state.getGridIds().get(state.getCurrentGridIndex());
        ImposterGrid grid = imposterGridRepository.findById(currentGridId)
                .orElseThrow(() -> new ResourceNotFoundException("Imposter-brettet finnes ikke lenger"));

        Map<Long, ImposterFlippedTile> flipByTileId = flippedTileRepository.findByRoomState_Id(state.getId()).stream()
                .collect(Collectors.toMap(ImposterFlippedTile::getTileId, f -> f));

        return grid.getTiles().stream()
                .filter(ImposterTile::isImposter)
                .sorted((a, b) -> Integer.compare(a.getOrderIndex(), b.getOrderIndex()))
                .map(t -> {
                    ImposterFlippedTile flip = flipByTileId.get(t.getId());
                    return new ImposterOnlineRevealDto(
                            t.getId(),
                            t.getAthlete().getName(),
                            t.getReplacedAthlete() != null ? t.getReplacedAthlete().getName() : null,
                            flip != null ? flip.getFlippedBy().getDisplayName() : null);
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public ImposterOnlineStateDto advanceToNextBoard(GameRoom room, String requestingEmail) {
        if (!room.getHostEmail().equals(requestingEmail)) {
            throw new IllegalStateException("Bare verten kan gå videre til neste brett.");
        }
        ImposterOnlineStateDto current = getState(room, requestingEmail);
        if (!current.isBoardComplete()) {
            throw new IllegalStateException("Dette brettet er ikke ferdig ennå.");
        }

        ImposterRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Fant ingen spilltilstand for dette rommet"));

        flippedTileRepository.deleteByRoomState_Id(state.getId());

        // "Random" mode's gridIds only holds what's been chosen so far, not the
        // whole planned game - randomTotalCount is the real round count there.
        int totalGrids = state.getRandomTotalCount() != null ? state.getRandomTotalCount() : state.getGridIds().size();
        if (state.getCurrentGridIndex() + 1 >= totalGrids) {
            state.setFinished(true);
            room.setStatus(RoomStatus.FINISHED);
            gameRoomRepository.save(room);
            gamePlayEventService.record(BattleGameType.IMPOSTER);
        } else {
            state.setCurrentGridIndex(state.getCurrentGridIndex() + 1);
            // rotate who starts each board, same convention as grid battle between grids
            List<GameRoomParticipant> ordered = room.getParticipants();
            state.setCurrentTurnParticipantId(ordered.get(state.getCurrentGridIndex() % ordered.size()).getId());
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
    public ImposterOnlineStateDto chooseGrid(GameRoom room, String requestingEmail, Long gridId) {
        GameRoomParticipant me = roomService.requireParticipant(room, requestingEmail);
        ImposterRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Fant ingen spilltilstand for dette rommet"));

        if (state.getRandomTotalCount() == null) {
            throw new IllegalStateException("Dette rommet bruker ikke tilfeldig brettvalg.");
        }
        if (state.getGridIds().size() > state.getCurrentGridIndex()) {
            throw new IllegalStateException("Et brett er allerede valgt for denne runden.");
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
        state.setCurrentTurnParticipantId(ordered.get(state.getCurrentGridIndex() % ordered.size()).getId());
        roomStateRepository.save(state);

        return getState(room, requestingEmail);
    }

    /**
     * "Random" mode only: the picker asks for 3 different boards instead of the
     * ones currently offered - mirrors GridBattleOnlineService.rerollChoices
     * (picker-only, only before a board's been committed, current options excluded).
     */
    @Transactional
    public ImposterOnlineStateDto rerollChoices(GameRoom room, String requestingEmail) {
        GameRoomParticipant me = roomService.requireParticipant(room, requestingEmail);
        ImposterRoomState state = roomStateRepository.findByRoom_Id(room.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Fant ingen spilltilstand for dette rommet"));

        if (state.getRandomTotalCount() == null) {
            throw new IllegalStateException("Dette rommet bruker ikke tilfeldig brettvalg.");
        }
        if (state.getGridIds().size() > state.getCurrentGridIndex()) {
            throw new IllegalStateException("Et brett er allerede valgt for denne runden.");
        }
        List<GameRoomParticipant> ordered = room.getParticipants();
        GameRoomParticipant picker = ordered.get(state.getCurrentGridIndex() % ordered.size());
        if (!me.getId().equals(picker.getId())) {
            throw new IllegalStateException("Det er ikke din tur til å velge.");
        }

        List<Long> exclude = new ArrayList<>(state.getGridIds());
        exclude.addAll(state.getPendingChoiceIds());
        List<ImposterGridSummaryDto> fresh = imposterGridPlayService.getBattleRoundChoices(3, exclude);
        if (fresh.isEmpty()) {
            throw new IllegalStateException("Ingen andre brett igjen å vise.");
        }
        state.setPendingChoiceIds(fresh.stream().map(ImposterGridSummaryDto::getId).collect(Collectors.toSet()));
        roomStateRepository.save(state);
        return getState(room, requestingEmail);
    }

    private void ensurePendingChoices(ImposterRoomState state) {
        if (!state.getPendingChoiceIds().isEmpty()) return;
        List<ImposterGridSummaryDto> choices = imposterGridPlayService.getBattleRoundChoices(3, new ArrayList<>(state.getGridIds()));
        state.setPendingChoiceIds(choices.stream().map(ImposterGridSummaryDto::getId).collect(Collectors.toSet()));
        roomStateRepository.save(state);
    }

    private List<ImposterGridSummaryDto> resolveChoiceSummaries(Set<Long> ids) {
        if (ids.isEmpty()) return Collections.emptyList();
        return imposterGridPlayService.resolveSummaries(ids);
    }
}
