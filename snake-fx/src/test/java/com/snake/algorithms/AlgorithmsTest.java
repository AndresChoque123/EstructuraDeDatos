package com.snake.algorithms;

import com.snake.model.CellType;
import com.snake.model.Point;
import com.snake.structures.DoublyLinkedList;
import com.snake.structures.Matrix;
import org.junit.Test;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Random;

import static org.junit.Assert.*;

public class AlgorithmsTest {

    @Test
    public void mergeSortSortsRandomArrays() {
        Random random = new Random(42);
        for (int n = 0; n < 60; n++) {
            Integer[] data = new Integer[n];
            for (int i = 0; i < n; i++) {
                data[i] = random.nextInt(50);
            }
            Integer[] expected = data.clone();
            Arrays.sort(expected);
            Sorting.mergeSort(data, Comparator.naturalOrder());
            assertArrayEquals(expected, data);
        }
    }

    @Test
    public void mergeSortIsStable() {
        String[] data = {"b1", "a1", "b2", "a2", "b3"};
        Sorting.mergeSort(data, Comparator.comparing((String s) -> s.charAt(0)));
        assertArrayEquals(new String[]{"a1", "a2", "b1", "b2", "b3"}, data);
    }

    @Test
    public void mergeSortHandlesEmptyAndSingle() {
        Integer[] empty = {};
        Sorting.mergeSort(empty, Comparator.naturalOrder());
        Integer[] one = {7};
        Sorting.mergeSort(one, Comparator.naturalOrder());
        assertEquals(Integer.valueOf(7), one[0]);
    }

    @Test
    public void countReachableOnEmptyGridCountsEveryCell() {
        Matrix<CellType> grid = new Matrix<>(5, 6, CellType.EMPTY);
        assertEquals(30, GridAlgorithms.countReachable(grid, new Point(0, 0)));
    }

    @Test
    public void countReachableStopsAtWall() {
        Matrix<CellType> grid = new Matrix<>(4, 4, CellType.EMPTY);
        for (int r = 0; r < 4; r++) {
            grid.set(r, 2, CellType.OBSTACLE); // muro vertical completo
        }
        assertEquals(8, GridAlgorithms.countReachable(grid, new Point(0, 0)));
    }

    @Test
    public void findPathReachesTargetAvoidingObstacles() {
        Matrix<CellType> grid = new Matrix<>(5, 5, CellType.EMPTY);
        grid.set(2, 1, CellType.OBSTACLE);
        grid.set(2, 2, CellType.OBSTACLE);
        grid.set(2, 3, CellType.OBSTACLE);
        Point start = new Point(0, 2);
        Point target = new Point(4, 2);

        DoublyLinkedList<Point> path = GridAlgorithms.findPath(grid, start, target);

        assertNotNull(path);
        assertEquals(target, path.getLast());
        Point previous = start;
        for (Point p : path) {
            assertEquals("pasos de una celda", 1, previous.manhattan(p));
            assertNotEquals(CellType.OBSTACLE, grid.get(p.row(), p.col()));
            previous = p;
        }
    }

    @Test
    public void findPathReturnsNullWhenBlocked() {
        Matrix<CellType> grid = new Matrix<>(3, 3, CellType.EMPTY);
        grid.set(0, 1, CellType.OBSTACLE);
        grid.set(1, 0, CellType.OBSTACLE);
        grid.set(1, 1, CellType.OBSTACLE);
        assertNull(GridAlgorithms.findPath(grid, new Point(0, 0), new Point(2, 2)));
    }
}
