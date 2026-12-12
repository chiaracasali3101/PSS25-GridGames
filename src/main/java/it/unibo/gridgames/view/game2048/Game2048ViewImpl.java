package it.unibo.gridgames.view.game2048;

import java.time.Duration;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Consumer;

import it.unibo.gridgames.model.game2048.Direction;
import it.unibo.gridgames.model.game2048.GameState2048;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Polygon;
import javafx.stage.Popup;
import javafx.stage.PopupWindow;

/**
 * JavaFX screen of the 2048 game: the grid, the score, the moves, the time, the buttons
 * to play and, at the end of a match, the outcome of the save of the score. Messages are
 * shown inside the screen, so the window is never blocked. It only shows what
 * the controller asks and notifies the player's choices, without deciding anything.
 * The "Regole" button opens a balloon below it with a short explanation of the game.
 */
public final class Game2048ViewImpl extends BorderPane implements Game2048View {

    private static final double MARGIN = 10;
    private static final double FOOTER_BUTTON_WIDTH = 120;
    private static final long SECONDS_PER_MINUTE = 60;
    // stesso stile del bottone "Indietro" del Sudoku, comune a tutte le schermate
    private static final String BUTTON_STYLE =
        "-fx-background-color: darkorange; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String INFO_STYLE = "-fx-font-size: 16;";
    private static final String MESSAGE_STYLE = "-fx-font-size: 16; -fx-font-weight: bold;";
    private static final String LISTENER_NO_NULL = "listener cannot be null";
    private static final String RULES = String.join("\n",
        "• Usa le frecce (o W A S D) per spostare tutte le tessere nella stessa direzione.",
        "• Due tessere uguali che si scontrano si uniscono e il loro valore va nel punteggio;"
            + " dopo ogni mossa compare una nuova tessera (2 o 4).",
        "• Vinci quando crei la tessera 2048, perdi quando non puoi più muoverti."
            + " \"Undo\" annulla l'ultima mossa.");
    private static final double RULES_WIDTH = 300;
    private static final double ARROW_SIZE = 10;
    private static final double ARROW_INSET = 25;
    private static final String RULES_STYLE = "-fx-background-color: white; -fx-border-color: darkorange;"
        + " -fx-border-width: 2; -fx-background-radius: 8; -fx-border-radius: 8; -fx-padding: 10;"
        + " -fx-font-size: 14; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 8, 0, 0, 2);";

    private final Consumer<Parent> rootSetter;
    private final Game2048Panel panel = new Game2048Panel();
    private final Label info = new Label();
    private final Label time = new Label();
    private final Label message = new Label();
    private final Label saveStatus = new Label();
    private final Button backButton = createButton("Indietro");
    private final Button newGameButton = createButton("Nuova partita");
    private final Button undoButton = createButton("Undo");
    private final Button retryButton = createButton("Riprova");
    private final Button rulesButton = createButton("Regole");
    private final Popup rulesPopup = createRulesPopup();
    private Consumer<Direction> directionListener = direction -> { };

    /**
     * Creates the screen, without showing it.
     *
     * @param scene the application scene, where the screen is shown
     * @throws NullPointerException if scene is null
     */
    public Game2048ViewImpl(final Scene scene) {
        super();
        this.rootSetter = Objects.requireNonNull(scene, "scene cannot be null")::setRoot;
        this.info.setStyle(INFO_STYLE);
        this.time.setStyle(INFO_STYLE);
        this.message.setStyle(MESSAGE_STYLE);
        this.saveStatus.setStyle(INFO_STYLE);
        setRetryVisible(false);
        // "Indietro" in alto a sinistra, come nelle altre schermate; "Regole" in alto a destra
        final Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        final HBox backBar = new HBox(this.backButton, spacer, this.rulesButton);
        backBar.setAlignment(Pos.CENTER_LEFT);
        setAction(this.rulesButton, this::toggleRules);
        final HBox stats = new HBox(MARGIN, this.info, this.time);
        stats.setAlignment(Pos.CENTER);
        final HBox saveBox = new HBox(MARGIN, this.saveStatus, this.retryButton);
        saveBox.setAlignment(Pos.CENTER);
        final VBox top = new VBox(MARGIN, backBar, stats, this.message, saveBox);
        top.setAlignment(Pos.CENTER);
        top.setPadding(new Insets(MARGIN));
        this.setTop(top);
        this.setCenter(this.panel);
        this.setBottom(createFooter());
        this.setFocusTraversable(true);
        this.addEventFilter(KeyEvent.KEY_PRESSED, new Game2048KeyHandler(this::notifyDirection));
    }

    @Override
    public void show() {
        this.rootSetter.accept(this);
        this.requestFocus();
    }

