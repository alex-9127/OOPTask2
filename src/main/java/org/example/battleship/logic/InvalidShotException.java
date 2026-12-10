package org.example.battleship.logic;

/** Недопустимый выстрел: вне поля или в уже обстрелянную клетку. */
public class InvalidShotException extends RuntimeException {

    /** Создаёт исключение с сообщением о недопустимом выстреле. */
    public InvalidShotException(String message) {
        super(message);
    }
}
