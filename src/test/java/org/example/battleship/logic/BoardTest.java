package org.example.battleship.logic;

import org.junit.jupiter.api.Test;
import java.util.List;

import org.example.battleship.Cell;
import org.example.battleship.fleet.InvalidPlacementException;
import org.example.battleship.fleet.Orientation;
import org.example.battleship.fleet.Ship;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardTest {

    private final Board board = new Board();

    @Test
    void placesShip() {
        Ship ship = new Ship(new Cell(0, 0), 4, Orientation.HORIZONTAL);
        board.place(ship);
        assertEquals(List.of(ship), board.ships());
    }

    @Test
    void placesShipsAtFarEdges() {
        board.place(new Ship(new Cell(Board.SIZE - 4, Board.SIZE - 1), 4, Orientation.HORIZONTAL));
        board.place(new Ship(new Cell(Board.SIZE - 1, 0), 4, Orientation.VERTICAL));
        assertEquals(2, board.ships().size());
    }

    @Test
    void rejectsOutOfBounds() {
        assertThrows(InvalidPlacementException.class,
                () -> board.place(new Ship(new Cell(Board.SIZE - 3, 0), 4, Orientation.HORIZONTAL)));
        assertThrows(InvalidPlacementException.class,
                () -> board.place(new Ship(new Cell(-1, 0), 1, Orientation.HORIZONTAL)));
        assertTrue(board.ships().isEmpty());
    }

    @Test
    void rejectsOverlap() {
        board.place(new Ship(new Cell(2, 2), 3, Orientation.HORIZONTAL));
        assertThrows(InvalidPlacementException.class,
                () -> board.place(new Ship(new Cell(3, 1), 3, Orientation.VERTICAL)));
    }

    @Test
    void rejectsSideTouch() {
        board.place(new Ship(new Cell(2, 2), 2, Orientation.HORIZONTAL));
        assertThrows(InvalidPlacementException.class,
                () -> board.place(new Ship(new Cell(2, 3), 1, Orientation.HORIZONTAL)));
    }

    @Test
    void rejectsCornerTouch() {
        board.place(new Ship(new Cell(2, 2), 1, Orientation.HORIZONTAL));
        assertThrows(InvalidPlacementException.class,
                () -> board.place(new Ship(new Cell(3, 3), 1, Orientation.HORIZONTAL)));
    }

    @Test
    void allowsOneCellGap() {
        board.place(new Ship(new Cell(2, 2), 1, Orientation.HORIZONTAL));
        board.place(new Ship(new Cell(4, 2), 1, Orientation.HORIZONTAL));
        assertEquals(2, board.ships().size());
    }

    @Test
    void shipsViewIsUnmodifiable() {
        board.place(new Ship(new Cell(0, 0), 1, Orientation.HORIZONTAL));
        assertThrows(UnsupportedOperationException.class,
                () -> board.ships().add(new Ship(new Cell(9, 9), 1, Orientation.HORIZONTAL)));
    }

    @Test
    void failedPlacementDoesNotChangeBoard() {
        Ship first = new Ship(new Cell(0, 0), 1, Orientation.HORIZONTAL);
        board.place(first);
        assertThrows(InvalidPlacementException.class,
                () -> board.place(new Ship(new Cell(1, 1), 1, Orientation.HORIZONTAL)));
        assertEquals(List.of(first), board.ships());
        board.place(new Ship(new Cell(2, 2), 1, Orientation.HORIZONTAL));
        assertEquals(2, board.ships().size());
    }

    @Test
    void canPlaceChecksRulesWithoutMutating() {
        assertTrue(board.canPlace(new Ship(new Cell(0, 0), 4, Orientation.HORIZONTAL)));
        assertFalse(board.canPlace(new Ship(new Cell(7, 0), 4, Orientation.HORIZONTAL)));
        board.place(new Ship(new Cell(2, 2), 1, Orientation.HORIZONTAL));
        assertFalse(board.canPlace(new Ship(new Cell(3, 3), 1, Orientation.HORIZONTAL)));
        assertTrue(board.canPlace(new Ship(new Cell(5, 5), 1, Orientation.HORIZONTAL)));
        assertEquals(1, board.ships().size());
    }
}
