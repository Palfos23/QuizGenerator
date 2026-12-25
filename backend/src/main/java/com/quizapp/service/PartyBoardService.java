package com.quizapp.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.quizapp.config.RequestLang;
import com.quizapp.dto.PartyBoardDto.*;
import com.quizapp.exception.ResourceNotFoundException;
import com.quizapp.model.AppUser;
import com.quizapp.model.PartyBoard;
import com.quizapp.repository.AppUserRepository;
import com.quizapp.repository.PartyBoardRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Users' own category boards. Only the board is stored (a few KB of text); the game itself - scores, turns, used
 * tiles - runs in the host's browser and never touches the server. Every field is checked and capped here, so a
 * board can't grow past what a full one needs, and each user has at most MAX_BOARDS.
 */
@Service
public class PartyBoardService {

    public static final int MAX_BOARDS = 5;
    static final int MAX_CATEGORIES = 6;
    static final int MAX_TILES = 5;
    static final int MAX_TEAMS = 8;
    static final int MAX_TITLE = 80;
    static final int MAX_NAME = 60;
    static final int MAX_PLAYERS = 200;
    static final int MAX_QUESTION = 400;
    static final int MAX_ANSWER = 200;
    static final int MAX_IMAGE = 500;
    private static final Set<String> RULES = Set.of("classic", "turns");
    /** the automatic per-question timer: off, or one of these (same choices as every game's "Timer per tur") */
    private static final Set<Integer> TURN_TIMERS = Set.of(0, 15, 30, 60);
    private static final Set<String> THEMES = Set.of("arcade", "studio", "paper");

    private final PartyBoardRepository repository;
    private final AppUserRepository userRepository;
    private final ObjectMapper json;

    public PartyBoardService(PartyBoardRepository repository, AppUserRepository userRepository, ObjectMapper json) {
        this.repository = repository;
        this.userRepository = userRepository;
        this.json = json;
    }

    @Transactional(readOnly = true)
    public List<Summary> mine(String email) {
        return repository.findByOwnerUserIdOrderByUpdatedAtDesc(user(email).getId()).stream().map(this::summary).toList();
    }

    @Transactional(readOnly = true)
    public Board get(String email, long id) {
        PartyBoard b = owned(email, id);
        return new Board(b.getId(), read(b), b.getUpdatedAt());
    }

    @Transactional
    public Board create(String email, Content content) {
        AppUser u = user(email);
        if (repository.countByOwnerUserId(u.getId()) >= MAX_BOARDS) {
            throw new IllegalStateException(RequestLang.t(
                    "Du kan ha opptil " + MAX_BOARDS + " brett. Slett et gammelt for å lagre et nytt.",
                    "You can have up to " + MAX_BOARDS + " boards. Delete an old one to save a new one."));
        }
        Content clean = clean(content);
        PartyBoard b = new PartyBoard();
        b.setOwnerUserId(u.getId());
        write(b, clean);
        repository.save(b);
        return new Board(b.getId(), clean, b.getUpdatedAt());
    }

    /**
     * Saves over a board. base is the version (updatedAt) the editor started from: if the board has been saved since -
     * from another device - it is refused rather than overwriting the newer version with an older copy. A null base
     * saves regardless (the user chose to overwrite).
     */
    @Transactional
    public Board update(String email, long id, Content content, Instant base) {
        PartyBoard b = owned(email, id);
        if (base != null && b.getUpdatedAt().toEpochMilli() != base.toEpochMilli()) {
            throw new IllegalStateException(RequestLang.t(
                    "Brettet er endret på en annen enhet siden du åpnet det.",
                    "The board was changed on another device after you opened it."));
        }
        Content clean = clean(content);
        write(b, clean);
        b.setUpdatedAt(Instant.now().truncatedTo(java.time.temporal.ChronoUnit.MILLIS));
        return new Board(b.getId(), clean, b.getUpdatedAt());
    }

    @Transactional
    public void delete(String email, long id) {
        repository.delete(owned(email, id));
    }

    // ---- checking a board

