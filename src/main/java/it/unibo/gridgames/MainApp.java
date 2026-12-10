package it.unibo.gridgames;

import it.unibo.gridgames.controller.leaderboard.MenuController;
import it.unibo.gridgames.persistence.ScoreManager;
import it.unibo.gridgames.persistence.ScoreManagerImpl;
import it.unibo.gridgames.view.menu.MainAppView;
import it.unibo.gridgames.controller.ControllerConstants;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * The main application class for the GridGames project.
 */
public final class MainApp extends Application {

    /**
     * Constructs the main JavaFX application instance.
     */
    public MainApp() {
        super();
    }

    /**
     * Initializes and displays the primary stage of the application.
     *
     * @param stage the primary stage for this application
     */
    @Override
    public void start(final Stage stage) {
        final MainAppView view = new MainAppView();
        final Scene scene = new Scene(view,
            ControllerConstants.WINDOW_WIDTH.getValue(),
            ControllerConstants.WINDOW_HEIGHT.getValue());
        final ScoreManager scoreManager = new ScoreManagerImpl();
        new MenuController(view, scene, scoreManager);

        stage.setTitle("GridGames");
        stage.setScene(scene);

        stage.setWidth(ControllerConstants.WINDOW_WIDTH.getValue());
        stage.setHeight(ControllerConstants.WINDOW_HEIGHT.getValue());
        stage.setMinWidth(ControllerConstants.WINDOW_MIN_SIZE.getValue());
        stage.setMinHeight(ControllerConstants.WINDOW_MIN_SIZE.getValue());
        stage.setResizable(true); //ridimensionamento

        stage.show();
    }

    /**
     * Application entry point for JavaFX runtime.
     *
     * @param args command-line arguments
     */
    public static void main(final String[] args) {
        launch(args);
    }
}
