package it.unibo.gridgames.view.sudoku;

// Locale: serve a String.format per scrivere il tempo sempre nello stesso modo
import java.util.Locale;
// Consumer: un "contenitore" per un'azione che riceve un valore (qui: il numero cliccato)
import java.util.function.Consumer;

import it.unibo.gridgames.model.sudoku.Grid;
import it.unibo.gridgames.view.UIConstants;
import javafx.animation.PauseTransition;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Polygon;
import javafx.stage.Popup;
import javafx.stage.PopupWindow;
import javafx.util.Duration;

/**
 * Screen where the player plays a Sudoku game.
 * The "Regole" button opens a balloon below it with a short explanation of the game.
 */
// La schermata è un BorderPane: zone in alto (top), al centro (center) e in basso (bottom)
public final class SudokuView extends BorderPane {

    // pezzo di stile aggiunto alla cella scelta: sfondo arancione chiaro
    // (in CSS, se una proprietà è scritta due volte, vale l'ultima)
    private static final String SELECTED = " -fx-background-color: #fde3c8;";
    // stile di una cella con un numero sbagliato: sfondo rosso e numero bianco
    private static final String WRONG = " -fx-background-color: #e74c3c; -fx-text-fill: white;";
    // per quanto tempo la cella sbagliata resta rossa (in millisecondi)
    private static final int WRONG_MILLIS = 700;
    // stesso stile dei bottoni del 2048 e del Gioco del 15
    private static final String BUTTON_STYLE =
        "-fx-background-color: darkorange; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String LABEL_STYLE = "-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #333333;";
    // spessore delle linee: sottile dentro un quadrato 3x3, spessa tra un quadrato e l'altro
    private static final int THIN_LINE = 1;
    private static final int THICK_LINE = 3;
    // secondi in un minuto, per scrivere il tempo come mm:ss
    private static final int SECONDS_PER_MINUTE = 60;
    // testo e aspetto del fumetto delle regole, come nel 2048 e nel Gioco del 15
    private static final String RULES = String.join("\n",
        "• Clicca una cella vuota e poi un numero da 1 a 9 per inserirlo.",
        "• Ogni numero può comparire una sola volta in ogni riga, colonna e quadrato 3x3.",
        "• I numeri in grassetto sono quelli di partenza e non si possono cambiare.",
        "• Se il numero è sbagliato la cella diventa rossa e conta come errore:"
            + " con 3 errori la partita è persa.",
        "• Il punteggio dipende dalla difficoltà, dal tempo e dagli errori.");
    private static final double RULES_WIDTH = 300;
    private static final double ARROW_SIZE = 10;
    private static final double ARROW_INSET = 25;
    private static final String RULES_STYLE = "-fx-background-color: white; -fx-border-color: darkorange;"
        + " -fx-border-width: 2; -fx-background-radius: 8; -fx-border-radius: 8; -fx-padding: 10;"
        + " -fx-font-size: 14; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 8, 0, 0, 2);";

    // bottoni
    private final Button btnBack = createButton("Indietro");
    private final Button rulesButton = createButton("Regole");
    private final Popup rulesPopup = createRulesPopup();
    // le 81 celle della griglia, salvate in una tabella per poterle cambiare dopo
    private final Button[][] cells = new Button[Grid.SIZE][Grid.SIZE];
    // i 9 bottoni dei numeri in basso (posizione 0 = numero 1, ..., posizione 8 = numero 9)
    private final Button[] numberButtons = new Button[Grid.SIZE];
    // la riga dei numeri, salvata per rimetterla dopo la fine della partita
    private final HBox numbersBox = new HBox(UIConstants.GRID_SIZE.getValue());

    // la cella scelta dal giocatore (-1 = nessuna cella scelta)
    private int selectedRow = -1;
    private int selectedCol = -1;

    // scritte
    private final Label errorsLabel = new Label("Errori: 0/3");
    private final Label timeLabel = new Label("Tempo: 00:00");
    // messaggio sotto errori e tempo ("Risultato salvato!", ...)
    private final Label messageLabel = new Label("");

