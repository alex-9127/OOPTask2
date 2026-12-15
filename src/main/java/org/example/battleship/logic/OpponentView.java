package org.example.battleship.logic;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.example.battleship.Cell;
import org.example.battleship.fleet.Fleet;

/** Знание игрока о поле противника: только результаты выстрелов, без доступа к самому полю. */
public class OpponentView {
    private final Map<Cell, ShotResult> shotResultMap = new HashMap<>();

    /** Известна ли клетка: по ней стреляли или она помечена в ореоле потопленного корабля. */
    public boolean didShot(Cell cell) {
        return shotResultMap.containsKey(cell);
    }

    /** Записывает результат выстрела; при SUNK достраивает корабль по HIT-соседям и помечает его ореол как MISS. */
    public void shoot(Cell cell, ShotResult result) {
        shotResultMap.put(cell, result);

        if (result == ShotResult.SUNK) {
            List<Cell> sunkCells = new ArrayList<>();
            sunkCells.add(cell);
            for (int x = cell.x() - 1; ; x--) {
                Cell newCell = new Cell(x, cell.y());
                if (shotResultMap.get(newCell) == ShotResult.HIT) {
                    sunkCells.add(newCell);
                    shotResultMap.put(newCell, ShotResult.SUNK);
                }
                else break;
            }
            for (int x = cell.x() + 1; ; x++) {
                Cell newCell = new Cell(x, cell.y());
                if (shotResultMap.get(newCell) == ShotResult.HIT) {
                    sunkCells.add(newCell);
                    shotResultMap.put(newCell, ShotResult.SUNK);
                }
                else break;
            }
            for (int y = cell.y() - 1; ; y--) {
                Cell newCell = new Cell(cell.x(), y);
                if (shotResultMap.get(newCell) == ShotResult.HIT) {
                    sunkCells.add(newCell);
                    shotResultMap.put(newCell, ShotResult.SUNK);
                }
                else break;
            }
            for (int y = cell.y() + 1; ; y++) {
                Cell newCell = new Cell(cell.x(), y);
                if (shotResultMap.get(newCell) == ShotResult.HIT) {
                    sunkCells.add(newCell);
                    shotResultMap.put(newCell, ShotResult.SUNK);
                }
                else break;
            }
            for (Cell c : sunkCells) {
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dy = -1; dy <= 1; dy++) {
                        Cell o = new Cell(c.x() + dx, c.y() + dy);
                        if (!Board.outOfBounds(o)) {
                            shotResultMap.putIfAbsent(o, ShotResult.MISS);
                        }
                    }
                }
            }
        }
    }

    /** Результат по клетке или null, если клетка ещё не известна. */
    public ShotResult getShotResult(int x, int y) {
        return shotResultMap.get(new Cell(x, y));
    }

    /** Потопленные корабли: связные компоненты SUNK-клеток по сторонам; корабли не касаются, поэтому компонент = корабль. */
    public List<List<Cell>> sunkShips() {
        return components(ShotResult.SUNK);
    }

    /** Раненые корабли: связные компоненты HIT-клеток по сторонам. */
    public List<List<Cell>> woundedShips() {
        return components(ShotResult.HIT);
    }

    /** Длины ещё не потопленных кораблей, исходя из классического состава Fleet.STANDARD. */
    public List<Integer> remainingLengths() {
        List<Integer> remaining = new ArrayList<>(Fleet.STANDARD);
        for (List<Cell> ship : sunkShips()) {
            remaining.remove(Integer.valueOf(ship.size()));
        }
        return remaining;
    }

    private List<List<Cell>> components(ShotResult target) {
        Set<Cell> visited = new HashSet<>();
        List<List<Cell>> groups = new ArrayList<>();
        for (Cell start : shotResultMap.keySet()) {
            if (shotResultMap.get(start) != target || !visited.add(start)) {
                continue;
            }
            List<Cell> group = new ArrayList<>();
            Deque<Cell> stack = new ArrayDeque<>();
            stack.push(start);
            while (!stack.isEmpty()) {
                Cell cell = stack.pop();
                group.add(cell);
                for (Cell next : List.of(
                        new Cell(cell.x() + 1, cell.y()),
                        new Cell(cell.x() - 1, cell.y()),
                        new Cell(cell.x(), cell.y() + 1),
                        new Cell(cell.x(), cell.y() - 1))) {
                    if (shotResultMap.get(next) == target && visited.add(next)) {
                        stack.push(next);
                    }
                }
            }
            groups.add(group);
        }
        return groups;
    }
}
