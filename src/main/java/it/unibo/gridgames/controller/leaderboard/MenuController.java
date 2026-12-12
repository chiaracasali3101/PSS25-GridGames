package it.unibo.gridgames.controller.leaderboard;

import java.util.Objects;
import javafx.scene.Scene;

import it.unibo.gridgames.controller.sudoku.SudokuController;
import it.unibo.gridgames.controller.fifteen.FifteenController;
import it.unibo.gridgames.controller.game2048.Game2048Controller;
import it.unibo.gridgames.controller.game2048.Game2048ControllerImpl;
import it.unibo.gridgames.controller.fifteen.FifteenControllerImpl;
import it.unibo.gridgames.persistence.ScoreManager;
import it.unibo.gridgames.view.menu.LeaderboardView;
import it.unibo.gridgames.view.menu.MainAppView;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;

/**
 * Controller for handling main menu navigation.
 */
public final class MenuController {
    private final MainAppView view;
    private final Scene scene;
    private final ScoreManager scoreManager;

    /**
     * Constructs a new MenuController.
     *
     * @param view the main app view
     * @param scene the application scene
     * @param scoreManager the manager of the saved scores
     */
    @SuppressFBWarnings(
        value = "EI_EXPOSE_REP2",
        justification = "MenuController holds references to view and scene for navigation."
    )
    public MenuController(final MainAppView view, final Scene scene, final ScoreManager scoreManager) {
        this.view = view;
        this.scene = scene;
        this.scoreManager = Objects.requireNonNull(scoreManager, "ScoreManager cannot be null");

        final LeaderboardView leaderboardView = new LeaderboardView(); //pannello grafico per la classifica
        final LeaderboardController leaderboardController =
        new LeaderboardController(scoreManager, leaderboardView, this.view::getPlayerName);

        //carica i dati salvati e popola la vista della classifica
        leaderboardController.loadAndDisplayScores();

        //configura il tasto 'Indietro' per ripristinare il menu principale
        leaderboardView.setOnBackSelected(() -> this.scene.setRoot(this.view));

        this.view.setOnLeaderboardSelected(() -> {
            leaderboardController.loadAndDisplayScores();
            this.scene.setRoot(leaderboardView);
        });

        //Sudoku: il pulsante apre la schermata delle difficoltà
        final SudokuController sudokuController =
            new SudokuController(this.scene, this.scoreManager, this.view::getPlayerName,
                () -> this.scene.setRoot(this.view));
        this.view.setOnSudokuSelected(sudokuController::start);

        //2048: il pulsante apre la schermata di gioco
        final Game2048Controller game2048Controller =
            new Game2048ControllerImpl(this.scene, this.scoreManager, this.view::getPlayerName,
                () -> this.scene.setRoot(this.view));
        this.view.setOn2048Selected(game2048Controller::start);

        //Gioco del 15: il pulsante apre la schermata di gioco
        final FifteenController fifteenController =
            new FifteenControllerImpl(this.scene, this.scoreManager, this.view::getPlayerName,
                () -> this.scene.setRoot(this.view));
        this.view.setOnFifteenSelected(fifteenController::start);

        this.scene.setRoot(this.view);
    }
}
