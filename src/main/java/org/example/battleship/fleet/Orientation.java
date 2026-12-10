package org.example.battleship.fleet;

/** Направление корабля на поле. */
public enum Orientation {
    HORIZONTAL(1, 0),
    VERTICAL(0, 1);

    private final int dx;
    private final int dy;

    Orientation(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    /** Шаг по x на одну клетку корабля. */
    public int dx() {
        return dx;
    }

    /** Шаг по y на одну клетку корабля. */
    public int dy() {
        return dy;
    }
}
