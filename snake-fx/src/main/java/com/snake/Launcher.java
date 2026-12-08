package com.snake;

import com.snake.ui.SnakeApp;
import javafx.application.Application;

/**
 * Punto de entrada. Existe como clase aparte (que no extiende Application) para que el
 * juego pueda ejecutarse también desde el IDE o un JAR sin errores de
 * "JavaFX runtime components are missing".
 */
public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) {
        Application.launch(SnakeApp.class, args);
    }
}
