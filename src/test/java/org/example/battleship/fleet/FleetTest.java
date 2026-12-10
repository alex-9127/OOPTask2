package org.example.battleship.fleet;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.List;
import java.util.Random;

import org.example.battleship.Cell;
import org.example.battleship.logic.Board;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class FleetTest {

    @ParameterizedTest
    @ValueSource(longs = {0, 1, 42, 123, 999})
    void sameSeedGivesSameFleet(long seed) {
        Board a = new Board();
        Board b = new Board();
        Fleet.placeRandom(a, new Random(seed));
        Fleet.placeRandom(b, new Random(seed));
        assertEquals(a.ships(), b.ships());
    }

    @Test
    void differentSeedsGiveDifferentFleet() {
        Board a = new Board();
        Board b = new Board();
        Fleet.placeRandom(a, new Random(1));
        Fleet.placeRandom(b, new Random(2));
        assertNotEquals(a.ships(), b.ships());
    }

    @Test
    void placesFullClassicFleet() {
        Board board = new Board();
        Fleet.placeRandom(board, new Random(42));
        List<Integer> lengths = board.ships().stream().map(Ship::length).sorted().toList();
        assertEquals(List.of(1, 1, 1, 1, 2, 2, 2, 3, 3, 4), lengths);
    }

    @ParameterizedTest
    @ValueSource(longs = {0, 1, 2, 3, 7, 42, 123, 999, 2026, 31337})
    void allShipsInBounds(long seed) {
        Board board = new Board();
        Fleet.placeRandom(board, new Random(seed));
        for (Ship ship : board.ships()) {
            for (Cell cell : ship.cells()) {
                assertFalse(Board.outOfBounds(cell));
            }
        }
    }

    @ParameterizedTest
    @ValueSource(longs = {0, 1, 2, 3, 7, 42, 123, 999, 2026, 31337})
    void noShipsTouch(long seed) {
        Board board = new Board();
        Fleet.placeRandom(board, new Random(seed));
        List<Ship> ships = board.ships();
        for (int i = 0; i < ships.size(); i++) {
            for (int j = i + 1; j < ships.size(); j++) {
                for (Cell a : ships.get(i).cells()) {
                    for (Cell b : ships.get(j).cells()) {
                        assertFalse(a.touches(b));
                    }
                }
            }
        }
    }

    @ParameterizedTest
    @ValueSource(longs = {0, 1, 2, 3, 7, 42, 123, 999, 2026, 31337})
    void placesThreeMinesOnEmptyCells(long seed) {
        Board board = new Board();
        Fleet.placeRandom(board, new Random(seed));
        assertEquals(Fleet.MINES, board.mines().size());
        for (Cell mine : board.mines()) {
            assertFalse(Board.outOfBounds(mine));
            assertFalse(board.isShipCell(mine));
        }
    }

    @ParameterizedTest
    @ValueSource(longs = {0, 1, 2, 3, 7, 42, 123, 999, 2026, 31337})
    void placesExactlyOneSubmarine(long seed) {
        Board board = new Board();
        Fleet.placeRandom(board, new Random(seed));
        assertEquals(1, board.ships().stream().filter(Ship::submarine).count());
        assertEquals(1, board.submarine().length());
    }
}
