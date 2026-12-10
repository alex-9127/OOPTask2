package org.example.battleship.logic;

import org.junit.jupiter.api.Test;
import java.util.Random;

import org.example.battleship.Cell;
import org.example.battleship.fleet.Orientation;
import org.example.battleship.fleet.Ship;
import org.example.battleship.logic.Game.Player;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameSweepTest {

    private Game game() {
        Game game = new Game(new Random(1));
        game.place(Player.FIRST, new Ship(new Cell(0, 0), 1, Orientation.HORIZONTAL));
        game.place(Player.SECOND, new Ship(new Cell(9, 9), 1, Orientation.HORIZONTAL));
        return game;
    }

    @Test
    void sweepRevealsPlusPatternAndPassesTurn() {
        Game game = game();
        game.sweep(new Cell(5, 5));
        for (Cell cell : new Cell[]{new Cell(5, 5), new Cell(6, 5), new Cell(4, 5), new Cell(5, 6), new Cell(5, 4)}) {
            assertEquals(ShotResult.NO_MINE, game.view(Player.FIRST).getShotResult(cell.x(), cell.y()));
        }
        assertEquals(Player.SECOND, game.currentPlayer());
    }

    @Test
    void sweepDefusesMineWithoutExplosion() {
        Game game = game();
        game.placeMine(Player.SECOND, new Cell(5, 5));
        game.sweep(new Cell(5, 5));
        assertEquals(ShotResult.MISS, game.view(Player.FIRST).getShotResult(5, 5));
        assertTrue(game.view(Player.SECOND).getShotResult(5, 5) == null);
        assertFalse(game.isOver());
    }

    @Test
    void sweepDoesNotRevealShip() {
        Game game = game();
        game.sweep(new Cell(9, 9));
        assertEquals(ShotResult.NO_MINE, game.view(Player.FIRST).getShotResult(9, 9));
        assertFalse(game.isOver());
    }

    @Test
    void sweepClipsAtBoardEdge() {
        Game game = game();
        game.sweep(new Cell(0, 0));
        assertEquals(ShotResult.NO_MINE, game.view(Player.FIRST).getShotResult(0, 0));
        assertEquals(ShotResult.NO_MINE, game.view(Player.FIRST).getShotResult(1, 0));
        assertEquals(ShotResult.NO_MINE, game.view(Player.FIRST).getShotResult(0, 1));
        assertFalse(game.view(Player.FIRST).didShot(new Cell(-1, 0)));
    }

    @Test
    void sweepCanBeUsedRepeatedly() {
        Game game = game();
        game.sweep(new Cell(2, 2));
        game.sweep(new Cell(7, 7));
        assertEquals(Player.FIRST, game.currentPlayer());
        assertTrue(game.view(Player.FIRST).didShot(new Cell(2, 2)));
        assertTrue(game.view(Player.SECOND).didShot(new Cell(7, 7)));
    }
}
