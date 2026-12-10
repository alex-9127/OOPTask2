package org.example.battleship.fleet;

import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;

import org.example.battleship.Cell;

/** Корабль: прямая линия из 1–4 клеток от начальной в заданной ориентации. */
public record Ship(Cell start, int length, Orientation orientation, boolean submarine) {
    /** Минимальная длина корабля. */
    public static final int MIN_LENGTH = 1;
    /** Максимальная длина корабля. */
    public static final int MAX_LENGTH = 4;

    /** Обычный корабль (не подлодка). */
    public Ship(Cell start, int length, Orientation orientation) {
        this(start, length, orientation, false);
    }

    /** Проверяет start/orientation, длину в диапазоне MIN_LENGTH..MAX_LENGTH и что подлодка однопалубная. */
    public Ship {
        Objects.requireNonNull(start, "Начальная клетка не задана");
        Objects.requireNonNull(orientation, "Ориентация не задана");
        if (length < MIN_LENGTH || length > MAX_LENGTH) {
            throw new IllegalArgumentException(
                    "Длина корабля должна быть от " + MIN_LENGTH + " до " + MAX_LENGTH + ": " + length);
        }
        if (submarine && length != 1) {
            throw new IllegalArgumentException("Подлодка должна быть однопалубной");
        }
    }

    /** Клетки корабля по порядку от начальной. */
    public List<Cell> cells() {
        return IntStream.range(0, length)
                .mapToObj(i -> new Cell(start.x() + i * orientation.dx(), start.y() + i * orientation.dy()))
                .toList();
    }
}
