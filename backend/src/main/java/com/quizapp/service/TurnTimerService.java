package com.quizapp.service;

import com.quizapp.dto.TurnTimerDto;
import com.quizapp.model.GameRoom;
import com.quizapp.repository.GameRoomRepository;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.function.LongSupplier;

/**
 * The optional per-turn timer in online rooms. There's no scheduler: each game's getState names the turn
 * that's running (a key that changes whenever the turn does - see the *OnlineService callers) and asks
 * here for its deadline, which starts the first time a turn is seen. A turn found past its deadline is
 * resolved right there ("lazily") by whoever's request sees it first - claim() makes sure that's exactly
 * one request - and the game treats it as that game's pass/miss. The clients' own countdown asks for the
 * state again the moment it reaches zero, so in practice the turn moves on within a second or so.
 */
@Service
public class TurnTimerService {

    /** The host's choices: off, or one of these (same as pass-and-play's "Timer per tur"). */
    public static final Set<Integer> ALLOWED_SECONDS = Set.of(15, 30, 60);

    private final GameRoomRepository gameRoomRepository;
    private final LongSupplier clock = System::currentTimeMillis;

    public TurnTimerService(GameRoomRepository gameRoomRepository) {
        this.gameRoomRepository = gameRoomRepository;
    }

    /** A create-room request's value as stored on the room: anything but 15/30/60 is off (0). */
    public static int normalize(Integer seconds) {
        return seconds != null && ALLOWED_SECONDS.contains(seconds) ? seconds : 0;
    }

    /**
     * The timer for the turn named turnKey - starting its deadline now if this is the first time the turn
     * is seen. Null when the room has no timer. Call inside the caller's transaction.
     */
    public TurnTimerDto forTurn(GameRoom room, String turnKey) {
        int seconds = room.getTurnSeconds();
        if (seconds <= 0 || turnKey == null) return null;
        long now = clock.getAsLong();
        Long deadline = gameRoomRepository.findTurnDeadline(room.getId(), turnKey);
        if (deadline == null) {
            gameRoomRepository.startTurnTimer(room.getId(), turnKey, now + seconds * 1000L);
            deadline = gameRoomRepository.findTurnDeadline(room.getId(), turnKey);
            if (deadline == null) deadline = now + seconds * 1000L; // a racing request moved on already - harmless
        }
        return new TurnTimerDto(seconds, deadline, now);
    }

    /**
     * True for exactly one request once turnKey's deadline has passed: that request resolves the turn
     * (the game's own pass/miss), then builds the state again - the next turn gets a fresh deadline.
     */
    public boolean claim(GameRoom room, String turnKey) {
        return gameRoomRepository.claimExpiredTurn(room.getId(), turnKey, turnKey + "!", clock.getAsLong()) == 1;
    }

    /** forTurn + claim in one: the timer to show, or null when it ran out and this request must resolve it. */
    public Result check(GameRoom room, String turnKey) {
        TurnTimerDto timer = forTurn(room, turnKey);
        if (timer != null && timer.expired() && claim(room, turnKey)) return new Result(null, true);
        return new Result(timer, false);
    }

    public record Result(TurnTimerDto timer, boolean expired) {}
}
