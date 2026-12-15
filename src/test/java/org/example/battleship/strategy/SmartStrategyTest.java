package org.example.battleship.strategy;

import org.example.battleship.Cell;
import org.example.battleship.fleet.Orientation;
import org.example.battleship.fleet.Ship;
import org.example.battleship.logic.Game;
import org.example.battleship.logic.Game.Player;
import org.example.battleship.logic.OpponentView;
import org.example.battleship.logic.ShotResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SmartStrategyTest {

    @Test
    void finishesWoundedShipBeforeHunting() {
        Game game = new Game(new Random(1));
        game.place(Player.SECOND, new Ship(new Cell(5, 5), 2, Orientation.HORIZONTAL));
        assertEquals(ShotResult.HIT, game.shoot(new Cell(5, 5)));
        Cell next = new SmartStrategy().nextShot(game);
        assertEquals(new Cell(6, 5), next);
        assertEquals(ShotResult.SUNK, game.shoot(next));
    }

    @Test
    void extendsWoundedLineAtBothEnds() {
        Game game = new Game(new Random(1));
        game.place(Player.SECOND, new Ship(new Cell(3, 5), 4, Orientation.HORIZONTAL));
        assertEquals(ShotResult.HIT, game.shoot(new Cell(4, 5)));
        assertEquals(ShotResult.HIT, game.shoot(new Cell(5, 5)));
        Cell next = new SmartStrategy().nextShot(game);
        assertTrue(next.equals(new Cell(3, 5)) || next.equals(new Cell(6, 5)),
                "Ожидалось продолжение линии, получено " + next);
    }

    @Test
    void huntSkipsParityWhileBigShipsRemain() {
        Game game = new Game(new Random(1));
        game.view(Player.FIRST).shoot(new Cell(0, 0), ShotResult.MISS);
        assertEquals(new Cell(0, 2), new SmartStrategy().nextShot(game));
    }

    @Test
    void huntScansEveryCellWhenOnlySingleDeckRemain() {
        Game game = new Game(new Random(1));
        OpponentView view = game.view(Player.FIRST);
        int[][] ships = {{0, 9, 4}, {6, 9, 3}, {0, 7, 3}, {6, 7, 2}, {0, 5, 2}, {6, 5, 2}};
        for (int[] ship : ships) {
            for (int i = 0; i < ship[2] - 1; i++) {
                view.shoot(new Cell(ship[0] + i, ship[1]), ShotResult.HIT);
            }
            view.shoot(new Cell(ship[0] + ship[2] - 1, ship[1]), ShotResult.SUNK);
        }
        view.shoot(new Cell(0, 0), ShotResult.MISS);
        assertEquals(List.of(1, 1, 1, 1), view.remainingLengths());
        assertEquals(new Cell(0, 1), new SmartStrategy().nextShot(game));
    }

    @ParameterizedTest
    @ValueSource(longs = {1, 7, 42, 123, 999, 2026, 31337, 555, 8080, 1234567})
    void fullGameTerminatesAndNeverRepeatsCell(long seed) {
        Game game = seededGame(seed);
        ShotStrategy strategy = new SmartStrategy();
        int shots = 0;
        while (!game.isOver() && shots < 1000) {
            Player current = game.currentPlayer();
            Cell cell = strategy.nextShot(game);
            assertFalse(game.view(current).didShot(cell));
            game.shoot(cell);
            shots++;
        }
        assertTrue(game.isOver(), "Партия не завершилась для зерна " + seed);
        assertNotNull(game.winner());
    }

    private Game seededGame(long seed) {
        Game game = new Game(new Random(seed));
        game.placeRandomFleet(Player.FIRST);
        game.placeRandomFleet(Player.SECOND);
        return game;
    }
}
