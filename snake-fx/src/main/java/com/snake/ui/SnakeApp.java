package com.snake.ui;

import com.snake.model.ScoreBoard;
import com.snake.model.ScoreEntry;
import com.snake.persistence.ScoreRepository;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * Aplicación JavaFX: administra la ventana, la navegación entre pantallas y el ranking.
 * Las vistas ({@link MenuView}, {@link GameView}, {@link RankingView}) le piden cambiar de pantalla.
 */
public class SnakeApp extends Application {

    static final int ROWS = 20;
    static final int COLS = 20;

    private Scene scene;
    private ScoreRepository repository;
    private ScoreBoard scoreBoard;
    private GameView activeGame;
    private String storageWarning;
    private String lastPlayer = "";

    @Override
    public void start(Stage stage) {
        repository = ScoreRepository.defaultLocation();
        try {
            scoreBoard = repository.load();
        } catch (IOException e) {
            scoreBoard = new ScoreBoard();
            storageWarning = "No se pudo leer el ranking guardado: " + e.getMessage();
        }

        scene = new Scene(new StackPane(), 620, 740);
        URL css = getClass().getResource("/style.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }

        stage.setTitle("Snake - Estructuras de Datos");
        stage.setScene(scene);
        stage.setResizable(false);
        showMenu();
        stage.show();
    }

    @Override
    public void stop() {
        stopActiveGame();
    }

    // ------------------------------------------------------------------ navegación

    void showMenu() {
        stopActiveGame();
        scene.setRoot(new MenuView(this, lastPlayer));
    }

    void showGame(String player, int startLevel) {
        stopActiveGame();
        lastPlayer = player;
        activeGame = new GameView(this, player, startLevel);
        scene.setRoot(activeGame);
        activeGame.start(scene);
    }

    void showRanking(String player) {
        stopActiveGame();
        scene.setRoot(new RankingView(this, scoreBoard, player));
    }

    private void stopActiveGame() {
        if (activeGame != null) {
            activeGame.stop(scene);
            activeGame = null;
        }
    }

    // ------------------------------------------------------------------ datos

    ScoreBoard scoreBoard() {
        return scoreBoard;
    }

    String storageWarning() {
        return storageWarning;
    }

    /** Registra la partida y la guarda en disco; si falla, deja un aviso en lugar de cerrar el juego. */
    void saveScore(ScoreEntry entry) {
        scoreBoard.add(entry);
        try {
            repository.save(scoreBoard);
            storageWarning = null;
        } catch (IOException e) {
            storageWarning = "No se pudo guardar el ranking: " + e.getMessage();
        }
    }
}
