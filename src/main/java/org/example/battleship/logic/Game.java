package org.example.battleship.logic;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.example.battleship.Cell;
import org.example.battleship.fleet.Fleet;
import org.example.battleship.fleet.Ship;

/** Судья партии: владеет полями и знаниями обоих игроков, ведёт ходы и определяет победителя. */
public final class Game {

    /** Сторона партии. */
    public enum Player {
        FIRST,
        SECOND;

        /** Противник этой стороны. */
        public Player opponent() {
            return this == FIRST ? SECOND : FIRST;
        }
    }

    /** Тип действия в журнале. */
    public enum Kind {
        SHOOT,
        MOVE,
        SWEEP
    }

    /** Запись журнала: кто, что, куда; результат выстрела или null для хода и траления. */
    public record Action(Player player, Kind kind, Cell cell, ShotResult result) {
    }

    private final Board firstBoard = new Board();
    private final Board secondBoard = new Board();
    private final OpponentView firstView = new OpponentView();
    private final OpponentView secondView = new OpponentView();

    private Player current = Player.FIRST;
    private Player winner;

    private final long rngSeed;
    private final Random random;
    private final List<Action> journal = new ArrayList<>();

    /** Партия без задаваемого зерна. */
    public Game() {
        this(new Random().nextLong());
    }

    /** Партия с заданным зерном для случайного генератора. */
    public Game(long seed) {
        this.rngSeed = seed;
        this.random = new Random(seed);
    }

    /** Ставит корабль на поле указанной стороны. */
    public void place(Player player, Ship ship) {
        boardOf(player).place(ship);
    }

    /** Ставит мину на поле указанной стороны. */
    public void placeMine(Player player, Cell cell) {
        boardOf(player).placeMine(cell);
    }

    /** Случайная расстановка флота, подлодки и мин указанной стороны общим генератором партии. */
    public void placeRandomFleet(Player player) {
        Fleet.placeRandom(boardOf(player), random);
    }

    /** Перемещение подлодки текущей стороны на соседнюю свободную клетку; ход передаётся противнику. */
    public void moveSubmarine(Cell to) {
        if (isOver()) {
            throw new IllegalStateException("Игра окончена");
        }
        boardOf(current).moveSubmarine(to);
        journal.add(new Action(current, Kind.MOVE, to, null));
        current = current.opponent();
    }

    /** Траление: раскрывает 5 клеток в паттерне «+» на поле противника и обезвреживает мины без взрыва; ход передаётся. */
    public void sweep(Cell center) {
        if (isOver()) {
            throw new IllegalStateException("Игра окончена");
        }
        Board target = boardOf(current.opponent());
        OpponentView view = viewOf(current);
        for (Cell cell : plusPattern(center)) {
            if (Board.outOfBounds(cell) || view.didShot(cell)) {
                continue;
            }
            if (target.defuseMine(cell)) {
                view.shoot(cell, target.shoot(cell));
            } else {
                view.shoot(cell, ShotResult.NO_MINE);
            }
        }
        journal.add(new Action(current, Kind.SWEEP, center, null));
        current = current.opponent();
    }

    private static List<Cell> plusPattern(Cell center) {
        return List.of(
                center,
                new Cell(center.x() + 1, center.y()),
                new Cell(center.x() - 1, center.y()),
                new Cell(center.x(), center.y() + 1),
                new Cell(center.x(), center.y() - 1));
    }

    /** Выстрел текущей стороны: промах передаёт ход, попадание и потопление оставляют, гибель всего флота завершает партию. */
    public ShotResult shoot(Cell cell) {
        if (isOver()) {
            throw new IllegalStateException("Игра окончена");
        }
        Player actor = current;
        Board target = boardOf(current.opponent());
        ShotResult result = target.shoot(cell);
        viewOf(current).shoot(cell, result);
        if (result == ShotResult.MINE) {
            applyMinePenalty(current);
            if (!isOver()) {
                current = current.opponent();
            }
        } else if (target.allSunk()) {
            winner = current;
        } else if (result == ShotResult.MISS) {
            current = current.opponent();
        }
        journal.add(new Action(actor, Kind.SHOOT, cell, result));
        return result;
    }

    /** Чья сторона сейчас ходит. */
    public Player currentPlayer() {
        return current;
    }

    /** Противоположный игрок. */
    public Player opponentPlayer() {
        return current == Player.FIRST ? Player.SECOND : Player.FIRST;
    }

    /** Знание указанной стороны о поле противника. */
    public OpponentView view(Player player) {
        return viewOf(player);
    }

    /** Зерно случайного генератора. */
    public long seed() {
        return rngSeed;
    }

    /** Партия завершена. */
    public boolean isOver() {
        return winner != null;
    }

    /** Победитель или null, если партия не завершена. */
    public Player winner() {
        return winner;
    }

    /** Журнал действий партии в порядке совершения; список неизменяемый. */
    public List<Action> journal() {
        return List.copyOf(journal);
    }

    /** Случайная клетка, по которой указанная сторона ещё не стреляла, или null, если таких не осталось. */
    public Cell randomUnshotCell(Player player) {
        List<Cell> cells = randomUnshotCells(player, 1);
        return cells.isEmpty() ? null : cells.getFirst();
    }

    /** Выбор из одного снимка нераскрытых клеток: отметки, появившиеся между выстрелами, не влияют на выбор. */
    private List<Cell> randomUnshotCells(Player player, int count) {
        OpponentView view = viewOf(player);
        List<Cell> unshot = new ArrayList<>();
        for (int x = 0; x < Board.SIZE; x++) {
            for (int y = 0; y < Board.SIZE; y++) {
                Cell cell = new Cell(x, y);
                if (!view.didShot(cell)) {
                    unshot.add(cell);
                }
            }
        }
        List<Cell> picked = new ArrayList<>();
        for (int i = 0; i < count && !unshot.isEmpty(); i++) {
            picked.add(unshot.remove(random.nextInt(unshot.size())));
        }
        return picked;
    }

    /** Мина бьёт по трём случайным нераскрытым клеткам поля атакующего — как три выстрела владельца мины. */
    private void applyMinePenalty(Player attacker) {
        Player owner = attacker.opponent();
        Board board = boardOf(attacker);
        OpponentView view = viewOf(owner);
        for (Cell cell : randomUnshotCells(owner, 3)) {
            view.shoot(cell, board.shoot(cell));
        }
        if (board.allSunk()) {
            winner = owner;
        }
    }

    private Board boardOf(Player player) {
        return player == Player.FIRST ? firstBoard : secondBoard;
    }

    private OpponentView viewOf(Player player) {
        return player == Player.FIRST ? firstView : secondView;
    }
}
