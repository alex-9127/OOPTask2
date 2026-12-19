package org.example.battleship.save;

import java.util.List;

import com.google.gson.Gson;

import org.example.battleship.logic.Game;
import org.example.battleship.logic.Game.Action;
import org.example.battleship.logic.Replay;
import org.example.battleship.strategy.CheckerboardStrategy;
import org.example.battleship.strategy.RandomStrategy;
import org.example.battleship.strategy.ShotStrategy;
import org.example.battleship.strategy.SmartStrategy;

/** Сохранение и восстановление бот-партии в JSON: посев, стратегии и журнал; восстановление через повтор. */
public final class GameSave {

    private static final Gson GSON = new Gson();

    private GameSave() {
    }

    /** Данные сохранения: посев, имена стратегий и журнал действий. */
    public record Data(long seed, String firstStrategy, String secondStrategy, List<Action> journal) {
    }

    /** Сериализует состояние партии в JSON: зерно и журнал берутся из самой партии. */
    public static String toJson(Game game, ShotStrategy first, ShotStrategy second) {
        return GSON.toJson(new Data(game.seed(), first.getClass().getSimpleName(), second.getClass().getSimpleName(), game.journal()));
    }

    /** Восстанавливает партию из JSON без потерь через повтор. */
    public static Game fromJson(String json) {
        Data data = GSON.fromJson(json, Data.class);
        return Replay.play(data.seed(), strategy(data.firstStrategy()), strategy(data.secondStrategy()), data.journal());
    }

    private static ShotStrategy strategy(String name) {
        return switch (name) {
            case "RandomStrategy" -> new RandomStrategy();
            case "CheckerboardStrategy" -> new CheckerboardStrategy();
            case "SmartStrategy" -> new SmartStrategy();
            default -> throw new IllegalArgumentException("Неизвестная стратегия: " + name);
        };
    }
}
