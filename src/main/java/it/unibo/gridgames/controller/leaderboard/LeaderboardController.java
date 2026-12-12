package it.unibo.gridgames.controller.leaderboard;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

import it.unibo.gridgames.controller.ControllerConstants;
import it.unibo.gridgames.model.score.GameRecordImpl;
import it.unibo.gridgames.model.score.GameType;
import it.unibo.gridgames.persistence.ScoreManager;
import it.unibo.gridgames.view.menu.LeaderboardView;

/**
 * Controller responsible for managing and displaying the leaderboard.
 */
public final class LeaderboardController {

    private final ScoreManager scoreManager;
    private final LeaderboardView view;
    private final Supplier<String> playerNameSupplier;

    /**
     * Constructs a new LeaderboardController.
     *
     * @param scoreManager the score manager used to retrieve scores
     * @param view the leaderboard view to be updated
     * @param playerNameSupplier the supplier for the current player's name
     */
    public LeaderboardController(
        final ScoreManager scoreManager, 
        final LeaderboardView view, 
        final Supplier<String> playerNameSupplier) {
        this.scoreManager = Objects.requireNonNull(scoreManager, "ScoreManager cannot be null");
        this.view = Objects.requireNonNull(view, "LeaderboardView cannot be null");
        this.playerNameSupplier = Objects.requireNonNull(playerNameSupplier, "PlayerNameSupplier cannot be null");
    }

    /**
     * Filters the top entries for each game type
     * and updates the view with the results.
     */
    public void loadAndDisplayScores() {
        this.view.setTitle("Classifica Generale");

        final String currentPlayer = this.playerNameSupplier.get();
        final List<GameRecordImpl> allScores = this.scoreManager.loadAllScores().stream()
        .filter(record -> record.getPlayerName().equals(currentPlayer))
        .toList();
        final List<GameRecordImpl> topScoresAllGames = new ArrayList<>();
        final Comparator<GameRecordImpl> comparator = Comparator.comparingInt(GameRecordImpl::getScore);

        for (final GameType type : GameType.values()) {
            final List<GameRecordImpl> topPerGame = allScores.stream()
                .filter(record -> record.getGameType() == type)
                //nel gioco del 15 vince il punteggio più basso
                .sorted(type == GameType.FIFTEEN ? comparator : comparator.reversed())
                .limit(ControllerConstants.MAX_SIZE.getValue())
                .toList();

            topScoresAllGames.addAll(topPerGame);
        }

        this.view.updateScores(topScoresAllGames);

        //per i grafici
        this.view.updateAllCharts(allScores);
    }
}
