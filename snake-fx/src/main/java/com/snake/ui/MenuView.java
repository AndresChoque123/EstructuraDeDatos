package com.snake.ui;

import com.snake.model.ScoreEntry;
import com.snake.model.SnakeGame;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

/** Pantalla de inicio: nombre del jugador, nivel inicial, jugar, ranking y salir. */
final class MenuView extends VBox {

    MenuView(SnakeApp app, String lastPlayer) {
        super(16);
        getStyleClass().add("screen");
        setAlignment(Pos.CENTER);
        setPadding(new Insets(40));

        Label title = new Label("SNAKE");
        title.getStyleClass().add("title");
        Label subtitle = new Label("Proyecto Final · Estructuras de Datos");
        subtitle.getStyleClass().add("subtitle");

        TextField nameField = new TextField(lastPlayer);
        nameField.setPromptText("Tu nombre");
        nameField.setMaxWidth(260);
        nameField.setTextFormatter(new javafx.scene.control.TextFormatter<String>(change ->
                change.getControlNewText().length() <= ScoreEntry.MAX_NAME_LENGTH ? change : null));

        ComboBox<String> levelBox = new ComboBox<>();
        for (int level = 1; level <= SnakeGame.MAX_LEVEL; level++) {
            levelBox.getItems().add(level == 1 ? "Nivel 1 (sin obstáculos)" : "Nivel " + level);
        }
        levelBox.getSelectionModel().selectFirst();
        levelBox.setPrefWidth(260);

        Runnable play = () -> app.showGame(
                ScoreEntry.sanitize(nameField.getText()),
                levelBox.getSelectionModel().getSelectedIndex() + 1);

        Button playButton = new Button("Jugar");
        playButton.getStyleClass().add("primary");
        playButton.setPrefWidth(260);
        playButton.setDefaultButton(true);
        playButton.setOnAction(e -> play.run());

        Button rankingButton = new Button("Ranking");
        rankingButton.setPrefWidth(260);
        rankingButton.setOnAction(e -> app.showRanking(ScoreEntry.sanitize(nameField.getText())));

        Button exitButton = new Button("Salir");
        exitButton.setPrefWidth(260);
        exitButton.setOnAction(e -> Platform.exit());

        Label help = new Label("""
                Flechas o WASD: mover   ·   P / Espacio: pausa
                H: mostrar ruta sugerida   ·   Esc: volver al menú
                Cada 5 manzanas subes de nivel: más obstáculos y más velocidad""");
        help.getStyleClass().add("hint");
        help.setWrapText(true);

        getChildren().addAll(title, subtitle, nameField, levelBox, playButton, rankingButton, exitButton, help);

        if (app.storageWarning() != null) {
            Label warning = new Label(app.storageWarning());
            warning.getStyleClass().add("warning");
            warning.setWrapText(true);
            getChildren().add(warning);
        }
    }
}
