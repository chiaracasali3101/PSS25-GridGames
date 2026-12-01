package it.unibo.gridgames.model.fifteen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Unit tests for the FifteenScore class.
 */
class FifteenScoreTest {

    private static final int POINTS_PER_MOVE = 10;
    private static final int MOVES = 150;
    private static final int SCORE_OF_MOVES = 1_500;

    /**
     * Tests that a game without moves is worth zero points.
     */
    @Test
    void noMovesAreWorthNothing() {
        assertEquals(0, FifteenScore.compute(0), "Senza mosse il punteggio deve essere 0");
    }

    /**
     * Tests that a single move is worth ten points.
     */
    @Test
    void oneMoveIsWorthTenPoints() {
        assertEquals(POINTS_PER_MOVE, FifteenScore.compute(1), "Una mossa deve valere 10 punti");
    }

    /**
     * Tests that the score is the number of moves times ten.
     */
    @Test
    void scoreIsTheMovesTimesTen() {
        assertEquals(SCORE_OF_MOVES, FifteenScore.compute(MOVES), "Il punteggio deve essere mosse x 10");
    }

    /**
     * Tests that each extra move adds ten points.
     */
    @Test
    void everyMoveRaisesTheScore() {
        assertEquals(FifteenScore.compute(MOVES) + POINTS_PER_MOVE, FifteenScore.compute(MOVES + 1),
            "Ogni mossa in più deve aggiungere 10 punti");
    }

    /**
     * Tests that fewer moves give a lower, and so better, score.
     */
    @Test
    void fewerMovesGiveALowerScore() {
        assertTrue(FifteenScore.compute(MOVES) < FifteenScore.compute(MOVES + 1),
            "Con meno mosse il punteggio deve essere più basso");
    }

    /**
     * Tests that a negative number of moves throws an exception.
     */
    @Test
    void negativeMovesAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> FifteenScore.compute(-1),
            "Deve lanciare IllegalArgumentException se le mosse sono negative");
    }
}
