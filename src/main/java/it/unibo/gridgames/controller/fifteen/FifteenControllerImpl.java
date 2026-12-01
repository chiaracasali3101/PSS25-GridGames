package it.unibo.gridgames.controller.fifteen;

import it.unibo.gridgames.model.fifteen.Direction;
import it.unibo.gridgames.model.fifteen.FifteenGame;
import it.unibo.gridgames.model.fifteen.FifteenGameImpl;
import it.unibo.gridgames.model.fifteen.FifteenGameState;
import it.unibo.gridgames.model.fifteen.FifteenScore;
import it.unibo.gridgames.model.fifteen.FifteenShufflerImpl;
import it.unibo.gridgames.model.score.GameRecordImpl;
import it.unibo.gridgames.model.score.GameType;
import it.unibo.gridgames.model.timer.GameTimer;
import it.unibo.gridgames.model.timer.GameTimerImpl;
import it.unibo.gridgames.persistence.ScoreManager;
import it.unibo.gridgames.view.fifteen.FifteenView;
import it.unibo.gridgames.view.fifteen.FifteenViewImpl;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.concurrent.Executor;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.random.RandomGenerator;
import javafx.application.Platform;
import javafx.scene.Scene;

/**
 * Default implementation of {@link FifteenController}.
 */
public final class FifteenControllerImpl implements FifteenController {

    private static final Logger LOGGER = Logger.getLogger(FifteenControllerImpl.class.getName());

    private final FifteenView view;
    private final FifteenGame game;
    private final GameTimer timer;
    private final Executor uiExecutor;
    private final ScoreManager scoreManager;
    private final Supplier<String> playerName;

    /**
     * Creates a controller with the real screen, game and timer, ready to be used by the menu.
     *
     * @param scene the scene of the application, where the game is shown
     * @param scoreManager saves the results of the won games
     * @param playerName gives the name entered in the menu, read at the end of each won game
     * @param onBack the action that leaves the game screen
     * @throws IllegalArgumentException if an argument is null
     */

    // costruttore usato dal MenuController
    public FifteenControllerImpl(
        final Scene scene,
        final ScoreManager scoreManager,
        final Supplier<String> playerName,
        final Runnable onBack
    ) {
        this(
            new FifteenViewImpl(scene),
            new FifteenGameImpl(new FifteenShufflerImpl(RandomGenerator.getDefault())),
            new GameTimerImpl(),
            Platform::runLater, // i tick arrivano da un altro thread, la grafica va aggiornata su quello di JavaFX
            scoreManager,
            playerName,
            onBack
        );
    }

    /**
     * Creates a controller and connects it to the view and to the timer.
     *
     * @param view the screen of the game
     * @param game the game to play
     * @param timer the timer that measures each game
     * @param uiExecutor runs an action on the thread of the graphical toolkit
     * @param scoreManager saves the results of the won games
     * @param playerName gives the name entered in the menu, read at the end of each won game
     * @param onBack the action that leaves the game screen
     * @throws IllegalArgumentException if an argument is null
     */
    public FifteenControllerImpl(
        final FifteenView view,
        final FifteenGame game,
        final GameTimer timer,
        final Executor uiExecutor,
        final ScoreManager scoreManager,
        final Supplier<String> playerName,
        final Runnable onBack
    ) {
        if (view == null || game == null || timer == null || uiExecutor == null || scoreManager == null
            || playerName == null || onBack == null) {
            throw new IllegalArgumentException("The arguments must not be null");
        }
        this.view = view;
        this.game = game;
        this.timer = timer;
        this.uiExecutor = uiExecutor;
        this.scoreManager = scoreManager;
        this.playerName = playerName;

        // collego i comandi della view ai metodi del controller
        this.view.onTileSelected(this::moveTile);
        this.view.onDirectionSelected(this::move);
        this.view.onNewGameSelected(this::startNewGame);
        //tasto indietro: la partita viene abbandonata
        this.view.onBackSelected(() -> {
            this.timer.reset();
            onBack.run();
        });
        // chiusura della finestra: fermo il cronometro, così termina anche il suo thread
        this.view.onWindowClosed(this.timer::stop);
        this.timer.onTick(elapsed -> this.uiExecutor.execute(this::showRunningTime));
    }

    @Override
    public void start() {
        startNewGame();
        this.view.show();
    }

    // nuova griglia, contatori a zero e cronometro che riparte
    private void startNewGame() {
        this.game.newGame();
        this.timer.reset();
        this.view.showBoard(this.game.getTiles());
        this.view.showMoves(this.game.getMoveCount());
        this.view.showTime(this.timer.getElapsed());
        this.timer.start();
    }

    private void moveTile(final int row, final int column) {
        handleMoveResult(this.game.moveTile(row, column));
    }

    private void move(final Direction direction) {
        handleMoveResult(this.game.move(direction));
    }

    private void handleMoveResult(final boolean moved) {
        if (moved) {
            handleMove();
        } else if (this.game.getState() == FifteenGameState.PLAYING) {
            this.view.showIllegalMove(); // mossa non valida, la partita continua
        }
    }

    private void handleMove() {
        this.view.showBoard(this.game.getTiles());
        this.view.showMoves(this.game.getMoveCount());
        // vittoria: fermo il tempo e salvo subito il risultato in classifica
        if (this.game.getState() == FifteenGameState.WON) {
            this.timer.stop();
            this.view.showTime(this.timer.getElapsed());
            this.view.showVictory();
            saveResult(this.game.getMoveCount(), this.timer.getElapsed().toSeconds());
        }
    }

    // salva il risultato nella classifica con il nome scritto nel menu, senza chiedere niente
    private void saveResult(final int moves, final long seconds) {
        final GameRecordImpl result;
        try {
            result = new GameRecordImpl(
                this.playerName.get(),
                FifteenScore.compute(moves),
                GameType.PUZZLE_15,
                moves,
                seconds,
                LocalDateTime.now()
            );
        } catch (final IllegalArgumentException e) {
            // il menu accetta anche nomi con la virgola, che la classifica rifiuta
            LOGGER.log(Level.WARNING, "Player name refused", e);
            this.view.showSaveError();
            return;
        }
        try {
            this.scoreManager.saveScore(result);
        } catch (final IOException e) {
            LOGGER.log(Level.SEVERE, "Cannot save the result of the game", e);
            this.view.showSaveError();
        }
    }

    // un tick può arrivare dopo la fine della partita, quando il cronometro è già fermo
    private void showRunningTime() {
        if (this.timer.isRunning()) {
            this.view.showTime(this.timer.getElapsed());
        }
    }
}
