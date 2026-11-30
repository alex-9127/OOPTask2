package org.example.battleship;

/** Недопустимый ход подлодки. */
public class InvalidMoveException extends RuntimeException {

    /** Создаёт исключение с сообщением о недопустимом ходе. */
    public InvalidMoveException(String message) {
        super(message);
    }
}
