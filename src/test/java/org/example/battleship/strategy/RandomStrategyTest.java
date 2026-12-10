package org.example.battleship.strategy;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.Random;

import org.example.battleship.Cell;
import org.example.battleship.logic.Game.Player;
import org.example.battleship.logic.Game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RandomStrategyTest {

    @ParameterizedTest
    @ValueSource(longs = {1, 7, 42, 123, 999, 2026, 31337, 555, 8080, 1234567})
    void picksUnshotCellForCurrentPlayer(long seed) {
        Game game = seededGame(seed);
        ShotStrategy strategy = new RandomStrategy();
        for (int i = 0; i < 40 && !game.isOver(); i++) {
            Player current = game.currentPlayer();
            Cell cell = strategy.nextShot(game);
            assertFalse(game.view(current).didShot(cell));
            game.shoot(cell);
        }
    }

    @ParameterizedTest
    @ValueSource(longs = {1, 7, 42, 123, 999})
    void delegatesToSharedGameGenerator(long seed) {
        Game viaStrategy = seededGame(seed);
        Game direct = seededGame(seed);
        ShotStrategy strategy = new RandomStrategy();
        while (!viaStrategy.isOver()) {
            assertEquals(direct.currentPlayer(), viaStrategy.currentPlayer());
            Cell expected = direct.randomUnshotCell(direct.currentPlayer());
            Cell actual = strategy.nextShot(viaStrategy);
            assertEquals(expected, actual);
            assertEquals(direct.shoot(expected), viaStrategy.shoot(actual));
        }
        assertTrue(direct.isOver());
        assertEquals(direct.winner(), viaStrategy.winner());
    }

    private Game seededGame(long seed) {
        Game game = new Game(new Random(seed));
        game.placeRandomFleet(Player.FIRST);
        game.placeRandomFleet(Player.SECOND);
        return game;
    }
}
