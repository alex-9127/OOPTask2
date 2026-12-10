package org.example.battleship;

/** Стратегия стрельбы: выбирает клетку для выстрела текущей стороны. */
public interface ShotStrategy {

    /** Клетка, в которую стреляет текущая сторона. */
    Cell nextShot(Game game);
}
