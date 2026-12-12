package it.unibo.gridgames.view.menu;

import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import it.unibo.gridgames.view.UIConstants;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.VBox;
import javafx.scene.control.TextField;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Main view of the application, displaying the title and buttons for different games and leaderboard.
 */
public class MainAppView extends BorderPane {

    private static final String BUTTON_COLOR = "-fx-background-color: #e67e22; -fx-text-fill: white; -fx-background-radius: 8;";
    private static final Path PLAYER_FILE = Path.of("player.txt");
    // bottoni
    private final Button btn2048 = new Button("2048");
    private final Button btnSudoku = new Button("Sudoku");
    private final Button btn15Game = new Button("Gioco del 15");
    private final Button btnLeaderboard = new Button("Classifica");
    private final TextField playerNameField = new TextField();
    private final Button btnSaveName = new Button("Salva Nome");
    private final Label activePlayerLabel = new Label("Giocatore attivo: Player");
    private String savedPlayerName = "Player";

    /**
     * Constructs a new instance and initializes the UI components.
     */
    public MainAppView() {
        final Label titleLabel = new Label("GridGames");
        BorderPane.setAlignment(titleLabel, Pos.CENTER); // titolo in alto al centro
        BorderPane.setMargin(titleLabel, new Insets(
            UIConstants.MARGIN_TOP.getValue(), 
            0, 
            UIConstants.MARGIN_BOTTOM.getValue(), 
            0)); 
        this.setTop(titleLabel);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, UIConstants.FONT_SIZE_TITLE.getValue())); // testo
        titleLabel.setTextFill(Color.DARKORANGE); // colore

        // griglia per i bottoni
        final GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(UIConstants.GRID_SIZE.getValue());
        grid.setVgap(UIConstants.GRID_SIZE.getValue());

        //colonne
        final ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(UIConstants.GRID_CELL_PERCENT.getValue());
        col1.setHalignment(HPos.CENTER);
        col1.setHgrow(Priority.ALWAYS);

        final ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(UIConstants.GRID_CELL_PERCENT.getValue());
        col2.setHalignment(HPos.CENTER);
        col2.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(col1, col2);

        // rige
        final RowConstraints row1 = new RowConstraints();
        row1.setPercentHeight(UIConstants.GRID_CELL_PERCENT.getValue());
        row1.setValignment(VPos.CENTER);
        row1.setVgrow(Priority.ALWAYS);

        final RowConstraints row2 = new RowConstraints();
        row2.setPercentHeight(UIConstants.GRID_CELL_PERCENT.getValue());
        row2.setValignment(VPos.CENTER);
        row2.setVgrow(Priority.ALWAYS);
        grid.getRowConstraints().addAll(row1, row2);

        grid.maxWidthProperty().bind(this.widthProperty().multiply(UIConstants.GRID_WIDTH_RATIO.getValue()));
        grid.maxHeightProperty().bind(this.heightProperty().multiply(UIConstants.GRID_HEIGHT_RATIO.getValue()));
        final Button[] buttons = {btn2048, btn15Game, btnSudoku, btnLeaderboard};

        for (final Button btn : buttons) {
            btn.setStyle(MainAppView.BUTTON_COLOR + " -fx-font-size: 15px; -fx-font-weight: bold;");
            btn.setMaxWidth(UIConstants.MENU_BTN_MAX_WIDTH.getValue());
            btn.setMaxHeight(UIConstants.MENU_BTN_MAX_HEIGHT.getValue());
            btn.setMinWidth(UIConstants.MENU_BTN_MIN_WIDTH.getValue());
            btn.setMinHeight(UIConstants.MENU_BTN_MIN_HEIGHT.getValue());
        }

        grid.add(btn2048, 0, 0);
        //btn2048.setStyle(BUTTON_COLOR);
        grid.add(btn15Game, 1, 0);
        //btn15Game.setStyle(BUTTON_COLOR);
        grid.add(btnSudoku, 0, 1);
        //btnSudoku.setStyle(BUTTON_COLOR);
        grid.add(btnLeaderboard, 1, 1);
        //btnLeaderboard.setStyle(BUTTON_COLOR);

        final Label nameLabel = new Label("Nome Giocatore");
        nameLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #333333;");

        this.playerNameField.setPromptText("Inserisci il tuo nome...");
        this.playerNameField.setPrefWidth(180);
        this.playerNameField.setStyle(
            "-fx-font-size: 14px;"
            + "-fx-background-radius: 8;"
            + "-fx-border-color: #e67e22;"
            + "-fx-border-radius: 8;"
            + "-fx-padding: 6 10 6 10;"
        );

        this.btnSaveName.setStyle(BUTTON_COLOR + " -fx-font-size: 13px; -fx-font-weight: bold;");
        this.activePlayerLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #555555;");

        final HBox playerBox = new HBox(10, nameLabel, this.playerNameField, btnSaveName);
        playerBox.setAlignment(Pos.CENTER);

        final Runnable saveAction = () -> {
            final String input = this.playerNameField.getText().trim();
            if (!input.isEmpty()) {
                this.savedPlayerName = input;
                try {
                    Files.writeString(PLAYER_FILE, this.savedPlayerName);
                } catch (final IOException ignored) {
                    //Ignored intentionally
                }
                this.showWelcome(playerBox);
            }
        };
        this.btnSaveName.setOnAction(e -> saveAction.run());
        this.playerNameField.setOnAction(e -> saveAction.run());

    // controlla se il nome era già stato salvato
    if (Files.exists(PLAYER_FILE)) {
        try {
            final String storedName = Files.readString(PLAYER_FILE).trim();
            if (!storedName.isEmpty()) {
                this.savedPlayerName = storedName;
                this.showWelcome(playerBox);
            } else {
                this.activePlayerLabel.setVisible(false);
                this.activePlayerLabel.setManaged(false);
            }
        } catch (final IOException e) {
            this.savedPlayerName = "Player";
            this.activePlayerLabel.setVisible(false);
            this.activePlayerLabel.setManaged(false);
        }
    } else {
        this.activePlayerLabel.setVisible(false);
        this.activePlayerLabel.setManaged(false);
    }

        final VBox playerSection = new VBox(6, playerBox, this.activePlayerLabel);
        playerSection.setAlignment(Pos.CENTER);

        final VBox centerBox = new VBox(25, grid, playerSection);
        centerBox.setAlignment(Pos.CENTER);
        this.setCenter(centerBox);
    }

    /**
     * Sets the action handler for the 2048 button.
     * 
     * @param handler sets the action handler for the 2048 button
     */
    public void setOn2048Selected(final Runnable handler) {
        this.btn2048.setOnAction(e -> handler.run());
    }

    /**
     * Sets the action handler for the 15Game button.
     * 
     * @param handler sets the action handler for the 15Game button
     */
    public void setOnFifteenSelected(final Runnable handler) {
        this.btn15Game.setOnAction(e -> handler.run());
    }

    /**
     * Sets the action handler for the Sudoku button.
     * 
     * @param handler sets the action handler for the Sudoku button
     */
    public void setOnSudokuSelected(final Runnable handler) {
        this.btnSudoku.setOnAction(e -> handler.run());
    }

    /**
     * Sets the action handler for the Leader button.
     * 
     * @param handler sets the action handler for the Leader button
     */
    public void setOnLeaderboardSelected(final Runnable handler) {
        this.btnLeaderboard.setOnAction(e -> handler.run());
    }

    /**
     * Returns the player name entered in the text field, or "Player" if blank.
     *
     * @return the player name
     */
    public String getPlayerName() {
    final String currentInput = this.playerNameField.getText().trim();
    if (!currentInput.isEmpty()) {
        this.savedPlayerName = currentInput;
        this.activePlayerLabel.setText("Giocatore attivo: " + this.savedPlayerName);
    }
    return this.savedPlayerName;
    }

    /**
     * Displays a welcome message with the saved player name and hides the player input box.
     * 
     * @param playerBox the HBox containing the player input elements to be hidden
     */
    private void showWelcome(final HBox playerBox) {
        this.activePlayerLabel.setText("Ciao, " + this.savedPlayerName + "!");
        this.activePlayerLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #333333;");
        this.activePlayerLabel.setVisible(true);
        this.activePlayerLabel.setManaged(true);
        playerBox.setVisible(false);
        playerBox.setManaged(false);
    }
}
