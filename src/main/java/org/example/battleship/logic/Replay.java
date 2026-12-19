package org.example.battleship.logic;

import java.util.List;
import java.util.Random;

import org.example.battleship.Cell;
import org.example.battleship.logic.Game.Action;
import org.example.battleship.logic.Game.Kind;
import org.example.battleship.logic.Game.Player;
import org.example.battleship.strategy.ShotStrategy;

/** Повтор партии: тот же посев и те же стратегии воспроизводят журнал и ту же позицию. */
public final class Replay {

    private Replay() {
    }

    /** Перепрогоняет партию из посева и стратегий, сверяя каждое действие с журналом; расхождение — исключение. */
    public static Game play(long seed, ShotStrategy first, ShotStrategy second, List<Action> journal) {
        Game game = new Game(seed);
        game.placeRandomFleet(Player.FIRST);
        game.placeRandomFleet(Player.SECOND);
        for (int index = 0; index < journal.size(); index++) {
            if (game.isOver()) {
                throw new IllegalStateException("Журнал длиннее повтора партии");
            }
            Player current = game.currentPlayer();
            ShotStrategy strategy = current == Player.FIRST ? first : second;
            Cell cell = strategy.nextShot(game);
            Action expected = journal.get(index);
            if (expected.kind() != Kind.SHOOT || expected.player() != current || !expected.cell().equals(cell)) {
                throw new IllegalStateException("Журнал не совпадает с повтором на действии " + index);
            }
            game.shoot(cell);
        }
        return game;
    }
}
