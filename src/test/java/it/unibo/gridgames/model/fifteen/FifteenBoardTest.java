package it.unibo.gridgames.model.fifteen;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the FifteenBoard class: creation, reading, victory and solvability.
 */
class FifteenBoardTest {

    private static final int[][] SOLVED = {
        {1, 2, 3, 4},
        {5, 6, 7, 8},
        {9, 10, 11, 12},
        {13, 14, 15, 0},
    };
    private static final int[][] MIXED = {
        {5, 1, 2, 4},
        {9, 6, 0, 3},
        {13, 10, 7, 8},
        {14, 15, 11, 12},
    };
    // 14 e 15 scambiati: è il caso classico di griglia non risolvibile
    private static final int[][] LAST_TILES_SWAPPED = {
        {1, 2, 3, 4},
        {5, 6, 7, 8},
        {9, 10, 11, 12},
        {13, 15, 14, 0},
    };
    private static final int[][] EMPTY_CELL_FIRST = {
        {0, 1, 2, 3},
        {4, 5, 6, 7},
        {8, 9, 10, 11},
        {12, 13, 14, 15},
    };
    private static final int[][] EMPTY_CELL_ONE_ROW_UP = {
        {1, 2, 3, 4},
        {5, 6, 7, 8},
        {9, 10, 11, 0},
        {13, 14, 15, 12},
    };
    private static final int[][] EMPTY_CELL_ONE_ROW_UP_WITH_SWAP = {
        {2, 1, 3, 4},
        {5, 6, 7, 8},
        {9, 10, 11, 0},
        {13, 14, 15, 12},
    };
    // griglie non valide
    private static final int[][] NULL_ROW = {
        {1, 2, 3, 4},
        null,
        {9, 10, 11, 12},
        {13, 14, 15, 0},
    };
    private static final int[][] MISSING_ROW = {
        {1, 2, 3, 4},
        {5, 6, 7, 8},
        {9, 10, 11, 12},
    };
    private static final int[][] SHORT_ROW = {
        {1, 2, 3, 4},
        {5, 6, 7},
        {8, 9, 10, 11},
        {12, 13, 14, 0},
    };
    private static final int[][] DUPLICATED_TILE = {
        {1, 1, 3, 4},
        {5, 6, 7, 8},
        {9, 10, 11, 12},
        {13, 14, 15, 0},
    };
    private static final int[][] TILE_OUT_OF_RANGE = {
        {1, 2, 3, 4},
        {5, 6, 7, 8},
        {9, 10, 11, 12},
        {13, 14, 16, 0},
    };
    private static final int[][] NO_EMPTY_CELL = {
        {1, 2, 3, 4},
        {5, 6, 7, 8},
        {9, 10, 11, 12},
        {13, 14, 15, 15},
    };
    private static final int MIXED_EMPTY_ROW = 1;
    private static final int MIXED_EMPTY_COLUMN = 2;
    private static final int LAST_INDEX = FifteenBoard.SIZE - 1;
    private static final int FIRST_TILE_OF_MIXED = 5;
    private static final int TAMPERED_VALUE = 99;

    private static final String OUTSIDE = "Deve lanciare IllegalArgumentException se la casella è fuori dalla griglia";
    private static final String NOT_SOLVABLE = "La griglia non deve essere risolvibile";

    /**
     * Tests that a new board is in order.
     */
    @Test
    void newBoardIsInSolvedLayout() {
        assertArrayEquals(SOLVED, new FifteenBoardImpl().getTiles(), "La griglia nuova deve essere ordinata");
    }

    /**
     * Tests that in a new board the empty cell is in the bottom right corner.
     */
    @Test
    void newBoardHasEmptyCellInBottomRightCorner() {
        final FifteenBoard board = new FifteenBoardImpl();
        assertEquals(LAST_INDEX, board.getEmptyRow(), "La casella vuota deve essere nell'ultima riga");
        assertEquals(LAST_INDEX, board.getEmptyColumn(), "La casella vuota deve essere nell'ultima colonna");
    }

