package org.example.battleship.strategy;

import org.example.battleship.Cell;
import org.example.battleship.logic.Board;
import org.example.battleship.logic.Game;
import org.example.battleship.logic.Game.Player;
import org.example.battleship.logic.OpponentView;
import org.example.battleship.logic.ShotResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CheckerboardStrategyTest {

    @ParameterizedTest
    @ValueSource(longs = {1, 7, 42, 123, 999, 2026, 31337, 555, 8080, 1234567})
    void firesParityZeroThenParityOne(long seed) {
        Game game = seededGame(seed);
        ShotStrategy strategy = new CheckerboardStrategy();
        int[] lastParity = new int[2];
        int shots = 0;
        while (!game.isOver() && shots < 1000) {
            Player current = game.currentPlayer();
            OpponentView view = game.view(current);
            Cell cell = strategy.nextShot(game);
            assertFalse(view.didShot(cell));
            int parity = (cell.x() + cell.y()) % 2;
            assertTrue(parity >= lastParity[current.ordinal()],
                    "Чётность вернулась к меньшей для " + current + " на зерне " + seed);
            lastParity[current.ordinal()] = parity;
            game.shoot(cell);
            shots++;
        }
        assertTrue(game.isOver(), "Партия не завершилась для зерна " + seed);
        assertNotNull(game.winner());
    }

    @Test
    void firstShotIsCorner() {
        Game game = new Game(new Random(1));
        assertEquals(new Cell(0, 0), new CheckerboardStrategy().nextShot(game));
    }

    @Test
    void switchesToParityOneWhenParityZeroExhausted() {
        Game game = new Game(new Random(1));
        OpponentView view = game.view(Player.FIRST);
        for (int x = 0; x < Board.SIZE; x++) {
            for (int y = 0; y < Board.SIZE; y++) {
                if ((x + y) % 2 == 0) {
                    view.shoot(new Cell(x, y), ShotResult.MISS);
                }
            }
        }
        assertEquals(new Cell(0, 1), new CheckerboardStrategy().nextShot(game));
    }

    private Game seededGame(long seed) {
        Game game = new Game(new Random(seed));
        game.placeRandomFleet(Player.FIRST);
        game.placeRandomFleet(Player.SECOND);
        return game;
    }
}
