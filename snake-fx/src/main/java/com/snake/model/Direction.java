package com.snake.model;

/** Direcciones posibles de movimiento de la serpiente. */
public enum Direction {
    UP(-1, 0),
    DOWN(1, 0),
    LEFT(0, -1),
    RIGHT(0, 1);

    private final int dRow;
    private final int dCol;

    Direction(int dRow, int dCol) {
        this.dRow = dRow;
        this.dCol = dCol;
    }

    public int dRow() {
        return dRow;
    }

    public int dCol() {
        return dCol;
    }

    /** {@code true} si {@code other} es exactamente la dirección contraria (giro de 180°). */
    public boolean isOpposite(Direction other) {
        return dRow == -other.dRow && dCol == -other.dCol;
    }
}
