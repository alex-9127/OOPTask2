package org.example.battleship.logic;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.example.battleship.Cell;
import org.example.battleship.logic.Game.Player;
import org.example.battleship.strategy.RandomStrategy;
import org.example.battleship.strategy.ShotStrategy;
import org.example.battleship.strategy.SmartStrategy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MatchTest {

    @ParameterizedTest
    @ValueSource(longs = {1, 7, 42, 123, 999})
    void sameSeedGivesSameResult(long seed) {
        Match.Result a = Match.play(new SmartStrategy(), new RandomStrategy(), new Random(seed));
        Match.Result b = Match.play(new SmartStrategy(), new RandomStrategy(), new Random(seed));
        assertEquals(a, b);
    }

    @Test
    void eachSideUsesItsOwnStrategy() {
        Recording first = new Recording();
        Recording second = new Recording();
        Match.play(first, second, new Random(42));
        assertFalse(first.calledFor.isEmpty());
        assertFalse(second.calledFor.isEmpty());
        assertTrue(first.calledFor.stream().allMatch(p -> p == Player.FIRST));
        assertTrue(second.calledFor.stream().allMatch(p -> p == Player.SECOND));
    }

    @Test
    void winnerShotsAtLeastFleetCells() {
        Match.Result result = Match.play(new SmartStrategy(), new SmartStrategy(), new Random(42));
        int winnerShots = result.winner() == Player.FIRST ? result.firstShots() : result.secondShots();
        assertTrue(winnerShots >= 20, "Победитель сделал " + winnerShots + " выстрелов");
        assertTrue(result.firstShots() + result.secondShots() <= 200);
    }

    @Test
    void smartWinsMoreAgainstRandom() {
        int smartWins = 0;
        for (long seed = 1000; seed < 1050; seed++) {
            Match.Result result = Match.play(new SmartStrategy(), new RandomStrategy(), new Random(seed));
            if (result.winner() == Player.FIRST) {
                smartWins++;
            }
        }
        assertTrue(smartWins > 25, "Smart выиграл только " + smartWins + " из 50");
    }

    private static final class Recording implements ShotStrategy {
        private final ShotStrategy delegate = new RandomStrategy();
        private final List<Player> calledFor = new ArrayList<>();

        @Override
        public Cell nextShot(Game game) {
            calledFor.add(game.currentPlayer());
            return delegate.nextShot(game);
        }
    }
}
