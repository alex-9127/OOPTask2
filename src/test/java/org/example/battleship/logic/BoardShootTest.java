package org.example.battleship.logic;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.util.List;

import org.example.battleship.Cell;
import org.example.battleship.fleet.Orientation;
import org.example.battleship.fleet.Ship;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardShootTest {

    private final Board board = new Board();

    @Test
    void missOnEmptyCell() {
        board.place(new Ship(new Cell(0, 0), 1, Orientation.HORIZONTAL));
        assertEquals(ShotResult.MISS, board.shoot(new Cell(5, 5)));
    }

    @Test
    void hitWithoutSinking() {
        board.place(new Ship(new Cell(2, 2), 3, Orientation.HORIZONTAL));
        assertEquals(ShotResult.HIT, board.shoot(new Cell(2, 2)));
        assertEquals(ShotResult.HIT, board.shoot(new Cell(3, 2)));
    }

    @Test
    void sinkAfterLastCell() {
        board.place(new Ship(new Cell(2, 2), 3, Orientation.HORIZONTAL));
        board.shoot(new Cell(2, 2));
        board.shoot(new Cell(3, 2));
        assertEquals(ShotResult.SUNK, board.shoot(new Cell(4, 2)));
    }

    @Test
    void singleCellShipSinksImmediately() {
        board.place(new Ship(new Cell(7, 7), 1, Orientation.VERTICAL));
        assertEquals(ShotResult.SUNK, board.shoot(new Cell(7, 7)));
    }

    @Test
    void repeatedShotThrows() {
        board.place(new Ship(new Cell(0, 0), 2, Orientation.HORIZONTAL));
        board.shoot(new Cell(5, 5));
        board.shoot(new Cell(0, 0));
        assertThrows(InvalidShotException.class, () -> board.shoot(new Cell(5, 5)));
        assertThrows(InvalidShotException.class, () -> board.shoot(new Cell(0, 0)));
    }

    @ParameterizedTest
    @CsvSource({"-1,0", "0,-1", "10,0", "0,10"})
    void outOfBoundsShotThrows(int x, int y) {
        assertThrows(InvalidShotException.class, () -> board.shoot(new Cell(x, y)));
    }

    @Test
    void allSunkRequiresEveryShip() {
        board.place(new Ship(new Cell(0, 0), 1, Orientation.HORIZONTAL));
        board.place(new Ship(new Cell(8, 9), 2, Orientation.HORIZONTAL));
        assertFalse(board.allSunk());
        board.shoot(new Cell(0, 0));
        assertFalse(board.allSunk());
        board.shoot(new Cell(8, 9));
        assertFalse(board.allSunk());
        board.shoot(new Cell(9, 9));
        assertTrue(board.allSunk());
    }

    @Test
    void emptyBoardIsNotAllSunk() {
        assertFalse(board.allSunk());
    }

    @Test
    void missesAroundShipDoNotSinkIt() {
        board.place(new Ship(new Cell(3, 3), 1, Orientation.HORIZONTAL));
        for (Cell around : List.of(new Cell(2, 2), new Cell(4, 4), new Cell(2, 4), new Cell(4, 2))) {
            assertEquals(ShotResult.MISS, board.shoot(around));
        }
        assertFalse(board.allSunk());
    }
}
