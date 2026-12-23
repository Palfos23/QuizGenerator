package com.quizapp.service;

import com.quizapp.dto.FlashbackOnlineStateDto;
import com.quizapp.dto.FlashbackYearRequest;
import com.quizapp.dto.TurnTimerDto;
import com.quizapp.model.GameRoom;
import com.quizapp.model.RoomGameType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

// The optional per-turn timer in online rooms (TurnTimerService): the server owns the deadline, starts it
// the first time a turn is seen, and resolves a turn that ran out the next time anyone fetches the state -
// exactly once, as that game's pass/miss.
@SpringBootTest
class TurnTimerOnlineTest {

    @Autowired
    private RoomService roomService;
    @Autowired
    private FlashbackOnlineService flashbackOnlineService;
    @Autowired
    private FlashbackAdminService flashbackAdminService;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final String HOST = "timer-host@example.com";
    private static final String GUEST = "timer-guest@example.com";

    private GameRoom startedFlashback(int turnSeconds) {
        FlashbackYearRequest request = new FlashbackYearRequest();
        request.setTitle("Timer year " + System.nanoTime());
        request.setYear(1994);
        request.setHints(List.of("First hint", "Second hint", "Third hint"));
        flashbackAdminService.create(request);

        GameRoom room = roomService.createRoomShell(RoomGameType.FLASHBACK, HOST, "Host", null);
        if (turnSeconds > 0) room = roomService.setTurnSeconds(room, turnSeconds);
        flashbackOnlineService.initializeYearSequence(room, 1);
        roomService.join(room.getRoomCode(), GUEST, "Guest", null);
        room = roomService.findByCode(room.getRoomCode());
        flashbackOnlineService.startGame(room, HOST);
        return roomService.findByCode(room.getRoomCode());
    }

    /** Pretends the running turn's deadline has passed. */
    private void expireRunningTurn(GameRoom room) {
        jdbcTemplate.update("UPDATE game_rooms SET turn_deadline_ms = 0 WHERE id = ?", room.getId());
    }

    @Test
    void createRoomValueIsNormalisedToOffOrAnAllowedLength() {
        assertThat(TurnTimerService.normalize(null)).isZero();
        assertThat(TurnTimerService.normalize(0)).isZero();
        assertThat(TurnTimerService.normalize(7)).isZero();
        assertThat(TurnTimerService.normalize(15)).isEqualTo(15);
        assertThat(TurnTimerService.normalize(30)).isEqualTo(30);
        assertThat(TurnTimerService.normalize(60)).isEqualTo(60);
    }

    @Test
    void aRoomWithoutTheTimerSendsNoDeadline() {
        GameRoom room = startedFlashback(0);
        FlashbackOnlineStateDto state = flashbackOnlineService.getState(room, HOST);
        assertThat(state.isRoundRevealed()).isFalse();
        assertThat(state.getTurnTimer()).isNull();
        assertThat(roomService.toDto(room, HOST).getTurnSeconds()).isZero();
    }

    @Test
    void theDeadlineStartsOnceAndStaysPutAcrossPolls() {
        GameRoom room = startedFlashback(30);
        assertThat(roomService.toDto(room, HOST).getTurnSeconds()).isEqualTo(30);

        TurnTimerDto first = flashbackOnlineService.getState(room, HOST).getTurnTimer();
        assertThat(first).isNotNull();
        assertThat(first.getSecondsPerTurn()).isEqualTo(30);
        assertThat(first.getDeadline() - first.getServerNow()).isBetween(29_000L, 30_000L);

        TurnTimerDto second = flashbackOnlineService.getState(room, GUEST).getTurnTimer();
        assertThat(second.getDeadline()).as("a poll must not restart the clock").isEqualTo(first.getDeadline());
    }

