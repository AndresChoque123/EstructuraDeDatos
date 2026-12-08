package com.snake.model;

import com.snake.persistence.ScoreRepository;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public class ScoreBoardTest {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    @Test
    public void rankingSortsByScoreThenLevelThenOldest() {
        ScoreBoard board = new ScoreBoard();
        board.add(new ScoreEntry("Ana", 50, 1, 100));
        board.add(new ScoreEntry("Beto", 200, 2, 200));
        board.add(new ScoreEntry("Caro", 50, 3, 300));
        board.add(new ScoreEntry("Dani", 50, 1, 50));

        ScoreEntry[] ranking = board.ranking(10);

        assertEquals("Beto", ranking[0].name());
        assertEquals("Caro", ranking[1].name());  // mismo puntaje, más nivel
        assertEquals("Dani", ranking[2].name());  // mismo puntaje y nivel, más antigua
        assertEquals("Ana", ranking[3].name());
    }

    @Test
    public void rankingRespectsLimit() {
        ScoreBoard board = new ScoreBoard();
        for (int i = 0; i < 15; i++) {
            board.add(new ScoreEntry("P" + i, i, 1, i));
        }
        ScoreEntry[] top = board.ranking(10);
        assertEquals(10, top.length);
        assertEquals(14, top[0].score());
    }

    @Test
    public void personalBestIgnoresCaseAndReturnsZeroIfUnknown() {
        ScoreBoard board = new ScoreBoard();
        board.add(new ScoreEntry("Luis", 30, 1, 1));
        board.add(new ScoreEntry("luis", 80, 2, 2));
        assertEquals(80, board.personalBest("LUIS"));
        assertEquals(0, board.personalBest("Nadie"));
    }

    @Test
    public void entrySanitizesName() {
        assertEquals(ScoreEntry.DEFAULT_NAME, new ScoreEntry("   ", 1, 1, 1).name());
        assertEquals("a b", new ScoreEntry("a,b", 1, 1, 1).name());
        assertEquals(16, new ScoreEntry("x".repeat(40), 1, 1, 1).name().length());
    }

    @Test(expected = IllegalArgumentException.class)
    public void fromCsvRejectsMalformedLine() {
        ScoreEntry.fromCsv("solo,tres,campos");
    }

    @Test
    public void repositoryRoundTrip() throws IOException {
        Path file = tmp.getRoot().toPath().resolve("sub").resolve("scores.csv");
        ScoreRepository repo = new ScoreRepository(file);
        ScoreBoard board = new ScoreBoard();
        board.add(new ScoreEntry("Ana", 120, 2, 111));
        board.add(new ScoreEntry("Beto", 40, 1, 222));
        repo.save(board);

        ScoreBoard loaded = repo.load();

        assertEquals(2, loaded.size());
        assertEquals("Ana", loaded.ranking(1)[0].name());
    }

    @Test
    public void repositoryLoadOfMissingFileGivesEmptyBoard() throws IOException {
        ScoreRepository repo = new ScoreRepository(tmp.getRoot().toPath().resolve("nada.csv"));
        assertEquals(0, repo.load().size());
    }

    @Test
    public void repositorySkipsCorruptLines() throws IOException {
        Path file = tmp.newFile("scores.csv").toPath();
        Files.write(file, "Ana,10,1,5\nbasura\nBeto,x,1,5\n\nCaro,20,2,6\n".getBytes(StandardCharsets.UTF_8));
        ScoreBoard loaded = new ScoreRepository(file).load();
        assertEquals(2, loaded.size());
    }
}
