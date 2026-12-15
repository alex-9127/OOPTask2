package org.example.battleship.logic;

import java.util.Random;

import org.example.battleship.logic.Game.Player;
import org.example.battleship.strategy.ShotStrategy;

/** Прогон партии двух стратегий: расстановка и все случайные величины — из одного генератора. */
public final class Match {

    private Match() {
    }

    /** Итог партии: победитель и число выстрелов каждой стороны; штрафные выстрелы мин не считаются. */
    public record Result(Player winner, int firstShots, int secondShots) {
    }

    /** Играет партию до победы: стратегии ходят по очереди, посев задаёт расстановку и все случайные события. */
    public static Result play(ShotStrategy first, ShotStrategy second, Random random) {
        Game game = new Game(random);
        game.placeRandomFleet(Player.FIRST);
        game.placeRandomFleet(Player.SECOND);
        int[] shots = new int[2];
        while (!game.isOver()) {
            Player current = game.currentPlayer();
            ShotStrategy strategy = current == Player.FIRST ? first : second;
            game.shoot(strategy.nextShot(game));
            shots[current.ordinal()]++;
        }
        return new Result(game.winner(), shots[0], shots[1]);
    }
}
