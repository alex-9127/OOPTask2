package org.example.battleship;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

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

    private final Board firstBoard = new Board();
    private final Board secondBoard = new Board();
    private final OpponentView firstView = new OpponentView();
    private final OpponentView secondView = new OpponentView();

    private Player current = Player.FIRST;
    private Player winner;
    private final Random random;

    /** Партия со случайным генератором (без задаваемого зерна). */
    public Game() {
        this(new Random());
    }

    /** Партия с заданным генератором: один посев даёт одну партию. */
    public Game(Random random) {
        this.random = random;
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

    /** Партия завершена. */
    public boolean isOver() {
        return winner != null;
    }

    /** Победитель или null, если партия не завершена. */
    public Player winner() {
        return winner;
    }

    /** Мина бьёт по трём случайным нераскрытым клеткам поля атакующего — как три выстрела владельца мины. */
    private void applyMinePenalty(Player attacker) {
        Player owner = attacker.opponent();
        Board board = boardOf(attacker);
        OpponentView view = viewOf(owner);
        List<Cell> unrevealed = new ArrayList<>();
        for (int x = 0; x < Board.SIZE; x++) {
            for (int y = 0; y < Board.SIZE; y++) {
                Cell cell = new Cell(x, y);
                if (!view.didShot(cell)) {
                    unrevealed.add(cell);
                }
            }
        }
        for (int i = 0; i < 3 && !unrevealed.isEmpty(); i++) {
            Cell cell = unrevealed.remove(random.nextInt(unrevealed.size()));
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
