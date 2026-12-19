package org.example.battleship.save;

import com.google.gson.Gson;

import org.example.battleship.logic.Board;
import org.example.battleship.logic.Game;
import org.example.battleship.logic.Game.Player;
import org.example.battleship.strategy.RandomStrategy;
import org.example.battleship.strategy.ShotStrategy;
import org.example.battleship.strategy.SmartStrategy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GameSaveTest {

    @ParameterizedTest
    @ValueSource(longs = {1, 7, 42, 123, 999})
    void roundTripRestoresFullGame(long seed) {
        ShotStrategy first = new SmartStrategy();
        ShotStrategy second = new RandomStrategy();
        Game original = playFull(seed, first, second);
        String json = GameSave.toJson(original, first, second);
        Game restored = GameSave.fromJson(json);
        assertEquals(original.winner(), restored.winner());
        assertEquals(original.journal(), restored.journal());
        assertViewsEqual(original, restored);
    }

    @Test
    void roundTripRestoresMidGameAndContinuesIdentically() {
        long seed = 42;
        ShotStrategy first = new SmartStrategy();
        ShotStrategy second = new RandomStrategy();
        Game original = seededGame(seed);
        for (int i = 0; i < 30 && !original.isOver(); i++) {
            step(original, first, second);
        }
        Game restored = GameSave.fromJson(GameSave.toJson(original, first, second));
        assertEquals(original.currentPlayer(), restored.currentPlayer());
        assertViewsEqual(original, restored);
        while (!original.isOver()) {
            step(original, first, second);
            step(restored, first, second);
        }
        assertEquals(original.winner(), restored.winner());
        assertEquals(original.journal(), restored.journal());
    }

    @Test
    void jsonCarriesSeedStrategiesAndJournal() {
        Game game = playFull(42, new SmartStrategy(), new RandomStrategy());
        String json = GameSave.toJson(game, new SmartStrategy(), new RandomStrategy());
        GameSave.Data data = new Gson().fromJson(json, GameSave.Data.class);
        assertEquals(42, data.seed());
        assertEquals("SmartStrategy", data.firstStrategy());
        assertEquals("RandomStrategy", data.secondStrategy());
        assertEquals(game.journal(), data.journal());
    }

    @Test
    void unknownStrategyThrows() {
        Game game = playFull(42, new SmartStrategy(), new RandomStrategy());
        String json = GameSave.toJson(game, new SmartStrategy(), new RandomStrategy());
        String bad = json.replace("SmartStrategy", "BogusStrategy");
        assertThrows(IllegalArgumentException.class, () -> GameSave.fromJson(bad));
    }

    @Test
    void noSeedGameIsSaveableViaSeedGetter() {
        Game original = new Game();
        ShotStrategy first = new SmartStrategy();
        ShotStrategy second = new RandomStrategy();
        original.placeRandomFleet(Player.FIRST);
        original.placeRandomFleet(Player.SECOND);
        while (!original.isOver()) {
            step(original, first, second);
        }
        Game restored = GameSave.fromJson(GameSave.toJson(original, first, second));
        assertEquals(original.seed(), restored.seed());
        assertEquals(original.journal(), restored.journal());
        assertEquals(original.winner(), restored.winner());
        assertViewsEqual(original, restored);
    }

    private static void step(Game game, ShotStrategy first, ShotStrategy second) {
        ShotStrategy strategy = game.currentPlayer() == Player.FIRST ? first : second;
        game.shoot(strategy.nextShot(game));
    }

    private Game playFull(long seed, ShotStrategy first, ShotStrategy second) {
        Game game = seededGame(seed);
        while (!game.isOver()) {
            step(game, first, second);
        }
        return game;
    }

    private Game seededGame(long seed) {
        Game game = new Game(seed);
        game.placeRandomFleet(Player.FIRST);
        game.placeRandomFleet(Player.SECOND);
        return game;
    }

    private static void assertViewsEqual(Game a, Game b) {
        for (Player player : Player.values()) {
            for (int x = 0; x < Board.SIZE; x++) {
                for (int y = 0; y < Board.SIZE; y++) {
                    assertEquals(a.view(player).getShotResult(x, y), b.view(player).getShotResult(x, y),
                            "Клетка " + x + "," + y + " стороны " + player);
                }
            }
        }
    }
}
