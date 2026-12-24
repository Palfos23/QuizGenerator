package com.quizapp.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quizapp.dto.PartyBoardDto.*;
import com.quizapp.exception.ResourceNotFoundException;
import com.quizapp.model.AppUser;
import com.quizapp.repository.AppUserRepository;
import com.quizapp.repository.PartyBoardRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class PartyBoardServiceTest {

    @Autowired private PartyBoardService service;
    @Autowired private PartyBoardRepository repository;
    @Autowired private AppUserRepository userRepository;
    @Autowired private ObjectMapper json;

    private final List<AppUser> users = new ArrayList<>();

    @AfterEach
    void cleanUp() {
        users.forEach(u -> repository.deleteAll(repository.findByOwnerUserIdOrderByUpdatedAtDesc(u.getId())));
        userRepository.deleteAll(users);
        users.clear();
    }

    private AppUser user(String name) {
        AppUser u = new AppUser();
        u.setEmail("board-" + name + "-" + System.nanoTime() + "@example.com");
        u.setName(name);
        AppUser saved = userRepository.save(u);
        users.add(saved);
        return saved;
    }

    private static Content board(String title) {
        List<Category> cats = IntStream.range(0, 5).mapToObj(i -> new Category("Kategori " + i,
                IntStream.range(0, 5).mapToObj(j -> new Tile((j + 1) * 100, " Spørsmål " + j + " ", "Svar", "", j == 3 && i == 2)).toList())).toList();
        return new Content(title, "classic", false, 30, List.of(new Team("Nissene", "Ola, Kari"), new Team("Reinsdyrene", "")),
                cats, new Final(true, "Jul", "Hvor bor nissen?", "Nordpolen", ""));
    }

    @Test
    void aBoardIsSavedCleanedAndListedForItsOwnerOnly() {
        AppUser ada = user("Ada"), bo = user("Bo");

        Board saved = service.create(ada.getEmail(), board("  Julebord  "));

        assertThat(saved.content().title()).isEqualTo("Julebord");
        assertThat(saved.content().categories().get(0).tiles().get(0).q()).as("trimmed").isEqualTo("Spørsmål 0");
        assertThat(service.get(ada.getEmail(), saved.id()).content().categories().get(2).tiles().get(3).doubleTile()).isTrue();
        assertThat(service.mine(ada.getEmail())).singleElement().satisfies(s -> {
            assertThat(s.title()).isEqualTo("Julebord");
            assertThat(s.categories()).isEqualTo(5);
            assertThat(s.questions()).isEqualTo(25);
        });
        assertThat(service.mine(bo.getEmail())).isEmpty();
        assertThatThrownBy(() -> service.get(bo.getEmail(), saved.id())).isInstanceOf(ResourceNotFoundException.class);
        assertThatThrownBy(() -> service.update(bo.getEmail(), saved.id(), board("Mitt nå"), null)).isInstanceOf(ResourceNotFoundException.class);
        assertThatThrownBy(() -> service.delete(bo.getEmail(), saved.id())).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updatingAndDeletingWork() {
        AppUser ada = user("Ada");
        Board saved = service.create(ada.getEmail(), board("Første"));

        service.update(ada.getEmail(), saved.id(), board("Andre"), saved.updatedAt());
        assertThat(service.get(ada.getEmail(), saved.id()).content().title()).isEqualTo("Andre");

        service.delete(ada.getEmail(), saved.id());
        assertThat(service.mine(ada.getEmail())).isEmpty();
    }

    @Test
    void anOlderCopyCannotOverwriteANewerSaveFromAnotherDevice() throws Exception {
        AppUser ada = user("Ada");
        Board first = service.create(ada.getEmail(), board("Original"));
        Thread.sleep(5);
        // device A saves on top of the version it opened
        Board fromA = service.update(ada.getEmail(), first.id(), board("Fra PC A"), first.updatedAt());
        assertThat(fromA.updatedAt()).isAfter(first.updatedAt());

        // device B still holds the first version: refused, nothing lost
        assertThatThrownBy(() -> service.update(ada.getEmail(), first.id(), board("Gammel fra PC B"), first.updatedAt()))
                .isInstanceOf(IllegalStateException.class);
        assertThat(service.get(ada.getEmail(), first.id()).content().title()).isEqualTo("Fra PC A");
        // the version the server hands back is the one a later save must name
        assertThat(service.get(ada.getEmail(), first.id()).updatedAt()).isEqualTo(fromA.updatedAt());

        // choosing to overwrite (no base) still works
        service.update(ada.getEmail(), first.id(), board("Overskrevet"), null);
        assertThat(service.get(ada.getEmail(), first.id()).content().title()).isEqualTo("Overskrevet");
    }

    @Test
    void theJsonUsesTheSameNamesAsTheGame() throws Exception {
        String text = json.writeValueAsString(board("Navn"));
        assertThat(text).contains("\"double\":").contains("\"final\":").doesNotContain("doubleTile").doesNotContain("finalRound");
        Content back = json.readValue(text, Content.class);
        assertThat(back.finalRound().a()).isEqualTo("Nordpolen");
    }

    @Test
    void tooLongTextOddLinksAndTooManyCategoriesAreRefused() {
        AppUser ada = user("Ada");
        Content b = board("Navn");
        Tile tooLong = new Tile(100, "x".repeat(401), "a", "", false);
        Content longQuestion = new Content("Navn", "classic", false, 30, b.teams(),
                List.of(new Category("K", List.of(tooLong))), b.finalRound());
        assertThatThrownBy(() -> service.create(ada.getEmail(), longQuestion)).isInstanceOf(IllegalArgumentException.class);

        Content badLink = new Content("Navn", "classic", false, 30, b.teams(),
                List.of(new Category("K", List.of(new Tile(100, "q", "a", "javascript:alert(1)", false)))), b.finalRound());
        assertThatThrownBy(() -> service.create(ada.getEmail(), badLink)).isInstanceOf(IllegalArgumentException.class);

        List<Category> seven = IntStream.range(0, 7).mapToObj(i -> new Category("K" + i, List.of())).toList();
        Content tooMany = new Content("Navn", "classic", false, 30, b.teams(), seven, b.finalRound());
        assertThatThrownBy(() -> service.create(ada.getEmail(), tooMany)).isInstanceOf(IllegalArgumentException.class);

        Content noName = new Content("  ", "classic", false, 30, b.teams(), b.categories(), b.finalRound());
        assertThatThrownBy(() -> service.create(ada.getEmail(), noName)).isInstanceOf(IllegalArgumentException.class);

        Content oddRules = new Content("Navn", "anything", false, 30, b.teams(), b.categories(), b.finalRound());
        assertThatThrownBy(() -> service.create(ada.getEmail(), oddRules)).isInstanceOf(IllegalArgumentException.class);
        assertThat(service.mine(ada.getEmail())).isEmpty();
    }

    @Test
    void aUserCanHaveAtMostThreeBoards() {
        AppUser ada = user("Ada");
        for (int i = 0; i < PartyBoardService.MAX_BOARDS; i++) service.create(ada.getEmail(), board("Brett " + i));

        assertThatThrownBy(() -> service.create(ada.getEmail(), board("Ett for mye"))).isInstanceOf(IllegalStateException.class);
        assertThat(service.mine(ada.getEmail())).hasSize(PartyBoardService.MAX_BOARDS);
    }

    // The automatic per-question timer ("Timer per tur"): kept as 0/15/30/60, anything else is off, and boards
    // saved before it existed (no turnTimer in their JSON) read as off.
    @Test
    void turnTimerIsKeptWhenAllowedAndOffOtherwise() throws Exception {
        Content b = board("Med timer");
        Content withTimer = new Content(b.title(), b.rules(), b.minusOnWrong(), b.timerSeconds(), b.teams(), b.categories(), b.finalRound(), 30);
        assertThat(service.clean(withTimer).turnTimer()).isEqualTo(30);
        Content odd = new Content(b.title(), b.rules(), b.minusOnWrong(), b.timerSeconds(), b.teams(), b.categories(), b.finalRound(), 7);
        assertThat(service.clean(odd).turnTimer()).isZero();
        assertThat(service.clean(b).turnTimer()).isZero();

        Content read = json.readValue(json.writeValueAsString(withTimer), Content.class);
        assertThat(read.turnTimer()).isEqualTo(30);
        String old = json.writeValueAsString(b).replace(",\"turnTimer\":0", "");
        assertThat(old).doesNotContain("turnTimer");
        assertThat(service.clean(json.readValue(old, Content.class)).turnTimer()).isZero();
    }

    // The board's look: arcade, studio or paper; anything else, and boards saved before it existed, are arcade.
    @Test
    void themeIsKeptWhenKnownAndArcadeOtherwise() throws Exception {
        Content b = board("Med tema");
        Content paper = new Content(b.title(), b.rules(), b.minusOnWrong(), b.timerSeconds(), b.teams(), b.categories(), b.finalRound(), 0, "paper");
        assertThat(service.clean(paper).theme()).isEqualTo("paper");
        Content odd = new Content(b.title(), b.rules(), b.minusOnWrong(), b.timerSeconds(), b.teams(), b.categories(), b.finalRound(), 0, "<neon>");
        assertThat(service.clean(odd).theme()).isEqualTo("arcade");

        String old = json.writeValueAsString(paper).replace(",\"theme\":\"paper\"", "");
        assertThat(old).doesNotContain("theme");
        assertThat(service.clean(json.readValue(old, Content.class)).theme()).isEqualTo("arcade");
    }

    // The quizmaster's countdown button: 0 turns it off, anything else is kept within 5-300 seconds.
    @Test
    void countdownCanBeTurnedOff() {
        Content b = board("Uten nedtelling");
        Content off = new Content(b.title(), b.rules(), b.minusOnWrong(), 0, b.teams(), b.categories(), b.finalRound());
        assertThat(service.clean(off).timerSeconds()).isZero();
        Content tiny = new Content(b.title(), b.rules(), b.minusOnWrong(), 2, b.teams(), b.categories(), b.finalRound());
        assertThat(service.clean(tiny).timerSeconds()).isEqualTo(5);
    }
}
