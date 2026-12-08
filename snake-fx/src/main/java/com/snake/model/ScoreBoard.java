package com.snake.model;

import com.snake.algorithms.Sorting;
import com.snake.structures.DoublyLinkedList;

import java.util.Comparator;

/**
 * Historial de partidas y ranking.
 *
 * <p>El historial se guarda en una {@link DoublyLinkedList} en orden cronológico;
 * el ranking se obtiene ordenando una copia con {@link Sorting#mergeSort}.
 */
public class ScoreBoard {

    /** Más puntos primero; a igual puntaje, más nivel; a igual nivel, la partida más antigua. */
    public static final Comparator<ScoreEntry> RANKING_ORDER = (a, b) -> {
        int byScore = Integer.compare(b.score(), a.score());
        if (byScore != 0) {
            return byScore;
        }
        int byLevel = Integer.compare(b.level(), a.level());
        if (byLevel != 0) {
            return byLevel;
        }
        return Long.compare(a.timestamp(), b.timestamp());
    };

    private final DoublyLinkedList<ScoreEntry> history = new DoublyLinkedList<>();

    public void add(ScoreEntry entry) {
        history.addLast(entry);
    }

    public int size() {
        return history.size();
    }

    /** Todas las partidas en orden cronológico. */
    public Iterable<ScoreEntry> history() {
        return history;
    }

    /** Las mejores {@code limit} partidas, ordenadas con Merge Sort. */
    public ScoreEntry[] ranking(int limit) {
        ScoreEntry[] all = history.toArray(new ScoreEntry[0]);
        Sorting.mergeSort(all, RANKING_ORDER);
        return limit >= all.length ? all : java.util.Arrays.copyOf(all, limit);
    }

    /** Récord personal (mayor puntaje) del jugador, sin distinguir mayúsculas; 0 si no tiene partidas. */
    public int personalBest(String name) {
        String wanted = ScoreEntry.sanitize(name);
        int best = 0;
        for (ScoreEntry entry : history) {
            if (entry.name().equalsIgnoreCase(wanted) && entry.score() > best) {
                best = entry.score();
            }
        }
        return best;
    }
}
