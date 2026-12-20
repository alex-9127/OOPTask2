package org.example.battleship.logic;

import java.util.List;

import org.example.battleship.logic.Game.Player;
import org.example.battleship.logic.Tournament.Row;
import org.example.battleship.strategy.CheckerboardStrategy;
import org.example.battleship.strategy.RandomStrategy;
import org.example.battleship.strategy.ShotStrategy;
import org.example.battleship.strategy.SmartStrategy;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TournamentTest {

    @Test
    void reproducibleAcrossRuns() {
        List<ShotStrategy> strategies = List.of(new SmartStrategy(), new RandomStrategy(), new CheckerboardStrategy());
        assertEquals(Tournament.run(strategies, 20, 100), Tournament.run(strategies, 20, 100));
    }

    @Test
    void allOrderedPairsPresent() {
        List<ShotStrategy> strategies = List.of(new SmartStrategy(), new RandomStrategy(), new CheckerboardStrategy());
        assertEquals(9, Tournament.run(strategies, 1, 100).size());
    }

    @Test
    void gamesCountPerPair() {
        List<Row> rows = Tournament.run(List.of(new SmartStrategy(), new RandomStrategy()), 7, 100);
        assertEquals(4, rows.size());
        assertTrue(rows.stream().allMatch(r -> r.games() == 7));
    }

    @Test
    void singleGameStatsMatchDirectMatch() {
        List<Row> rows = Tournament.run(List.of(new SmartStrategy(), new RandomStrategy()), 1, 100);
        Match.Result direct = Match.play(new SmartStrategy(), new RandomStrategy(), 101);
        Row row = findRow(rows, "SmartStrategy", "RandomStrategy");
        assertEquals(1, row.games());
        assertEquals(direct.winner() == Player.FIRST ? 1 : 0, row.firstWins());
        int winnerShots = direct.winner() == Player.FIRST ? direct.firstShots() : direct.secondShots();
        assertEquals(winnerShots, row.averageWinnerShots(), 1e-9);
    }

    @Test
    void smartWinsMoreAgainstRandom() {
        List<Row> rows = Tournament.run(List.of(new SmartStrategy(), new RandomStrategy()), 100, 1000);
        Row row = findRow(rows, "SmartStrategy", "RandomStrategy");
        assertTrue(row.firstWins() > 50, "Smart выиграл " + row.firstWins() + " из 100");
    }

    @Test
    void parallelMatchesSequential() {
        List<ShotStrategy> strategies = List.of(new SmartStrategy(), new RandomStrategy(), new CheckerboardStrategy());
        List<Row> sequential = Tournament.run(strategies, 50, 100, false);
        for (int attempt = 0; attempt < 3; attempt++) {
            assertEquals(sequential, Tournament.run(strategies, 50, 100, true),
                    "Параллельный прогон разошёлся с последовательным на попытке " + attempt);
        }
    }

    private static Row findRow(List<Row> rows, String first, String second) {
        return rows.stream()
                .filter(r -> r.first().equals(first) && r.second().equals(second))
                .findFirst()
                .orElseThrow();
    }
}
