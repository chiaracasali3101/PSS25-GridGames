package it.unibo.gridgames.controller.fifteen;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unibo.gridgames.model.fifteen.Direction;
import it.unibo.gridgames.model.fifteen.FifteenBoardImpl;
import it.unibo.gridgames.model.fifteen.FifteenGame;
import it.unibo.gridgames.model.fifteen.FifteenGameImpl;
import it.unibo.gridgames.model.fifteen.FifteenScore;
import it.unibo.gridgames.model.score.GameRecordImpl;
import it.unibo.gridgames.model.score.GameType;
import it.unibo.gridgames.model.timer.GameTimer;
import it.unibo.gridgames.persistence.ScoreManager;
import it.unibo.gridgames.view.fifteen.FifteenView;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.Executor;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the FifteenController class, with a fake view, timer and score manager.
 */
class FifteenControllerTest {

    // ogni partita parte da qui: basta spostare il 15 per vincere
    private static final int[][] ONE_MOVE_LEFT = {
        {1, 2, 3, 4},
        {5, 6, 7, 8},
        {9, 10, 11, 12},
        {13, 14, 0, 15},
    };
    private static final int[][] AFTER_SLIDING_FOURTEEN = {
        {1, 2, 3, 4},
        {5, 6, 7, 8},
        {9, 10, 11, 12},
        {13, 0, 14, 15},
    };
    private static final int[][] SOLVED = {
        {1, 2, 3, 4},
        {5, 6, 7, 8},
        {9, 10, 11, 12},
        {13, 14, 15, 0},
    };
    private static final int LAST = 3;
    private static final int EMPTY_COLUMN = 2;
    private static final int FOURTEEN_COLUMN = 1;
    private static final Duration PLAYED = Duration.ofSeconds(7);
    private static final Duration PLAYED_LATER = Duration.ofSeconds(9);
    private static final Duration PLAYED_WITH_FRACTION = Duration.ofMillis(7_900);
    private static final long PLAYED_SECONDS = 7L;
    private static final String PLAYER = "Martina";

    // messaggi usati in più test
    private static final String NULL_ARGUMENT = "Deve lanciare IllegalArgumentException se un argomento è nullo";
    private static final String TIMER_RUNNING = "Il cronometro deve essere in funzione";
    private static final String TIMER_STOPPED = "Il cronometro deve essere fermo";
    private static final String BOARD_SHOWN = "La griglia mostrata non corrisponde";
    private static final String NO_MOVES = "Le mosse mostrate devono essere 0";
    private static final String ONE_MOVE = "Le mosse mostrate devono essere 1";
    private static final String TIME_ZERO = "Il tempo mostrato deve essere 0";
    private static final String TIME_SHOWN = "Il tempo mostrato non corrisponde";
    private static final String NOT_REDRAWN = "La griglia non deve essere ridisegnata";
    private static final String ONE_ILLEGAL = "La mossa non valida deve essere segnalata una volta";
    private static final String NO_ILLEGAL = "Nessuna mossa deve essere segnalata come non valida";
    private static final String ONE_VICTORY = "La vittoria deve essere mostrata una volta";
    private static final String NOTHING_SAVED = "Non deve essere salvato nessun record";
    private static final String SAVED_MOVES = "Le mosse salvate non corrispondono";
    private static final String SAVED_SECONDS = "I secondi salvati non corrispondono";
    private static final String TIME_NOT_UPDATED = "Il tempo non deve essere aggiornato";
    private static final String TWO_REQUESTS = "Il nome deve essere chiesto due volte";

    private FakeView view;
    private FakeTimer timer;
    private FakeScoreManager scoreManager;
    private QueuedExecutor uiExecutor;
    private int backCalls;
    private FifteenController controller;

