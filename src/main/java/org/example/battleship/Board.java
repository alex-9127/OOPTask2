package org.example.battleship;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Поле 10×10 одного игрока: хранит корабли, запрещает выход за границы и касания кораблей. */
public final class Board {

    /** Сторона квадратного поля. */
    public static final int SIZE = 10;

    private final List<Ship> ships = new ArrayList<>();
    private final Set<Cell> forbidden = new HashSet<>();

    private final Set<Cell> shots = new HashSet<>();
    private final Set<Cell> hits = new HashSet<>();

    /** Ставит корабль; бросает {@link InvalidPlacementException} при выходе за поле или касании уже стоящего корабля. */
    public void place(Ship ship) {
        List<Cell> cells = ship.cells();
        for (Cell cell : cells) {
            if (outOfBounds(cell)) {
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

    /** Можно ли поставить корабль: все клетки в границах и без касания уже стоящих кораблей. */
    public boolean canPlace(Ship ship) {
        for (Cell cell : ship.cells()) {
            if (outOfBounds(cell) || forbidden.contains(cell)) {
                return false;
            }
        }
        return true;
    }

    /** Корабли в порядке расстановки; список неизменяемый. */
    public List<Ship> ships() {
        return List.copyOf(ships);
    }

    /** Выстрел по клетке; вне поля или повторный — {@link InvalidShotException}. */
    public ShotResult shoot(Cell cell) {
        if (outOfBounds(cell)) {
            throw new InvalidShotException("Выстрел вне поля: " + cell);
        }
        if (!shots.add(cell)) {
            throw new InvalidShotException("Повторный выстрел: " + cell);
        }
        for (Ship ship : ships) {
            if (ship.cells().contains(cell)) {
                hits.add(cell);
                return hits.containsAll(ship.cells()) ? ShotResult.SUNK : ShotResult.HIT;
            }
        }
        return ShotResult.MISS;
    }

    /** Все корабли потоплены; пустое поле потопленным не считается. */
    public boolean allSunk() {
        return !ships.isEmpty() && ships.stream().allMatch(ship -> hits.containsAll(ship.cells()));
    }

    /** Клетка вне границ поля. */
    public static boolean outOfBounds(Cell cell) {
        return cell.x() < 0 || cell.x() >= SIZE || cell.y() < 0 || cell.y() >= SIZE;
    }
}
