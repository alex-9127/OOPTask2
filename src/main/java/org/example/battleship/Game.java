package org.example.battleship;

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

    /** Ставит корабль на поле указанной стороны. */
    public void place(Player player, Ship ship) {
        boardOf(player).place(ship);
    }

    /** Выстрел текущей стороны: промах передаёт ход, попадание и потопление оставляют, гибель всего флота завершает партию. */
    public ShotResult shoot(Cell cell) {
        if (isOver()) {
            throw new IllegalStateException("Игра окончена");
        }
        Board target = boardOf(current.opponent());
        ShotResult result = target.shoot(cell);
        viewOf(current).shoot(cell, result);
        if (target.allSunk()) {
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

    private Board boardOf(Player player) {
        return player == Player.FIRST ? firstBoard : secondBoard;
    }

    private OpponentView viewOf(Player player) {
        return player == Player.FIRST ? firstView : secondView;
    }
}
