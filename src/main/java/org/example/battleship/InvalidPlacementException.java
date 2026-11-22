package org.example.battleship;

/** Нарушение правил расстановки флота. */
public class InvalidPlacementException extends RuntimeException {

    public InvalidPlacementException(String message) {
        super(message);
    }
}
