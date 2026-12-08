package com.snake.ui;

import com.snake.algorithms.GridAlgorithms;
import com.snake.model.Direction;
import com.snake.model.GameState;
import com.snake.model.Point;
import com.snake.model.ScoreEntry;
import com.snake.model.SnakeGame;
import com.snake.structures.DoublyLinkedList;
import javafx.animation.AnimationTimer;
import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.util.Random;

/**
 * Pantalla de juego. Un {@link AnimationTimer} llama a {@link SnakeGame#tick()} cada
 * {@link SnakeGame#tickMillis()} milisegundos (velocidad progresiva) y redibuja en cada fotograma.
 */
final class GameView extends BorderPane {

    private final SnakeApp app;
    private final String player;
    private final int startLevel;
    private final int personalBestBefore;

    private final SnakeGame game;
    private final Canvas canvas = new Canvas(SnakeApp.COLS * BoardRenderer.CELL, SnakeApp.ROWS * BoardRenderer.CELL);
    private final BoardRenderer renderer = new BoardRenderer();

    private final Label scoreLabel = new Label();
    private final Label levelLabel = new Label();
    private final Label recordLabel = new Label();
    private final Label speedLabel = new Label();
    private final Label toast = new Label();
    private final VBox overlay = new VBox(12);

    private AnimationTimer timer;
    private long lastTick;
    private boolean paused;
    private boolean showHint;
    private DoublyLinkedList<Point> hintPath;

    GameView(SnakeApp app, String player, int startLevel) {
        this.app = app;
        this.player = player;
        this.startLevel = startLevel;
        this.personalBestBefore = app.scoreBoard().personalBest(player);
        this.game = new SnakeGame(SnakeApp.ROWS, SnakeApp.COLS, startLevel, new Random());

        getStyleClass().add("screen");
        setPadding(new Insets(14));
        setTop(buildHeader());
        setCenter(buildBoard());
        setBottom(buildFooter());
        updateStats();
    }

    // ------------------------------------------------------------------ construcción de la vista

    private HBox buildHeader() {
        Label name = new Label("Jugador: " + player);
        for (Label label : new Label[]{name, scoreLabel, levelLabel, recordLabel, speedLabel}) {
            label.getStyleClass().add("stat");
        }
        HBox header = new HBox(18, name, scoreLabel, levelLabel, recordLabel, speedLabel);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(0, 0, 10, 0));
        return header;
    }

    private StackPane buildBoard() {
        toast.getStyleClass().add("toast");
        toast.setVisible(false);

        overlay.getStyleClass().add("overlay");
        overlay.setAlignment(Pos.CENTER);
        overlay.setMaxSize(300, Region.USE_PREF_SIZE);
        overlay.setVisible(false);

        StackPane board = new StackPane(canvas, toast, overlay);
        board.setMaxSize(canvas.getWidth(), canvas.getHeight());
        board.getStyleClass().add("board");
        return board;
    }

    private Label buildFooter() {
        Label help = new Label("Flechas/WASD mover · P pausa · H ruta sugerida · Esc menú");
        help.getStyleClass().add("hint");
        BorderPane.setAlignment(help, Pos.CENTER);
        BorderPane.setMargin(help, new Insets(10, 0, 0, 0));
        return help;
    }

    // ------------------------------------------------------------------ ciclo de vida

    void start(Scene scene) {
        scene.setOnKeyPressed(this::onKey);
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (lastTick == 0 || paused) {
                    lastTick = now; // al reanudar no se acumulan ticks
                }
                if (!paused && game.state() == GameState.RUNNING
                        && now - lastTick >= game.tickMillis() * 1_000_000L) {
                    lastTick = now;
                    step();
                }
                renderer.render(canvas.getGraphicsContext2D(), game, showHint ? hintPath : null);
            }
        };
        timer.start();
    }

    void stop(Scene scene) {
        if (timer != null) {
            timer.stop();
        }
        scene.setOnKeyPressed(null);
    }

    private void step() {
        int levelBefore = game.level();
        game.tick();
        if (game.level() > levelBefore) {
            showToast("¡Nivel " + game.level() + "!");
        }
        updateStats();
        refreshHint();
        if (game.state() != GameState.RUNNING) {
            finish();
        }
    }

    // ------------------------------------------------------------------ entrada

    private void onKey(KeyEvent event) {
        switch (event.getCode()) {
            case UP, W -> game.queueDirection(Direction.UP);
            case DOWN, S -> game.queueDirection(Direction.DOWN);
            case LEFT, A -> game.queueDirection(Direction.LEFT);
            case RIGHT, D -> game.queueDirection(Direction.RIGHT);
            case P, SPACE -> togglePause();
            case H -> {
                showHint = !showHint;
                refreshHint();
            }
            case ESCAPE -> app.showMenu();
            default -> {
                return;
            }
        }
        event.consume();
    }

    private void togglePause() {
        if (game.state() != GameState.RUNNING) {
            return;
        }
        paused = !paused;
        if (paused) {
            toast.setText("PAUSA");
            toast.setVisible(true);
        } else {
            toast.setVisible(false);
        }
    }

    // ------------------------------------------------------------------ presentación

    private void updateStats() {
        scoreLabel.setText("Puntos: " + game.score());
        levelLabel.setText("Nivel: " + game.level());
        recordLabel.setText("Récord: " + Math.max(personalBestBefore, game.score()));
        speedLabel.setText("Vel: " + (1000 / game.tickMillis()) + " c/s");
    }

    /** Recalcula la ruta sugerida (DFS recursivo) hacia la comida. */
    private void refreshHint() {
        hintPath = showHint && game.state() == GameState.RUNNING && game.food() != null
                ? GridAlgorithms.findPath(game.grid(), game.head(), game.food())
                : null;
    }

    private void showToast(String text) {
        toast.setText(text);
        toast.setVisible(true);
        PauseTransition delay = new PauseTransition(Duration.seconds(1.2));
        delay.setOnFinished(e -> {
            if (!paused) {
                toast.setVisible(false);
            }
        });
        delay.play();
    }

    private void finish() {
        timer.stop();
        if (game.score() > 0) {
            app.saveScore(new ScoreEntry(player, game.score(), game.level(), System.currentTimeMillis()));
        }
        renderer.render(canvas.getGraphicsContext2D(), game, null);

        Label title = new Label(game.state() == GameState.WON ? "¡Ganaste!" : "Game Over");
        title.getStyleClass().add("title-small");
        Label result = new Label("Puntos: " + game.score() + "   ·   Nivel: " + game.level());
        result.getStyleClass().add("stat");

        overlay.getChildren().addAll(title, result);
        if (game.score() > personalBestBefore) {
            Label record = new Label("¡Nuevo récord personal!");
            record.getStyleClass().add("record");
            overlay.getChildren().add(record);
        }
        if (app.storageWarning() != null) {
            Label warning = new Label(app.storageWarning());
            warning.getStyleClass().add("warning");
            warning.setWrapText(true);
            overlay.getChildren().add(warning);
        }

        Button again = new Button("Jugar de nuevo");
        again.getStyleClass().add("primary");
        again.setOnAction(e -> app.showGame(player, startLevel));
        Button ranking = new Button("Ranking");
        ranking.setOnAction(e -> app.showRanking(player));
        Button menu = new Button("Menú");
        menu.setOnAction(e -> app.showMenu());
        overlay.getChildren().addAll(again, ranking, menu);
        overlay.setVisible(true);
    }
}