    /**
     * Creates the controller with the fake objects before each test.
     */
    @BeforeEach
    void createController() {
        this.view = new FakeView();
        this.timer = new FakeTimer();
        this.scoreManager = new FakeScoreManager();
        this.uiExecutor = new QueuedExecutor();
        this.controller = new FifteenControllerImpl(
            this.view,
            newGame(),
            this.timer,
            this.uiExecutor,
            this.scoreManager,
            () -> this.backCalls++
        );
    }

    /**
     * Tests that a null argument in the constructor throws an exception.
     */
    @Test
    void nullArgumentsAreRejected() {
        final FifteenGame game = newGame();
        final Runnable onBack = () -> { };
        assertThrows(IllegalArgumentException.class,
            () -> new FifteenControllerImpl(null, game, this.timer, this.uiExecutor, this.scoreManager, onBack),
            NULL_ARGUMENT);
        assertThrows(IllegalArgumentException.class,
            () -> new FifteenControllerImpl(this.view, null, this.timer, this.uiExecutor, this.scoreManager, onBack),
            NULL_ARGUMENT);
        assertThrows(IllegalArgumentException.class,
            () -> new FifteenControllerImpl(this.view, game, null, this.uiExecutor, this.scoreManager, onBack),
            NULL_ARGUMENT);
        assertThrows(IllegalArgumentException.class,
            () -> new FifteenControllerImpl(this.view, game, this.timer, null, this.scoreManager, onBack),
            NULL_ARGUMENT);
        assertThrows(IllegalArgumentException.class,
            () -> new FifteenControllerImpl(this.view, game, this.timer, this.uiExecutor, null, onBack),
            NULL_ARGUMENT);
        assertThrows(IllegalArgumentException.class,
            () -> new FifteenControllerImpl(this.view, game, this.timer, this.uiExecutor, this.scoreManager, null),
            NULL_ARGUMENT);
    }

    /**
     * Tests that creating the controller does not show the screen or start the timer.
     */
    @Test
    void creatingTheControllerDoesNotStartAnything() {
        assertEquals(0, this.view.showCalls, "La schermata non deve essere ancora mostrata");
        assertFalse(this.timer.isRunning(), TIMER_STOPPED);
    }

    /**
     * Tests that start shows the screen with a new game and starts the timer.
     */
    @Test
    void startShowsTheScreenWithANewGame() {
        this.controller.start();
        assertEquals(1, this.view.showCalls, "La schermata deve essere mostrata una volta");
        assertArrayEquals(ONE_MOVE_LEFT, this.view.board, BOARD_SHOWN);
        assertEquals(0, this.view.moves, NO_MOVES);
        assertEquals(Duration.ZERO, this.view.time, TIME_ZERO);
        assertTrue(this.timer.isRunning(), TIMER_RUNNING);
    }

    /**
     * Tests that a legal click on a tile updates the screen.
     */
    @Test
    void legalMoveOnATileUpdatesTheScreen() {
        this.controller.start();
        this.view.selectTile(LAST, FOURTEEN_COLUMN);
        assertArrayEquals(AFTER_SLIDING_FOURTEEN, this.view.board, BOARD_SHOWN);
        assertEquals(1, this.view.moves, ONE_MOVE);
        assertTrue(this.timer.isRunning(), TIMER_RUNNING);
        assertEquals(0, this.view.victories, "La vittoria non deve essere mostrata");
    }

    /**
     * Tests that a legal move with the arrows updates the screen.
     */
    @Test
    void legalMoveByDirectionUpdatesTheScreen() {
        this.controller.start();
        this.view.selectDirection(Direction.RIGHT);
        assertArrayEquals(AFTER_SLIDING_FOURTEEN, this.view.board, BOARD_SHOWN);
        assertEquals(1, this.view.moves, ONE_MOVE);
    }

    /**
     * Tests that an illegal click on a tile does not change the screen.
     */
    @Test
    void illegalMoveOnATileChangesNothing() {
        this.controller.start();
        final int drawsBefore = this.view.boardDraws;
        this.view.selectTile(0, 0);
        assertEquals(drawsBefore, this.view.boardDraws, NOT_REDRAWN);
        assertArrayEquals(ONE_MOVE_LEFT, this.view.board, BOARD_SHOWN);
        assertEquals(0, this.view.moves, NO_MOVES);
    }

