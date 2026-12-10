package org.example.battleship;

/** Случайная стратегия: выстрел в случайную нераскрытую клетку общим генератором партии. */
public final class RandomStrategy implements ShotStrategy {

    @Override
    public Cell nextShot(Game game) {
        return game.randomUnshotCell(game.currentPlayer());
    }
}
