package org.example.battleship;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Состав флота и случайная расстановка полного флота по правилам поля. */
public final class Fleet {

    /** Классический состав флота: длины кораблей (1×4, 2×3, 3×2, 4×1). */
    public static final List<Integer> STANDARD = List.of(4, 3, 3, 2, 2, 2, 1, 1, 1, 1);

    private static final int MAX_ATTEMPTS = 1000;

    private Fleet() {
    }

    /** Расставляет полный классический флот на пустое поле; зерно генератора задаётся случайно. */
    public static void placeRandom(Board board) {
        placeRandom(board, new Random());
    }

    /** Расставляет полный классический флот на пустое поле данным генератором; один посев даёт одну расстановку. */
    public static void placeRandom(Board board, Random random) {
        for (Ship ship : randomFleet(random)) {
            board.place(ship);
        }
    }

    private static List<Ship> randomFleet(Random random) {
        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
            Board trial = new Board();
            List<Ship> ships = new ArrayList<>();
            for (int length : STANDARD) {
                Ship ship = randomShip(trial, length, random);
                if (ship == null) {
                    break;
                }
                trial.place(ship);
                ships.add(ship);
            }
            if (ships.size() == STANDARD.size()) {
                return ships;
            }
        }
        throw new IllegalStateException("Не удалось расставить флот");
    }

    private static Ship randomShip(Board trial, int length, Random random) {
        Orientation[] orientations = Orientation.values();
        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
            Orientation orientation = orientations[random.nextInt(orientations.length)];
            Cell start = new Cell(random.nextInt(Board.SIZE), random.nextInt(Board.SIZE));
            Ship ship = new Ship(start, length, orientation);
            if (trial.canPlace(ship)) {
                return ship;
            }
        }
        return null;
    }
}