    /**
     * Tests that an illegal move with the arrows does not change the screen.
     */
    @Test
    void illegalMoveByDirectionChangesNothing() {
        this.controller.start();
        final int drawsBefore = this.view.boardDraws;
        this.view.selectDirection(Direction.UP);
        assertEquals(drawsBefore, this.view.boardDraws, NOT_REDRAWN);
        assertEquals(0, this.view.moves, NO_MOVES);
    }

    /**
     * Tests that an illegal click on a tile is shown to the user.
     */
    @Test
    void illegalMoveOnATileIsReported() {
        this.controller.start();
        this.view.selectTile(0, 0);
        assertEquals(1, this.view.illegalMoves, ONE_ILLEGAL);
    }

    /**
     * Tests that an illegal move with the arrows is shown to the user.
     */
    @Test
    void illegalMoveByDirectionIsReported() {
        this.controller.start();
        this.view.selectDirection(Direction.UP);
        assertEquals(1, this.view.illegalMoves, ONE_ILLEGAL);
    }

    /**
     * Tests that legal moves are not shown as illegal.
     */
    @Test
    void legalMovesAreNotReportedAsIllegal() {
        this.controller.start();
        this.view.selectTile(LAST, FOURTEEN_COLUMN);
        this.view.selectDirection(Direction.LEFT);
        assertEquals(0, this.view.illegalMoves, NO_ILLEGAL);
    }

    /**
     * Tests that moves after the victory are not shown as illegal.
     */
    @Test
    void movesAfterTheVictoryAreNotReportedAsIllegal() {
        this.controller.start();
        this.view.selectTile(LAST, LAST);
        this.view.selectTile(0, 0);
        this.view.selectDirection(Direction.UP);
        assertEquals(0, this.view.illegalMoves, NO_ILLEGAL);
    }

    /**
     * Tests that the winning click ends the game and stops the timer.
     */
    @Test
    void winningOnATileEndsTheGame() {
        this.controller.start();
        this.timer.elapsed = PLAYED;
        this.view.selectTile(LAST, LAST);
        assertArrayEquals(SOLVED, this.view.board, "La griglia mostrata deve essere ordinata");
        assertEquals(1, this.view.moves, ONE_MOVE);
        assertEquals(1, this.view.victories, ONE_VICTORY);
        assertEquals(PLAYED, this.view.time, "Deve essere mostrato il tempo finale");
        assertFalse(this.timer.isRunning(), TIMER_STOPPED);
    }

    /**
     * Tests that the winning move with the arrows ends the game and stops the timer.
     */
    @Test
    void winningByDirectionEndsTheGame() {
        this.controller.start();
        this.view.selectDirection(Direction.LEFT);
        assertEquals(1, this.view.victories, ONE_VICTORY);
        assertFalse(this.timer.isRunning(), TIMER_STOPPED);
    }

    /**
     * Tests that the moves after the victory do nothing.
     */
    @Test
    void movesAfterTheVictoryAreIgnored() {
        this.controller.start();
        this.view.selectTile(LAST, LAST);
        final int drawsBefore = this.view.boardDraws;
        this.view.selectTile(LAST, EMPTY_COLUMN);
        this.view.selectDirection(Direction.RIGHT);
        assertEquals(drawsBefore, this.view.boardDraws, NOT_REDRAWN);
        assertEquals(1, this.view.moves, ONE_MOVE);
        assertEquals(1, this.view.victories, ONE_VICTORY);
    }

