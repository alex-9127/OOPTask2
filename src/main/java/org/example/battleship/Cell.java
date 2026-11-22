package org.example.battleship;

/** Клетка поля; границы координат проверяет поле, не сама клетка. */
public record Cell(int x, int y) {

    /** Совпадает с другой клеткой или касается её стороной либо углом. */
    public boolean touches(Cell other) {
        return Math.abs(x - other.x) <= 1 && Math.abs(y - other.y) <= 1;
    }
}
