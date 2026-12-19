package org.example.battleship.logic;

import java.util.ArrayList;
import java.util.List;

import org.example.battleship.Cell;
import org.example.battleship.fleet.Orientation;
import org.example.battleship.fleet.Ship;
import org.example.battleship.logic.Game.Action;
import org.example.battleship.logic.Game.Kind;
import org.example.battleship.logic.Game.Player;
import org.example.battleship.strategy.RandomStrategy;
import org.example.battleship.strategy.ShotStrategy;
import org.example.battleship.strategy.SmartStrategy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReplayTest {

    @ParameterizedTest
    @ValueSource(longs = {1, 7, 42, 123, 999})
    void replayGivesSamePosition(long seed) {
        Game original = playFull(seed, new SmartStrategy());
        Game replayed = Replay.play(seed, new SmartStrategy(), new SmartStrategy(), original.journal());
        assertEquals(original.winner(), replayed.winner());
        assertEquals(original.currentPlayer(), replayed.currentPlayer());
        assertEquals(original.journal(), replayed.journal());
        assertViewsEqual(original, replayed);
    }

    @ParameterizedTest
    @ValueSource(longs = {1, 7, 42, 123, 999})
    void replayReproducesRandomSelection(long seed) {
        Game original = playFull(seed, new RandomStrategy());
        Game replayed = Replay.play(seed, new RandomStrategy(), new RandomStrategy(), original.journal());
        assertEquals(original.journal(), replayed.journal());
        assertEquals(original.winner(), replayed.winner());
        assertViewsEqual(original, replayed);
    }

    @Test
    void replayPrefixMatchesMidGamePosition() {
        Game original = seededGame(42);
        ShotStrategy strategy = new RandomStrategy();
        for (int i = 0; i < 30 && !original.isOver(); i++) {
            original.shoot(strategy.nextShot(original));
        }
        Game replayed = Replay.play(42, new RandomStrategy(), new RandomStrategy(), original.journal());
        assertEquals(original.currentPlayer(), replayed.currentPlayer());
        assertEquals(original.winner(), replayed.winner());
        assertViewsEqual(original, replayed);
    }

    @Test
    void replayRejectsTamperedJournal() {
        Game original = playFull(42, new SmartStrategy());
        List<Action> tampered = new ArrayList<>(original.journal());
        Action first = tampered.getFirst();
        tampered.set(0, new Action(first.player(), first.kind(), new Cell(0, 1), first.result()));
        assertThrows(IllegalStateException.class,
                () -> Replay.play(42, new SmartStrategy(), new SmartStrategy(), tampered));
    }

    @Test
    void journalRecordsAllKinds() {
        Game game = new Game(7);
        game.place(Player.FIRST, new Ship(new Cell(5, 5), 1, Orientation.HORIZONTAL, true));
        game.place(Player.SECOND, new Ship(new Cell(9, 9), 1, Orientation.HORIZONTAL, true));
        game.placeMine(Player.SECOND, new Cell(2, 2));
        game.sweep(new Cell(2, 2));
        game.moveSubmarine(new Cell(8, 9));
        ShotResult result = game.shoot(new Cell(0, 0));
        assertEquals(List.of(
                new Action(Player.FIRST, Kind.SWEEP, new Cell(2, 2), null),
                new Action(Player.SECOND, Kind.MOVE, new Cell(8, 9), null),
                new Action(Player.FIRST, Kind.SHOOT, new Cell(0, 0), result)), game.journal());
    }

    @Test
    void journalIsUnmodifiable() {
        Game game = seededGame(1);
        game.shoot(new Cell(0, 0));
        List<Action> journal = game.journal();
        assertThrows(UnsupportedOperationException.class,
                () -> journal.add(new Action(Player.FIRST, Kind.SHOOT, new Cell(1, 1), ShotResult.MISS)));
    }

    private Game playFull(long seed, ShotStrategy strategy) {
        Game game = seededGame(seed);
        while (!game.isOver()) {
            game.shoot(strategy.nextShot(game));
        }
        return game;
    }

    private static void assertViewsEqual(Game a, Game b) {
        for (Player player : Player.values()) {
            for (int x = 0; x < Board.SIZE; x++) {
                for (int y = 0; y < Board.SIZE; y++) {
                    assertEquals(a.view(player).getShotResult(x, y), b.view(player).getShotResult(x, y),
                            "Клетка " + x + "," + y + " стороны " + player);
                }
            }
        }
    }

    private Game seededGame(long seed) {
        Game game = new Game(seed);
        game.placeRandomFleet(Player.FIRST);
        game.placeRandomFleet(Player.SECOND);
        return game;
    }
}
