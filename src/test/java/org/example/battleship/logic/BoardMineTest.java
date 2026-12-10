package org.example.battleship.logic;

import org.junit.jupiter.api.Test;

import org.example.battleship.Cell;
import org.example.battleship.fleet.InvalidPlacementException;
import org.example.battleship.fleet.Orientation;
import org.example.battleship.fleet.Ship;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardMineTest {

    private final Board board = new Board();

    @Test
    void placesMineOnEmptyCell() {
        board.placeMine(new Cell(5, 5));
        assertTrue(board.mines().contains(new Cell(5, 5)));
    }

    @Test
    void mineMayTouchShip() {
        board.place(new Ship(new Cell(2, 2), 1, Orientation.HORIZONTAL));
        board.placeMine(new Cell(3, 3));
        assertTrue(board.mines().contains(new Cell(3, 3)));
    }

    @Test
    void rejectsMineOnShipCell() {
        board.place(new Ship(new Cell(2, 2), 2, Orientation.HORIZONTAL));
        assertThrows(InvalidPlacementException.class, () -> board.placeMine(new Cell(3, 2)));
    }

    @Test
    void rejectsDuplicateMine() {
        board.placeMine(new Cell(5, 5));
        assertThrows(InvalidPlacementException.class, () -> board.placeMine(new Cell(5, 5)));
    }

    @Test
    void rejectsOutOfBoundsMine() {
        assertThrows(InvalidPlacementException.class, () -> board.placeMine(new Cell(10, 0)));
    }

    @Test
    void shootingMineReturnsMineAndRemovesIt() {
        board.placeMine(new Cell(5, 5));
        assertEquals(ShotResult.MINE, board.shoot(new Cell(5, 5)));
        assertFalse(board.mines().contains(new Cell(5, 5)));
    }

    @Test
    void shootingMineDoesNotSinkFleet() {
        board.place(new Ship(new Cell(0, 0), 1, Orientation.HORIZONTAL));
        board.placeMine(new Cell(5, 5));
        board.shoot(new Cell(5, 5));
        assertFalse(board.allSunk());
    }

    @Test
    void defuseMineRemovesItWithoutShot() {
        board.placeMine(new Cell(5, 5));
        assertTrue(board.defuseMine(new Cell(5, 5)));
        assertFalse(board.hasMine(new Cell(5, 5)));
        assertFalse(board.defuseMine(new Cell(5, 5)));
    }
}
