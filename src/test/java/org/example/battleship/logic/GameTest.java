package org.example.battleship.logic;

import org.junit.jupiter.api.Test;

import org.example.battleship.Cell;
import org.example.battleship.fleet.Orientation;
import org.example.battleship.fleet.Ship;
import org.example.battleship.logic.Game.Player;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameTest {

    private final Game game = new Game(42);

    private void place(Player player, int x, int y, int len, Orientation o) {
        game.place(player, new Ship(new Cell(x, y), len, o));
    }

    private ShotResult fire(int x, int y) {
        return game.shoot(new Cell(x, y));
    }

    @Test
    void firstPlayerStarts() {
        assertEquals(Player.FIRST, game.currentPlayer());
    }

    @Test
    void missSwitchesTurn() {
        place(Player.FIRST, 0, 0, 1, Orientation.HORIZONTAL);
        place(Player.SECOND, 9, 9, 1, Orientation.HORIZONTAL);
        assertEquals(ShotResult.MISS, fire(5, 5));
        assertEquals(Player.SECOND, game.currentPlayer());
    }

    @Test
    void hitKeepsTurn() {
        place(Player.SECOND, 5, 5, 2, Orientation.HORIZONTAL);
        place(Player.FIRST, 0, 0, 1, Orientation.HORIZONTAL);
        assertEquals(ShotResult.HIT, fire(5, 5));
        assertEquals(Player.FIRST, game.currentPlayer());
    }

    @Test
    void sunkKeepsTurnWhenFleetRemains() {
        place(Player.SECOND, 0, 0, 1, Orientation.HORIZONTAL);
        place(Player.SECOND, 9, 9, 1, Orientation.HORIZONTAL);
        place(Player.FIRST, 5, 5, 1, Orientation.HORIZONTAL);
        assertEquals(ShotResult.SUNK, fire(0, 0));
        assertFalse(game.isOver());
        assertEquals(Player.FIRST, game.currentPlayer());
    }

    @Test
    void winWhenAllSunk() {
        place(Player.SECOND, 9, 9, 1, Orientation.HORIZONTAL);
        place(Player.FIRST, 0, 0, 1, Orientation.HORIZONTAL);
        assertEquals(ShotResult.SUNK, fire(9, 9));
        assertTrue(game.isOver());
        assertEquals(Player.FIRST, game.winner());
    }

    @Test
    void shootAfterGameOverThrows() {
        place(Player.SECOND, 9, 9, 1, Orientation.HORIZONTAL);
        place(Player.FIRST, 0, 0, 1, Orientation.HORIZONTAL);
        fire(9, 9);
        assertThrows(IllegalStateException.class, () -> fire(5, 5));
    }

    @Test
    void viewRecordsShooterKnowledgeOnly() {
        place(Player.SECOND, 5, 5, 2, Orientation.HORIZONTAL);
        place(Player.FIRST, 0, 0, 1, Orientation.HORIZONTAL);
        fire(5, 5);
        assertTrue(game.view(Player.FIRST).didShot(new Cell(5, 5)));
        assertEquals(ShotResult.HIT, game.view(Player.FIRST).getShotResult(5, 5));
        assertFalse(game.view(Player.SECOND).didShot(new Cell(5, 5)));
    }

    @Test
    void invalidShotDoesNotSwitchTurn() {
        assertThrows(InvalidShotException.class, () -> fire(10, 0));
        assertEquals(Player.FIRST, game.currentPlayer());
    }

    @Test
    void repeatedShotDoesNotSwitchTurn() {
        place(Player.SECOND, 5, 5, 2, Orientation.HORIZONTAL);
        place(Player.FIRST, 0, 0, 1, Orientation.HORIZONTAL);
        fire(5, 5);
        assertThrows(InvalidShotException.class, () -> fire(5, 5));
        assertEquals(Player.FIRST, game.currentPlayer());
    }

    @Test
    void secondPlayerCanWin() {
        place(Player.FIRST, 0, 0, 1, Orientation.HORIZONTAL);
        place(Player.SECOND, 9, 9, 1, Orientation.HORIZONTAL);
        fire(5, 5);
        assertEquals(ShotResult.SUNK, fire(0, 0));
        assertEquals(Player.SECOND, game.winner());
    }
}
