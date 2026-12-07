package com.snake.model;

import com.snake.algorithms.GridAlgorithms;
import com.snake.structures.DoublyLinkedList;
import com.snake.structures.LinkedQueue;
import com.snake.structures.Matrix;

import java.util.Random;

/**
 * Lógica pura del juego (sin dependencias de JavaFX, por lo que es fácil de probar).
 *
 * <p>Estructuras de datos utilizadas:
 * <ul>
 *   <li>{@link DoublyLinkedList}: cuerpo de la serpiente (cabeza al inicio, cola al final).</li>
 *   <li>{@link LinkedQueue}: movimientos pendientes introducidos por el jugador.</li>
 *   <li>{@link Matrix}: escenario con el contenido de cada celda.</li>
 * </ul>
 *
 * <p>Reglas: la serpiente crece al comer; chocar con pared, obstáculo o su propio cuerpo
 * termina la partida; cada {@value #FOODS_PER_LEVEL} comidas sube de nivel (más obstáculos
 * y más velocidad). Se gana al llenar todo el tablero.
 */
public final class SnakeGame {

    public static final int FOODS_PER_LEVEL = 5;
    public static final int MAX_LEVEL = 5;
    public static final int OBSTACLES_PER_LEVEL = 4;

    private static final int INITIAL_LENGTH = 3;
    private static final int MAX_PENDING_MOVES = 3;
    /** Los obstáculos no aparecen a menos de esta distancia (Manhattan) de la cabeza. */
    private static final int SAFE_DISTANCE = 3;
    private static final int PLACEMENT_ATTEMPTS = 60;

    private static final int BASE_TICK_MILLIS = 170;
    private static final int MIN_TICK_MILLIS = 60;

    private final Matrix<CellType> grid;
    private final DoublyLinkedList<Point> body = new DoublyLinkedList<>();
    private final LinkedQueue<Direction> pendingMoves = new LinkedQueue<>();
    private final Random random;

    private Direction direction = Direction.RIGHT;
    private Point food;
    private int score;
    private int level;
    private int foodsEaten;
    private GameState state = GameState.RUNNING;

    public SnakeGame(int rows, int cols, int startLevel, Random random) {
        if (rows < 8 || cols < 8) {
            throw new IllegalArgumentException("El tablero debe ser de al menos 8x8");
        }
        if (startLevel < 1 || startLevel > MAX_LEVEL) {
            throw new IllegalArgumentException("El nivel debe estar entre 1 y " + MAX_LEVEL);
        }
        this.random = random;
        this.level = startLevel;
        this.grid = new Matrix<>(rows, cols, CellType.EMPTY);

        int midRow = rows / 2;
        for (int i = 0; i < INITIAL_LENGTH; i++) {
            Point p = new Point(midRow, INITIAL_LENGTH - i);
            body.addLast(p);
            grid.set(p.row(), p.col(), CellType.SNAKE);
        }
        placeObstacles((startLevel - 1) * OBSTACLES_PER_LEVEL);
        spawnFood();
    }

    /**
     * Encola un cambio de dirección. Se ignora si es igual o contrario a la última
     * dirección programada (evita giros de 180° y duplicados) o si la cola está llena.
     */
    public void queueDirection(Direction requested) {
        if (state != GameState.RUNNING || pendingMoves.size() >= MAX_PENDING_MOVES) {
            return;
        }
        Direction last = pendingMoves.isEmpty() ? direction : pendingMoves.peekLast();
        if (requested == last || requested.isOpposite(last)) {
            return;
        }
        pendingMoves.enqueue(requested);
    }

