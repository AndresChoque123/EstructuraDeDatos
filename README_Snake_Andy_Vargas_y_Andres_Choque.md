# Snake FX — Juego de la Serpiente en Java

**Proyecto final de [SIS-211] Estructuras de Datos**  
**Autores:** Andy Vargas y Andres Choque

## 1. Descripción

Snake FX es un videojuego de serpiente desarrollado en **Java 17 y JavaFX 21**. El jugador dirige una serpiente sobre un tablero de 20 × 20 celdas, recoge comida, aumenta su longitud y evita paredes, obstáculos y su propio cuerpo. La lógica del juego está separada de la interfaz gráfica y utiliza estructuras de datos implementadas en el propio proyecto.

## 2. Características

- Movimiento con flechas o WASD.
- Crecimiento al recoger comida y puntuación de `10 × nivel` por alimento.
- Velocidad progresiva: el intervalo entre movimientos disminuye con las comidas y los niveles, con un mínimo de 60 ms.
- Cinco niveles; cada cinco comidas se incrementa el nivel (hasta el máximo) y se intenta añadir cuatro obstáculos.
- Selección de nivel inicial.
- Pausa y reanudación.
- Ruta sugerida opcional hacia la comida mediante DFS recursivo.
- Ranking Top 10, récord personal e historial persistente en CSV.
- Pantalla de victoria al no quedar celdas libres para comida.
- Pruebas unitarias con JUnit 4.

## 3. Reglas del juego

1. La serpiente comienza con longitud tres y se mueve continuamente.
2. El jugador puede programar giros mediante flechas o WASD. Los movimientos se procesan en orden FIFO y se rechazan direcciones repetidas o giros de 180 grados.
3. Comer una manzana incrementa la puntuación en diez puntos multiplicados por el nivel y conserva la cola durante ese movimiento, por lo que la serpiente crece.
4. Chocar con un límite, obstáculo o segmento propio termina la partida. Es legal entrar en la celda que la cola abandona en ese mismo tick, siempre que no se esté creciendo.
5. Cada cinco comidas se avanza de nivel, hasta el nivel cinco, y se intenta colocar cuatro obstáculos sin reducir indebidamente la región alcanzable.
6. La partida se gana cuando no queda ninguna celda vacía donde colocar comida.

## 4. Estructuras de datos y algoritmos

| Elemento | Implementación y uso |
|---|---|
| Lista doblemente enlazada | `DoublyLinkedList<T>`; cuerpo de la serpiente (`SnakeGame.body`) e historial (`ScoreBoard.history`). `addFirst` y `removeLast` son O(1). |
| Cola enlazada FIFO | `LinkedQueue<T>`; movimientos pendientes (`SnakeGame.pendingMoves`). `enqueue` y `dequeue` son O(1). |
| Matriz bidimensional | `Matrix<T>`; tablero (`SnakeGame.grid`) y consultas de celdas en O(1). |
| Merge Sort | `Sorting.mergeSort`; ordena una copia del historial para construir el ranking. Tiempo O(n log n), espacio auxiliar O(n). |
| Flood Fill recursivo | `GridAlgorithms.countReachable` / `flood`; cuenta celdas transitables al validar obstáculos. |
| DFS recursivo con retroceso | `GridAlgorithms.findPath` / `dfs`; calcula la ruta sugerida hasta la comida. No garantiza el camino mínimo. |

El proyecto también usa arreglos, `ArrayList` en persistencia y colecciones de JavaFX como apoyo; no se confunden con las tres estructuras principales implementadas desde cero.

## 5. Arquitectura y paquetes

```text
src/main/java/com/snake
├── Launcher.java
├── algorithms/
│   ├── GridAlgorithms.java
│   └── Sorting.java
├── model/
│   ├── CellType.java
│   ├── Direction.java
│   ├── GameState.java
│   ├── Point.java
│   ├── ScoreBoard.java
│   ├── ScoreEntry.java
│   └── SnakeGame.java
├── persistence/
│   └── ScoreRepository.java
├── structures/
│   ├── DoublyLinkedList.java
│   ├── LinkedQueue.java
│   └── Matrix.java
└── ui/
    ├── BoardRenderer.java
    ├── GameView.java
    ├── MenuView.java
    ├── RankingView.java
    └── SnakeApp.java
src/main/resources/style.css
src/test/java/com/snake/...
```

### Diagrama de arquitectura

```mermaid
flowchart LR
  U[Usuario] --> UI[ui: JavaFX]
  UI -->|teclas / tick| M[model: SnakeGame]
  UI -->|mostrar ranking| SB[model: ScoreBoard]
  M --> DS[structures: lista, cola y matriz]
  M --> GA[algorithms: GridAlgorithms]
  SB --> SO[algorithms: Sorting / Merge Sort]
  SB --> L[DoublyLinkedList: historial]
  UI --> PR[persistence: ScoreRepository]
  PR <--> CSV[(scores.csv)]
  M --> UI
```

El diseño es una **separación MVC ligera**: `SnakeGame` concentra el modelo; las vistas JavaFX presentan e interpretan la interacción; `GameView` coordina eventos y temporización. `SnakeApp` administra navegación y servicios compartidos.

## 6. Requisitos

- JDK 17 o superior.
- Maven 3.8 o superior.
- Sistema operativo con soporte gráfico para JavaFX.

Dependencias declaradas en `pom.xml`:
- OpenJFX `javafx-controls` 21.0.5.
- JUnit 4.13.2 (alcance de pruebas).
- Plugins Maven Compiler 3.11.0, Surefire 3.2.5 y JavaFX Maven Plugin 0.0.8.

## 7. Compilar, probar y ejecutar

Desde la carpeta raíz del proyecto (donde está `pom.xml`):

```bash
mvn clean test
mvn javafx:run
```

Para abrirlo desde un IDE, importar el proyecto como Maven y ejecutar `com.snake.Launcher`.

## 8. Controles

| Tecla | Acción |
|---|---|
| Flechas / WASD | Cambiar dirección |
| P / Espacio | Pausar o reanudar |
| H | Mostrar u ocultar ruta sugerida |
| Esc | Volver al menú |

## 9. Ranking y persistencia

El ranking ordena por puntuación descendente; en empate, por nivel descendente; y, si persiste el empate, por fecha más antigua. El historial se guarda en `~/.snake-fx/scores.csv`. Las líneas corruptas se omiten durante la carga. Si ocurre un error de lectura o escritura, la aplicación conserva su funcionamiento y muestra una advertencia.

## 10. Pruebas y manejo de errores

El repositorio incluye pruebas JUnit para modelo, estructuras, algoritmos, ranking y persistencia. El README original del proyecto declara 39 pruebas. Los constructores y operaciones validan dimensiones, límites e índices; las estructuras lanzan excepciones específicas ante operaciones inválidas. **La ejecución de Maven no pudo verificarse en el entorno de elaboración de estos entregables porque Maven no está instalado**, por lo que se debe ejecutar `mvn clean test` en el equipo de desarrollo antes de entregar.

## 11. Licencia

No se declara una licencia de distribución en el proyecto entregado. Añadir un archivo `LICENSE` si se desea publicar el código con condiciones explícitas.
