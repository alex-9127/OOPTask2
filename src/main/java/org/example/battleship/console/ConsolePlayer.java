package org.example.battleship.console;

import java.util.Scanner;

import org.example.battleship.Cell;
import org.example.battleship.fleet.Orientation;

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
                case "shoot" -> System.out.println("Введите координаты, куда хотите произвести выстрел:");
                case "move" -> System.out.println("Введите координаты, куда хотите перенести подлодку:");
                case "sweep" -> {
                    System.out.println("Введите координаты, которые хотите проверить на мины.");
                    System.out.println("Прибор проверит указанную клетку и 4 соседние по стороне клетки:");
                }
                case "place" -> System.out.println("Введите координаты левой верхней клетки корабля или клетки мины.");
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

    /** Спрашивает ориентацию корабля: h или v, повторяет запрос до корректного ввода. */
    public Orientation askOrientation() {
        while (true) {
            System.out.println("Введите ориентацию корабля (h - горизонтально, v - вертикально)");
            String input = scanner.nextLine().trim();
            if (input.equals("h")) {
                return Orientation.HORIZONTAL;
            }
            if (input.equals("v")) {
                return Orientation.VERTICAL;
            }
            System.out.println("Неверная ориентация - нужно ввести h или v");
        }
    }

    /** Спрашивает путь файла для сохранения партии. */
    public String askSavePath() {
        System.out.println("Введите путь файла для сохранения данной партии:");
        return scanner.nextLine().trim();
    }

    /** Спрашивает путь файла для загрузки и повтора партии. */
    public String askLoadPath() {
        System.out.println("Введите путь файла, из которого требуется загрузить партию:");
        return scanner.nextLine().trim();
    }
}
