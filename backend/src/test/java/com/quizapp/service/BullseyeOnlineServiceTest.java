package com.quizapp.service;

import com.quizapp.dto.BullseyeEntryViewDto;
import com.quizapp.dto.BullseyeOnlinePlayerDto;
import com.quizapp.dto.BullseyeOnlineResultDto;
import com.quizapp.dto.BullseyeOnlineStateDto;
import com.quizapp.model.Athlete;
import com.quizapp.model.BullseyeEntry;
import com.quizapp.model.BullseyeQuestion;
import com.quizapp.model.GameRoom;
import com.quizapp.model.RoomGameType;
import com.quizapp.model.RoomStatus;
import com.quizapp.repository.AthleteRepository;
import com.quizapp.repository.BullseyeQuestionRepository;
import com.quizapp.repository.BullseyeRoomStateRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Comparator;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// Online Bullseye pre-picks its questions when the host starts the game. The host can
// swap the CURRENT round's question for a different, not-yet-used one before anyone
// has answered.
@SpringBootTest
class BullseyeOnlineServiceTest {

    @Autowired
    private RoomService roomService;
    @Autowired
    private BullseyeOnlineService bullseyeOnlineService;
    @Autowired
    private BullseyeQuestionRepository bullseyeQuestionRepository;
    @Autowired
    private BullseyeRoomStateRepository roomStateRepository;
    @Autowired
    private AthleteRepository athleteRepository;
    @Autowired
    private TransactionTemplate transactionTemplate;

    private static final String HOST = "bullseye-host@example.com";
    private static final String GUEST = "bullseye-guest@example.com";

    @BeforeEach
    void seedTwoEligibleQuestions() {
        // a swap needs at least one eligible question beyond the one in play
        saveQuestion("Swap Q1 " + System.nanoTime());
        saveQuestion("Swap Q2 " + System.nanoTime());
    }

    private void saveQuestion(String title) {
        String sport = "Football-" + System.nanoTime();
        Athlete a = new Athlete();
        a.setName("Bullseye Player A " + System.nanoTime());
        a.setSport(sport);
        a = athleteRepository.save(a);
        Athlete b = new Athlete();
        b.setName("Bullseye Player B " + System.nanoTime());
        b.setSport(sport);
        b = athleteRepository.save(b);

        BullseyeQuestion q = new BullseyeQuestion();
        q.setTitle(title);
        q.setSport(sport);
        q.setTargetValue(13);
        q.setStatLabel("goals");

        BullseyeEntry e1 = new BullseyeEntry();
        e1.setAthlete(a);
        e1.setStatValue(27);
        e1.setOrderIndex(0);
        BullseyeEntry e2 = new BullseyeEntry();
        e2.setAthlete(b);
        e2.setStatValue(18);
        e2.setOrderIndex(1);
        Set<BullseyeEntry> entries = new HashSet<>();
        entries.add(e1);
        entries.add(e2);
        q.setEntries(entries);
        bullseyeQuestionRepository.save(q);
    }

    private GameRoom startTwoPlayerRoom() {
        GameRoom room = roomService.createRoomShell(RoomGameType.BULLSEYE, HOST, "Host", null);
        roomService.join(room.getRoomCode(), GUEST, "Guest", null);
        room = roomService.findByCode(room.getRoomCode());
        bullseyeOnlineService.startGame(room, HOST);
        return roomService.findByCode(room.getRoomCode());
    }

    private Long currentQuestionId(GameRoom room) {
        // questionIds is a lazy collection - needs a session open while it's read
        return transactionTemplate.execute(status ->
                roomStateRepository.findByRoom_Id(room.getId()).orElseThrow().getQuestionIds().get(0));
    }

    @Test
    void hostCanSwapTheQuestionBeforeAnyoneAnswers() {
        GameRoom room = startTwoPlayerRoom();
        Long before = currentQuestionId(room);

        bullseyeOnlineService.rerollQuestion(room, HOST);

        assertThat(currentQuestionId(room)).isNotEqualTo(before);
    }

    @Test
    void onlyTheHostCanSwapTheQuestion() {
        GameRoom room = startTwoPlayerRoom();

        assertThatThrownBy(() -> bullseyeOnlineService.rerollQuestion(room, GUEST))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Bare verten");
    }

    @Test
    void cannotSwapOnceSomeoneHasAnswered() {
        GameRoom room = startTwoPlayerRoom();
        BullseyeOnlineStateDto state = bullseyeOnlineService.getState(room, HOST);
        String firstEntryName = state.getEntries().get(0).getAthleteName();
        bullseyeOnlineService.submitAnswer(room, HOST, firstEntryName);

        assertThatThrownBy(() -> bullseyeOnlineService.rerollQuestion(room, HOST))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("for sent");
    }

