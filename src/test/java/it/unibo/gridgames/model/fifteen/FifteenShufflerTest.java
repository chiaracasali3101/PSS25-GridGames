package it.unibo.gridgames.model.fifteen;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import java.util.random.RandomGenerator;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the FifteenShuffler class.
 */
class FifteenShufflerTest {

    private static final long SEED = 42L;
    private static final long OTHER_SEED = 7L;
    private static final int SAMPLES = 1000; // numero di griglie generate nei test ripetuti
    private static final int CELLS = FifteenBoard.SIZE * FifteenBoard.SIZE;

    /**
     * Tests that creating a shuffler without a generator throws an exception.
     */
    @Test
    void nullGeneratorIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new FifteenShufflerImpl(null),
            "Deve lanciare IllegalArgumentException se il generatore è nullo");
    }

    /**
     * Tests that every shuffled board can be solved.
     */
    @Test
    void shuffledBoardsAreAlwaysSolvable() {
        final FifteenShuffler shuffler = seededShuffler(SEED);
        for (int sample = 0; sample < SAMPLES; sample++) {
            assertTrue(shuffler.shuffle().isSolvable(), "Ogni griglia mescolata deve essere risolvibile");
        }
    }

    /**
     * Tests that a shuffled board is never already in order.
     */
    @Test
    void shuffledBoardsAreNeverAlreadySolved() {
        final FifteenShuffler shuffler = seededShuffler(SEED);
        for (int sample = 0; sample < SAMPLES; sample++) {
            assertFalse(shuffler.shuffle().isSolved(), "La griglia mescolata non deve essere già risolta");
        }
    }

    /**
     * Tests that a permutation that comes out solved is thrown away.
     */
    @Test
    void solvedPermutationIsDiscarded() {
        final FifteenBoard board = new FifteenShufflerImpl(new SolvedFirstRandom()).shuffle();
        assertFalse(board.isSolved(), "La griglia già ordinata deve essere scartata");
        assertTrue(board.isSolvable(), "La nuova griglia deve essere risolvibile");
    }

    /**
     * Tests that a shuffled board has no moves yet.
     */
    @Test
    void shuffledBoardStartsWithoutMoves() {
        assertEquals(0, seededShuffler(SEED).shuffle().getMoveCount(), "La griglia nuova deve partire da 0 mosse");
    }

    /**
     * Tests that two shufflers with the same seed give the same boards.
     */
    @Test
    void sameSeedGivesSameBoards() {
        final FifteenShuffler first = seededShuffler(SEED);
        final FifteenShuffler second = seededShuffler(SEED);
        for (int sample = 0; sample < SAMPLES; sample++) {
            assertArrayEquals(first.shuffle().getTiles(), second.shuffle().getTiles(),
                "Con lo stesso seed le griglie devono essere uguali");
        }
    }

    /**
     * Tests that two different seeds give different boards.
     */
    @Test
    void differentSeedsGiveDifferentBoards() {
        final int[][] first = seededShuffler(SEED).shuffle().getTiles();
        final int[][] second = seededShuffler(OTHER_SEED).shuffle().getTiles();
        assertFalse(Arrays.deepEquals(first, second), "Con seed diversi le griglie devono essere diverse");
    }

    /**
     * Tests that two shuffles in a row give different boards.
     */
    @Test
    void consecutiveShufflesGiveDifferentBoards() {
        final FifteenShuffler shuffler = seededShuffler(SEED);
        assertFalse(Arrays.deepEquals(shuffler.shuffle().getTiles(), shuffler.shuffle().getTiles()),
            "Due mescolamenti di fila devono dare griglie diverse");
    }

    /**
     * Tests that the empty cell can end up in every position of the board.
     */
    @Test
    void emptyCellCanEndUpInEveryCell() {
        final FifteenShuffler shuffler = seededShuffler(SEED);
        final Set<Integer> emptyCells = new HashSet<>();
        // salvo tutte le posizioni in cui finisce la casella vuota
        for (int sample = 0; sample < SAMPLES; sample++) {
            final FifteenBoard board = shuffler.shuffle();
            emptyCells.add(board.getEmptyRow() * FifteenBoard.SIZE + board.getEmptyColumn());
        }
        assertEquals(CELLS, emptyCells.size(), "La casella vuota deve poter finire in tutte le 16 posizioni");
    }

    private static FifteenShuffler seededShuffler(final long seed) {
        return new FifteenShufflerImpl(new Random(seed));
    }

    /**
     * Picks the last allowed index for one whole permutation, which leaves the tiles in the
     * solved order when they are swapped from the last cell backwards, and then always the first.
     */
    private static final class SolvedFirstRandom implements RandomGenerator {

        private int calls;

        @Override
        public long nextLong() {
            return 0;
        }

        // la prima permutazione esce ordinata, le successive no
        @Override
        public int nextInt(final int bound) {
            this.calls++;
            return this.calls < CELLS ? bound - 1 : 0;
        }
    }
}
