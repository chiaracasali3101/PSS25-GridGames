package it.unibo.gridgames.view.sudoku;

// Locale: serve a String.format per scrivere il tempo sempre nello stesso modo
import java.util.Locale;
// Consumer: un "contenitore" per un'azione che riceve un valore (qui: il numero cliccato)
import java.util.function.Consumer;

import it.unibo.gridgames.model.sudoku.Grid;
import it.unibo.gridgames.view.UIConstants;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

/**
 * Screen where the player plays a Sudoku game.
 */
// La schermata è un BorderPane: zone in alto (top), al centro (center) e in basso (bottom)
public final class SudokuView extends BorderPane {

    // pezzo di stile aggiunto alla cella scelta: sfondo arancione chiaro
    // (in CSS, se una proprietà è scritta due volte, vale l'ultima)
    private static final String SELECTED = " -fx-background-color: #fde3c8;";
    // spessore delle linee: sottile dentro un quadrato 3x3, spessa tra un quadrato e l'altro
    private static final int THIN_LINE = 1;
    private static final int THICK_LINE = 3;
    // secondi in un minuto, per scrivere il tempo come mm:ss
    private static final int SECONDS_PER_MINUTE = 60;

    // bottoni
    private final Button btnBack = new Button("Indietro");
    // le 81 celle della griglia, salvate in una tabella per poterle cambiare dopo
    private final Button[][] cells = new Button[Grid.SIZE][Grid.SIZE];
    // i 9 bottoni dei numeri in basso (posizione 0 = numero 1, ..., posizione 8 = numero 9)
    private final Button[] numberButtons = new Button[Grid.SIZE];

    // la cella scelta dal giocatore (-1 = nessuna cella scelta)
    private int selectedRow = -1;
    private int selectedCol = -1;

    // scritte
    private final Label errorsLabel = new Label("Errori: 0/3");
    private final Label timeLabel = new Label("Tempo: 00:00");
    // messaggio di fine partita ("Hai vinto!", "Hai perso", ...)
    private final Label messageLabel = new Label("");

    /**
     * Creates the screen with the 9x9 grid and the numbers from 1 to 9.
     */
    public SudokuView() {
        this.setStyle("-fx-background-color: #f7f9fa;"); // sfondo, come la classifica di Chiara

        // ----- IN ALTO: bottone indietro, errori, tempo e messaggio -----
        btnBack.setStyle("-fx-background-color: darkorange; -fx-text-fill: white; -fx-font-weight: bold;");
        errorsLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #333333;");
        timeLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #333333;");
        messageLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: darkorange;");
        // HBox: mette gli elementi uno accanto all'altro, con 10 di spazio tra loro
        final HBox topBox = new HBox(UIConstants.GRID_SIZE.getValue());
        topBox.setAlignment(Pos.CENTER_LEFT); // tutto a sinistra
        topBox.getChildren().add(btnBack);
        topBox.getChildren().add(errorsLabel);
        topBox.getChildren().add(timeLabel);
        topBox.getChildren().add(messageLabel);
        BorderPane.setMargin(topBox, new Insets(UIConstants.GRID_SIZE.getValue())); // margine intorno
        this.setTop(topBox); // la scatola va nella zona in alto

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
        final HBox numbersBox = new HBox(UIConstants.GRID_SIZE.getValue());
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
     * Shows a message to the player, for example at the end of the game.
     *
     * @param message the text to show, or an empty text to hide the message
     */
    // il controller lo usa per "Hai vinto!", "Hai perso", "Risultato salvato"...
    public void showMessage(final String message) {
        messageLabel.setText(message);
    }

    /**
     * Shows a small window at the end of the game, with the choice of a new game or the menu.
     *
     * @param title     the title of the window, for example "Hai vinto!"
     * @param text      the text of the window, for example the score
     * @param onNewGame the action to run if the player wants a new game
     * @param onMenu    the action to run if the player wants to go back to the menu
     */
    // finestrella di fine partita con due bottoni: "Nuova partita" e "Menu"
    public void showEndOfGame(final String title, final String text, final Runnable onNewGame,
            final Runnable onMenu) {
        final ButtonType newGame = new ButtonType("Nuova partita");
        // CANCEL_CLOSE: anche chiudendo la finestra con la X si torna al menu
        final ButtonType menu = new ButtonType("Menu", ButtonBar.ButtonData.CANCEL_CLOSE);
        final Alert alert = new Alert(Alert.AlertType.INFORMATION, text, newGame, menu);
        alert.initOwner(this.getScene().getWindow());
        alert.setTitle(title);
        alert.setHeaderText(title);
        // showAndWait aspetta che il giocatore scelga un bottone
        alert.showAndWait().ifPresent(choice -> {
            if (choice == newGame) {
                onNewGame.run();
            } else {
                onMenu.run();
            }
        });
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
}
