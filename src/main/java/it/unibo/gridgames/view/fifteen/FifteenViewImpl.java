package it.unibo.gridgames.view.fifteen;

import it.unibo.gridgames.model.fifteen.Direction;
import it.unibo.gridgames.model.fifteen.FifteenBoard;
import it.unibo.gridgames.view.UIConstants;
import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Polygon;
import javafx.stage.Popup;
import javafx.stage.PopupWindow;
import javafx.stage.Window;
import javafx.stage.WindowEvent;

/**
 * JavaFX implementation of {@link FifteenView}.
 * The "Regole" button opens a balloon below it with a short explanation of the game.
 */
public final class FifteenViewImpl extends BorderPane implements FifteenView {

    private static final int SECONDS_PER_MINUTE = 60;
    // stesso stile dei bottoni di Sudoku e 2048, comune a tutte le schermate
    private static final String BUTTON_STYLE =
        "-fx-background-color: darkorange; -fx-text-fill: white; -fx-font-weight: bold;";
    // le tessere fanno parte della griglia, restano con il loro stile
    private static final String TILE_STYLE =
        "-fx-background-color: #e67e22; -fx-text-fill: white; -fx-background-radius: 8;"
        + " -fx-font-size: 20; -fx-font-weight: bold;";
    private static final String COUNTER_STYLE = "-fx-font-size: 16;";
    // frecce della tastiera
    private static final Map<KeyCode, Direction> ARROWS = Map.of(
        KeyCode.UP, Direction.UP,
        KeyCode.DOWN, Direction.DOWN,
        KeyCode.LEFT, Direction.LEFT,
        KeyCode.RIGHT, Direction.RIGHT
    );
    // testo e aspetto del fumetto delle regole, come nel 2048
    private static final String RULES = String.join("\n",
        "• Sposta le tessere cliccando una vicina alla casella vuota o usando le frecce"
            + " per farla scivolare al suo posto.",
        "• Vinci quando metti in ordine le tessere da 1 a 15, con la casella vuota in basso a destra.",
        "• Ogni mossa vale 10 punti: risolvi il gioco facendone il meno possibile"
            + " per posizionarti più in alto nella classifica.",
        "• Il tasto \"Nuova partita\" rimescola la griglia.");
    private static final double RULES_WIDTH = 300;
    private static final double ARROW_SIZE = 10;
    private static final double ARROW_INSET = 25;
    private static final String RULES_STYLE = "-fx-background-color: white; -fx-border-color: darkorange;"
        + " -fx-border-width: 2; -fx-background-radius: 8; -fx-border-radius: 8; -fx-padding: 10;"
        + " -fx-font-size: 14; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 8, 0, 0, 2);";

    private final Consumer<Parent> rootSetter;
    private final Button[][] tiles = new Button[FifteenBoard.SIZE][FifteenBoard.SIZE];
    private final Label moves = new Label();
    private final Label time = new Label();
    private final Label message = new Label(); // messaggi sotto la griglia (vittoria, mossa non valida)
    private final Button rulesButton = createButton("Regole", this::toggleRules);
    private final Popup rulesPopup = createRulesPopup();
    // azioni vuote finché il controller non imposta le sue
    private BiConsumer<Integer, Integer> tileListener = (row, column) -> { };
    private Consumer<Direction> directionListener = direction -> { };
    private Runnable newGameListener = () -> { };
    private Runnable backListener = () -> { };
    private Runnable windowClosedListener = () -> { };

    /**
     * Creates the screen, without showing it.
     *
     * @param scene the scene of the application, where the screen is shown
     * @throws IllegalArgumentException if the scene is null
     */
    public FifteenViewImpl(final Scene scene) {
        super();
        if (scene == null) {
            throw new IllegalArgumentException("The scene must not be null");
        }
        this.rootSetter = scene::setRoot;
        // "Indietro" e contatori in alto, griglia al centro, "Nuova partita" in basso
        this.setTop(createHeader());
        this.setCenter(createBoard());
        this.setBottom(createFooter());
        this.setFocusTraversable(true);
        this.setOnKeyPressed(this::handleKey);
        // la finestra arriva solo dopo stage.setScene, quindi controllo anche quando viene assegnata
        watchWindow(scene.getWindow());
        scene.windowProperty().addListener((property, oldWindow, newWindow) -> watchWindow(newWindow));
    }

    @Override
    public void show() {
        this.rootSetter.accept(this);
        this.requestFocus(); // serve per ricevere le frecce
    }

    @Override
    public void showBoard(final int[][] board) {
        this.message.setText("");
        for (int row = 0; row < FifteenBoard.SIZE; row++) {
            for (int column = 0; column < FifteenBoard.SIZE; column++) {
                final int tile = board[row][column];
                this.tiles[row][column].setText(String.valueOf(tile));
                this.tiles[row][column].setVisible(tile != FifteenBoard.EMPTY); //la casella vuota non si vede
            }
        }
    }

    @Override
    public void showMoves(final int count) {
        this.moves.setText("Mosse: " + count);
    }