    /**
     * Tests that a new game resets the board, the move count and the time.
     */
    @Test
    void newGameRestartsBoardCounterAndTime() {
        this.controller.start();
        this.view.selectTile(LAST, FOURTEEN_COLUMN);
        this.timer.elapsed = PLAYED;
        this.view.selectNewGame();
        assertArrayEquals(ONE_MOVE_LEFT, this.view.board, BOARD_SHOWN);
        assertEquals(0, this.view.moves, NO_MOVES);
        assertEquals(Duration.ZERO, this.view.time, TIME_ZERO);
        assertEquals(Duration.ZERO, this.timer.getElapsed(), "Il cronometro deve ripartire da zero");
        assertTrue(this.timer.isRunning(), TIMER_RUNNING);
    }

    /**
     * Tests that after a victory a new game can be played and won.
     */
    @Test
    void newGameAfterTheVictoryCanBePlayed() {
        this.controller.start();
        this.view.selectTile(LAST, LAST);
        this.view.selectNewGame();
        assertTrue(this.timer.isRunning(), TIMER_RUNNING);
        this.view.selectTile(LAST, LAST);
        assertEquals(1, this.view.moves, ONE_MOVE);
        assertEquals(2, this.view.victories, "Le vittorie mostrate devono essere 2");
    }

    /**
     * Tests that the back button stops the timer and leaves the game.
     */
    @Test
    void backStopsTheTimerAndLeaves() {
        this.controller.start();
        this.timer.elapsed = PLAYED;
        this.view.selectBack();
        assertEquals(1, this.backCalls, "L'azione per tornare al menu deve essere chiamata una volta");
        assertFalse(this.timer.isRunning(), TIMER_STOPPED);
        assertEquals(Duration.ZERO, this.timer.getElapsed(), "Il cronometro deve tornare a zero");
    }

    /**
     * Tests that start after back begins a new game.
     */
    @Test
    void startAfterBackBeginsAFreshGame() {
        this.controller.start();
        this.view.selectTile(LAST, FOURTEEN_COLUMN);
        this.view.selectBack();
        this.controller.start();
        assertArrayEquals(ONE_MOVE_LEFT, this.view.board, BOARD_SHOWN);
        assertEquals(0, this.view.moves, NO_MOVES);
        assertEquals(Duration.ZERO, this.view.time, TIME_ZERO);
        assertTrue(this.timer.isRunning(), TIMER_RUNNING);
    }

    /**
     * Tests that the ticks reach the view only through the executor of the graphical thread.
     */
    @Test
    void ticksReachTheViewOnlyThroughTheUiExecutor() {
        this.controller.start();
        this.timer.elapsed = PLAYED;
        this.timer.tick();
        assertEquals(Duration.ZERO, this.view.time, "Il tick non deve aggiornare la view direttamente");
        this.uiExecutor.runAll();
        assertEquals(PLAYED, this.view.time, TIME_SHOWN);
    }

    /**
     * Tests that a tick shows the time reached when it is handled, not when it was sent.
     */
    @Test
    void tickShowsTheTimeReachedWhenItIsHandled() {
        this.controller.start();
        this.timer.elapsed = PLAYED;
        this.timer.tick();
        this.timer.elapsed = PLAYED_LATER;
        this.uiExecutor.runAll();
        assertEquals(PLAYED_LATER, this.view.time, TIME_SHOWN);
    }

    /**
     * Tests that a late tick does not change the final time of a won game.
     */
    @Test
    void lateTickDoesNotOverwriteTheFinalTime() {
        this.controller.start();
        this.timer.elapsed = PLAYED;
        this.timer.tick();
        this.timer.elapsed = PLAYED_LATER;
        this.view.selectTile(LAST, LAST);
        final int updatesBefore = this.view.timeUpdates;
        this.uiExecutor.runAll();
        assertEquals(updatesBefore, this.view.timeUpdates, TIME_NOT_UPDATED);
        assertEquals(PLAYED_LATER, this.view.time, "Deve restare il tempo finale");
    }

    /**
     * Tests that a late tick does not change the time of the new game.
     */
    @Test
    void lateTickDoesNotOverwriteTheTimeOfANewGame() {
        this.controller.start();
        this.timer.elapsed = PLAYED;
        this.timer.tick();
        this.view.selectNewGame();
        this.uiExecutor.runAll();
        assertEquals(Duration.ZERO, this.view.time, TIME_ZERO);
    }

