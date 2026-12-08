package com.snake.model;

/**
 * Registro de una partida terminada.
 *
 * @param name      nombre del jugador (sin comas ni saltos de línea, máx. 16 caracteres)
 * @param score     puntos obtenidos
 * @param level     nivel alcanzado
 * @param timestamp fecha en milisegundos desde epoch
 */
public record ScoreEntry(String name, int score, int level, long timestamp) {

    public static final int MAX_NAME_LENGTH = 16;
    public static final String DEFAULT_NAME = "Anónimo";

    public ScoreEntry {
        name = sanitize(name);
    }

    public static String sanitize(String raw) {
        if (raw == null) {
            return DEFAULT_NAME;
        }
        String clean = raw.replaceAll("[,\\r\\n]", " ").trim();
        if (clean.isEmpty()) {
            return DEFAULT_NAME;
        }
        return clean.length() > MAX_NAME_LENGTH ? clean.substring(0, MAX_NAME_LENGTH) : clean;
    }

    public String toCsv() {
        return name + "," + score + "," + level + "," + timestamp;
    }

    /** @throws IllegalArgumentException si la línea no tiene el formato esperado */
    public static ScoreEntry fromCsv(String line) {
        String[] parts = line.split(",", -1);
        if (parts.length != 4) {
            throw new IllegalArgumentException("Línea inválida: " + line);
        }
        try {
            return new ScoreEntry(parts[0], Integer.parseInt(parts[1].trim()),
                    Integer.parseInt(parts[2].trim()), Long.parseLong(parts[3].trim()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Número inválido en línea: " + line, e);
        }
    }
}
