package org.example.battleship.strategy;

import org.example.battleship.Cell;
import org.example.battleship.logic.Game;

/** Стратегия стрельбы: выбирает клетку для выстрела текущей стороны. */
public interface ShotStrategy {

    /** Клетка, в которую стреляет текущая сторона. */
    Cell nextShot(Game game);
}