    /**
     * Tests that a late tick after leaving the game does not touch the view.
     */
    @Test
    void lateTickAfterBackDoesNotTouchTheView() {
        this.controller.start();
        this.timer.tick();
        this.view.selectBack();
        final int updatesBefore = this.view.timeUpdates;
        this.uiExecutor.runAll();
        assertEquals(updatesBefore, this.view.timeUpdates, TIME_NOT_UPDATED);
    }

    /**
     * Tests that the name is asked only once after the victory.
     */
    @Test
    void victoryAsksForThePlayerNameOnce() {
        this.controller.start();
        this.view.selectTile(LAST, LAST);
        this.view.selectTile(LAST, EMPTY_COLUMN);
        assertEquals(1, this.view.nameRequests, "Il nome deve essere chiesto una volta");
    }

    /**
     * Tests that the name is not asked while the game is not won.
     */
    @Test
    void movesThatDoNotWinDoNotAskForTheName() {
        this.controller.start();
        this.view.selectTile(LAST, FOURTEEN_COLUMN);
        this.view.selectTile(0, 0);
        assertEquals(0, this.view.nameRequests, "Il nome non deve essere chiesto");
    }

    /**
     * Tests that nothing is saved until the player enters the name.
     */
    @Test
    void nothingIsSavedBeforeTheNameIsEntered() {
        winGame(PLAYED);
        assertTrue(this.scoreManager.saved.isEmpty(), NOTHING_SAVED);
    }

    /**
     * Tests that the entered name saves the record of the won game.
     */
    @Test
    void enteredNameSavesTheRecordOfTheGame() {
        winGame(PLAYED);
        final LocalDateTime before = LocalDateTime.now();
        this.view.enterName(PLAYER);
        final LocalDateTime after = LocalDateTime.now();
        assertEquals(1, this.scoreManager.saved.size(), "Deve essere salvato un record");
        final GameRecordImpl record = this.scoreManager.saved.getFirst();
        assertEquals(PLAYER, record.getPlayerName(), "Il nome del giocatore non corrisponde");
        assertEquals(GameType.PUZZLE_15, record.getGameType(), "Il gioco deve essere il Gioco del 15");
        assertEquals(1, record.getMoves(), SAVED_MOVES);
        assertEquals(PLAYED_SECONDS, record.getDurationSeconds(), SAVED_SECONDS);
        assertEquals(FifteenScore.compute(1), record.getScore(), "Il punteggio non corrisponde");
        // la data deve essere quella del salvataggio
        assertFalse(record.getDateTime().isBefore(before), "La data non può essere precedente al salvataggio");
        assertFalse(record.getDateTime().isAfter(after), "La data non può essere successiva al salvataggio");
    }

    /**
     * Tests that the duration is saved in whole seconds.
     */
    @Test
    void savedDurationIsInWholeSeconds() {
        winGame(PLAYED_WITH_FRACTION);
        this.view.enterName(PLAYER);
        assertEquals(PLAYED_SECONDS, this.scoreManager.saved.getFirst().getDurationSeconds(),
            "La durata deve essere in secondi interi");
    }

    /**
     * Tests that a name entered after starting a new game saves the game that was won.
     */
    @Test
    void nameEnteredAfterANewGameSavesTheFinishedGame() {
        winGame(PLAYED);
        this.view.selectNewGame();
        this.view.selectTile(LAST, FOURTEEN_COLUMN);
        this.timer.elapsed = PLAYED_LATER;
        this.view.enterName(PLAYER);
        final GameRecordImpl record = this.scoreManager.saved.getFirst();
        assertEquals(1, record.getMoves(), SAVED_MOVES);
        assertEquals(PLAYED_SECONDS, record.getDurationSeconds(), SAVED_SECONDS);
    }

