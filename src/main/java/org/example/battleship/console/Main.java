package org.example.battleship.console;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import java.util.Scanner;

import org.example.battleship.Cell;
import org.example.battleship.logic.Game;
import org.example.battleship.logic.InvalidMoveException;
import org.example.battleship.logic.InvalidShotException;
import org.example.battleship.save.GameSave;
import org.example.battleship.strategy.ShotStrategy;
import org.example.battleship.strategy.SmartStrategy;

/** Точка входа: разбирает аргументы (режим, зерно), собирает партию и ведёт игровой цикл. */
public final class Main {

    /** Запуск: args[0] — режим bot (по умолчанию), bots или human. args[1] — зерно (необязательно), */
    public static void main(String[] args) {
        String mode = args.length > 0 ? args[0] : "bot";
        long seed = args.length > 1 ? Long.parseLong(args[1]) : new Random().nextLong();
        Game game = new Game(seed);
        ConsoleView view = new ConsoleView();
        ConsolePlayer console = new ConsolePlayer(new Scanner(System.in));
        for (Game.Player player : Game.Player.values()) {
            if (isBot(player, mode)) {
                game.placeRandomFleet(player);
            } else {
                ConsolePlacement.place(game, player, console, view);
            }
        }
        ShotStrategy strategy = new SmartStrategy();
        while (!game.isOver()) {
            Game.Player current = game.currentPlayer();
            view.printTurn(current);
            view.printView(game.view(game.opponentPlayer()), game.view(current));
            if (isBot(current, mode)) {
                botShoot(game, strategy, view);
            } else {
                humanTurn(game, console, view);
            }
        }
        view.printWinner(game.winner());
        view.printView(game.view(game.opponentPlayer()), game.view(game.currentPlayer()));
        if (mode.equals("bots")) {
            String path = console.askSavePath();
            if (!path.isEmpty()) {
                try {
                    Files.writeString(Path.of(path), GameSave.toJson(game, strategy, strategy));
                    view.printSaved(path);
                } catch (IOException | RuntimeException e) {
                    view.printError(e.getMessage());
                }
            }
        }
    }

    private static boolean isBot(Game.Player player, String mode) {
        return switch (mode) {
            case "bots" -> true;
            case "human" -> false;
            case "bot" -> player == Game.Player.SECOND;
            default -> throw new IllegalArgumentException("Неизвестный режим: " + mode);
        };
    }

    private static void botShoot(Game game, ShotStrategy strategy, ConsoleView view) {
        view.printResult(game.shoot(strategy.nextShot(game)));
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
