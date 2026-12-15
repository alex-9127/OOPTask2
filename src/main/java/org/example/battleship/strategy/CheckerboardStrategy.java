package org.example.battleship.strategy;

import org.example.battleship.Cell;
import org.example.battleship.logic.Board;
import org.example.battleship.logic.Game;
import org.example.battleship.logic.OpponentView;

/** Стратегия «в шахматном порядке»: сначала все клетки одной чётности, затем остальные. */
public final class CheckerboardStrategy implements ShotStrategy {

    @Override
    public Cell nextShot(Game game) {
        OpponentView view = game.view(game.currentPlayer());
        for (int parity = 0; parity <= 1; parity++) {
            for (int x = 0; x < Board.SIZE; x++) {
                for (int y = 0; y < Board.SIZE; y++) {
                    Cell cell = new Cell(x, y);
                    if ((x + y) % 2 == parity && !view.didShot(cell)) {
                        return cell;
                    }
                }
            }
        }
        throw new IllegalStateException("Нет клеток для выстрела");
    }
}