    /**
     * Tests that a board built from a layout keeps that layout.
     */
    @Test
    void boardBuiltFromTilesKeepsTheirLayout() {
        assertArrayEquals(MIXED, new FifteenBoardImpl(MIXED).getTiles(), "La griglia deve restare quella passata");
    }

    /**
     * Tests that a board built from a layout finds where the empty cell is.
     */
    @Test
    void boardBuiltFromTilesLocatesEmptyCell() {
        final FifteenBoard board = new FifteenBoardImpl(MIXED);
        assertEquals(MIXED_EMPTY_ROW, board.getEmptyRow(), "La riga della casella vuota non corrisponde");
        assertEquals(MIXED_EMPTY_COLUMN, board.getEmptyColumn(), "La colonna della casella vuota non corrisponde");
    }

    /**
     * Tests that getTile reads the value of the requested cell.
     */
    @Test
    void tileIsReadFromTheRequestedCell() {
        final FifteenBoard board = new FifteenBoardImpl(MIXED);
        assertEquals(FIRST_TILE_OF_MIXED, board.getTile(0, 0), "La tessera letta non corrisponde");
        assertEquals(FifteenBoard.EMPTY, board.getTile(MIXED_EMPTY_ROW, MIXED_EMPTY_COLUMN),
            "La casella vuota deve valere 0");
    }

    /**
     * Tests that reading a cell outside the board throws an exception.
     */
    @Test
    void readingOutsideTheBoardIsRejected() {
        final FifteenBoard board = new FifteenBoardImpl();
        assertThrows(IllegalArgumentException.class, () -> board.getTile(-1, 0), OUTSIDE);
        assertThrows(IllegalArgumentException.class, () -> board.getTile(0, -1), OUTSIDE);
        assertThrows(IllegalArgumentException.class, () -> board.getTile(FifteenBoard.SIZE, 0), OUTSIDE);
        assertThrows(IllegalArgumentException.class, () -> board.getTile(0, FifteenBoard.SIZE), OUTSIDE);
    }

    /**
     * Tests that changing the returned board does not change the board itself.
     */
    @Test
    void returnedTilesAreDefensiveCopy() {
        final FifteenBoard board = new FifteenBoardImpl();
        board.getTiles()[0][0] = TAMPERED_VALUE;
        assertArrayEquals(SOLVED, board.getTiles(), "Modificare la copia restituita non deve cambiare la griglia");
    }

    /**
     * Tests that changing the array given to the constructor does not change the board.
     */
    @Test
    void constructorCopiesTheGivenTiles() {
        final int[][] tiles = Arrays.stream(MIXED).map(int[]::clone).toArray(int[][]::new);
        final FifteenBoard board = new FifteenBoardImpl(tiles);
        tiles[0][0] = TAMPERED_VALUE;
        assertArrayEquals(MIXED, board.getTiles(), "Modificare l'array passato non deve cambiare la griglia");
    }

    /**
     * Tests that a null layout is rejected.
     */
    @Test
    void nullTilesAreRejected() {
        assertRejected(null);
    }

    /**
     * Tests that a layout with a null row is rejected.
     */
    @Test
    void nullRowIsRejected() {
        assertRejected(NULL_ROW);
    }

    /**
     * Tests that a layout with less than four rows is rejected.
     */
    @Test
    void wrongNumberOfRowsIsRejected() {
        assertRejected(MISSING_ROW);
    }

    /**
     * Tests that a layout with a row that is too short is rejected.
     */
    @Test
    void wrongNumberOfColumnsIsRejected() {
        assertRejected(SHORT_ROW);
    }

    /**
     * Tests that a layout with the same tile twice is rejected.
     */
    @Test
    void duplicatedTileIsRejected() {
        assertRejected(DUPLICATED_TILE);
    }

    /**
     * Tests that a layout with a tile greater than 15 is rejected.
     */
    @Test
    void tileOutOfRangeIsRejected() {
        assertRejected(TILE_OUT_OF_RANGE);
    }

