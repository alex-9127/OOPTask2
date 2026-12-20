package org.example.battleship.logic;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.example.battleship.logic.Game.Player;
import org.example.battleship.strategy.ShotStrategy;

import static java.util.Comparator.comparing;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.mapping;
import static java.util.stream.Collectors.toList;

/** Турнир стратегий: прогон партий и таблица среднего числа выстрелов до победы на Stream API. */
public final class Tournament {

    private Tournament() {
    }

    /** Строка таблицы: пара стратегий, число партий, победы первой и среднее число выстрелов победителя. */
    public record Row(String first, String second, int games, int firstWins, double averageWinnerShots) {
    }

    private record Spec(ShotStrategy first, ShotStrategy second, long seed) {
    }

    private record Key(String first, String second) {
    }

    /** Гоняет все упорядоченные пары стратегий по gamesPerPair партий последовательно. */
    public static List<Row> run(List<ShotStrategy> strategies, int gamesPerPair, long baseSeed) {
        return run(strategies, gamesPerPair, baseSeed, false);
    }

    /** Гоняет все упорядоченные пары. Параметр parallel определяет последовательность или параллельность запусков. */
    public static List<Row> run(List<ShotStrategy> strategies, int gamesPerPair, long baseSeed, boolean parallel) {
        List<Spec> specs = new ArrayList<>();
        int pairIndex = 0;
        for (ShotStrategy first : strategies) {
            for (ShotStrategy second : strategies) {
                for (int game = 0; game < gamesPerPair; game++) {
                    specs.add(new Spec(first, second, baseSeed + (long) pairIndex * gamesPerPair + game));
                }
                pairIndex++;
            }
        }
        Stream<Spec> stream = parallel ? specs.parallelStream() : specs.stream();
        Map<Key, List<Match.Result>> results = stream
                .collect(groupingBy(
                        s -> new Key(name(s.first()), name(s.second())),
                        mapping(s -> Match.play(s.first(), s.second(), s.seed()), toList())));
        return results.entrySet().stream()
                .map(entry -> row(entry.getKey(), entry.getValue()))
                .sorted(comparing(Row::first).thenComparing(Row::second))
                .toList();
    }

    private static Row row(Key key, List<Match.Result> results) {
        double average = results.stream().mapToInt(Tournament::winnerShots).average().orElse(0);
        int firstWins = (int) results.stream().filter(r -> r.winner() == Player.FIRST).count();
        return new Row(key.first(), key.second(), results.size(), firstWins, average);
    }

    private static int winnerShots(Match.Result result) {
        return result.winner() == Player.FIRST ? result.firstShots() : result.secondShots();
    }

    private static String name(ShotStrategy strategy) {
        return strategy.getClass().getSimpleName();
    }
}
