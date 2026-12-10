package org.example.battleship.logic;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.example.battleship.Cell;
import org.example.battleship.fleet.InvalidPlacementException;
import org.example.battleship.fleet.Ship;

/** Поле 10×10 одного игрока: хранит корабли, запрещает выход за границы и касания кораблей. */
public final class Board {

    /** Сторона квадратного поля. */
    public static final int SIZE = 10;

    private final List<Ship> ships = new ArrayList<>();
    private final Set<Cell> forbidden = new HashSet<>();

    private final Set<Cell> shots = new HashSet<>();
    private final Set<Cell> hits = new HashSet<>();
    private final Set<Cell> mines = new HashSet<>();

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
        rebuildForbidden();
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

    /** Ставит мину на пустую клетку (не занятую кораблём); касание кораблей разрешено. */
    public void placeMine(Cell cell) {
        if (!canPlaceMine(cell)) {
            throw new InvalidPlacementException("Мину нельзя поставить на клетку " + cell);
        }
        mines.add(cell);
    }

    /** Можно ли поставить мину: в границах, не на корабле и не на другой мине. */
    public boolean canPlaceMine(Cell cell) {
        return !outOfBounds(cell) && !isShipCell(cell) && !mines.contains(cell);
    }

    /** Мины поля; множество неизменяемое. */
    public Set<Cell> mines() {
        return Set.copyOf(mines);
    }

    /** Есть ли мина в клетке. */
    public boolean hasMine(Cell cell) {
        return mines.contains(cell);
    }

    /** Обезвреживает мину в клетке; возвращает true, если мина там была. */
    public boolean defuseMine(Cell cell) {
        return mines.remove(cell);
    }

    /** Занята ли клетка живым кораблём. */
    public boolean isShipCell(Cell cell) {
        return ships.stream().anyMatch(ship -> ship.cells().contains(cell));
    }

    /** Живая подлодка поля или null, если её нет или она потоплена. */
    public Ship submarine() {
        return ships.stream()
                .filter(Ship::submarine)
                .filter(ship -> !hits.containsAll(ship.cells()))
                .findFirst()
                .orElse(null);
    }

    /** Перемещает подлодку на соседнюю свободную клетку: не раскрытую противником, не на мине и без касания кораблей. */
    public void moveSubmarine(Cell to) {
        Ship sub = submarine();
        if (sub == null) {
            throw new InvalidMoveException("Подлодка не найдена или потоплена");
        }
        if (!isAdjacent(sub.start(), to)) {
            throw new InvalidMoveException("Подлодка ходит только на соседнюю клетку: " + to);
        }
        ships.remove(sub);
        rebuildForbidden();
        Ship moved = new Ship(to, 1, sub.orientation(), true);
        if (!canPlace(moved) || mines.contains(to) || shots.contains(to)) {
            ships.add(sub);
            rebuildForbidden();
            throw new InvalidMoveException("Клетка недоступна для подлодки: " + to);
        }
        ships.add(moved);
        rebuildForbidden();
    }

    private static boolean isAdjacent(Cell a, Cell b) {
        return Math.abs(a.x() - b.x()) + Math.abs(a.y() - b.y()) == 1;
    }

    private void rebuildForbidden() {
        forbidden.clear();
        for (Ship ship : ships) {
            for (Cell cell : ship.cells()) {
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dy = -1; dy <= 1; dy++) {
                        forbidden.add(new Cell(cell.x() + dx, cell.y() + dy));
                    }
                }
            }
        }
    }

    /** Выстрел по клетке; вне поля или повторный — {@link InvalidShotException}. */
    public ShotResult shoot(Cell cell) {
        if (outOfBounds(cell)) {
            throw new InvalidShotException("Выстрел вне поля: " + cell);
        }
        if (!shots.add(cell)) {
            throw new InvalidShotException("Повторный выстрел: " + cell);
        }
        if (mines.remove(cell)) {
            return ShotResult.MINE;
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
