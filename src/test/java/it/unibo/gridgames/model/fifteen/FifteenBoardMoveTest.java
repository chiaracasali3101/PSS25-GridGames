package it.unibo.gridgames.model.fifteen;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Unit tests for the moves of the FifteenBoard class.
 */
class FifteenBoardMoveTest {

    private static final int[][] SOLVED = {
        {1, 2, 3, 4},
        {5, 6, 7, 8},
        {9, 10, 11, 12},
        {13, 14, 15, 0},
    };
    private static final int[][] EMPTY_CELL_FIRST = {
        {0, 1, 2, 3},
        {4, 5, 6, 7},
        {8, 9, 10, 11},
        {12, 13, 14, 15},
    };
    // la casella vuota è in mezzo, così si può muovere in tutte e quattro le direzioni
    private static final int[][] MIXED = {
        {5, 1, 2, 4},
        {9, 6, 0, 3},
        {13, 10, 7, 8},
        {14, 15, 11, 12},
    };
    private static final int[][] MIXED_AFTER_UP = {
        {5, 1, 2, 4},
        {9, 6, 7, 3},
        {13, 10, 0, 8},
        {14, 15, 11, 12},
    };
    private static final int[][] MIXED_AFTER_DOWN = {
        {5, 1, 0, 4},
        {9, 6, 2, 3},
        {13, 10, 7, 8},
        {14, 15, 11, 12},
    };
    private static final int[][] MIXED_AFTER_LEFT = {
        {5, 1, 2, 4},
        {9, 6, 3, 0},
        {13, 10, 7, 8},
        {14, 15, 11, 12},
    };
    private static final int[][] MIXED_AFTER_RIGHT = {
        {5, 1, 2, 4},
        {9, 0, 6, 3},
        {13, 10, 7, 8},
        {14, 15, 11, 12},
    };
    private static final int EMPTY_ROW = 1;
    private static final int EMPTY_COLUMN = 2;

    private static final String OUTSIDE = "Deve lanciare IllegalArgumentException se la casella è fuori dalla griglia";
    private static final String NO_MOVES = "Il contatore delle mosse deve essere 0";

    /**
     * Tests that the tile below the empty cell slides up.
     */
    @Test
    void tileBelowEmptyCellSlidesUp() {
        assertDirectionApplied(Direction.UP, MIXED_AFTER_UP);
    }

    /**
     * Tests that the tile above the empty cell slides down.
     */
    @Test
    void tileAboveEmptyCellSlidesDown() {
        assertDirectionApplied(Direction.DOWN, MIXED_AFTER_DOWN);
    }

    /**
     * Tests that the tile on the right of the empty cell slides left.
     */
    @Test
    void tileOnTheRightOfEmptyCellSlidesLeft() {
        assertDirectionApplied(Direction.LEFT, MIXED_AFTER_LEFT);
    }

    /**
     * Tests that the tile on the left of the empty cell slides right.
     */
    @Test
    void tileOnTheLeftOfEmptyCellSlidesRight() {
        assertDirectionApplied(Direction.RIGHT, MIXED_AFTER_RIGHT);
    }

    /**
     * Tests that after a move the empty cell is where the tile was.
     */
    @Test
    void emptyCellPositionFollowsTheMove() {
        final FifteenBoard board = new FifteenBoardImpl(MIXED);
        board.move(Direction.UP);
        assertEquals(EMPTY_ROW + 1, board.getEmptyRow(), "La casella vuota deve scendere di una riga");
        assertEquals(EMPTY_COLUMN, board.getEmptyColumn(), "La colonna della casella vuota non deve cambiare");
    }

    /**
     * Tests that a direction with no tile to slide is refused.
     */
    @Test
    void directionWithoutTileToSlideIsRefused() {
        // casella vuota in un angolo: due direzioni non hanno tessere da spostare
        assertDirectionRefused(SOLVED, Direction.UP);
        assertDirectionRefused(SOLVED, Direction.LEFT);
        assertDirectionRefused(EMPTY_CELL_FIRST, Direction.DOWN);
        assertDirectionRefused(EMPTY_CELL_FIRST, Direction.RIGHT);
    }

    /**
     * Tests that a null direction throws an exception.
     */
    @Test
    void nullDirectionIsRejected() {
        final FifteenBoard board = new FifteenBoardImpl();
        assertThrows(IllegalArgumentException.class, () -> board.move(null),
            "Deve lanciare IllegalArgumentException se la direzione è nulla");
    }

    /**
     * Tests that two moves in opposite directions bring the board back.
     */
    @Test
    void movesInOppositeDirectionsRestoreTheLayout() {
        final FifteenBoard board = new FifteenBoardImpl();
        board.move(Direction.DOWN);
        assertFalse(board.isSolved(), "Dopo la prima mossa la griglia non deve essere ordinata");
        board.move(Direction.UP);
        assertTrue(board.isSolved(), "La mossa opposta deve rimettere in ordine la griglia");
    }

    /**
     * Tests that clicking the tile below the empty cell moves it.
     */
    @Test
    void adjacentTileBelowMovesIntoEmptyCell() {
        assertTileApplied(EMPTY_ROW + 1, EMPTY_COLUMN, MIXED_AFTER_UP);
    }

