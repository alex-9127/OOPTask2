package org.example.battleship.console;

import java.util.ArrayList;
import java.util.List;

import org.example.battleship.Cell;
import org.example.battleship.fleet.Fleet;
import org.example.battleship.fleet.InvalidPlacementException;
import org.example.battleship.fleet.Orientation;
import org.example.battleship.fleet.Ship;
import org.example.battleship.logic.Game;
import org.example.battleship.logic.Game.Player;

/** Ручная расстановка флота человека: от длинных кораблей к однопалубным, затем подлодка и мины. */
public final class ConsolePlacement {

    private ConsolePlacement() {
    }

    /** Расставляет флот указанной стороны вручную; недопустимое размещение повторяет запрос той же фигуры. */
    public static void place(Game game, Player player, ConsolePlayer console, ConsoleView view) {
        List<Integer> lengths = new ArrayList<>(Fleet.STANDARD);
        lengths.remove(Integer.valueOf(1));
        for (int length : lengths) {
            placeShip(game, player, length, false, console, view);
        }
        placeShip(game, player, 1, true, console, view);
        for (int number = 1; number <= Fleet.MINES; number++) {
            placeMine(game, player, number, console, view);
        }
    }

    private static void placeShip(Game game, Player player, int length, boolean submarine,
                                  ConsolePlayer console, ConsoleView view) {
        while (true) {
            view.printPlaceShip(length, submarine);
            Cell cell = console.askCell("place");
            Orientation orientation = length >= 2 ? console.askOrientation() : Orientation.HORIZONTAL;
            try {
                game.place(player, new Ship(cell, length, orientation, submarine));
                return;
            } catch (InvalidPlacementException e) {
                view.printError(e.getMessage());
            }
        }
    }

    private static void placeMine(Game game, Player player, int number,
                                  ConsolePlayer console, ConsoleView view) {
        while (true) {
            view.printPlaceMine(number);
            Cell cell = console.askCell("place");
            try {
                game.placeMine(player, cell);
                return;
            } catch (InvalidPlacementException e) {
                view.printError(e.getMessage());
            }
        }
    }
}