    @Test
    void aGuessWithTheNorwegianNameCountsAsTheSubject() {
        GameRoom room = startTwoPlayerRoom();
        String english = bullseyeOnlineService.getState(room, HOST).getEntries().get(0).getAthleteName();
        Athlete subject = athleteRepository.findAll().stream().filter(a -> a.getName().equals(english)).findFirst().orElseThrow();
        subject.setNameNo("Norsk navn " + System.nanoTime());
        athleteRepository.save(subject);
        SubjectNameService.invalidate();

        BullseyeOnlineStateDto after = bullseyeOnlineService.submitAnswer(room, HOST, "  " + subject.getNameNo().toUpperCase() + " ");

        assertThat(after.getAnswersSoFar()).extracting(a -> a.getGuessedName()).containsExactly(english);
    }

    // --- Points variant ("uten eliminasjon") ---

    private static final String GUEST2 = "bullseye-guest2@example.com";

    private GameRoom startThreePlayerPointsRoom() {
        saveQuestion("Points Q3 " + System.nanoTime()); // 3 players -> 3 rounds
        GameRoom room = roomService.createRoomShell(RoomGameType.BULLSEYE, HOST, "Host", null);
        bullseyeOnlineService.setPointsMode(room, true);
        roomService.join(room.getRoomCode(), GUEST, "Guest", null);
        roomService.join(room.getRoomCode(), GUEST2, "Guest2", null);
        room = roomService.findByCode(room.getRoomCode());
        bullseyeOnlineService.startGame(room, HOST);
        return roomService.findByCode(room.getRoomCode());
    }

    private String emailForTurn(GameRoom room, BullseyeOnlineStateDto state) {
        return room.getParticipants().stream()
                .filter(p -> p.getId().equals(state.getCurrentTurnParticipantId()))
                .findFirst().orElseThrow().getUserEmail();
    }

    @Test
    void defaultModeIsStillElimination() {
        GameRoom room = startTwoPlayerRoom();
        BullseyeOnlineStateDto state = bullseyeOnlineService.getState(room, HOST);

        assertThat(state.isPointsMode()).isFalse();
        assertThat(roomService.toDto(room, HOST).isBullseyePointsMode()).isFalse();
        assertThat(state.getTotalQuestions()).isEqualTo(1); // 2 players -> 1 elimination round
    }

    @Test
    void pointsModePlaysOneRoundPerPlayer() {
        GameRoom room = startThreePlayerPointsRoom();
        BullseyeOnlineStateDto state = bullseyeOnlineService.getState(room, HOST);

        assertThat(state.isPointsMode()).isTrue();
        assertThat(roomService.toDto(room, GUEST).isBullseyePointsMode()).isTrue();
        assertThat(state.getTotalQuestions()).isEqualTo(3);
    }

    @Test
    void pointsModeGivesSharedPlacementPointsAndEliminatesNobody() {
        GameRoom room = startThreePlayerPointsRoom();
        BullseyeOnlineStateDto state = bullseyeOnlineService.getState(room, HOST);
        int target = state.getTargetValue();
        BullseyeEntryViewDto closest = state.getEntries().stream()
                .filter(e -> e.getStatValue() != null)
                .min(Comparator.comparingInt(e -> Math.abs(e.getStatValue() - target)))
                .orElseThrow();
        int closestDistance = Math.abs(closest.getStatValue() - target);

        // Two names that aren't in the pool both count as 0 - an exact tie.
        Map<String, String> guessByEmail = Map.of(
                HOST, "Nobody One " + System.nanoTime(),
                GUEST, "Nobody Two " + System.nanoTime(),
                GUEST2, closest.getAthleteName());
        for (int i = 0; i < 3; i++) {
            String email = emailForTurn(room, state);
            state = bullseyeOnlineService.submitAnswer(room, email, guessByEmail.get(email));
        }
        assertThat(state.isRoundRevealed()).isTrue();

        int tied = target; // distance of a 0
        int expectedTied = closestDistance < tied ? 2 : 1;
        int expectedClosest = closestDistance < tied ? 1 : (closestDistance == tied ? 1 : 3);
        Map<String, Integer> placementByName = state.getRoundResults().stream()
                .collect(Collectors.toMap(BullseyeOnlineResultDto::getName, BullseyeOnlineResultDto::getPlacement));
        assertThat(placementByName).containsEntry("Host", expectedTied)
                .containsEntry("Guest", expectedTied)
                .containsEntry("Guest2", expectedClosest);
        assertThat(state.getRoundResults()).noneMatch(BullseyeOnlineResultDto::isEliminatedThisRound);
        assertThat(state.getPlayers()).noneMatch(BullseyeOnlinePlayerDto::isEliminated);

        // Re-reading the revealed round must not add the points a second time.
        BullseyeOnlineStateDto again = bullseyeOnlineService.getState(room, GUEST);
        Map<String, Integer> totals = again.getPlayers().stream()
                .collect(Collectors.toMap(BullseyeOnlinePlayerDto::getName, BullseyeOnlinePlayerDto::getPoints));
        assertThat(totals).containsEntry("Host", expectedTied)
                .containsEntry("Guest", expectedTied)
                .containsEntry("Guest2", expectedClosest);
    }

