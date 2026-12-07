package com.snake.persistence;

import com.snake.model.ScoreBoard;
import com.snake.model.ScoreEntry;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Guarda y carga el historial de puntuaciones en un archivo CSV. */
public class ScoreRepository {

    private final Path file;

    public ScoreRepository(Path file) {
        this.file = file;
    }

    /** Ubicación por defecto: {@code ~/.snake-fx/scores.csv}. */
    public static ScoreRepository defaultLocation() {
        return new ScoreRepository(Path.of(System.getProperty("user.home"), ".snake-fx", "scores.csv"));
    }

    /**
     * Carga el historial. Si el archivo no existe devuelve un tablero vacío; las líneas
     * corruptas se omiten en lugar de abortar la carga.
     *
     * @throws IOException si el archivo existe pero no se puede leer
     */
    public ScoreBoard load() throws IOException {
        ScoreBoard board = new ScoreBoard();
        if (!Files.exists(file)) {
            return board;
        }
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            if (line.isBlank()) {
                continue;
            }
            try {
                board.add(ScoreEntry.fromCsv(line));
            } catch (IllegalArgumentException ignored) {
                // línea corrupta: se descarta
            }
        }
        return board;
    }

    /** @throws IOException si no se puede escribir el archivo */
    public void save(ScoreBoard board) throws IOException {
        Path parent = file.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        List<String> lines = new ArrayList<>();
        for (ScoreEntry entry : board.history()) {
            lines.add(entry.toCsv());
        }
        Files.write(file, lines, StandardCharsets.UTF_8);
    }
}
