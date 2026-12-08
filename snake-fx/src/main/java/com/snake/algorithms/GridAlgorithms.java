package com.snake.algorithms;

import com.snake.model.CellType;
import com.snake.model.Direction;
import com.snake.model.Point;
import com.snake.structures.DoublyLinkedList;
import com.snake.structures.Matrix;

import java.util.Arrays;
import java.util.Comparator;

/**
 * Algoritmos recursivos sobre el escenario.
 * Ambos son DFS (búsqueda en profundidad) con marcado de celdas visitadas.
 */
public final class GridAlgorithms {

    private GridAlgorithms() {
    }

    /**
     * Cuenta las celdas alcanzables desde {@code start} (incluida) sin atravesar obstáculos
     * ni la serpiente (flood fill recursivo). Se usa para garantizar que al generar
     * obstáculos no se encierren zonas del tablero.
     *
     * <p>Tiempo O(R·C); espacio O(R·C) por la matriz de visitados y la pila de recursión.
     */
    public static int countReachable(Matrix<CellType> grid, Point start) {
        boolean[][] visited = new boolean[grid.rows()][grid.cols()];
        visited[start.row()][start.col()] = true;
        int total = 1;
        for (Direction d : Direction.values()) {
            Point n = start.move(d);
            total += flood(grid, n.row(), n.col(), visited);
        }
        return total;
    }

    private static int flood(Matrix<CellType> grid, int row, int col, boolean[][] visited) {
        // Casos base: fuera del tablero, ya visitada o bloqueada.
        if (!grid.inBounds(row, col) || visited[row][col] || isBlocked(grid.get(row, col))) {
            return 0;
        }
        visited[row][col] = true;
        int total = 1;
        for (Direction d : Direction.values()) {
            total += flood(grid, row + d.dRow(), col + d.dCol(), visited);
        }
        return total;
    }

    /**
     * Busca una ruta de {@code start} a {@code target} esquivando obstáculos y cuerpo
     * mediante DFS recursivo con retroceso (backtracking). Los vecinos se exploran primero
     * hacia el objetivo (menor distancia Manhattan), lo que suele dar rutas cortas,
     * aunque no garantiza la más corta (para eso se usaría BFS con cola).
     *
     * @return lista con las celdas del camino (sin {@code start}, con {@code target}),
     *         o {@code null} si no existe ruta
     */
    public static DoublyLinkedList<Point> findPath(Matrix<CellType> grid, Point start, Point target) {
        boolean[][] visited = new boolean[grid.rows()][grid.cols()];
        DoublyLinkedList<Point> path = new DoublyLinkedList<>();
        visited[start.row()][start.col()] = true;
        return dfs(grid, start, target, visited, path) ? path : null;
    }

    private static boolean dfs(Matrix<CellType> grid, Point current, Point target,
                               boolean[][] visited, DoublyLinkedList<Point> path) {
        if (current.equals(target)) { // caso base: llegamos
            return true;
        }
        Direction[] order = Direction.values();
        Arrays.sort(order, Comparator.comparingInt((Direction d) -> current.move(d).manhattan(target)));
        for (Direction d : order) {
            Point next = current.move(d);
            if (!grid.inBounds(next.row(), next.col()) || visited[next.row()][next.col()]
                    || isBlocked(grid.get(next.row(), next.col()))) {
                continue;
            }
            visited[next.row()][next.col()] = true;
            path.addLast(next);
            if (dfs(grid, next, target, visited, path)) { // caso recursivo
                return true;
            }
            path.removeLast(); // retroceso
        }
        return false;
    }

    private static boolean isBlocked(CellType type) {
        return type == CellType.OBSTACLE || type == CellType.SNAKE;
    }
}
