package org.example.battleship.fleet;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.List;

import org.example.battleship.Cell;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ShipTest {

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, Ship.MAX_LENGTH + 1})
    void rejectsInvalidLength(int length) {
        assertThrows(IllegalArgumentException.class,
                () -> new Ship(new Cell(0, 0), length, Orientation.HORIZONTAL));
    }

    @Test
    void horizontalCells() {
        Ship ship = new Ship(new Cell(2, 3), 3, Orientation.HORIZONTAL);
        assertEquals(List.of(new Cell(2, 3), new Cell(3, 3), new Cell(4, 3)), ship.cells());
    }

    @Test
    void verticalCells() {
        Ship ship = new Ship(new Cell(9, 7), 3, Orientation.VERTICAL);
        assertEquals(List.of(new Cell(9, 7), new Cell(9, 8), new Cell(9, 9)), ship.cells());
    }

    @Test
    void singleCellShip() {
        Ship ship = new Ship(new Cell(5, 5), 1, Orientation.VERTICAL);
        assertEquals(List.of(new Cell(5, 5)), ship.cells());
    }
}
