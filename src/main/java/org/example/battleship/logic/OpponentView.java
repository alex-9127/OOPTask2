package org.example.battleship.logic;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.battleship.Cell;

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
}
