package org.example.battleship.logic;

import org.junit.jupiter.api.Test;

import org.example.battleship.Cell;
import org.example.battleship.fleet.Orientation;
import org.example.battleship.fleet.Ship;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BoardSubmarineTest {

    private final Board board = new Board();

    private void placeSub(int x, int y) {
        board.place(new Ship(new Cell(x, y), 1, Orientation.HORIZONTAL, true));
    }

    @Test
    void submarineMustBeSingleDeck() {
        assertThrows(IllegalArgumentException.class,
                () -> new Ship(new Cell(0, 0), 2, Orientation.HORIZONTAL, true));
    }

    @Test
    void defaultShipIsNotSubmarine() {
        assertFalse(new Ship(new Cell(0, 0), 1, Orientation.HORIZONTAL).submarine());
    }

    @Test
    void movesToAdjacentFreeCell() {
        placeSub(5, 5);
        board.moveSubmarine(new Cell(6, 5));
        assertEquals(new Cell(6, 5), board.submarine().start());
    }

    @Test
    void rejectsNonAdjacentMove() {
        placeSub(5, 5);
        assertThrows(InvalidMoveException.class, () -> board.moveSubmarine(new Cell(7, 5)));
        assertThrows(InvalidMoveException.class, () -> board.moveSubmarine(new Cell(6, 6)));
    }

    @Test
    void rejectsMoveTouchingShip() {
        placeSub(5, 5);
        board.place(new Ship(new Cell(7, 6), 1, Orientation.HORIZONTAL));
        assertThrows(InvalidMoveException.class, () -> board.moveSubmarine(new Cell(6, 5)));
    }

    @Test
    void rejectsMoveOntoRevealedCell() {
        placeSub(5, 5);
        board.shoot(new Cell(6, 5));
        assertThrows(InvalidMoveException.class, () -> board.moveSubmarine(new Cell(6, 5)));
    }

    @Test
    void rejectsMoveOntoMine() {
        placeSub(5, 5);
        board.placeMine(new Cell(6, 5));
        assertThrows(InvalidMoveException.class, () -> board.moveSubmarine(new Cell(6, 5)));
    }

    @Test
    void sunkSubmarineCannotMove() {
        placeSub(5, 5);
        board.shoot(new Cell(5, 5));
        assertNull(board.submarine());
        assertThrows(InvalidMoveException.class, () -> board.moveSubmarine(new Cell(6, 5)));
    }

    @Test
    void moveKeepsNoTouchInvariant() {
        placeSub(5, 5);
        board.place(new Ship(new Cell(0, 0), 4, Orientation.HORIZONTAL));
        board.moveSubmarine(new Cell(5, 6));
        for (Cell a : board.submarine().cells()) {
            for (Ship ship : board.ships()) {
                if (!ship.submarine()) {
                    for (Cell b : ship.cells()) {
                        assertFalse(a.touches(b));
                    }
                }
            }
        }
    }
}
