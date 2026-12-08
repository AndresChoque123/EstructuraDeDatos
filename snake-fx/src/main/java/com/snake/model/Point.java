package com.snake.model;

/** Posición (fila, columna) en el tablero. Inmutable. */
public record Point(int row, int col) {

    public Point move(Direction direction) {
        return new Point(row + direction.dRow(), col + direction.dCol());
    }

    public int manhattan(Point other) {
        return Math.abs(row - other.row) + Math.abs(col - other.col);
    }
}