    /**
     * Tests that a blank name is refused and asked again.
     */
    @Test
    void blankNameIsRefusedAndAskedAgain() {
        checkRefusedName("   ");
    }

    /**
     * Tests that a name with a comma is refused and asked again.
     */
    @Test
    void nameWithACommaIsRefusedAndAskedAgain() {
        checkRefusedName("Mar,tina");
    }

    /**
     * Tests that a save error is shown and the game can go on.
     */
    @Test
    void saveFailureIsReportedWithoutStoppingTheApplication() {
        this.scoreManager.failing = true;
        winGame(PLAYED);
        this.view.enterName(PLAYER);
        assertEquals(1, this.view.saveErrors, "L'errore di salvataggio deve essere mostrato");
        assertTrue(this.scoreManager.saved.isEmpty(), NOTHING_SAVED);
        this.view.selectNewGame();
        assertTrue(this.timer.isRunning(), "Dopo l'errore si deve poter giocare ancora");
    }

    /**
     * Tests that a successful save does not show any error.
     */
    @Test
    void successfulSaveReportsNoError() {
        winGame(PLAYED);
        this.view.enterName(PLAYER);
        assertEquals(0, this.view.saveErrors, "Non deve essere mostrato nessun errore di salvataggio");
        assertEquals(0, this.view.invalidNames, "Il nome non deve essere segnalato come non valido");
    }

    /**
     * Tests that closing the window of the application stops the timer of the game.
     */
    @Test
    void closingTheWindowStopsTheTimer() {
        this.controller.start();
        this.view.closeWindow();
        assertFalse(this.timer.isRunning(), TIMER_STOPPED);
        assertEquals(0, this.backCalls, "Chiudere la finestra non deve tornare al menu");
    }

    /**
     * Tests that closing the window before starting a game does not show the game screen.
     */
    @Test
    void closingTheWindowBeforeStartingIsHarmless() {
        this.view.closeWindow();
        assertFalse(this.timer.isRunning(), TIMER_STOPPED);
        assertEquals(0, this.view.showCalls, "La schermata del gioco non deve essere mostrata");
    }

    // avvia una partita e la vince con una mossa
    private void winGame(final Duration played) {
        this.controller.start();
        this.timer.elapsed = played;
        this.view.selectTile(LAST, LAST);
    }

    // il nome sbagliato non viene salvato, il nome giusto sì
    private void checkRefusedName(final String name) {
        winGame(PLAYED);
        this.view.enterName(name);
        assertTrue(this.scoreManager.saved.isEmpty(), NOTHING_SAVED);
        assertEquals(1, this.view.invalidNames, "Il nome deve essere segnalato come non valido");
        assertEquals(2, this.view.nameRequests, TWO_REQUESTS);
        this.view.enterName(PLAYER);
        assertEquals(1, this.scoreManager.saved.size(), "Con il nome giusto il record deve essere salvato");
        assertEquals(2, this.view.nameRequests, TWO_REQUESTS);
    }

    private static FifteenGame newGame() {
        return new FifteenGameImpl(() -> new FifteenBoardImpl(ONE_MOVE_LEFT));
    }

    // esegue le azioni solo quando lo chiede il test, come farebbe Platform.runLater
    private static final class QueuedExecutor implements Executor {

        private final Queue<Runnable> tasks = new ArrayDeque<>();

        @Override
        public void execute(final Runnable task) {
            this.tasks.add(task);
        }

        void runAll() {
            while (!this.tasks.isEmpty()) {
                this.tasks.remove().run();
            }
        }
    }

    // cronometro finto: il tempo lo decide il test
    private static final class FakeTimer implements GameTimer {

        private Duration elapsed = Duration.ZERO;
        private boolean running;
        private Consumer<Duration> listener = time -> { };

        void tick() {
            this.listener.accept(this.elapsed);
        }

        @Override
        public void start() {
            this.running = true;
        }

        @Override
        public void pause() {
            this.running = false;
        }

