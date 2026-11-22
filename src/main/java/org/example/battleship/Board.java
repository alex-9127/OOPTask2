package org.example.battleship;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Поле 10×10 одного игрока: хранит корабли, запрещает выход за границы и касания кораблей. */
public final class Board {

    public static final int SIZE = 10;

    private final List<Ship> ships = new ArrayList<>();
    private final Set<Cell> forbidden = new HashSet<>();

    /** Ставит корабль; бросает {@link InvalidPlacementException} при выходе за поле или касании уже стоящего корабля. */
    public void place(Ship ship) {
        List<Cell> cells = ship.cells();
        for (Cell cell : cells) {
            if (cell.x() < 0 || cell.x() >= SIZE || cell.y() < 0 || cell.y() >= SIZE) {
                throw new InvalidPlacementException("Корабль вне поля: " + cells);
            }
            if (forbidden.contains(cell)) {
                throw new InvalidPlacementException("Касание с уже стоящим кораблём: " + cells);
            }
        }
        ships.add(ship);
        for (Cell cell : cells) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    forbidden.add(new Cell(cell.x() + dx, cell.y() + dy));
                }
            }
        }
    }

    /** Корабли в порядке расстановки; список неизменяемый. */
    public List<Ship> ships() {
        return List.copyOf(ships);
    }
}
