package org.example.battleship;

/** Недопустимый выстрел: вне поля или в уже обстрелянную клетку. */
public class InvalidShotException extends RuntimeException {

    public InvalidShotException(String message) {
        super(message);
    }
}
