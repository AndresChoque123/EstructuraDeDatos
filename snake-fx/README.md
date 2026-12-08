# 🐍 Snake FX

Juego de la serpiente en **Java 17 + JavaFX 21**.
Proyecto Final de **[SIS-211] Estructuras de Datos**.

El jugador controla una serpiente que recoge manzanas y crece sin chocar contra las paredes,
los obstáculos o su propio cuerpo.

## Características

- Velocidad progresiva: acelera con cada manzana y con cada nivel.
- 5 niveles: cada 5 manzanas se sube de nivel y aparecen 4 obstáculos nuevos. Se puede elegir el nivel inicial.
- Ranking Top 10 y récord personal por jugador (se guarda en `~/.snake-fx/scores.csv`).
- Ruta sugerida hasta la manzana (tecla `H`), calculada con un DFS recursivo.
- Cola de movimientos: si pulsas dos teclas muy rápido, ninguna se pierde.
- Pausa, mensajes de nivel y pantalla de fin de partida.

## Controles

| Tecla | Acción |
|---|---|
| Flechas / WASD | Mover |
| `P` / Espacio | Pausa |
| `H` | Mostrar/ocultar ruta sugerida |
| `Esc` | Volver al menú |

## Requisitos

- JDK 17 o superior
- Maven 3.8+ (descarga JavaFX automáticamente)

## Compilar y ejecutar

```bash
mvn clean test          # compila y corre las pruebas unitarias
mvn javafx:run          # abre el juego
```

Desde un IDE (IntelliJ, Eclipse, NetBeans, VS Code) basta con importar el proyecto como
proyecto Maven y ejecutar la clase `com.snake.Launcher`.

## Organización del código

```
src/main/java/com/snake
├── Launcher.java              punto de entrada
├── structures/                estructuras de datos propias (sin java.util)
│   ├── DoublyLinkedList.java
│   ├── LinkedQueue.java
│   └── Matrix.java
├── algorithms/
│   ├── Sorting.java           Merge Sort (recursivo)
│   └── GridAlgorithms.java    flood fill y búsqueda de ruta (DFS recursivo)
├── model/                     lógica del juego, sin JavaFX
│   ├── SnakeGame.java, Point, Direction, CellType, GameState
│   └── ScoreEntry.java, ScoreBoard.java
├── persistence/
│   └── ScoreRepository.java   lectura/escritura del CSV
└── ui/                        JavaFX
    ├── SnakeApp, MenuView, GameView, RankingView, BoardRenderer
src/main/resources/style.css
src/test/java/...              pruebas JUnit 4
```

### Arquitectura

La lógica está separada de la interfaz: `model` no conoce JavaFX, por eso se puede probar sin abrir ventanas.

```mermaid
flowchart LR
    subgraph UI [ui - JavaFX]
        A[SnakeApp] --> M[MenuView]
        A --> G[GameView]
        A --> R[RankingView]
        G --> B[BoardRenderer]
    end
    subgraph Core [model]
        S[SnakeGame]
        SB[ScoreBoard]
    end
    subgraph DS [structures]
        L[DoublyLinkedList]
        Q[LinkedQueue]
        X[Matrix]
    end
    subgraph AL [algorithms]
        SO[Sorting - MergeSort]
        GA[GridAlgorithms - DFS]
    end
    P[ScoreRepository CSV]

    G -->|tick / queueDirection| S
    G -->|findPath| GA
    S --> L & Q & X
    S -->|countReachable| GA
    SB --> L
    SB -->|ranking| SO
    A --> P
    A --> SB
```

Patrón: separación Modelo / Vista / Controlador ligero. `SnakeGame` es el modelo,
las clases de `ui` son la vista y `GameView` hace de controlador (captura el teclado y
dirige el ciclo de juego).

## Estructuras de datos (todas implementadas desde cero)

| Estructura | Dónde se usa | Por qué |
|---|---|---|
| **Lista doblemente enlazada** (`DoublyLinkedList`) | Cuerpo de la serpiente; historial de puntuaciones | Mover la serpiente = `addFirst` (nueva cabeza) + `removeLast` (cola), ambos O(1). Un arreglo obligaría a desplazar elementos (O(n)); una lista simple tendría `removeLast` en O(n). |
| **Cola** (`LinkedQueue`) | Movimientos pendientes del jugador | Los giros se ejecutan en el orden en que se pidieron (FIFO). `peekLast` permite impedir giros de 180°. |
| **Matriz** (`Matrix<CellType>`) | Escenario | Consultar qué hay en una celda es O(1), así que la detección de colisiones es inmediata. |

## Algoritmos

### Ordenamiento: Merge Sort
Ordena el ranking (más puntos primero; a igual puntaje, más nivel; luego la partida más antigua).
Se eligió porque es **estable** y tiene O(n log n) garantizado (QuickSort puede llegar a O(n²)).

### Recursividad
- **`Sorting.sort/merge`**: divide el arreglo en mitades (caso base: 0 o 1 elementos).
- **`GridAlgorithms.countReachable` (flood fill)**: al generar obstáculos se comprueba que no aíslen
  zonas del tablero. Caso base: celda fuera del tablero, visitada o bloqueada.
- **`GridAlgorithms.findPath` (DFS con backtracking)**: ruta sugerida hasta la manzana.
  Caso base: se llegó al objetivo; si ningún vecino lleva a él, se retrocede.

### Complejidad

R = filas, C = columnas, n = número de partidas guardadas.

| Algoritmo / operación | Tiempo | Espacio |
|---|---|---|
| Un `tick` del juego (mover serpiente) | O(1) | O(1) |
| Generar comida | O(R·C) | O(1) |
| Colocar un obstáculo (con comprobación) | O(R·C) | O(R·C) |
| Merge Sort del ranking | O(n log n) | O(n) |
| Flood fill (`countReachable`) | O(R·C) | O(R·C) |
| DFS (`findPath`) | O(R·C) | O(R·C) |
| `addFirst` / `removeLast` en la lista | O(1) | O(1) |
| `enqueue` / `dequeue` en la cola | O(1) | O(1) |
| Acceso `Matrix.get` | O(1) | O(1) |

## Pruebas y manejo de errores

`mvn test` ejecuta 39 pruebas JUnit: estructuras de datos, ordenamiento (aleatorio y estabilidad),
búsqueda de rutas, reglas del juego (colisiones, crecimiento, niveles, giros inválidos) y persistencia.

Manejo de errores: argumentos inválidos lanzan `IllegalArgumentException`; el CSV tolera
líneas corruptas; si no se puede leer o escribir el ranking, el juego sigue funcionando y
muestra un aviso en pantalla.

## Cumplimiento de los lineamientos

| Requisito | Cómo se cumple |
|---|---|
| Java con interfaz de usuario | JavaFX (menú, juego, ranking) |
| Mínimo 3 estructuras de datos | Lista doblemente enlazada, cola, matriz |
| Algoritmo de ordenamiento | Merge Sort |
| Algoritmo recursivo | Merge Sort, flood fill y DFS con backtracking |
| Funcionalidades adicionales de Snake | Velocidad progresiva, obstáculos, niveles, ranking, récord personal |
