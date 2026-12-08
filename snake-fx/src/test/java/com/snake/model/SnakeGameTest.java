package com.snake.model;

import com.snake.algorithms.GridAlgorithms;
import org.junit.Test;

import java.util.Random;

import static org.junit.Assert.*;

public class SnakeGameTest {

    private SnakeGame newGame(int level) {
        return new SnakeGame(20, 20, level, new Random(7));
    }

    private int count(SnakeGame game, CellType type) {
        int n = 0;
        for (int r = 0; r < game.grid().rows(); r++) {
            for (int c = 0; c < game.grid().cols(); c++) {
                if (game.grid().get(r, c) == type) {
                    n++;
                }
            }
        }
        return n;
    }

    @Test
    public void startsWithThreeSegmentsOneFoodAndNoObstaclesAtLevelOne() {
        SnakeGame game = newGame(1);
        assertEquals(3, game.length());
        assertEquals(3, count(game, CellType.SNAKE));
        assertEquals(1, count(game, CellType.FOOD));
        assertEquals(0, count(game, CellType.OBSTACLE));
        assertEquals(GameState.RUNNING, game.state());
    }

    @Test
    public void higherStartLevelHasMoreObstacles() {
        SnakeGame game = newGame(3);
        assertTrue(count(game, CellType.OBSTACLE) > 0);
        assertTrue(count(game, CellType.OBSTACLE) <= 2 * SnakeGame.OBSTACLES_PER_LEVEL);
    }

    @Test
    public void obstaclesNeverIsolateFreeCells() {
        for (int seed = 0; seed < 25; seed++) {
            SnakeGame game = new SnakeGame(20, 20, SnakeGame.MAX_LEVEL, new Random(seed));
            int free = count(game, CellType.EMPTY) + count(game, CellType.FOOD) + 1; // +1: la cabeza
            assertEquals("semilla " + seed, free, GridAlgorithms.countReachable(game.grid(), game.head()));
        }
    }

    @Test
    public void snakeMovesForwardKeepingLength() {
        SnakeGame game = newGame(1);
        Point head = game.head();
        game.tick();
        assertEquals(new Point(head.row(), head.col() + 1), game.head());
        assertEquals(3, game.length());
        assertEquals(3, count(game, CellType.SNAKE));
    }

    @Test
    public void hittingWallEndsGame() {
        SnakeGame game = newGame(1);
        for (int i = 0; i < 40 && game.state() == GameState.RUNNING; i++) {
            game.tick();
        }
        assertEquals(GameState.GAME_OVER, game.state());
    }

    @Test
    public void reverseTurnIsIgnored() {
        SnakeGame game = newGame(1);
        game.queueDirection(Direction.LEFT); // contraria a RIGHT
        Point head = game.head();
        game.tick();
        assertEquals(new Point(head.row(), head.col() + 1), game.head());
        assertEquals(GameState.RUNNING, game.state());
    }

    @Test
    public void queuedTurnsAreExecutedInOrder() {
        SnakeGame game = newGame(1);
        Point head = game.head();
        game.queueDirection(Direction.UP);
        game.queueDirection(Direction.LEFT);
        game.tick(); // sube
        assertEquals(new Point(head.row() - 1, head.col()), game.head());
        game.tick(); // luego izquierda
        assertEquals(new Point(head.row() - 1, head.col() - 1), game.head());
    }

    @Test
    public void eatingFoodGrowsAndScores() {
        SnakeGame game = newGame(1);
        // Coloca la comida justo delante de la cabeza (en la fila de la serpiente).
        Point oldFood = game.food();
        game.grid().set(oldFood.row(), oldFood.col(), CellType.EMPTY);
        Point ahead = game.head().move(Direction.RIGHT);
        game.grid().set(ahead.row(), ahead.col(), CellType.FOOD);

        game.tick();

        assertEquals(4, game.length());
        assertEquals(10, game.score());
        assertEquals(1, game.foodsEaten());
        assertEquals(1, count(game, CellType.FOOD));
    }

    @Test
    public void crossingOwnBodyEndsGame() {
        SnakeGame game = newGame(1);
        // Alarga la serpiente comiendo en línea recta y luego gira sobre sí misma.
        for (int i = 0; i < 4; i++) {
            Point ahead = game.head().move(Direction.RIGHT);
            Point f = game.food();
            game.grid().set(f.row(), f.col(), CellType.EMPTY);
            game.grid().set(ahead.row(), ahead.col(), CellType.FOOD);
            game.tick();
        }
        assertEquals(7, game.length());
        game.queueDirection(Direction.DOWN);
        game.tick();
        game.queueDirection(Direction.LEFT);
        game.tick();
        game.queueDirection(Direction.UP);
        game.tick(); // vuelve a la fila del cuerpo
        assertEquals(GameState.GAME_OVER, game.state());
    }

    @Test
    public void levelUpAfterFiveFoodsAddsObstaclesAndSpeed() {
        SnakeGame game = newGame(1);
        int initialTick = game.tickMillis();
        for (int i = 0; i < SnakeGame.FOODS_PER_LEVEL; i++) {
            Point f = game.food();
            game.grid().set(f.row(), f.col(), CellType.EMPTY);
            Point ahead = game.head().move(game.direction());
            if (!game.grid().inBounds(ahead.row(), ahead.col())) {
                game.queueDirection(Direction.DOWN);
                game.tick();
                ahead = game.head().move(game.direction());
            }
            game.grid().set(ahead.row(), ahead.col(), CellType.FOOD);
            game.tick();
            assertEquals(GameState.RUNNING, game.state());
        }
        assertEquals(2, game.level());
        assertTrue(count(game, CellType.OBSTACLE) > 0);
        assertTrue(game.tickMillis() < initialTick);
    }

    @Test
    public void tickMillisNeverDropsBelowMinimum() {
        SnakeGame game = newGame(SnakeGame.MAX_LEVEL);
        assertTrue(game.tickMillis() >= 60);
    }

    @Test
    public void tickAfterGameOverDoesNothing() {
        SnakeGame game = newGame(1);
        for (int i = 0; i < 40; i++) {
            game.tick();
        }
        Point head = game.head();
        game.tick();
        assertEquals(head, game.head());
    }

    @Test(expected = IllegalArgumentException.class)
    public void invalidLevelIsRejected() {
        newGame(0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void tooSmallBoardIsRejected() {
        new SnakeGame(5, 5, 1, new Random());
    }
}
