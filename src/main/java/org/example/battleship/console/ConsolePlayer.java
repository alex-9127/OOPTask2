package org.example.battleship.console;

import java.util.Scanner;

import org.example.battleship.Cell;

/** Ввод человека за консолью: выбор действия и координат. */
public final class ConsolePlayer {

    private final Scanner scanner;

    /** Игрок, читающий ходы из переданного источника ввода. */
    public ConsolePlayer(Scanner scanner) {
        this.scanner = scanner;
    }

    /** Спрашивает действие хода: shoot, move или sweep. */
    public String askAction() {
        System.out.println("Введите действие: ");
        System.out.println("0 - выстрел: ");
        System.out.println("1 - переместить подлодку: ");
        System.out.println("2 - разведать мины: ");
        try {
            return new String[]{"shoot", "move", "sweep"}[Integer.parseInt(scanner.nextLine().trim())];
        } catch (ArrayIndexOutOfBoundsException | NumberFormatException e) {
            return "";
        }
    }

    /** Спрашивает координаты клетки: два числа x y через пробел, повторяет запрос до корректного ввода. */
    public Cell askCell(String action) {
        while (true) {
            switch (action) {
                case "shoot" -> {
                    System.out.println("Введите координаты, куда хотите произвести выстрел:");
                }
                case "move" -> {
                    System.out.println("Введите координаты, куда хотите перенести подлодку:");
                }
                case "sweep" -> {
                    System.out.println("Введите координаты, которые хотите проверить на мины.");
                    System.out.println("Прибор проверит указанную клетку и 4 соседние по стороне клетки:");
                }
            }
            String[] parts = scanner.nextLine().trim().split("\\s+");
            if (parts.length == 2) {
                try {
                    return new Cell(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
                } catch (NumberFormatException ignored) {
                }
            }
            System.out.println("Некорректные координаты; попробуйте ещё раз:");
        }
    }
}