    /**
     * Creates the screen with the 9x9 grid and the numbers from 1 to 9.
     */
    public SudokuView() {
        this.setStyle("-fx-background-color: #f7f9fa;"); // sfondo, come la classifica di Chiara

        // ----- IN ALTO: "Indietro" a sinistra, "Regole" a destra, sotto errori e tempo centrati -----
        this.rulesButton.setOnAction(e -> toggleRules());
        // spacer: spazio vuoto che si allarga e spinge "Regole" a destra
        final Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        final HBox backBar = new HBox(btnBack, spacer, rulesButton);
        backBar.setAlignment(Pos.CENTER_LEFT);

        errorsLabel.setStyle(LABEL_STYLE);
        timeLabel.setStyle(LABEL_STYLE);
        messageLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: darkorange;");
        // errori e tempo uno accanto all'altro, al centro
        final HBox counters = new HBox(UIConstants.GRID_SIZE.getValue() * 2, errorsLabel, timeLabel);
        counters.setAlignment(Pos.CENTER);
        // VBox: mette gli elementi uno sotto l'altro
        final VBox header = new VBox(UIConstants.GRID_SIZE.getValue(), backBar, counters, messageLabel);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(UIConstants.GRID_SIZE.getValue()));
        this.setTop(header); // la scatola va nella zona in alto

        // ----- AL CENTRO: la griglia 9x9 -----
        // GridPane: una tabella che mette gli elementi in righe e colonne
        final GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        // primo for: le righe (da 0 a 8), secondo for: le colonne (da 0 a 8)
        for (int row = 0; row < Grid.SIZE; row++) {
            for (int col = 0; col < Grid.SIZE; col++) {
                // ogni cella è un bottone quadrato, bianco con i bordi neri
                final Button cell = new Button();
                cell.setPrefSize(UIConstants.CELL_SIZE.getValue(), UIConstants.CELL_SIZE.getValue());
                cell.setStyle(cellStyle(row, col));
                // copie "final" di row e col: dentro una lambda (e -> ...) Java accetta
                // solo variabili che non cambiano, mentre row e col cambiano a ogni giro
                final int r = row;
                final int c = col;
                // quando il giocatore clicca la cella, questa diventa la cella scelta
                cell.setOnAction(e -> selectCell(r, c));
                cells[row][col] = cell; // la salviamo nella tabella
                grid.add(cell, col, row); // attenzione: in GridPane prima la colonna, poi la riga
            }
        }
        this.setCenter(grid); // la griglia va nella zona centrale

