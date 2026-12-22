package com.quizapp.service;

import com.quizapp.dto.TensionAnswerEntryDto;
import com.quizapp.dto.TensionOnlineStateDto;
import com.quizapp.dto.TensionQuestionDto;
import com.quizapp.dto.TensionRoundResultDto;
import com.quizapp.model.GameRoom;
import com.quizapp.model.RoomGameType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// A question like "the first countries in alphabetical order" has different answers in Norwegian than in English.
// Such a question can carry its own Norwegian lists; a game in Norwegian plays with those, everything else with the
// main ones.
@SpringBootTest
class TensionNorwegianAnswersTest {

    @Autowired private TensionQuestionService questionService;
    @Autowired private TensionOnlineService onlineService;
    @Autowired private RoomService roomService;

    private static TensionAnswerEntryDto entry(int rank, String text) {
        TensionAnswerEntryDto e = new TensionAnswerEntryDto();
        e.setRank(rank);
        e.setText(text);
        return e;
    }

    private TensionQuestionDto alphabetical(String title, String category) {
        TensionQuestionDto dto = new TensionQuestionDto();
        dto.setTitle(title);
        dto.setMainCategory(category);
        dto.setSafeAnswers(List.of(entry(1, "Australia"), entry(2, "Austria")));
        dto.setTensionAnswers(List.of(entry(1, "Azerbaijan")));
        dto.setSafeAnswersNo(List.of(entry(1, "Aserbajdsjan"), entry(2, "Australia")));
        dto.setTensionAnswersNo(List.of(entry(1, "Bahamas")));
        return dto;
    }

    private static List<String> texts(List<TensionAnswerEntryDto> entries) {
        return entries.stream().map(TensionAnswerEntryDto::getText).toList();
    }

    @Test
    void theNorwegianListsAreKeptApartAndUsedOnlyWhenPlayingInNorwegian() {
        TensionQuestionDto saved = questionService.create(alphabetical("Alfabetisk " + System.nanoTime(), null));

        TensionQuestionDto admin = questionService.getOne(saved.getId());
        assertThat(texts(admin.getSafeAnswers())).containsExactly("Australia", "Austria");
        assertThat(texts(admin.getSafeAnswersNo())).containsExactly("Aserbajdsjan", "Australia");
        assertThat(texts(admin.getTensionAnswersNo())).containsExactly("Bahamas");

        TensionQuestionDto norwegian = questionService.getForPlay(saved.getId(), true);
        assertThat(texts(norwegian.getSafeAnswers())).containsExactly("Aserbajdsjan", "Australia");
        assertThat(texts(norwegian.getTensionAnswers())).containsExactly("Bahamas");
        assertThat(norwegian.getSafeAnswersNo()).isNull();

        TensionQuestionDto english = questionService.getForPlay(saved.getId(), false);
        assertThat(texts(english.getSafeAnswers())).containsExactly("Australia", "Austria");

        assertThat(questionService.findAll()).filteredOn(s -> s.getId().equals(saved.getId()))
                .singleElement().satisfies(s -> {
                    assertThat(s.isHasNorwegianAnswers()).isTrue();
                    assertThat(s.getSafeCount()).isEqualTo(2);
                    assertThat(s.getTensionCount()).isEqualTo(1);
                });
    }

    @Test
    void aQuestionWithoutNorwegianListsPlaysTheMainOnesInNorwegianToo() {
        TensionQuestionDto dto = alphabetical("Uten norsk " + System.nanoTime(), null);
        dto.setSafeAnswersNo(List.of());
        dto.setTensionAnswersNo(List.of());
        TensionQuestionDto saved = questionService.create(dto);

        assertThat(texts(questionService.getForPlay(saved.getId(), true).getSafeAnswers())).containsExactly("Australia", "Austria");
    }

    @Test
    void savingWithoutTheNorwegianListsLeavesThemAloneButEmptyListsClearThem() {
        TensionQuestionDto saved = questionService.create(alphabetical("Behold " + System.nanoTime(), null));

        TensionQuestionDto olderClient = alphabetical(saved.getTitle(), null);
        olderClient.setSafeAnswersNo(null);
        olderClient.setTensionAnswersNo(null);
        questionService.update(saved.getId(), olderClient);
        assertThat(texts(questionService.getOne(saved.getId()).getSafeAnswersNo())).containsExactly("Aserbajdsjan", "Australia");

        TensionQuestionDto cleared = alphabetical(saved.getTitle(), null);
        cleared.setSafeAnswersNo(List.of());
        cleared.setTensionAnswersNo(List.of());
        questionService.update(saved.getId(), cleared);
        assertThat(questionService.getOne(saved.getId()).getSafeAnswersNo()).isEmpty();
        assertThat(texts(questionService.getOne(saved.getId()).getSafeAnswers())).containsExactly("Australia", "Austria");
    }

    @Test
    void norwegianTensionAnswersWithoutSafeOnesAreRefused() {
        TensionQuestionDto dto = alphabetical("Ugyldig " + System.nanoTime(), null);
        dto.setSafeAnswersNo(List.of());
        assertThatThrownBy(() -> questionService.create(dto)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void aNorwegianRoomScoresEveryoneAgainstTheNorwegianLists() {
        String category = "NoRoom" + System.nanoTime();
        questionService.create(alphabetical(category + " 1", category));
        questionService.create(alphabetical(category + " 2", category));

        String host = "tension-no-host-" + System.nanoTime() + "@example.com";
        String guest = "tension-no-guest-" + System.nanoTime() + "@example.com";
        GameRoom room = roomService.createRoomShell(RoomGameType.TENSION, host, "Host", null);
        onlineService.initializeQuestionSequence(room, 2, category, List.of()); // no request = Norwegian
        roomService.join(room.getRoomCode(), guest, "Guest", null);
        room = roomService.findByCode(room.getRoomCode());
        onlineService.startGame(room, host);
        room = roomService.findByCode(room.getRoomCode());

        onlineService.submitAnswer(room, host, "Aserbajdsjan");
        TensionOnlineStateDto revealed = onlineService.submitAnswer(room, guest, "Austria");

        assertThat(revealed.isRoundRevealed()).isTrue();
        assertThat(texts(revealed.getSafeAnswers())).containsExactly("Aserbajdsjan", "Australia");
        assertThat(revealed.getRoundResults()).extracting(TensionRoundResultDto::getAnswerText, TensionRoundResultDto::getScore)
                .containsExactlyInAnyOrder(
                        org.assertj.core.groups.Tuple.tuple("Aserbajdsjan", 1),
                        org.assertj.core.groups.Tuple.tuple("Austria", -3)); // in the English list, but not the Norwegian one
    }
}
