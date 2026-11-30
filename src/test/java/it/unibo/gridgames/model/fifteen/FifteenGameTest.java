package it.unibo.gridgames.model.fifteen;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Iterator;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the FifteenGame class.
 */
class FifteenGameTest {

    private static final int[][] SOLVED = {
        {1, 2, 3, 4},
        {5, 6, 7, 8},
        {9, 10, 11, 12},
        {13, 14, 15, 0},
    };
    // basta spostare il 15 a sinistra per vincere
    private static final int[][] ONE_MOVE_LEFT = {
        {1, 2, 3, 4},
        {5, 6, 7, 8},
        {9, 10, 11, 12},
        {13, 14, 0, 15},
    };
    private static final int[][] ONE_MOVE_LEFT_AFTER_DOWN = {
        {1, 2, 3, 4},
        {5, 6, 7, 8},
        {9, 10, 0, 12},
        {13, 14, 11, 15},
    };
    private static final int[][] THREE_MOVES_LEFT = {
        {1, 2, 3, 4},
        {5, 6, 0, 8},
        {9, 10, 7, 11},
        {13, 14, 15, 12},
    };
    private static final int MOVES_TO_WIN = 3;
    private static final int LAST = FifteenBoard.SIZE - 1;
    private static final long SEED = 42L;

    // messaggi usati in più test
    private static final String STILL_PLAYING = "La partita deve essere ancora in corso";
    private static final String GAME_WON = "La partita deve risultare vinta";
    private static final String SAME_BOARD = "La griglia non corrisponde";
    private static final String NO_MOVES = "Il contatore delle mosse deve essere 0";
    private static final String ONE_MOVE = "Il contatore delle mosse deve essere 1";
    private static final String MOVE_ACCEPTED = "La mossa deve essere accettata";
    private static final String MOVE_REFUSED = "La mossa deve essere rifiutata";