    /**
     * Tests that clicking the tile above the empty cell moves it.
     */
    @Test
    void adjacentTileAboveMovesIntoEmptyCell() {
        assertTileApplied(EMPTY_ROW - 1, EMPTY_COLUMN, MIXED_AFTER_DOWN);
    }

    /**
     * Tests that clicking the tile on the right of the empty cell moves it.
     */
    @Test
    void adjacentTileOnTheRightMovesIntoEmptyCell() {
        assertTileApplied(EMPTY_ROW, EMPTY_COLUMN + 1, MIXED_AFTER_LEFT);
    }

    /**
     * Tests that clicking the tile on the left of the empty cell moves it.
     */
    @Test
    void adjacentTileOnTheLeftMovesIntoEmptyCell() {
        assertTileApplied(EMPTY_ROW, EMPTY_COLUMN - 1, MIXED_AFTER_RIGHT);
    }

    /**
     * Tests that a tile on the diagonal of the empty cell does not move.
     */
    @Test
    void diagonalTileIsRefused() {
        assertTileRefused(EMPTY_ROW - 1, EMPTY_COLUMN - 1);
    }

    /**
     * Tests that a distant tile in the same row does not move.
     */
    @Test
    void distantTileInTheSameRowIsRefused() {
        assertTileRefused(EMPTY_ROW, EMPTY_COLUMN - 2);
    }

    /**
     * Tests that a distant tile in the same column does not move.
     */
    @Test
    void distantTileInTheSameColumnIsRefused() {
        assertTileRefused(EMPTY_ROW + 2, EMPTY_COLUMN);
    }

    /**
     * Tests that clicking the empty cell does nothing.
     */
    @Test
    void emptyCellCannotMoveOntoItself() {
        assertTileRefused(EMPTY_ROW, EMPTY_COLUMN);
    }

    /**
     * Tests that clicking a cell outside the board throws an exception.
     */
    @Test
    void movingOutsideTheBoardIsRejected() {
        final FifteenBoard board = new FifteenBoardImpl();
        assertThrows(IllegalArgumentException.class, () -> board.moveTile(-1, 0), OUTSIDE);
        assertThrows(IllegalArgumentException.class, () -> board.moveTile(0, -1), OUTSIDE);
        assertThrows(IllegalArgumentException.class, () -> board.moveTile(FifteenBoard.SIZE, 0), OUTSIDE);
        assertThrows(IllegalArgumentException.class, () -> board.moveTile(0, FifteenBoard.SIZE), OUTSIDE);
    }

    /**
     * Tests that a new board starts from zero moves.
     */
    @Test
    void newBoardHasNoMoves() {
        assertEquals(0, new FifteenBoardImpl().getMoveCount(), NO_MOVES);
        assertEquals(0, new FifteenBoardImpl(MIXED).getMoveCount(), NO_MOVES);
    }

    /**
     * Tests that every legal move increases the move count by one.
     */
    @Test
    void everyLegalMoveIncrementsTheCounter() {
        final FifteenBoard board = new FifteenBoardImpl(MIXED);
        board.move(Direction.UP);
        assertEquals(1, board.getMoveCount(), "Dopo una mossa il contatore deve essere 1");
        board.moveTile(EMPTY_ROW, EMPTY_COLUMN);
        assertEquals(2, board.getMoveCount(), "Dopo due mosse il contatore deve essere 2");
    }

    /**
     * Tests that illegal moves do not change the move count.
     */
    @Test
    void illegalMovesLeaveTheCounterUnchanged() {
        final FifteenBoard board = new FifteenBoardImpl();
        board.move(Direction.UP);
        board.moveTile(0, 0);
        assertEquals(0, board.getMoveCount(), NO_MOVES);
    }

    // metodi di supporto: provano una mossa sulla griglia MIXED e controllano il risultato

    private static void assertDirectionApplied(final Direction direction, final int[][] expected) {
        final FifteenBoard board = new FifteenBoardImpl(MIXED);
        assertTrue(board.move(direction), "La mossa con la freccia deve essere accettata");
        assertArrayEquals(expected, board.getTiles(), "La griglia dopo la mossa non corrisponde");
    }

    private static void assertDirectionRefused(final int[][] layout, final Direction direction) {
        final FifteenBoard board = new FifteenBoardImpl(layout);
        assertFalse(board.move(direction), "La mossa con la freccia deve essere rifiutata");
        assertArrayEquals(layout, board.getTiles(), "Dopo una mossa rifiutata la griglia non deve cambiare");
    }

    private static void assertTileApplied(final int row, final int column, final int[][] expected) {
        final FifteenBoard board = new FifteenBoardImpl(MIXED);
        assertTrue(board.moveTile(row, column), "La tessera vicina alla casella vuota si deve spostare");
        assertArrayEquals(expected, board.getTiles(), "La griglia dopo il click non corrisponde");
    }

    private static void assertTileRefused(final int row, final int column) {
        final FifteenBoard board = new FifteenBoardImpl(MIXED);
        assertFalse(board.moveTile(row, column), "La tessera non vicina alla casella vuota non si deve spostare");
        assertArrayEquals(MIXED, board.getTiles(), "Dopo un click non valido la griglia non deve cambiare");
    }
}