    /** Avanza el juego un paso. No hace nada si la partida ya terminó. */
    public void tick() {
        if (state != GameState.RUNNING) {
            return;
        }
        if (!pendingMoves.isEmpty()) {
            direction = pendingMoves.dequeue();
        }

        Point next = head().move(direction);
        if (!grid.inBounds(next.row(), next.col())) {
            state = GameState.GAME_OVER;
            return;
        }

        CellType target = grid.get(next.row(), next.col());
        boolean grows = target == CellType.FOOD;
        // La cola se libera en este mismo tick, así que moverse a su celda es legal si no crece.
        boolean hitsBody = target == CellType.SNAKE && !(!grows && next.equals(body.getLast()));
        if (target == CellType.OBSTACLE || hitsBody) {
            state = GameState.GAME_OVER;
            return;
        }

        if (!grows) {
            Point tail = body.removeLast();
            grid.set(tail.row(), tail.col(), CellType.EMPTY);
        }
        body.addFirst(next);
        grid.set(next.row(), next.col(), CellType.SNAKE);

        if (grows) {
            score += 10 * level;
            foodsEaten++;
            if (foodsEaten % FOODS_PER_LEVEL == 0 && level < MAX_LEVEL) {
                level++;
                placeObstacles(OBSTACLES_PER_LEVEL);
            }
            if (!spawnFood()) {
                state = GameState.WON;
            }
        }
    }

    /** Milisegundos entre ticks: la velocidad aumenta con el nivel y con cada comida. */
    public int tickMillis() {
        int millis = BASE_TICK_MILLIS - 12 * (level - 1) - 2 * foodsEaten;
        return Math.max(MIN_TICK_MILLIS, millis);
    }

    // ------------------------------------------------------------------ generación

    /** Coloca comida en una celda vacía al azar. Devuelve {@code false} si no queda espacio. */
    private boolean spawnFood() {
        int empty = 0;
        for (int r = 0; r < grid.rows(); r++) {
            for (int c = 0; c < grid.cols(); c++) {
                if (grid.get(r, c) == CellType.EMPTY) {
                    empty++;
                }
            }
        }
        if (empty == 0) {
            food = null;
            return false;
        }
        int pick = random.nextInt(empty);
        for (int r = 0; r < grid.rows(); r++) {
            for (int c = 0; c < grid.cols(); c++) {
                if (grid.get(r, c) == CellType.EMPTY && pick-- == 0) {
                    food = new Point(r, c);
                    grid.set(r, c, CellType.FOOD);
                    return true;
                }
            }
        }
        return false; // inalcanzable
    }

    /**
     * Coloca hasta {@code count} obstáculos al azar. Cada candidato se acepta solo si no
     * deja celdas aisladas: se compara, con un recorrido recursivo, cuántas celdas son
     * alcanzables desde la cabeza antes y después de colocarlo.
     */
    private void placeObstacles(int count) {
        int reachable = GridAlgorithms.countReachable(grid, head());
        for (int placed = 0; placed < count; placed++) {
            for (int attempt = 0; attempt < PLACEMENT_ATTEMPTS; attempt++) {
                int r = random.nextInt(grid.rows());
                int c = random.nextInt(grid.cols());
                if (grid.get(r, c) != CellType.EMPTY || head().manhattan(new Point(r, c)) <= SAFE_DISTANCE) {
                    continue;
                }
                grid.set(r, c, CellType.OBSTACLE);
                int after = GridAlgorithms.countReachable(grid, head());
                if (after == reachable - 1) {
                    reachable = after;
                    break;
                }
                grid.set(r, c, CellType.EMPTY); // aislaría celdas: se descarta
            }
        }
    }

    // ------------------------------------------------------------------ consultas

    public Matrix<CellType> grid() {
        return grid;
    }

    public Iterable<Point> body() {
        return body;
    }

    public Point head() {
        return body.getFirst();
    }

    public int length() {
        return body.size();
    }

    public Point food() {
        return food;
    }

    public Direction direction() {
        return direction;
    }

    public int score() {
        return score;
    }

    public int level() {
        return level;
    }

    public int foodsEaten() {
        return foodsEaten;
    }

    public GameState state() {
        return state;
    }
}
