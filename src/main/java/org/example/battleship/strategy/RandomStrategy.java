package org.example.battleship.strategy;

import org.example.battleship.Cell;
import org.example.battleship.logic.Game;

/** Случайная стратегия: выстрел в случайную нераскрытую клетку общим генератором партии. */
public final class RandomStrategy implements ShotStrategy {

    @Override
    public Cell nextShot(Game game) {
        return game.randomUnshotCell(game.currentPlayer());
    }
}
