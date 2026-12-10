package org.example.battleship.logic;

import org.junit.jupiter.api.Test;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import org.example.battleship.Cell;
import org.example.battleship.fleet.Orientation;
import org.example.battleship.fleet.Ship;
import org.example.battleship.logic.Game.Player;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GameMineTest {

    private Game gameWithMine(long seed) {
        Game game = new Game(new Random(seed));
        game.place(Player.FIRST, new Ship(new Cell(0, 0), 4, Orientation.HORIZONTAL));
        game.place(Player.SECOND, new Ship(new Cell(9, 9), 1, Orientation.HORIZONTAL));
        game.placeMine(Player.SECOND, new Cell(5, 5));
        return game;
    }

    @Test
    void mineShotPassesTurnAndIsRecorded() {
        Game game = gameWithMine(42);
        assertEquals(ShotResult.MINE, game.shoot(new Cell(5, 5)));
        assertEquals(Player.SECOND, game.currentPlayer());
        assertEquals(ShotResult.MINE, game.view(Player.FIRST).getShotResult(5, 5));
    }

    @Test
    void minePenaltyRevealsThreeCellsToOwner() {
        Game game = gameWithMine(42);
        game.shoot(new Cell(5, 5));
        assertEquals(3, revealedCells(game.view(Player.SECOND)).size());
        assertEquals(Set.of(new Cell(5, 5)), revealedCells(game.view(Player.FIRST)));
    }

    @Test
    void minePenaltyIsDeterministic() {
        Game a = gameWithMine(42);
        Game b = gameWithMine(42);
        a.shoot(new Cell(5, 5));
        b.shoot(new Cell(5, 5));
        assertEquals(revealedCells(a.view(Player.SECOND)), revealedCells(b.view(Player.SECOND)));
    }

    private static Set<Cell> revealedCells(OpponentView view) {
        Set<Cell> cells = new HashSet<>();
        for (int x = 0; x < Board.SIZE; x++) {
            for (int y = 0; y < Board.SIZE; y++) {
                Cell cell = new Cell(x, y);
                if (view.didShot(cell)) {
                    cells.add(cell);
                }
            }
        }
        return cells;
    }
}