    @Test
    void aFlashbackHintThatRunsOutIsAPassForWhoeverHasntGuessed() {
        GameRoom started = startedFlashback(30);

        FlashbackOnlineStateDto first = flashbackOnlineService.submitGuess(started, GUEST, 1);
        assertThat(first.getTurnTimer()).isNotNull();
        assertThat(first.getHintIndex()).isZero();

        expireRunningTurn(started);
        FlashbackOnlineStateDto after = flashbackOnlineService.getState(started, GUEST);

        assertThat(after.isTurnTimedOut()).isTrue();
        // the host passed, the guest's guess wasn't exact - so the next hint is up, and the recap shows
        // the host's pass as a guess without a year
        assertThat(after.getHintIndex()).isEqualTo(1);
        assertThat(after.isRoundRevealed()).isFalse();
        assertThat(after.getGuesses()).anySatisfy(g -> {
            assertThat(g.getName()).isEqualTo("Host");
            assertThat(g.getYear()).isNull();
        });
        assertThat(after.getGuesses()).anySatisfy(g -> {
            assertThat(g.getName()).isEqualTo("Guest");
            assertThat(g.getYear()).isEqualTo(1);
        });

        // the next hint has a fresh deadline, and polling again resolves nothing more
        assertThat(after.getTurnTimer().getDeadline()).isGreaterThan(after.getTurnTimer().getServerNow());
        FlashbackOnlineStateDto again = flashbackOnlineService.getState(started, HOST);
        assertThat(again.isTurnTimedOut()).isFalse();
        assertThat(again.getGuesses()).hasSize(2);
    }

    @Autowired
    private GridBattleOnlineService gridBattleOnlineService;
    @Autowired
    private com.quizapp.repository.GridRepository gridRepository;
    @Autowired
    private com.quizapp.repository.AthleteRepository athleteRepository;

    @Test
    void aGridBattleTurnThatRunsOutCostsALifeAndPassesTheTurn() {
        com.quizapp.model.Athlete a = new com.quizapp.model.Athlete();
        a.setName("Timer player " + System.nanoTime());
        a.setSport("Football");
        a = athleteRepository.save(a);
        com.quizapp.model.Grid g = new com.quizapp.model.Grid();
        g.setTitle("Timer grid " + System.nanoTime());
        g.setSport("Football");
        g.setWeekStartDate(java.time.LocalDate.now());
        g.setMaxStrikes(3);
        com.quizapp.model.GridEntry e = new com.quizapp.model.GridEntry();
        e.setAthlete(a);
        e.setOrderIndex(0);
        g.setEntries(new java.util.HashSet<>(List.of(e)));
        g = gridRepository.save(g);

        GameRoom room = roomService.createRoomShell(RoomGameType.GRID_BATTLE, HOST, "Host", null);
        room = roomService.setTurnSeconds(room, 15);
        gridBattleOnlineService.initializeGridSequence(room, List.of(g.getId(), g.getId()), null);
        roomService.join(room.getRoomCode(), GUEST, "Guest", null);
        room = roomService.findByCode(room.getRoomCode());
        gridBattleOnlineService.startGame(room, HOST);
        GameRoom started = roomService.findByCode(room.getRoomCode());

        var before = gridBattleOnlineService.getState(started, HOST);
        Long hostId = before.getYourParticipantId();
        assertThat(before.getCurrentTurnParticipantId()).isEqualTo(hostId);
        assertThat(before.getTurnTimer()).isNotNull();

        expireRunningTurn(started);
        var after = gridBattleOnlineService.getState(started, GUEST);

        assertThat(after.isTurnTimedOut()).isTrue();
        assertThat(after.getCurrentTurnParticipantId()).isNotEqualTo(hostId);
        assertThat(after.getPlayers()).anySatisfy(p -> {
            assertThat(p.getParticipantId()).isEqualTo(hostId);
            assertThat(p.getLivesUsed()).isEqualTo(1);
        });
        assertThat(after.getTurnTimer().getDeadline()).isGreaterThan(after.getTurnTimer().getServerNow());
        assertThat(gridBattleOnlineService.getState(started, HOST).isTurnTimedOut()).isFalse();
    }
}
