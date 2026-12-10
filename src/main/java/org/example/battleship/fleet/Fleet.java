package org.example.battleship.fleet;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.example.battleship.Cell;
import org.example.battleship.logic.Board;

/** Состав флота и случайная расстановка полного флота по правилам поля. */
public final class Fleet {

    /** Классический состав флота: длины кораблей (1×4, 2×3, 3×2, 4×1). */
    public static final List<Integer> STANDARD = List.of(4, 3, 3, 2, 2, 2, 1, 1, 1, 1);

    /** Количество мин на игрока. */
    public static final int MINES = 3;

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
        placeMines(board, random);
    }

    private static void placeMines(Board board, Random random) {
        for (int i = 0; i < MINES; i++) {
            for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
                Cell cell = new Cell(random.nextInt(Board.SIZE), random.nextInt(Board.SIZE));
                if (board.canPlaceMine(cell)) {
                    board.placeMine(cell);
                    break;
                }
            }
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
                return withSubmarine(ships, random);
            }
        }
        throw new IllegalStateException("Не удалось расставить флот");
    }

    private static List<Ship> withSubmarine(List<Ship> ships, Random random) {
        List<Integer> singleDeck = new ArrayList<>();
        for (int i = 0; i < ships.size(); i++) {
            if (ships.get(i).length() == 1) {
                singleDeck.add(i);
            }
        }
        int index = singleDeck.get(random.nextInt(singleDeck.size()));
        Ship ship = ships.get(index);
        ships.set(index, new Ship(ship.start(), 1, ship.orientation(), true));
        return ships;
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