    @Test
    void pointsModeRunsAllRoundsWithEveryoneAndAddsUpTheTotals() {
        GameRoom room = startThreePlayerPointsRoom();
        BullseyeOnlineStateDto state = bullseyeOnlineService.getState(room, HOST);
        Map<String, Integer> expectedTotals = new java.util.HashMap<>();

        for (int round = 0; round < 3; round++) {
            assertThat(state.getCurrentQuestionIndex()).isEqualTo(round);
            // every player is still in and answers every round
            for (int i = 0; i < 3; i++) {
                String email = emailForTurn(room, state);
                state = bullseyeOnlineService.submitAnswer(room, email, "Nobody " + round + "-" + i + " " + System.nanoTime());
            }
            assertThat(state.isRoundRevealed()).isTrue();
            // all three guessed 0 -> a three-way tie for first, 1 point each
            assertThat(state.getRoundResults()).extracting(BullseyeOnlineResultDto::getPlacement).containsOnly(1);
            state.getRoundResults().forEach(r -> expectedTotals.merge(r.getName(), r.getPlacement(), Integer::sum));
            state = bullseyeOnlineService.nextRound(room, HOST);
        }

        assertThat(state.isFinished()).isTrue();
        assertThat(roomService.findByCode(room.getRoomCode()).getStatus()).isEqualTo(RoomStatus.FINISHED);
        assertThat(state.getPlayers()).hasSize(3).noneMatch(BullseyeOnlinePlayerDto::isEliminated);
        assertThat(state.getPlayers()).allMatch(p -> p.getPoints() == expectedTotals.get(p.getName()))
                .allMatch(p -> p.getPoints() == 3);
    }

    @Test
    void eliminationModeSendsResultsClosestFirstAndStillEliminatesTheFarthest() {
        saveQuestion("Order Q3 " + System.nanoTime()); // 3 players -> 2 rounds
        GameRoom room = roomService.createRoomShell(RoomGameType.BULLSEYE, HOST, "Host", null);
        roomService.join(room.getRoomCode(), GUEST, "Guest", null);
        roomService.join(room.getRoomCode(), GUEST2, "Guest2", null);
        room = roomService.findByCode(room.getRoomCode());
        bullseyeOnlineService.startGame(room, HOST);
        GameRoom started = roomService.findByCode(room.getRoomCode());

        BullseyeOnlineStateDto state = bullseyeOnlineService.getState(started, HOST);
        int target = state.getTargetValue();
        java.util.List<BullseyeEntryViewDto> byDistance = state.getEntries().stream()
                .filter(e -> e.getStatValue() != null)
                .sorted(Comparator.comparingInt(e -> Math.abs(e.getStatValue() - target)))
                .collect(Collectors.toList());
        // the closest entry, the farthest entry, and a name not in the pool (counts as 0)
        java.util.List<String> guesses = java.util.List.of(
                byDistance.get(0).getAthleteName(),
                byDistance.get(byDistance.size() - 1).getAthleteName(),
                "Nobody Order " + System.nanoTime());
        for (String guess : guesses) {
            state = bullseyeOnlineService.submitAnswer(started, emailForTurn(started, state), guess);
        }
        assertThat(state.isRoundRevealed()).isTrue();

        java.util.List<BullseyeOnlineResultDto> results = state.getRoundResults();
        assertThat(results).extracting(BullseyeOnlineResultDto::getDistance).isSortedAccordingTo(Integer::compare);
        assertThat(results.get(0).getGuessedName()).isEqualTo(guesses.get(0));
        // exactly one player is out: the farthest one (the earliest of them on a tie), last in the list
        assertThat(results).filteredOn(BullseyeOnlineResultDto::isEliminatedThisRound).hasSize(1);
        int maxDistance = results.stream().mapToInt(BullseyeOnlineResultDto::getDistance).max().orElseThrow();
        BullseyeOnlineResultDto out = results.stream().filter(BullseyeOnlineResultDto::isEliminatedThisRound).findFirst().orElseThrow();
        assertThat(out.getDistance()).isEqualTo(maxDistance);
        assertThat(results).extracting(BullseyeOnlineResultDto::getPlacement).containsOnlyNulls();
        assertThat(state.getPlayers()).filteredOn(BullseyeOnlinePlayerDto::isEliminated)
                .extracting(BullseyeOnlinePlayerDto::getParticipantId).containsExactly(out.getParticipantId());
    }
}
