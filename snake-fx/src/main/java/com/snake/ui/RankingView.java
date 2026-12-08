package com.snake.ui;

import com.snake.model.ScoreBoard;
import com.snake.model.ScoreEntry;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/** Muestra el Top 10 (ordenado con Merge Sort) y el récord personal del jugador actual. */
final class RankingView extends VBox {

    private static final int TOP = 10;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private record Row(int rank, ScoreEntry entry) {
    }

    RankingView(SnakeApp app, ScoreBoard board, String player) {
        super(14);
        getStyleClass().add("screen");
        setAlignment(Pos.TOP_CENTER);
        setPadding(new Insets(30));

        Label title = new Label("Ranking");
        title.getStyleClass().add("title");

        ScoreEntry[] top = board.ranking(TOP);
        Row[] rows = new Row[top.length];
        for (int i = 0; i < top.length; i++) {
            rows[i] = new Row(i + 1, top[i]);
        }

        TableView<Row> table = new TableView<>(FXCollections.observableArrayList(rows));
        table.setPlaceholder(new Label("Aún no hay partidas registradas"));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPrefHeight(480);
        table.getColumns().add(column("#", 50, row -> String.valueOf(row.rank())));
        table.getColumns().add(column("Jugador", 150, row -> row.entry().name()));
        table.getColumns().add(column("Puntos", 80, row -> String.valueOf(row.entry().score())));
        table.getColumns().add(column("Nivel", 60, row -> String.valueOf(row.entry().level())));
        table.getColumns().add(column("Fecha", 150, row -> DATE_FORMAT.format(
                Instant.ofEpochMilli(row.entry().timestamp()).atZone(ZoneId.systemDefault()))));

        Label record = new Label("Récord personal de " + player + ": " + board.personalBest(player));
        record.getStyleClass().add("subtitle");

        Button back = new Button("Volver al menú");
        back.getStyleClass().add("primary");
        back.setOnAction(e -> app.showMenu());

        getChildren().addAll(title, table, record, back);
    }

    private static TableColumn<Row, String> column(String header, double width,
                                                   java.util.function.Function<Row, String> text) {
        TableColumn<Row, String> col = new TableColumn<>(header);
        col.setPrefWidth(width);
        col.setSortable(false);
        col.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(text.apply(cell.getValue())));
        return col;
    }
}
