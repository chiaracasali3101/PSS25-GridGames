package it.unibo.gridgames.view.menu;

import java.time.format.DateTimeFormatter;
import java.util.List;
import it.unibo.gridgames.model.score.GameRecordImpl;
import it.unibo.gridgames.view.UIConstants;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import it.unibo.gridgames.model.score.GameType;

import java.util.ArrayList;
import java.util.Comparator;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

/**
 * LeaderboardView represents the user interface for displaying the leaderboard of game scores.
 */
public final class LeaderboardView extends BorderPane {
    private static final DateTimeFormatter CHART_DATE_FORMAT =
        DateTimeFormatter.ofPattern("dd/MM HH:mm");
    private final Label statsLabel = new Label();
    private final Button btnBack = new Button("Indietro");
    private final Label titleLabel = new Label("Classifica");
    private final ListView<String> scoreListView = new ListView<>();
    private final ToggleGroup gameGroup = new ToggleGroup();
    private final Label averageLabel = new Label("Media punteggi: -");
    private final LineChart<String, Number> scoreChart;
    private List<GameRecordImpl> topRecords = new ArrayList<>();
    private List<GameRecordImpl> allRecords = List.of();
    private GameType selectedGame = GameType.GAME_2048;

    /**
     * Constructs a new LeaderboardView instance and initializes the UI components.
     */
    public LeaderboardView() {
        this.setStyle("-fx-background-color: #f7f9fa;");

        btnBack.setStyle("-fx-background-color: darkorange; -fx-text-fill: white; -fx-font-weight: bold;");
        this.titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #333333;");
        this.scoreListView.setMaxWidth(Double.MAX_VALUE);
        this.scoreListView.setMaxHeight(Double.MAX_VALUE);
        final VBox topBox = new VBox(UIConstants.TOP_BOX_SPACING.getValue());
        topBox.setAlignment(Pos.CENTER);

        topBox.setFillWidth(true);

        final BorderPane headerBar = new BorderPane();
        headerBar.setMaxWidth(Double.MAX_VALUE);
        headerBar.setPadding(new Insets(
            UIConstants.BUTTON_BACK.getValue(),
            UIConstants.LIST_HORIZONTAL_MARGIN.getValue(),
            0,
            UIConstants.LIST_HORIZONTAL_MARGIN.getValue()
        ));
        BorderPane.setAlignment(this.btnBack, Pos.CENTER_LEFT);
        BorderPane.setAlignment(this.titleLabel, Pos.CENTER);
        headerBar.setLeft(this.btnBack);
        headerBar.setCenter(this.titleLabel);
        final VBox bottomBox = new VBox(this.statsLabel);
        bottomBox.setAlignment(Pos.CENTER);
        this.setBottom(bottomBox);
        this.setTop(topBox);
        BorderPane.setMargin(this.scoreListView, new Insets(
            UIConstants.LIST_VERTICAL_MARGIN.getValue(), 
            UIConstants.LIST_HORIZONTAL_MARGIN.getValue(), 
            UIConstants.LIST_HORIZONTAL_MARGIN.getValue(), 
            UIConstants.LIST_HORIZONTAL_MARGIN.getValue()
        ));

        final HBox buttonsBox = new HBox(15);
        buttonsBox.setAlignment(Pos.CENTER);

        for (final GameType type : GameType.values()) {
            final ToggleButton btn = new ToggleButton(type.name());
            btn.setToggleGroup(this.gameGroup);
            btn.setPrefWidth(UIConstants.GAME_BTN_WIDTH.getValue());
            btn.setPrefHeight(UIConstants.GAME_BTN_HEIGHT.getValue());
            this.updateButtonStyle(btn, type == this.selectedGame);
            if (type == this.selectedGame) {
                btn.setSelected(true);
            }

            btn.setOnAction(e -> {
                if (btn.isSelected()) {
                    this.selectedGame = type;
                    this.refreshButtonStyle();
                    this.updateViewSelectedGame();
                } else {
                    btn.setSelected(true);
                }
            });
            buttonsBox.getChildren().add(btn);
        }

        topBox.getChildren().addAll(headerBar, buttonsBox);

        final CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Data");
        final NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Punteggio");

        this.scoreChart = new LineChart<>(xAxis, yAxis);
        this.scoreChart.setLegendVisible(false);
        this.scoreChart.setAnimated(false);
        this.scoreChart.setMaxHeight(UIConstants.CHART_MAX_HEIGHT.getValue());

        final VBox centerBox = new VBox(
            UIConstants.TOP_BOX_SPACING.getValue(), this.averageLabel, this.scoreListView, this.scoreChart);
        VBox.setVgrow(this.scoreListView, Priority.ALWAYS);
        BorderPane.setMargin(centerBox, new Insets(
            UIConstants.LIST_VERTICAL_MARGIN.getValue(),
            UIConstants.LIST_HORIZONTAL_MARGIN.getValue(),
            UIConstants.LIST_HORIZONTAL_MARGIN.getValue(),
            UIConstants.LIST_HORIZONTAL_MARGIN.getValue()
        ));
        this.setCenter(centerBox);
    }

