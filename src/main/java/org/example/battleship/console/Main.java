package org.example.battleship.console;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

import org.example.battleship.Board;
import org.example.battleship.Cell;
import org.example.battleship.Game;
import org.example.battleship.InvalidMoveException;
import org.example.battleship.InvalidShotException;
import org.example.battleship.OpponentView;

/** Точка входа: разбирает аргументы (зерно, режим), собирает партию и ведёт игровой цикл. */
public final class Main {

    /** Запуск: args[0] — зерно (необязательно), args[1] — режим bot (по умолчанию), bots или human. */
    public static void main(String[] args) {
        Random random = args.length > 0 ? new Random(Long.parseLong(args[0])) : new Random();
        String mode = args.length > 1 ? args[1] : "bot";
        Game game = new Game(random);
        game.placeRandomFleet(Game.Player.FIRST);
        game.placeRandomFleet(Game.Player.SECOND);
        ConsoleView view = new ConsoleView();
        ConsolePlayer console = new ConsolePlayer(new Scanner(System.in));
        while (!game.isOver()) {
            Game.Player current = game.currentPlayer();
            view.printTurn(current);
            view.printView(game.view(game.opponentPlayer()), game.view(current));
            if (isBot(current, mode)) {
                botShoot(game, random, view);
            } else {
                humanTurn(game, console, view);
            }
        }
        view.printWinner(game.winner());
    }

    private static boolean isBot(Game.Player player, String mode) {
        return switch (mode) {
            case "bots" -> true;
            case "human" -> false;
            case "bot" -> player == Game.Player.SECOND;
            default -> throw new IllegalArgumentException("Неизвестный режим: " + mode);
        };
    }

    private static void botShoot(Game game, Random random, ConsoleView view) {
        OpponentView opponentView = game.view(game.currentPlayer());
        List<Cell> unknown = new ArrayList<>();
        for (int x = 0; x < Board.SIZE; x++) {
            for (int y = 0; y < Board.SIZE; y++) {
                Cell cell = new Cell(x, y);
                if (!opponentView.didShot(cell)) {
                    unknown.add(cell);
                }
            }
        }
        view.printResult(game.shoot(unknown.get(random.nextInt(unknown.size()))));
    }

    private static void humanTurn(Game game, ConsolePlayer console, ConsoleView view) {
        while (true) {
            String action = console.askAction();
            if (!action.equals("shoot") && !action.equals("move") && !action.equals("sweep")) {
                view.printError("Неизвестное действие. Попробуйте ввести число от 0 до 2");
                continue;
            }
            Cell cell = console.askCell(action);
            try {
                switch (action) {
                    case "shoot" -> view.printResult(game.shoot(cell));
                    case "move" -> game.moveSubmarine(cell);
                    case "sweep" -> game.sweep(cell);
                }
                return;
            } catch (InvalidShotException | InvalidMoveException e) {
                view.printError(e.getMessage());
            }
        }
    }
}
