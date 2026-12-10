package org.example.battleship.logic;

import org.junit.jupiter.api.Test;
import java.util.Random;

import org.example.battleship.Cell;
import org.example.battleship.fleet.Orientation;
import org.example.battleship.fleet.Ship;
import org.example.battleship.logic.Game.Player;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FullGameTest {

    @Test
    void fullGameFromFixedSeedIsReproducible() {
        Game a = seededGame(2026);
        int shotsA = play(a);
        assertTrue(a.isOver());
        assertNotNull(a.winner());

        Game b = seededGame(2026);
        int shotsB = play(b);
        assertEquals(a.winner(), b.winner());
        assertEquals(shotsA, shotsB);
    }

    @Test
    void fullGameTerminatesForVariousSeeds() {
        for (long seed : new long[]{1, 2, 7, 42, 123}) {
            Game game = seededGame(seed);
            play(game);
            assertTrue(game.isOver(), "партия не завершилась для зерна " + seed);
            assertNotNull(game.winner());
        }
    }

    @Test
    void submarineCountsForVictoryMinesDoNot() {
        Game game = new Game(new Random(1));
        game.place(Player.SECOND, new Ship(new Cell(9, 9), 1, Orientation.HORIZONTAL, true));
        game.placeMine(Player.SECOND, new Cell(0, 0));
        game.place(Player.FIRST, new Ship(new Cell(5, 5), 1, Orientation.HORIZONTAL));
        assertEquals(ShotResult.SUNK, game.shoot(new Cell(9, 9)));
        assertTrue(game.isOver());
        assertEquals(Player.FIRST, game.winner());
    }

    @Test
    void movedSubmarineOldCellBecomesMiss() {
        Game game = new Game(new Random(1));
        game.place(Player.FIRST, new Ship(new Cell(5, 5), 1, Orientation.HORIZONTAL, true));
        game.place(Player.SECOND, new Ship(new Cell(9, 9), 1, Orientation.HORIZONTAL));
        game.moveSubmarine(new Cell(6, 5));
        assertEquals(ShotResult.MISS, game.shoot(new Cell(5, 5)));
    }

    private Game seededGame(long seed) {
        Game game = new Game(new Random(seed));
        game.placeRandomFleet(Player.FIRST);
        game.placeRandomFleet(Player.SECOND);
        return game;
    }

    private int play(Game game) {
        int shots = 0;
        while (!game.isOver() && shots < 10000) {
            game.shoot(firstUnshot(game.view(game.currentPlayer())));
            shots++;
        }
        return shots;
    }

    private Cell firstUnshot(OpponentView view) {
        for (int x = 0; x < Board.SIZE; x++) {
            for (int y = 0; y < Board.SIZE; y++) {
                Cell cell = new Cell(x, y);
                if (!view.didShot(cell)) {
                    return cell;
                }
            }
        }
        throw new IllegalStateException("Нет клеток для выстрела");
    }
}
