package org.example.battleship.strategy;

import java.util.List;

import org.example.battleship.Cell;
import org.example.battleship.logic.Board;
import org.example.battleship.logic.Game;
import org.example.battleship.logic.OpponentView;

/** Стратегия с добиванием и учётом оставшихся кораблей: раненые добиваются, охота идёт шагом по минимальной длине оставшихся. */
public final class SmartStrategy implements ShotStrategy {

    @Override
    public Cell nextShot(Game game) {
        OpponentView view = game.view(game.currentPlayer());
        for (List<Cell> wounded : view.woundedShips()) {
            Cell cell = finishOff(wounded, view);
            if (cell != null) {
                return cell;
            }
        }
        int stride = view.remainingLengths().stream()
                .filter(length -> length >= 2)
                .mapToInt(Integer::intValue)
                .min()
                .orElse(1);
        for (int x = 0; x < Board.SIZE; x++) {
            for (int y = 0; y < Board.SIZE; y++) {
                Cell cell = new Cell(x, y);
                if ((x + y) % stride == 0 && !view.didShot(cell)) {
                    return cell;
                }
            }
        }
        for (int x = 0; x < Board.SIZE; x++) {
            for (int y = 0; y < Board.SIZE; y++) {
                Cell cell = new Cell(x, y);
                if (!view.didShot(cell)) {
                    return cell;
                }
            }
        }
        throw new IllegalStateException("Нет клеток для выстрела");
    }

    private static Cell finishOff(List<Cell> wounded, OpponentView view) {
        if (wounded.size() == 1) {
            Cell c = wounded.get(0);
            for (Cell next : List.of(
                    new Cell(c.x() + 1, c.y()),
                    new Cell(c.x() - 1, c.y()),
                    new Cell(c.x(), c.y() + 1),
                    new Cell(c.x(), c.y() - 1))) {
                if (!Board.outOfBounds(next) && !view.didShot(next)) {
                    return next;
                }
            }
            return null;
        }
        Cell first = wounded.get(0);
        Cell second = wounded.get(1);
        boolean horizontal = first.y() == second.y();
        int min = Integer.MAX_VALUE;
        int max = Integer.MIN_VALUE;
        for (Cell c : wounded) {
            int coord = horizontal ? c.x() : c.y();
            min = Math.min(min, coord);
            max = Math.max(max, coord);
        }
        Cell before = horizontal ? new Cell(min - 1, first.y()) : new Cell(first.x(), min - 1);
        Cell after = horizontal ? new Cell(max + 1, first.y()) : new Cell(first.x(), max + 1);
        for (Cell next : List.of(before, after)) {
            if (!Board.outOfBounds(next) && !view.didShot(next)) {
                return next;
            }
        }
        return null;
    }
}
