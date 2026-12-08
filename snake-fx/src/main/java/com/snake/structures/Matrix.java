package com.snake.structures;

/**
 * Matriz bidimensional genérica de tamaño fijo.
 *
 * <p>Representa el <b>escenario</b> del juego: cada celda guarda qué hay en ella
 * (vacío, serpiente, comida u obstáculo). Permite saber en O(1) qué hay en una
 * posición, lo que hace barata la detección de colisiones.
 *
 * @param <T> tipo de las celdas
 */
public final class Matrix<T> {

    private final Object[][] data;
    private final int rows;
    private final int cols;

    public Matrix(int rows, int cols, T initial) {
        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException("Las dimensiones deben ser positivas");
        }
        this.rows = rows;
        this.cols = cols;
        this.data = new Object[rows][cols];
        fill(initial);
    }

    public int rows() {
        return rows;
    }

    public int cols() {
        return cols;
    }

    public boolean inBounds(int row, int col) {
        return row >= 0 && row < rows && col >= 0 && col < cols;
    }

    @SuppressWarnings("unchecked")
    public T get(int row, int col) {
        checkBounds(row, col);
        return (T) data[row][col];
    }

    public void set(int row, int col, T value) {
        checkBounds(row, col);
        data[row][col] = value;
    }

    public void fill(T value) {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                data[r][c] = value;
            }
        }
    }

    private void checkBounds(int row, int col) {
        if (!inBounds(row, col)) {
            throw new IndexOutOfBoundsException("Celda fuera del tablero: (" + row + ", " + col + ")");
        }
    }
}
