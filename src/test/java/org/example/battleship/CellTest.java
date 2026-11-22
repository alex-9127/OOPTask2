package org.example.battleship;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CellTest {

    @Test
    void touchesSelfSideAndCorner() {
        Cell cell = new Cell(5, 5);
        assertTrue(cell.touches(cell));
        assertTrue(cell.touches(new Cell(6, 5)));
        assertTrue(cell.touches(new Cell(4, 4)));
    }

    @Test
    void doesNotTouchDistantCell() {
        Cell cell = new Cell(5, 5);
        assertFalse(cell.touches(new Cell(7, 5)));
        assertFalse(cell.touches(new Cell(7, 7)));
    }
}
