package org.example.battleship;

/** Результат выстрела по полю: промах, попадание или потопление корабля. */
public enum ShotResult {
    /** Промах. */
    MISS,
    /** Попадание. */
    HIT,
    /** Корабль потоплен. */
    SUNK,
    /** Сработала мина. */
    MINE
}