    private void updateButtonStyle(final ToggleButton btn, final boolean isSelected) {
        if (isSelected) {
            btn.setStyle("-fx-background-color: darkorange; -fx-text-fill: white; -fx-font-weight: bold;");
        } else {
            btn.setStyle("-fx-background-color: #e0e0e0; -fx-text-fill: #333333;");
        }
    }

    private void refreshButtonStyle() {
       for (final var toggle : this.gameGroup.getToggles()) {
            if (toggle instanceof ToggleButton btn) {
                this.updateButtonStyle(btn, btn.isSelected());
            }
       }
    }

    private void updateViewSelectedGame() {
        final List<GameRecordImpl> topGameRecords = this.topRecords.stream()
        .filter(r -> r.getGameType() == this.selectedGame)
        .toList();

        final List<GameRecordImpl> allGameRecords = this.allRecords.stream()
        .filter(r -> r.getGameType() == this.selectedGame)
        .toList();

        //Media 
        final double avg = allGameRecords.stream()
            .mapToInt(GameRecordImpl::getScore)
            .average()
            .orElse(0.0);
        this.averageLabel.setText(String.format("Media punteggi:%.2f pt", avg));

        //Lista ordinata
        this.scoreListView.getItems().clear();
        final Comparator<GameRecordImpl> scoreComparator = this.selectedGame == GameType.FIFTEEN
            ? Comparator.comparingInt(GameRecordImpl::getScore)
            : Comparator.comparingInt(GameRecordImpl::getScore).reversed();

            final List<GameRecordImpl> sorted = topGameRecords.stream()
            .sorted(scoreComparator)
            .toList();
        int rank = 1;
        for (final GameRecordImpl record : sorted) {
            this.scoreListView.getItems().add(String.format("#%d - %d pt (%s, %d mosse)",
                rank,
                record.getScore(),
                record.getDateTime().toLocalDate(),
                record.getMoves()));
            rank++;
        }

        //Grafico
        this.scoreChart.getData().clear();
        this.scoreChart.setTitle(this.selectedGame.name());
        final XYChart.Series<String, Number> series = new XYChart.Series<>();
        allGameRecords.stream()
            .sorted(Comparator.comparing(GameRecordImpl::getDateTime))
            .forEach(r -> series.getData().add(
                new XYChart.Data<>(r.getDateTime().format(CHART_DATE_FORMAT), r.getScore())));
        this.scoreChart.getData().add(series);
    }

    /**
     * Sets the title displayed above the scores list.
     *
     * @param title the game title to display
     */
    public void setTitle(final String title) {
        this.titleLabel.setText(title);
    }

    /**
     * Sets the action handler for the back button.
     *
     * @param handler the Runnable to execute when the back button is clicked
     */
    public void setOnBackSelected(final Runnable handler) {
        this.btnBack.setOnAction(e -> handler.run());
    }

    /**
     * Updates the score list displayed in the view.
     *
     * @param scores the list of records to show
     */
    public void updateScores(final List<GameRecordImpl> scores) {
        this.topRecords = new ArrayList<>(scores);
        this.updateViewSelectedGame();
    }

    /**
     * Updates the score trend line charts for all game types using the given records.
     *
     * @param records the complete list of game records
     */
    public void updateAllCharts(final List<GameRecordImpl> records) {
        this.allRecords = List.copyOf(records); 
        this.updateViewSelectedGame();
    }
}
