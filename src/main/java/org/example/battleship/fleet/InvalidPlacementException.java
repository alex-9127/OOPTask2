package org.example.battleship.fleet;

/** Нарушение правил расстановки флота. */
public class InvalidPlacementException extends RuntimeException {

    /** Создаёт исключение с сообщением о нарушении правил расстановки. */
    public InvalidPlacementException(String message) {
        super(message);
    }
}
