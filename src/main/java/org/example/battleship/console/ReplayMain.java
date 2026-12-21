package org.example.battleship.console;

import org.example.battleship.logic.Game;
import org.example.battleship.logic.Game.Player;
import org.example.battleship.save.GameSave;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

/** Точка входа повтора: загружает сохранённую партию из файла и воспроизводит её через повтор. */
public final class ReplayMain {

    /** Запуск: args[0] — путь к JSON-файлу сохранённой партии. */
    public static void main(String[] args) {
        ConsoleView view = new ConsoleView();
        String filename = args.length < 1
                ? new ConsolePlayer(new Scanner(System.in)).askLoadPath() : args[0];
        try {
            String json = Files.readString(Path.of(filename));
            Game game = GameSave.fromJson(json);
            view.printReplayResult(game.winner(), game.journal().size());
            view.printView(game.view(Player.FIRST), game.view(Player.SECOND));
        } catch (IOException | RuntimeException e) {
            view.printError(e.getMessage());
        }
    }
}