        // ----- IN BASSO: i numeri da 1 a 9 -----
        numbersBox.setAlignment(Pos.CENTER);
        for (int i = 1; i <= Grid.SIZE; i++) {
            // il testo del bottone è il numero (String.valueOf trasforma 5 in "5")
            final Button number = new Button(String.valueOf(i));
            number.setPrefSize(UIConstants.CELL_SIZE.getValue(), UIConstants.CELL_SIZE.getValue());
            number.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white; -fx-background-radius: 8;");
            numbersBox.getChildren().add(number);
            // i va da 1 a 9, l'array da 0 a 8: per questo i - 1
            numberButtons[i - 1] = number;
        }
        BorderPane.setMargin(numbersBox, new Insets(UIConstants.GRID_SIZE.getValue()));
        this.setBottom(numbersBox); // i numeri vanno nella zona in basso
    }

    /**
     * Sets what happens when the player wants to go back.
     *
     * @param handler the action to run
     */
    // il controller decide cosa fa il bottone "Indietro"
    public void setOnBackSelected(final Runnable handler) {
        this.btnBack.setOnAction(e -> handler.run());
    }

    /**
     * Sets what happens when the player clicks a number from 1 to 9.
     *
     * @param handler receives the clicked number
     */
    // il controller decide cosa succede quando si clicca un numero:
    // ogni bottone passa al controller il proprio numero
    public void setOnNumberSelected(final Consumer<Integer> handler) {
        for (int i = 0; i < Grid.SIZE; i++) {
            final int value = i + 1; // posizione 0 = numero 1, ecc.
            numberButtons[i].setOnAction(e -> handler.accept(value));
        }
    }

    /**
     * Returns the row of the selected cell.
     *
     * @return the row, or -1 if no cell is selected
     */
    // il controller lo usa per sapere in quale riga scrivere il numero
    public int getSelectedRow() {
        return selectedRow;
    }

    /**
     * Returns the column of the selected cell.
     *
     * @return the column, or -1 if no cell is selected
     */
    // il controller lo usa per sapere in quale colonna scrivere il numero
    public int getSelectedCol() {
        return selectedCol;
    }

    /**
     * Shows a number in a cell of the grid.
     *
     * @param row   the row of the cell
     * @param col   the column of the cell
     * @param value the number to show, or 0 for an empty cell
     * @param fixed true if the number was given at the start of the game
     */
    // il controller lo usa per scrivere un numero in una cella
    public void showCell(final int row, final int col, final int value, final boolean fixed) {
        final Button cell = cells[row][col];

        // il numero: niente se la cella è vuota (valore 0)
        if (value == 0) {
            cell.setText("");
        } else {
            cell.setText(String.valueOf(value));
        }

        // il colore: marrone per i numeri fissi, arancione per quelli del giocatore
        if (fixed) {
            cell.setStyle(cellStyle(row, col) + " -fx-text-fill: rgb(122, 60, 7); -fx-font-weight: bold;");
        } else {
            cell.setStyle(cellStyle(row, col) + " -fx-text-fill: #e67e22;");
        }

        // setStyle ha cancellato tutto lo stile: se è la cella scelta, rimettiamo lo sfondo arancione
        if (row == selectedRow && col == selectedCol) {
            cell.setStyle(cell.getStyle() + SELECTED);
        }
    }

    /**
     * Shows for a moment a wrong number in red, then empties the cell again.
     *
     * @param row   the row of the cell
     * @param col   the column of the cell
     * @param value the wrong number
     */
    // il controller lo usa quando il numero è sbagliato: la cella diventa rossa per poco tempo
    public void showWrongValue(final int row, final int col, final int value) {
        final Button cell = cells[row][col];
        cell.setText(String.valueOf(value));
        cell.setStyle(cellStyle(row, col) + WRONG);
        // PauseTransition: aspetta un po' sul thread di JavaFX, senza bloccare la finestra
        final PauseTransition pause = new PauseTransition(Duration.millis(WRONG_MILLIS));
        pause.setOnFinished(e -> {
            // svuotiamo la cella solo se c'è ancora il numero sbagliato
            if (cell.getText().equals(String.valueOf(value))) {
                showCell(row, col, 0, false);
            }
        });
        pause.play();
    }

    /**
     * Shows the number of errors made by the player.
     *
     * @param errors the number of errors
     */
    // il controller lo usa dopo ogni errore, e con 0 a inizio partita
    public void showErrors(final int errors) {
        errorsLabel.setText("Errori: " + errors + "/3");
    }

    /**
     * Shows the time of the game.
     *
     * @param seconds the seconds since the start of the game
     */
    // il controller lo usa a ogni tick del cronometro; il tempo è scritto come mm:ss
    // %02d vuol dire: numero intero scritto sempre con 2 cifre (5 diventa "05")
    public void showTime(final long seconds) {
        timeLabel.setText(String.format(Locale.ROOT, "Tempo: %02d:%02d",
                seconds / SECONDS_PER_MINUTE, seconds % SECONDS_PER_MINUTE));
    }

    /**
     * Shows a message to the player, for example when the result is saved.
     *
     * @param message the text to show, or an empty text to hide the message
     */
    // il controller lo usa per "Risultato salvato!", "Impossibile salvare il risultato"...
    public void showMessage(final String message) {
        messageLabel.setText(message);
    }

    /**
     * Shows the end of the game below the grid, with the choice of a new game or the menu.
     *
     * @param title     the main text, for example "Hai vinto!"
     * @param text      the details, for example the score
     * @param onNewGame the action to run if the player wants a new game
     * @param onMenu    the action to run if the player wants to go back to the menu
     */
    // a fine partita i numeri in basso vengono sostituiti da messaggio e due bottoni,
    // come il "Nuova partita" del Gioco del 15
    public void showEndOfGame(final String title, final String text, final Runnable onNewGame,
            final Runnable onMenu) {
        final Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: darkorange;");
        final Label textLabel = new Label(text);
        textLabel.setStyle(LABEL_STYLE);

        final Button newGame = createButton("Nuova partita");
        newGame.setPrefWidth(UIConstants.FOOTER_BUTTON_WIDTH.getValue());
        newGame.setOnAction(e -> onNewGame.run());
        final Button menu = createButton("Menu");
        menu.setPrefWidth(UIConstants.FOOTER_BUTTON_WIDTH.getValue());
        menu.setOnAction(e -> onMenu.run());
        final HBox buttons = new HBox(UIConstants.GRID_SIZE.getValue(), newGame, menu);
        buttons.setAlignment(Pos.CENTER);

        final VBox endBox = new VBox(UIConstants.GRID_SIZE.getValue(), titleLabel, textLabel, buttons);
        endBox.setAlignment(Pos.CENTER);
        BorderPane.setMargin(endBox, new Insets(UIConstants.GRID_SIZE.getValue()));
        this.setBottom(endBox);
    }

    /**
     * Shows again the numbers from 1 to 9, for example when a new game starts.
     */
    // a una nuova partita tornano i numeri al posto del messaggio di fine partita
    public void showNumbers() {
        this.setBottom(numbersBox);
    }

    /**
     * Forgets the selected cell, for example when a new game starts.
     */
    // a una nuova partita nessuna cella deve essere scelta
    public void clearSelection() {
        selectedRow = -1;
        selectedCol = -1;
    }

    // stile di base di una cella: sfondo bianco, numero grande e bordi neri.
    // Ogni cella disegna solo il suo bordo in alto e a sinistra (così le linee non si
    // sommano); le celle dell'ultima riga e dell'ultima colonna chiudono la griglia.
    private String cellStyle(final int row, final int col) {
        // in alto: linea spessa se la cella è la prima riga di un quadrato 3x3 (riga 0, 3, 6)
        int top = THIN_LINE;
        if (row % Grid.BOX_SIZE == 0) {
            top = THICK_LINE;
        }
        // a sinistra: linea spessa se la cella è la prima colonna di un quadrato 3x3
        int left = THIN_LINE;
        if (col % Grid.BOX_SIZE == 0) {
            left = THICK_LINE;
        }
        // in basso e a destra: niente, tranne per l'ultima riga e l'ultima colonna
        int bottom = 0;
        if (row == Grid.SIZE - 1) {
            bottom = THICK_LINE;
        }
        int right = 0;
        if (col == Grid.SIZE - 1) {
            right = THICK_LINE;
        }
        // -fx-border-width vuole 4 numeri in quest'ordine: alto, destra, basso, sinistra
        return "-fx-background-color: white; -fx-background-radius: 0; -fx-font-size: 18px;"
                + " -fx-border-color: black;"
                + " -fx-border-width: " + top + " " + right + " " + bottom + " " + left + ";";
    }

    // chiamato quando il giocatore clicca una cella: privato, lo usa solo la vista
    private void selectCell(final int row, final int col) {
        // togli lo sfondo arancione dalla cella scelta prima (se ce n'era una)
        if (selectedRow >= 0) {
            final Button old = cells[selectedRow][selectedCol];
            old.setStyle(old.getStyle().replace(SELECTED, ""));
        }
        // ricorda la nuova cella e mettile lo sfondo arancione
        selectedRow = row;
        selectedCol = col;
        cells[row][col].setStyle(cells[row][col].getStyle() + SELECTED);
    }

    // bottone arancione, come quelli delle altre schermate
    private static Button createButton(final String text) {
        final Button button = new Button(text);
        button.setStyle(BUTTON_STYLE);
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
    // (stesso fumetto del Gioco del 15 di Martina, cambia solo il testo)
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
}