        @Override
        public void resume() {
            this.running = true;
        }

        @Override
        public void stop() {
            this.running = false;
        }

        @Override
        public void reset() {
            this.running = false;
            this.elapsed = Duration.ZERO;
        }

        @Override
        public Duration getElapsed() {
            return this.elapsed;
        }

        @Override
        public boolean isRunning() {
            return this.running;
        }

        @Override
        public void onTick(final Consumer<Duration> tickListener) {
            this.listener = tickListener;
        }
    }

    // salva i record in una lista invece che nel file
    private static final class FakeScoreManager implements ScoreManager {

        private final List<GameRecordImpl> saved = new ArrayList<>();
        private boolean failing;

        @Override
        public void saveScore(final GameRecordImpl gameRecord) throws IOException {
            if (this.failing) {
                throw new IOException("Disk full");
            }
            this.saved.add(gameRecord);
        }

        @Override
        public List<GameRecordImpl> loadAllScores() {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<GameRecordImpl> getTopScores(final GameType gameType, final int limit) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int getNumberOfGamesPlayed(final GameType gameType) {
            throw new UnsupportedOperationException();
        }

        @Override
        public double getAverageScore(final GameType gameType) {
            throw new UnsupportedOperationException();
        }

        @Override
        public GameRecordImpl getHighestScore(final GameType gameType) {
            throw new UnsupportedOperationException();
        }
    }

    // view finta: conta le chiamate e simula i click dell'utente
    private static final class FakeView implements FifteenView {

        private int showCalls;
        private int[][] board;
        private int boardDraws;
        private int moves = -1;
        private Duration time;
        private int timeUpdates;
        private int victories;
        private int nameRequests;
        private int invalidNames;
        private int saveErrors;
        private int illegalMoves;
        private Consumer<String> onName = name -> { };
        private BiConsumer<Integer, Integer> onTile = (row, column) -> { };
        private Consumer<Direction> onDirection = direction -> { };
        private Runnable onNewGame = () -> { };
        private Runnable onBack = () -> { };
        private Runnable onWindowClosed = () -> { };

        void selectTile(final int row, final int column) {
            this.onTile.accept(row, column);
        }

        void selectDirection(final Direction direction) {
            this.onDirection.accept(direction);
        }

        void selectNewGame() {
            this.onNewGame.run();
        }

        void selectBack() {
            this.onBack.run();
        }

        void enterName(final String name) {
            this.onName.accept(name);
        }

        // simula la chiusura della finestra con la X
        void closeWindow() {
            this.onWindowClosed.run();
        }

        @Override
        public void show() {
            this.showCalls++;
        }

        @Override
        public void showBoard(final int[][] tiles) {
            this.board = tiles.clone();
            this.boardDraws++;
        }

        @Override
        public void showMoves(final int count) {
            this.moves = count;
        }

        @Override
        public void showTime(final Duration elapsed) {
            this.time = elapsed;
            this.timeUpdates++;
        }

        @Override
        public void showVictory() {
            this.victories++;
        }

        @Override
        public void showIllegalMove() {
            this.illegalMoves++;
        }

        @Override
        public void askPlayerName(final Consumer<String> listener) {
            this.onName = listener;
            this.nameRequests++;
        }

        @Override
        public void showInvalidPlayerName() {
            this.invalidNames++;
        }

        @Override
        public void showSaveError() {
            this.saveErrors++;
        }

        @Override
        public void onTileSelected(final BiConsumer<Integer, Integer> listener) {
            this.onTile = listener;
        }

        @Override
        public void onDirectionSelected(final Consumer<Direction> listener) {
            this.onDirection = listener;
        }

        @Override
        public void onNewGameSelected(final Runnable listener) {
            this.onNewGame = listener;
        }

        @Override
        public void onBackSelected(final Runnable listener) {
            this.onBack = listener;
        }

        @Override
        public void onWindowClosed(final Runnable listener) {
            this.onWindowClosed = listener;
        }
    }
}