    Content clean(Content c) {
        if (c == null) throw bad("Brettet mangler.", "The board is missing.");
        String title = text(c.title(), MAX_TITLE, "Navnet på brettet", "The board's name");
        if (title.isEmpty()) throw bad("Gi brettet et navn.", "Give the board a name.");
        String rules = c.rules() == null ? "classic" : c.rules();
        if (!RULES.contains(rules)) throw bad("Ukjente regler.", "Unknown rules.");
        // 0 = no countdown button at all; otherwise 5-300 seconds
        int timer = c.timerSeconds() == null ? 30 : c.timerSeconds() <= 0 ? 0 : Math.max(5, Math.min(300, c.timerSeconds()));

        List<Team> teams = new ArrayList<>();
        for (Team t : list(c.teams())) {
            teams.add(new Team(text(t == null ? null : t.name(), MAX_NAME, "Lagnavnet", "The team name"),
                    text(t == null ? null : t.players(), MAX_PLAYERS, "Spillerlista", "The player list")));
        }
        if (teams.size() > MAX_TEAMS) throw bad("Maks " + MAX_TEAMS + " lag.", "At most " + MAX_TEAMS + " teams.");

        List<Category> cats = new ArrayList<>();
        for (Category cat : list(c.categories())) {
            if (cat == null) continue;
            List<Tile> tiles = new ArrayList<>();
            for (Tile t : list(cat.tiles())) {
                if (t == null) continue;
                int value = t.value() == null ? 0 : t.value();
                if (value < 0 || value > 10_000) throw bad("Ugyldig verdi på en rute.", "Invalid value on a tile.");
                tiles.add(new Tile(value,
                        text(t.q(), MAX_QUESTION, "Et spørsmål", "A question"),
                        text(t.a(), MAX_ANSWER, "Et svar", "An answer"),
                        image(t.image()),
                        Boolean.TRUE.equals(t.doubleTile())));
            }
            if (tiles.size() > MAX_TILES) throw bad("Maks " + MAX_TILES + " ruter per kategori.", "At most " + MAX_TILES + " tiles per category.");
            cats.add(new Category(text(cat.name(), MAX_NAME, "Et kategorinavn", "A category name"), tiles));
        }
        if (cats.isEmpty()) throw bad("Brettet trenger minst én kategori.", "The board needs at least one category.");
        if (cats.size() > MAX_CATEGORIES) throw bad("Maks " + MAX_CATEGORIES + " kategorier.", "At most " + MAX_CATEGORIES + " categories.");

        Final f = c.finalRound();
        Final fin = new Final(f == null || !Boolean.FALSE.equals(f.enabled()),
                text(f == null ? null : f.category(), MAX_NAME, "Finalekategorien", "The final's category"),
                text(f == null ? null : f.q(), MAX_QUESTION, "Finalespørsmålet", "The final question"),
                text(f == null ? null : f.a(), MAX_ANSWER, "Finalesvaret", "The final answer"),
                image(f == null ? null : f.image()));

        int turnTimer = c.turnTimer() == null ? 0 : c.turnTimer();
        if (!TURN_TIMERS.contains(turnTimer)) turnTimer = 0;

        String theme = c.theme() != null && THEMES.contains(c.theme()) ? c.theme() : "arcade";

        return new Content(title, rules, Boolean.TRUE.equals(c.minusOnWrong()), timer, teams, cats, fin, turnTimer, theme);
    }

    private static <T> List<T> list(List<T> l) {
        return l == null ? List.of() : l;
    }

    private static String text(String s, int max, String whatNo, String whatEn) {
        String t = s == null ? "" : s.strip();
        if (t.length() > max) throw bad(whatNo + " er for langt (maks " + max + " tegn).", whatEn + " is too long (max " + max + " characters).");
        return t;
    }

    private static String image(String s) {
        String t = text(s, MAX_IMAGE, "En bildelenke", "A picture link");
        if (!t.isEmpty() && !(t.startsWith("https://") || t.startsWith("http://"))) {
            throw bad("Bildelenker må starte med https://", "Picture links must start with https://");
        }
        return t;
    }

    private static IllegalArgumentException bad(String no, String en) {
        return new IllegalArgumentException(RequestLang.t(no, en));
    }

    // ---- storage

    private void write(PartyBoard b, Content clean) {
        b.setTitle(clean.title());
        try {
            b.setContent(json.writeValueAsString(clean));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }

    private Content read(PartyBoard b) {
        try {
            return json.readValue(b.getContent(), Content.class);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Board " + b.getId() + " can't be read", e);
        }
    }

    private Summary summary(PartyBoard b) {
        Content c = read(b);
        int questions = c.categories().stream().mapToInt(cat -> (int) cat.tiles().stream().filter(t -> !t.q().isEmpty() || (t.image() != null && !t.image().isEmpty())).count()).sum(); // a picture or video can be the whole question
        return new Summary(b.getId(), b.getTitle(), c.categories().size(), questions, b.getUpdatedAt());
    }

    private PartyBoard owned(String email, long id) {
        return repository.findByIdAndOwnerUserId(id, user(email).getId())
                .orElseThrow(() -> new ResourceNotFoundException(RequestLang.t("Fant ikke brettet.", "Board not found.")));
    }

    private AppUser user(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(RequestLang.t("Fant ikke kontoen.", "Account not found.")));
    }
}