    /**
     * Tests that creating a game without a shuffler throws an exception.
     */
    @Test
    void nullShufflerIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new FifteenGameImpl(null),
            "Deve lanciare IllegalArgumentException se lo shuffler è nullo");
    }

    /**
     * Tests that a new game starts from the board given by the shuffler.
     */
    @Test
    void gameStartsFromTheShuffledBoard() {
        final FifteenGame game = gameFrom(THREE_MOVES_LEFT);
        assertArrayEquals(THREE_MOVES_LEFT, game.getTiles(), SAME_BOARD);
        assertEquals(FifteenGameState.PLAYING, game.getState(), STILL_PLAYING);
        assertEquals(0, game.getMoveCount(), NO_MOVES);
    }

    /**
     * Tests that the game works with the real shuffler.
     */
    @Test
    void gameWorksWithTheRealShuffler() {
        final FifteenGame game = new FifteenGameImpl(new FifteenShufflerImpl(new Random(SEED)));
        assertEquals(FifteenGameState.PLAYING, game.getState(), STILL_PLAYING);
        assertTrue(new FifteenBoardImpl(game.getTiles()).isSolvable(), "La griglia iniziale deve essere risolvibile");
    }

    /**
     * Tests that a legal move changes the board and increases the move count.
     */
    @Test
    void legalMoveUpdatesTheBoardAndTheCounter() {
        final FifteenGame game = gameFrom(ONE_MOVE_LEFT);
        assertTrue(game.move(Direction.DOWN), MOVE_ACCEPTED);
        assertArrayEquals(ONE_MOVE_LEFT_AFTER_DOWN, game.getTiles(), SAME_BOARD);
        assertEquals(1, game.getMoveCount(), ONE_MOVE);
        assertEquals(FifteenGameState.PLAYING, game.getState(), STILL_PLAYING);
    }

    /**
     * Tests that illegal moves leave the board and the count unchanged.
     */
    @Test
    void illegalMovesChangeNothing() {
        final FifteenGame game = gameFrom(ONE_MOVE_LEFT);
        assertFalse(game.move(Direction.UP), MOVE_REFUSED);
        assertFalse(game.moveTile(0, 0), "Una tessera lontana dalla casella vuota non si deve spostare");
        assertArrayEquals(ONE_MOVE_LEFT, game.getTiles(), SAME_BOARD);
        assertEquals(0, game.getMoveCount(), NO_MOVES);
        assertEquals(FifteenGameState.PLAYING, game.getState(), STILL_PLAYING);
    }

    /**
     * Tests that a null direction or a cell outside the board throw an exception during the game.
     */
    @Test
    void invalidMovesAreRejectedWhilePlaying() {
        final FifteenGame game = gameFrom(ONE_MOVE_LEFT);
        assertThrows(IllegalArgumentException.class, () -> game.move(null),
            "Deve lanciare IllegalArgumentException se la direzione è nulla");
        assertThrows(IllegalArgumentException.class, () -> game.moveTile(-1, 0),
            "Deve lanciare IllegalArgumentException se la casella è fuori dalla griglia");
    }

    /**
     * Tests that the last move made with the arrows wins the game.
     */
    @Test
    void lastMoveByDirectionWinsTheGame() {
        final FifteenGame game = gameFrom(ONE_MOVE_LEFT);
        assertTrue(game.move(Direction.LEFT), MOVE_ACCEPTED);
        assertEquals(FifteenGameState.WON, game.getState(), GAME_WON);
        assertArrayEquals(SOLVED, game.getTiles(), "La griglia deve essere ordinata");
    }

    /**
     * Tests that the last move made by clicking a tile wins the game.
     */
    @Test
    void lastMoveByTileWinsTheGame() {
        final FifteenGame game = gameFrom(ONE_MOVE_LEFT);
        assertTrue(game.moveTile(LAST, LAST), "La tessera vicina alla casella vuota si deve spostare");
        assertEquals(FifteenGameState.WON, game.getState(), GAME_WON);
        assertArrayEquals(SOLVED, game.getTiles(), "Dopo la vittoria la griglia deve essere ordinata");
    }

    /**
     * Tests a whole game, from the first move to the victory.
     */
    @Test
    void completeGameEndsInVictoryWithTheRightCount() {
        final FifteenGame game = gameFrom(THREE_MOVES_LEFT);
        assertTrue(game.move(Direction.UP), "La prima mossa deve essere accettata");
        assertEquals(FifteenGameState.PLAYING, game.getState(), "Dopo la prima mossa si gioca ancora");
        assertTrue(game.move(Direction.LEFT), "La seconda mossa deve essere accettata");
        assertEquals(FifteenGameState.PLAYING, game.getState(), "Dopo la seconda mossa si gioca ancora");
        assertTrue(game.move(Direction.UP), "La terza mossa deve essere accettata");
        assertEquals(FifteenGameState.WON, game.getState(), "Dopo la terza mossa la partita deve essere vinta");
        assertEquals(MOVES_TO_WIN, game.getMoveCount(), "Le mosse contate devono essere 3");
    }

    /**
     * Tests that a won game does not accept any other move.
     */
    @Test
    void wonGameRefusesEveryMove() {
        final FifteenGame game = gameFrom(ONE_MOVE_LEFT);
        game.move(Direction.LEFT); // vittoria
        assertFalse(game.move(Direction.DOWN), MOVE_REFUSED);
        assertFalse(game.moveTile(LAST - 1, LAST), "Dopo la vittoria il click non deve spostare tessere");
        assertArrayEquals(SOLVED, game.getTiles(), "La griglia vinta non deve cambiare");
        assertEquals(1, game.getMoveCount(), ONE_MOVE);
        assertEquals(FifteenGameState.WON, game.getState(), GAME_WON);
    }

    /**
     * Tests that changing the returned board does not change the game.
     */
    @Test
    void returnedTilesAreACopy() {
        final FifteenGame game = gameFrom(ONE_MOVE_LEFT);
        game.getTiles()[0][0] = FifteenBoard.EMPTY;
        assertArrayEquals(ONE_MOVE_LEFT, game.getTiles(), "Modificare la copia non deve cambiare la partita");
    }

    /**
     * Tests that a new game takes a new board and starts again from zero moves.
     */
    @Test
    void newGameTakesAnotherBoardAndResetsTheCounter() {
        final FifteenGame game = gameFrom(ONE_MOVE_LEFT, THREE_MOVES_LEFT);
        game.move(Direction.DOWN);
        game.newGame();
        assertArrayEquals(THREE_MOVES_LEFT, game.getTiles(), "La nuova partita deve usare la nuova griglia");
        assertEquals(0, game.getMoveCount(), NO_MOVES);
        assertEquals(FifteenGameState.PLAYING, game.getState(), STILL_PLAYING);
    }

    /**
     * Tests that after a victory a new game can be played.
     */
    @Test
    void newGameAfterVictoryCanBePlayed() {
        final FifteenGame game = gameFrom(ONE_MOVE_LEFT, ONE_MOVE_LEFT);
        game.move(Direction.LEFT);
        game.newGame();
        assertEquals(FifteenGameState.PLAYING, game.getState(), "La nuova partita deve essere in corso");
        assertTrue(game.move(Direction.LEFT), MOVE_ACCEPTED);
        assertEquals(FifteenGameState.WON, game.getState(), GAME_WON);
    }

    // crea una partita che usa le griglie passate, una per ogni nuova partita
    private static FifteenGame gameFrom(final int[][]... layouts) {
        final Iterator<int[][]> boards = List.of(layouts).iterator();
        return new FifteenGameImpl(() -> new FifteenBoardImpl(boards.next()));
    }
}
