package it.unibo.gridgames.persistence;

import it.unibo.gridgames.TestConstants;
import it.unibo.gridgames.model.score.GameRecordImpl;
import it.unibo.gridgames.model.score.GameType;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for the ScoreManager class.
 * ScoreManagerTest
 */
class ScoreManagerTest {

    @TempDir
    private Path tempDir;

    private ScoreManager scoreManager;

    /**
     * Setup method to initialize the ScoreManager instance before each test.
     */
    @BeforeEach
    public void setUp() {
        final Path testFile = this.tempDir.resolve("test_scores.json");
        this.scoreManager = new ScoreManagerImpl(testFile);
    }

    /**
     * Test for the loadAllScores method of ScoreManager when the file does not exist.
     * 
     * @throws IOException issued if there is an error reading or writing the score file.
     */
    @Test
    void testLoadScoresWhenFileDoesNotExist() throws IOException {
        final List<GameRecordImpl> scores = this.scoreManager.loadAllScores();
        assertTrue(scores.isEmpty(), "La lista deve essere vuota se il file non esiste");
    }

    /**
     * Test for the getNumberOfGamesPlayed method of ScoreManager.
     * 
     * @throws IOException issued if there is an error reading or writing the score file.
     */
    @Test
    void testGetNumberOfGamesPlayed() throws IOException {
        final LocalDateTime now = LocalDateTime.now().withNano(0);
        final GameRecordImpl record1 = new GameRecordImpl(TestConstants.P1, 100, 
            GameType.GAME_2048, 10, TestConstants.DURATION_60, now);
        final GameRecordImpl record2 = new GameRecordImpl(TestConstants.P2, 200, 
            GameType.SUDOKU, 20, TestConstants.DURATION_120, now);
        final GameRecordImpl record3 = new GameRecordImpl(TestConstants.P3, 300, 
            GameType.FIFTEEN, 0, TestConstants.DURATION_180, now);

        this.scoreManager.saveScore(record1);
        this.scoreManager.saveScore(record2);
        this.scoreManager.saveScore(record3);

        assertEquals(1, this.scoreManager.getNumberOfGamesPlayed(GameType.GAME_2048));
        assertEquals(1, this.scoreManager.getNumberOfGamesPlayed(GameType.SUDOKU));
        assertEquals(1, this.scoreManager.getNumberOfGamesPlayed(GameType.FIFTEEN));
    }

    /**
     * Test for the getTopScores method of ScoreManager.
     * 
     * @throws IOException issued if there is an error reading or writing the score file.
     */
    @Test
    void testGetTopScore() throws IOException {
        final LocalDateTime now = LocalDateTime.now().withNano(0);
        final GameRecordImpl record1 = new GameRecordImpl(TestConstants.P1, 100, 
            GameType.GAME_2048, 10, TestConstants.DURATION_60, now);
        final GameRecordImpl record2 = new GameRecordImpl(TestConstants.P2, 200, 
            GameType.SUDOKU, 20, TestConstants.DURATION_120, now);
        final GameRecordImpl record3 = new GameRecordImpl(TestConstants.P3, 300, 
            GameType.FIFTEEN, 30, TestConstants.DURATION_180, now);

        this.scoreManager.saveScore(record1);
        this.scoreManager.saveScore(record2);
        this.scoreManager.saveScore(record3);

        final List<GameRecordImpl> topScores = this.scoreManager.getTopScores(GameType.GAME_2048, 1);
 
        assertEquals(1, topScores.size(), "Dovrebbe esserci un solo record nella classifica");

        assertEquals(100, topScores.get(0).getScore(), "Il punteggio dovrebbe essere 100");
    }

    /**
     * Test for the getHighestScore method of ScoreManager.
     * 
     * @throws IOException issued if there is an error reading or writing the score file.
     */
    @Test
    void testGetHighestScore() throws IOException {
    final LocalDateTime now = LocalDateTime.now().withNano(0);
    this.scoreManager.saveScore(new GameRecordImpl(
        TestConstants.P1, TestConstants.SCORE_100, GameType.GAME_2048, 10, TestConstants.DURATION_60, now));
    this.scoreManager.saveScore(new GameRecordImpl(
        TestConstants.P2, 
        TestConstants.SCORE_300, 
        GameType.GAME_2048, 
        TestConstants.SCORE_20, 
        TestConstants.DURATION_120, now)); // BOB su GAME_2048
    this.scoreManager.saveScore(new GameRecordImpl(
        TestConstants.P3, 
        TestConstants.SCORE_200, 
        GameType.FIFTEEN, 
        TestConstants.SCORE_20,
        TestConstants.DURATION_180, now));

    final GameRecordImpl highest = this.scoreManager.getHighestScore(GameType.GAME_2048);
    assertNotNull(highest, "Il punteggio più alto non dovrebbe essere null");
    assertEquals(TestConstants.SCORE_300, highest.getScore());
    assertEquals(TestConstants.P2, highest.getPlayerName());
}

    /**
     * Test for the getAverageScore method of ScoreManager.
     * 
     * @throws IOException if an error occurs while saving test scores.
     */
    @Test 
    void testGetAverageScore() throws IOException {
        this.scoreManager.saveScore(new GameRecordImpl(
            TestConstants.P1, TestConstants.SCORE_100, 
            GameType.GAME_2048, 10, TestConstants.DURATION_60, LocalDateTime.now()));
        this.scoreManager.saveScore(new GameRecordImpl(
            TestConstants.P2, TestConstants.SCORE_200, 
            GameType.GAME_2048, TestConstants.MOVES_20, TestConstants.DURATION_120, LocalDateTime.now()));
        this.scoreManager.saveScore(new GameRecordImpl(
            TestConstants.P3, TestConstants.SCORE_300, 
            GameType.GAME_2048, TestConstants.MOVES_30, TestConstants.DURATION_180, LocalDateTime.now()));

        final double actualAverage = this.scoreManager.getAverageScore(GameType.GAME_2048);
        assertEquals(TestConstants.EXPECTED_AVERAGE, actualAverage, TestConstants.DELTA, "La media calcolata non è corretta");
    }

    /**
     * Test for the loadAllScores method of ScoreManager.
     * 
     * @throws IOException if an I/O error occurs during file operations.
     */
    @Test 
    void testloadAllScores() throws IOException {
        this.scoreManager.saveScore(new GameRecordImpl(
            TestConstants.P1, TestConstants.SCORE_100, 
            GameType.GAME_2048, TestConstants.MOVES_10, TestConstants.DURATION_60, LocalDateTime.now()));
        this.scoreManager.saveScore(new GameRecordImpl(
            TestConstants.P2, TestConstants.SCORE_200, 
            GameType.GAME_2048, TestConstants.MOVES_20, TestConstants.DURATION_120, LocalDateTime.now()));
        this.scoreManager.saveScore(new GameRecordImpl(
            TestConstants.P3, TestConstants.SCORE_300, 
            GameType.GAME_2048, TestConstants.MOVES_30, TestConstants.DURATION_180, LocalDateTime.now()));

        final List<GameRecordImpl> allScores = this.scoreManager.loadAllScores();
        assertEquals(TestConstants.EXPECTED_TOTAL_RECORDS, allScores.size(), 
        "Il numero totale di record caricati non corrisponde a quello salvato");
    }
}
