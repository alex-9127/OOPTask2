package org.example.battleship.logic;

import org.junit.jupiter.api.Test;
import java.util.Random;

import org.example.battleship.Cell;
import org.example.battleship.fleet.Orientation;
import org.example.battleship.fleet.Ship;
import org.example.battleship.logic.Game.Player;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GameSubmarineTest {

    private Game gameWithSub() {
        Game game = new Game(new Random(1));
        game.place(Player.FIRST, new Ship(new Cell(5, 5), 1, Orientation.HORIZONTAL, true));
        game.place(Player.SECOND, new Ship(new Cell(9, 9), 1, Orientation.HORIZONTAL));
        return game;
    }

    @Test
    void movePassesTurn() {
        Game game = gameWithSub();
        game.moveSubmarine(new Cell(6, 5));
        assertEquals(Player.SECOND, game.currentPlayer());
    }

    @Test
    void moveDoesNotRevealToOpponent() {
        Game game = gameWithSub();
        game.moveSubmarine(new Cell(6, 5));
        assertFalse(game.view(Player.SECOND).didShot(new Cell(6, 5)));
        assertFalse(game.view(Player.SECOND).didShot(new Cell(5, 5)));
    }

    @Test
    void invalidMoveKeepsTurn() {
        Game game = gameWithSub();
        assertThrows(InvalidMoveException.class, () -> game.moveSubmarine(new Cell(8, 8)));
        assertEquals(Player.FIRST, game.currentPlayer());
    }
}