    // tempo nel formato mm:ss
    @Override
    public void showTime(final Duration elapsed) {
        this.time.setText(String.format(
            Locale.ROOT,
            "Tempo: %02d:%02d",
            elapsed.toSeconds() / SECONDS_PER_MINUTE,
            elapsed.toSeconds() % SECONDS_PER_MINUTE
        ));
    }

    @Override
    public void showVictory() {
        this.message.setText("Hai vinto!");
    }

    @Override
    public void showIllegalMove() {
        this.message.setText("Mossa non valida");
    }

    @Override
    public void showSaveError() {
        this.message.setText("Impossibile salvare il risultato");
    }

    @Override
    public void onTileSelected(final BiConsumer<Integer, Integer> listener) {
        this.tileListener = listener;
    }

    @Override
    public void onDirectionSelected(final Consumer<Direction> listener) {
        this.directionListener = listener;
    }

    @Override
    public void onNewGameSelected(final Runnable listener) {
        this.newGameListener = listener;
    }

    @Override
    public void onBackSelected(final Runnable listener) {
        this.backListener = listener;
    }

    @Override
    public void onWindowClosed(final Runnable listener) {
        this.windowClosedListener = listener;
    }

    // "Indietro" in alto a sinistra come nelle altre schermate e "Regole" a destra, sotto mosse e tempo
    private VBox createHeader() {
        final Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        final HBox backBar = new HBox(createButton("Indietro", this::notifyBack), spacer, this.rulesButton);
        backBar.setAlignment(Pos.CENTER_LEFT);
        this.moves.setStyle(COUNTER_STYLE);
        this.time.setStyle(COUNTER_STYLE);
        final Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        final HBox counters = new HBox(this.moves, gap, this.time);
        final VBox header = new VBox(UIConstants.GRID_SIZE.getValue(), backBar, counters);
        header.setPadding(new Insets(UIConstants.GRID_SIZE.getValue()));
        return header;
    }

    //griglia 4x4 di bottoni
    private GridPane createBoard() {
        final GridPane board = new GridPane();
        board.setAlignment(Pos.CENTER);
        board.setHgap(UIConstants.TILE_SPACING.getValue());
        board.setVgap(UIConstants.TILE_SPACING.getValue());
        for (int row = 0; row < FifteenBoard.SIZE; row++) {
            for (int column = 0; column < FifteenBoard.SIZE; column++) {
                this.tiles[row][column] = createTile(row, column);
                board.add(this.tiles[row][column], column, row);
            }
        }
        return board;
    }

    private Button createTile(final int row, final int column) {
        final Button tile = createButton("", () -> this.tileListener.accept(row, column));
        tile.setStyle(TILE_STYLE);
        tile.setMinSize(UIConstants.TILE_SIZE.getValue(), UIConstants.TILE_SIZE.getValue());
        tile.setMaxSize(UIConstants.TILE_SIZE.getValue(), UIConstants.TILE_SIZE.getValue());
        return tile;
    }

    // messaggio e bottone "Nuova partita" al centro, largo come i bottoni in basso del 2048
    private VBox createFooter() {
        final Button newGame = createButton("Nuova partita", this::notifyNewGame);
        newGame.setPrefWidth(UIConstants.FOOTER_BUTTON_WIDTH.getValue());
        final VBox footer = new VBox(UIConstants.TILE_SPACING.getValue(), this.message, newGame);
        footer.setAlignment(Pos.CENTER);
        footer.setPadding(new Insets(UIConstants.GRID_SIZE.getValue()));
        return footer;
    }

    // i bottoni non prendono il focus, altrimenti le frecce sposterebbero il focus invece delle tessere
    private Button createButton(final String text, final Runnable action) {
        final Button button = new Button(text);
        button.setStyle(BUTTON_STYLE);
        button.setFocusTraversable(false);
        button.setOnAction(e -> action.run());
        return button;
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
        text.setMinHeight(Region.USE_PREF_SIZE);
        text.setStyle(RULES_STYLE);
        final Popup popup = new Popup();
        popup.getContent().add(new VBox(arrowBox, text));
        popup.setAutoHide(true);
        popup.setAnchorLocation(PopupWindow.AnchorLocation.CONTENT_TOP_RIGHT);
        return popup;
    }

    private void notifyBack() {
        this.backListener.run();
    }

    private void notifyNewGame() {
        this.newGameListener.run();
    }

    // uso addEventHandler e non setOnHidden, così non cancello i gestori messi dagli altri
    private void watchWindow(final Window window) {
        if (window != null) {
            window.addEventHandler(WindowEvent.WINDOW_HIDDEN, event -> notifyWindowClosed());
        }
    }

    private void notifyWindowClosed() {
        this.windowClosedListener.run();
    }

    // se il tasto è una freccia avvisa il controller
    private void handleKey(final KeyEvent event) {
        final Direction direction = ARROWS.get(event.getCode());
        if (direction != null) {
            this.directionListener.accept(direction);
            event.consume();
        }
    }
}
