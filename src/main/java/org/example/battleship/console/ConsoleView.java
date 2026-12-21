package org.example.battleship.console;

import java.util.List;

import org.example.battleship.logic.Board;
import org.example.battleship.logic.Game;
import org.example.battleship.logic.OpponentView;
import org.example.battleship.logic.ShotResult;
import org.example.battleship.logic.Tournament;

/** Слой вывода: печать состояния партии и сообщений. */
public final class ConsoleView {

    /** Печатает, чья сторона сейчас ходит. */
    public void printTurn(Game.Player player) {
        System.out.println("Ход игрока " + (player == Game.Player.FIRST ? 1 : 2));
    }

    /** Печатает знание игрока о поле противника. */
    public void printView(OpponentView view1, OpponentView view2) {
        System.out.println("    0   1   2   3   4   5   6   7   8   9           0   1   2   3   4   5   6   7   8   9  ");
        System.out.println("  +---------------------------------------+       +---------------------------------------+");
        for (int y = 0; y < Board.SIZE; y++) {
            printLine(view1, y);
            System.out.print(" |     ");
            printLine(view2, y);
            System.out.println(" |");
            System.out.println("  +---------------------------------------+       +---------------------------------------+");
        }
    }

    private void printLine(OpponentView view, int y) {
        System.out.print(y + " |");
        for (int x = 0; x < Board.SIZE; x++) {
            System.out.print(" ");
            switch (view.getShotResult(x, y)) {
                case null:
                case NO_MINE:
                    System.out.print(" ");
                    break;
                case MISS:
                    System.out.print(".");
                    break;
                case HIT:
                    System.out.print("X");
                    break;
                case SUNK:
                    System.out.print("@");
                    break;
                case MINE:
                    System.out.print("*");
                    break;
            }
            if (Board.SIZE - x > 1) System.out.print(" |");
        }
    }

    /** Печатает результат выстрела. */
    public void printResult(ShotResult result) {
        switch (result) {
            case MISS:
                System.out.println("Мимо! Ваш выстрел ничего не обнаружил");
                break;
            case HIT:
                System.out.println("Один из кораблей потерпел урон!");
                break;
            case SUNK:
                System.out.println("Этот корабль потоплен!");
                break;
            case MINE:
                System.out.println("Сработала мина - вы почувствовали, как на вашем поле разорвались снаряды");
                break;
        }
    }

    /** Печатает сообщение об ошибке хода. */
    public void printError(String message) {
        System.out.println(message);
    }

    /** Печатает, какой корабль расставляется: длина и признак подлодки. */
    public void printPlaceShip(int length, boolean submarine) {
        System.out.println("Расставляем " + length + "-палубный корабль" + (submarine ? " (подлодка)" : ""));
    }

    /** Печатает, что расставляется мина с указанным номером. */
    public void printPlaceMine(int number) {
        System.out.println("Расставляем мину " + number);
    }

    /** Печатает победителя партии. */
    public void printWinner(Game.Player winner) {
        System.out.println(
                "Поздравляем игрока " + (winner == Game.Player.FIRST ? 1 : 2) + " с победой!!"
        );
    }

    /** Печатает подтверждение сохранения партии в файл. */
    public void printSaved(String path) {
        System.out.println("Запись партии сохранена в файл " + path);
    }

    /** Печатает итог повтора партии: победитель и число действий в журнале. */
    public void printReplayResult(Game.Player winner, int actions) {
        System.out.println("Повтор партии восстановлен: " + actions + " действий.");
        System.out.println("Победитель: игрок " + (winner == Game.Player.FIRST ? 1 : 2));
    }

    /** Печатает таблицу турнира по строкам статистики. */
    public void printTournament(List<Tournament.Row> rows) {
        System.out.println("Среднее число выстрелов победителя до победы:");
        System.out.printf("%-22s %-22s %8s %10s %12s%n", "Первая", "Вторая", "Партий", "Побед 1", "Ср. выстр.");
        for (Tournament.Row row : rows) {
            System.out.printf("%-22s %-22s %8d %10d %12.2f%n",
                    row.first(), row.second(), row.games(), row.firstWins(), row.averageWinnerShots());
        }
    }
}
