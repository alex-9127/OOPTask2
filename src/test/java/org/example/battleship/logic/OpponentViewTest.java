package org.example.battleship.logic;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import org.example.battleship.Cell;
import org.example.battleship.fleet.Fleet;
import org.example.battleship.fleet.Orientation;
import org.example.battleship.fleet.Ship;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OpponentViewTest {

    private final Board board = new Board();
    private final OpponentView view = new OpponentView();

    private void place(int x, int y, int len, Orientation o) {
        board.place(new Ship(new Cell(x, y), len, o));
    }

    private void fire(int x, int y) {
        Cell cell = new Cell(x, y);
        ShotResult result = board.shoot(cell);
        view.shoot(cell, result);
    }

    private ShotResult at(int x, int y) {
        return view.getShotResult(x, y);
    }

    @Test
    void missIsRecorded() {
        place(0, 0, 1, Orientation.HORIZONTAL);
        fire(5, 5);
        assertTrue(view.didShot(new Cell(5, 5)));
        assertEquals(ShotResult.MISS, at(5, 5));
    }

    @Test
    void hitIsRecorded() {
        place(2, 2, 3, Orientation.HORIZONTAL);
        fire(2, 2);
        assertEquals(ShotResult.HIT, at(2, 2));
    }

    @Test
    void didShotIsFalseForUnshotCell() {
        assertFalse(view.didShot(new Cell(3, 3)));
    }

    @Test
    void repeatedShotThrowsAndLeavesViewUnchanged() {
        place(0, 0, 1, Orientation.HORIZONTAL);
        fire(5, 5);
        assertThrows(InvalidShotException.class, () -> fire(5, 5));
        assertEquals(ShotResult.MISS, at(5, 5));
    }

    @Test
    void outOfBoundsShotThrows() {
        assertThrows(InvalidShotException.class, () -> fire(10, 0));
        assertFalse(view.didShot(new Cell(10, 0)));
    }

    @Test
    void singleCellSunkMarksSurroundingCellsMiss() {
        place(5, 5, 1, Orientation.HORIZONTAL);
        fire(5, 5);
        assertEquals(ShotResult.SUNK, at(5, 5));
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx == 0 && dy == 0) {
                    continue;
                }
                assertEquals(ShotResult.MISS, at(5 + dx, 5 + dy),
                        "клетка " + (5 + dx) + "," + (5 + dy));
            }
        }
    }

    @Test
    void sunkShipCellsKeepTheirResults() {
        place(2, 2, 3, Orientation.HORIZONTAL);
        fire(2, 2);
        fire(3, 2);
        fire(4, 2);
        assertEquals(ShotResult.SUNK, at(2, 2));
        assertEquals(ShotResult.SUNK, at(3, 2));
        assertEquals(ShotResult.SUNK, at(4, 2));
    }

    @Test
    void horizontalSunkAtLeftEndMarksRightHalo() {
        place(2, 5, 3, Orientation.HORIZONTAL);
        fire(4, 5);
        fire(3, 5);
        fire(2, 5);
        assertEquals(ShotResult.MISS, at(5, 5));
        assertEquals(ShotResult.MISS, at(1, 5));
    }

    @Test
    void verticalSunkAtTopEndMarksBottomHalo() {
        place(5, 2, 3, Orientation.VERTICAL);
        fire(5, 2);
        fire(5, 3);
        fire(5, 4);
        assertEquals(ShotResult.MISS, at(5, 5));
        assertEquals(ShotResult.MISS, at(5, 1));
    }

    @Test
    void cornerSunkHaloIsClippedToBoard() {
        place(0, 0, 1, Orientation.HORIZONTAL);
        fire(0, 0);
        assertEquals(ShotResult.MISS, at(1, 0));
        assertEquals(ShotResult.MISS, at(0, 1));
        assertEquals(ShotResult.MISS, at(1, 1));
        assertFalse(view.didShot(new Cell(-1, 0)));
        assertFalse(view.didShot(new Cell(0, -1)));
    }

    @Test
    void sinkingOneShipLeavesDistantShipUntouched() {
        place(2, 2, 2, Orientation.HORIZONTAL);
        place(7, 7, 2, Orientation.HORIZONTAL);
        fire(7, 7);
        fire(2, 2);
        fire(3, 2);
        assertEquals(ShotResult.HIT, at(7, 7));
        assertFalse(view.didShot(new Cell(8, 7)));
    }

    @Test
    void sunkShipsAreConnectedComponents() {
        place(2, 2, 3, Orientation.HORIZONTAL);
        place(7, 7, 1, Orientation.HORIZONTAL);
        fire(2, 2);
        fire(3, 2);
        fire(4, 2);
        fire(7, 7);
        assertEquals(List.of(1, 3), view.sunkShips().stream().map(List::size).sorted().toList());
    }

    @Test
    void woundedShipsAreHitComponents() {
        place(2, 2, 3, Orientation.HORIZONTAL);
        place(7, 7, 2, Orientation.HORIZONTAL);
        fire(2, 2);
        fire(3, 2);
        fire(7, 7);
        assertEquals(List.of(1, 2), view.woundedShips().stream().map(List::size).sorted().toList());
    }

    @Test
    void remainingLengthsSubtractSunkShips() {
        assertEquals(Fleet.STANDARD, view.remainingLengths());
        place(2, 2, 3, Orientation.HORIZONTAL);
        place(7, 7, 1, Orientation.HORIZONTAL);
        fire(2, 2);
        fire(3, 2);
        fire(4, 2);
        fire(7, 7);
        List<Integer> expected = new ArrayList<>(Fleet.STANDARD);
        expected.remove(Integer.valueOf(3));
        expected.remove(Integer.valueOf(1));
        assertEquals(expected, view.remainingLengths());
    }

    @Test
    void componentsUseSideAdjacencyNotDiagonal() {
        view.shoot(new Cell(2, 2), ShotResult.SUNK);
        view.shoot(new Cell(3, 3), ShotResult.SUNK);
        assertEquals(2, view.sunkShips().size());
    }
}