    /**
     * Tests that a layout without the empty cell is rejected.
     */
    @Test
    void missingEmptyCellIsRejected() {
        assertRejected(NO_EMPTY_CELL);
    }

    /**
     * Tests that a new board counts as solved.
     */
    @Test
    void newBoardCountsAsSolved() {
        assertTrue(new FifteenBoardImpl().isSolved(), "La griglia nuova deve risultare risolta");
    }

    /**
     * Tests that the ordered layout counts as solved.
     */
    @Test
    void solvedLayoutCountsAsSolved() {
        assertTrue(new FifteenBoardImpl(SOLVED).isSolved(), "La griglia ordinata deve risultare risolta");
    }

    /**
     * Tests that a mixed layout does not count as solved.
     */
    @Test
    void mixedLayoutDoesNotCountAsSolved() {
        assertFalse(new FifteenBoardImpl(MIXED).isSolved(), "La griglia mescolata non deve risultare risolta");
    }

    /**
     * Tests that two swapped tiles are enough for the board not to be solved.
     */
    @Test
    void twoSwappedTilesDoNotCountAsSolved() {
        assertFalse(new FifteenBoardImpl(LAST_TILES_SWAPPED).isSolved(),
            "Con due tessere scambiate la griglia non è risolta");
    }

    /**
     * Tests that the tiles in order but with the empty cell first do not count as solved.
     */
    @Test
    void orderedTilesWithEmptyCellFirstDoNotCountAsSolved() {
        assertFalse(new FifteenBoardImpl(EMPTY_CELL_FIRST).isSolved(),
            "La casella vuota all'inizio non conta come griglia risolta");
    }

    /**
     * Tests that the ordered layout can be solved.
     */
    @Test
    void solvedLayoutIsSolvable() {
        assertTrue(new FifteenBoardImpl().isSolvable(), "La griglia ordinata deve essere risolvibile");
    }

    /**
     * Tests that a layout one move away from the solution can be solved.
     */
    @Test
    void layoutOneMoveFromSolvedIsSolvable() {
        assertTrue(new FifteenBoardImpl(EMPTY_CELL_ONE_ROW_UP).isSolvable(),
            "A una mossa dalla soluzione la griglia deve essere risolvibile");
    }

    /**
     * Tests that the layout with the last two tiles swapped cannot be solved.
     */
    @Test
    void lastTilesSwappedAreNotSolvable() {
        assertFalse(new FifteenBoardImpl(LAST_TILES_SWAPPED).isSolvable(), NOT_SOLVABLE);
    }

    /**
     * Tests that swapping two tiles of a solvable layout makes it not solvable.
     */
    @Test
    void swappingTwoTilesMakesLayoutNotSolvable() {
        assertFalse(new FifteenBoardImpl(EMPTY_CELL_ONE_ROW_UP_WITH_SWAP).isSolvable(), NOT_SOLVABLE);
    }

    /**
     * Tests that the tiles in order with the empty cell first cannot be solved.
     */
    @Test
    void orderedTilesWithEmptyCellFirstAreNotSolvable() {
        assertFalse(new FifteenBoardImpl(EMPTY_CELL_FIRST).isSolvable(), NOT_SOLVABLE);
    }

    /**
     * Tests that legal moves never make the board not solvable.
     */
    @Test
    void legalMovesKeepTheBoardSolvable() {
        final FifteenBoard board = new FifteenBoardImpl();
        for (final Direction direction : List.of(Direction.DOWN, Direction.RIGHT, Direction.DOWN, Direction.UP)) {
            assertTrue(board.move(direction), "La mossa deve essere valida");
            assertTrue(board.isSolvable(), "Dopo una mossa valida la griglia deve restare risolvibile");
        }
    }

    // controlla che il costruttore rifiuti la griglia
    private static void assertRejected(final int[][] tiles) {
        assertThrows(IllegalArgumentException.class, () -> new FifteenBoardImpl(tiles),
            "Deve lanciare IllegalArgumentException se la griglia non è valida");
    }
}