    @Override
    public void onDirectionSelected(final Consumer<Direction> listener) {
        this.directionListener = Objects.requireNonNull(listener, LISTENER_NO_NULL);
    }

    @Override
    public void onBackSelected(final Runnable listener) {
        setAction(this.backButton, listener);
    }

    @Override
    public void onNewGameSelected(final Runnable listener) {
        setAction(this.newGameButton, listener);
    }

    @Override
    public void onUndoSelected(final Runnable listener) {
        setAction(this.undoButton, listener);
    }

    @Override
    public void onRetrySaveSelected(final Runnable listener) {
        setAction(this.retryButton, listener);
    }

    @Override
    public void showGame(final int[][] grid, final int score, final int moves) {
        this.panel.showGrid(grid);
        this.info.setText("Punteggio: " + score + "    Mosse: " + moves);
        this.message.setText("");
        this.saveStatus.setText("");
        setRetryVisible(false);
    }

    @Override
    public void showTime(final Duration elapsed) {
        final long seconds = elapsed.toSeconds();
        this.time.setText(String.format(Locale.ROOT, "Tempo: %02d:%02d",
            seconds / SECONDS_PER_MINUTE, seconds % SECONDS_PER_MINUTE));
    }

    @Override
    public void showGameEnded(final GameState2048 result) {
        this.message.setText(result == GameState2048.WON ? "Hai vinto!" : "Game over: nessuna mossa possibile");
    }

    @Override
    public void showScoreSaved() {
        this.saveStatus.setText("Punteggio salvato");
        setRetryVisible(false);
    }

    @Override
    public void showSaveError(final String reason) {
        this.saveStatus.setText("Salvataggio non riuscito: " + reason);
        setRetryVisible(true);
    }

    // il listener si legge a ogni tasto: il controller lo imposta dopo la creazione della vista
    private void notifyDirection(final Direction direction) {
        this.directionListener.accept(direction);
    }

    // i due bottoni in basso hanno la stessa larghezza, l'altezza è già quella di "Indietro"
    private HBox createFooter() {
        this.newGameButton.setPrefWidth(FOOTER_BUTTON_WIDTH);
        this.undoButton.setPrefWidth(FOOTER_BUTTON_WIDTH);
        final HBox footer = new HBox(MARGIN, this.newGameButton, this.undoButton);
        footer.setAlignment(Pos.CENTER);
        footer.setPadding(new Insets(MARGIN));
        return footer;
    }

    // il fumetto si apre sotto "Regole", allineato al suo bordo destro; un secondo click lo chiude
    private void toggleRules() {
        if (this.rulesPopup.isShowing()) {
            this.rulesPopup.hide();
        } else {
            final Bounds button = this.rulesButton.localToScreen(this.rulesButton.getBoundsInLocal());
            this.rulesPopup.show(this.rulesButton, button.getMaxX(), button.getMaxY());
        }
    }

    // punta (triangolo) sopra il riquadro col testo; si chiude anche cliccando fuori o con Esc
    private static Popup createRulesPopup() {
        final Polygon arrow = new Polygon(0, ARROW_SIZE, ARROW_SIZE, 0, 2 * ARROW_SIZE, ARROW_SIZE);
        arrow.setStyle("-fx-fill: darkorange;");
        final HBox arrowBox = new HBox(arrow);
        arrowBox.setAlignment(Pos.CENTER_RIGHT);
        arrowBox.setPadding(new Insets(0, ARROW_INSET, 0, 0));
        final Label text = new Label(RULES);
        text.setWrapText(true);
        text.setMaxWidth(RULES_WIDTH);
        text.setMinHeight(USE_PREF_SIZE);
        text.setStyle(RULES_STYLE);
        final Popup popup = new Popup();
        popup.getContent().add(new VBox(arrowBox, text));
        popup.setAutoHide(true);
        popup.setAnchorLocation(PopupWindow.AnchorLocation.CONTENT_TOP_RIGHT);
        return popup;
    }

    // nascosto non occupa spazio, così la griglia non si sposta
    private void setRetryVisible(final boolean visible) {
        this.retryButton.setVisible(visible);
        this.retryButton.setManaged(visible);
    }

    // dopo il click il focus torna alla schermata, così le frecce restano al gioco
    private void setAction(final Button button, final Runnable listener) {
        Objects.requireNonNull(listener, LISTENER_NO_NULL);
        button.setOnAction(e -> {
            listener.run();
            this.requestFocus();
        });
    }

    // i bottoni non prendono il focus con le frecce/tab
    private static Button createButton(final String text) {
        final Button button = new Button(text);
        button.setStyle(BUTTON_STYLE);
        button.setFocusTraversable(false);
        return button;
    }
}
