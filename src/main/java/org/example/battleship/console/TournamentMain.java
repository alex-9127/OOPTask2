package org.example.battleship.console;

import java.util.List;

import org.example.battleship.logic.Tournament;
import org.example.battleship.strategy.CheckerboardStrategy;
import org.example.battleship.strategy.RandomStrategy;
import org.example.battleship.strategy.ShotStrategy;
import org.example.battleship.strategy.SmartStrategy;

/** Точка входа турнира: прогон партий между стратегиями и печать таблицы среднего числа выстрелов до победы. */
public final class TournamentMain {

    /** Запуск: args[0] — партий на пару (1000), args[1] — посев (1), args[2] — sequential для последовательного прогона. */
    public static void main(String[] args) {
        int gamesPerPair = args.length > 0 ? Integer.parseInt(args[0]) : 1000;
        long baseSeed = args.length > 1 ? Long.parseLong(args[1]) : 1;
        boolean parallel = args.length <= 2 || !args[2].equals("sequential");
        List<ShotStrategy> strategies = List.of(new RandomStrategy(), new CheckerboardStrategy(), new SmartStrategy());
        List<Tournament.Row> rows = Tournament.run(strategies, gamesPerPair, baseSeed, parallel);
        new ConsoleView().printTournament(rows);
    }
}
