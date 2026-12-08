package com.snake.ui;

import com.snake.model.CellType;
import com.snake.model.Direction;
import com.snake.model.Point;
import com.snake.model.SnakeGame;
import com.snake.structures.DoublyLinkedList;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/** Dibuja el escenario, la serpiente, la comida, los obstáculos y la ruta sugerida en un Canvas. */
final class BoardRenderer {

    static final int CELL = 28;

    private static final Color GRASS_A = Color.web("#5fb35a");
    private static final Color GRASS_B = Color.web("#56a851");
    private static final Color BODY = Color.web("#3f9a2f");
    private static final Color BODY_EDGE = Color.web("#2d6f22");
    private static final Color HEAD = Color.web("#4cb33a");
    private static final Color STONE = Color.web("#8a8f98");
    private static final Color STONE_EDGE = Color.web("#5d626b");
    private static final Color APPLE = Color.web("#e0382d");
    private static final Color LEAF = Color.web("#2f8f2f");
    private static final Color HINT = Color.web("#ffe066", 0.85);

    void render(GraphicsContext g, SnakeGame game, DoublyLinkedList<Point> hint) {
        drawGrass(g, game);
        drawObstacles(g, game);
        if (hint != null) {
            drawHint(g, hint);
        }
        drawFood(g, game.food());
        drawSnake(g, game);
    }

    private void drawGrass(GraphicsContext g, SnakeGame game) {
        for (int r = 0; r < game.grid().rows(); r++) {
            for (int c = 0; c < game.grid().cols(); c++) {
                g.setFill((r + c) % 2 == 0 ? GRASS_A : GRASS_B);
                g.fillRect(c * CELL, r * CELL, CELL, CELL);
            }
        }
    }

    private void drawObstacles(GraphicsContext g, SnakeGame game) {
        for (int r = 0; r < game.grid().rows(); r++) {
            for (int c = 0; c < game.grid().cols(); c++) {
                if (game.grid().get(r, c) == CellType.OBSTACLE) {
                    g.setFill(STONE);
                    g.fillRoundRect(c * CELL + 2, r * CELL + 2, CELL - 4, CELL - 4, 8, 8);
                    g.setStroke(STONE_EDGE);
                    g.setLineWidth(2);
                    g.strokeRoundRect(c * CELL + 2, r * CELL + 2, CELL - 4, CELL - 4, 8, 8);
                }
            }
        }
    }

    private void drawHint(GraphicsContext g, DoublyLinkedList<Point> hint) {
        g.setFill(HINT);
        for (Point p : hint) {
            g.fillOval(p.col() * CELL + CELL / 2.0 - 4, p.row() * CELL + CELL / 2.0 - 4, 8, 8);
        }
    }

    private void drawFood(GraphicsContext g, Point food) {
        if (food == null) {
            return;
        }
        double x = food.col() * CELL;
        double y = food.row() * CELL;
        g.setFill(APPLE);
        g.fillOval(x + 4, y + 6, CELL - 8, CELL - 9);
        g.setFill(LEAF);
        g.fillOval(x + CELL / 2.0, y + 2, 8, 5);
    }

    private void drawSnake(GraphicsContext g, SnakeGame game) {
        Point head = game.head();
        for (Point p : game.body()) {
            if (p.equals(head)) {
                continue;
            }
            g.setFill(BODY);
            g.fillRoundRect(p.col() * CELL + 2, p.row() * CELL + 2, CELL - 4, CELL - 4, 8, 8);
            g.setStroke(BODY_EDGE);
            g.setLineWidth(2);
            g.strokeRoundRect(p.col() * CELL + 2, p.row() * CELL + 2, CELL - 4, CELL - 4, 8, 8);
        }
        drawHead(g, head, game.direction());
    }

    private void drawHead(GraphicsContext g, Point head, Direction dir) {
        double x = head.col() * CELL;
        double y = head.row() * CELL;
        g.setFill(HEAD);
        g.fillRoundRect(x + 1, y + 1, CELL - 2, CELL - 2, 14, 14);
        g.setStroke(BODY_EDGE);
        g.setLineWidth(2);
        g.strokeRoundRect(x + 1, y + 1, CELL - 2, CELL - 2, 14, 14);

        double cx = x + CELL / 2.0;
        double cy = y + CELL / 2.0;
        double fx = dir.dCol();   // vector hacia adelante (x, y)
        double fy = dir.dRow();
        double px = -fy;          // vector perpendicular
        double py = fx;
        for (int side = -1; side <= 1; side += 2) {
            double ex = cx + fx * 5 + px * 5 * side;
            double ey = cy + fy * 5 + py * 5 * side;
            g.setFill(Color.WHITE);
            g.fillOval(ex - 3.5, ey - 3.5, 7, 7);
            g.setFill(Color.BLACK);
            g.fillOval(ex + fx * 1.5 - 1.5, ey + fy * 1.5 - 1.5, 3, 3);
        }
    }
}
