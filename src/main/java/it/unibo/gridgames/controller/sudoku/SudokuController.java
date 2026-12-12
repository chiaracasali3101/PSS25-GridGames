package it.unibo.gridgames.controller.sudoku;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

import it.unibo.gridgames.model.score.GameRecordImpl;
import it.unibo.gridgames.model.score.GameType;
import it.unibo.gridgames.model.sudoku.Difficulty;
import it.unibo.gridgames.model.sudoku.GameStatus;
import it.unibo.gridgames.model.sudoku.Grid;
import it.unibo.gridgames.model.sudoku.MoveResult;
import it.unibo.gridgames.model.sudoku.Position;
import it.unibo.gridgames.model.sudoku.SudokuGame;
import it.unibo.gridgames.model.sudoku.SudokuScore;
import it.unibo.gridgames.model.timer.GameTimer;
import it.unibo.gridgames.model.timer.GameTimerImpl;
import it.unibo.gridgames.persistence.ScoreManager;
import it.unibo.gridgames.view.sudoku.DifficultyView;
import it.unibo.gridgames.view.sudoku.SudokuView;
import javafx.application.Platform;
import javafx.scene.Scene;

/**
 * Controller that manages the screens of the Sudoku game.
 */
// Il controller fa da "ponte": riceve i clic dalle viste, chiede al model (SudokuGame)
// cosa succede e poi dice alle viste cosa mostrare. Vista e model non si parlano mai.
public final class SudokuController {

    // serve per scrivere i messaggi di errore (per esempio se il salvataggio fallisce)
    private static final Logger LOGGER = Logger.getLogger(SudokuController.class.getName());

    // la scena della finestra: cambiando la sua "root" si cambia schermata
    private final Scene scene;
    // le due schermate del Sudoku, create una volta sola
    private final DifficultyView difficultyView = new DifficultyView();
    private final SudokuView sudokuView = new SudokuView();
    // il gestore dei punteggi di Chiara, per salvare i risultati
    private final ScoreManager scoreManager;
    // dà il nome del giocatore scritto nel menu (lo leggiamo a fine partita)
    private final Supplier<String> playerName;
    // l'azione che riporta al menu principale (usata anche a fine partita)
    private final Runnable onBackToMenu;
    // il cronometro comune di Martina, misura la durata della partita
    private final GameTimer timer = new GameTimerImpl();
    // la partita in corso: non è final perché ogni nuova partita la sostituisce
    private SudokuGame game;

    /**
     * Creates the Sudoku controller.
     *
     * @param scene        the application scene
     * @param scoreManager the score persistence manager
     * @param playerName   gives the name of the current player, read at the end of each match
     * @param onBackToMenu the action that shows the main menu again
     */
    public SudokuController(final Scene scene, final ScoreManager scoreManager,
            final Supplier<String> playerName, final Runnable onBackToMenu) {
        // requireNonNull: se qualcuno passa null, il programma si ferma subito con un messaggio chiaro
        this.scene = Objects.requireNonNull(scene, "Scene cannot be null");
        this.scoreManager = Objects.requireNonNull(scoreManager, "ScoreManager cannot be null");
        this.playerName = Objects.requireNonNull(playerName, "playerName cannot be null");
        this.onBackToMenu = Objects.requireNonNull(onBackToMenu, "onBackToMenu cannot be null");

        // schermata difficoltà: "Indietro" torna al menu, una difficoltà fa partire il gioco
        this.difficultyView.setOnBackSelected(onBackToMenu);
        this.difficultyView.setOnDifficultySelected(this::startGame);
        // schermata di gioco: "Indietro" abbandona la partita e torna alla scelta della difficoltà
        this.sudokuView.setOnBackSelected(this::leaveGame);
        // schermata di gioco: un clic su un numero fa una mossa
        this.sudokuView.setOnNumberSelected(this::play);

        // il cronometro "ticchetta" ogni secondo su un altro thread:
        // Platform.runLater manda l'aggiornamento della grafica sul thread di JavaFX
        this.timer.onTick(elapsed -> Platform.runLater(this::showRunningTime));
    }

    /**
     * Shows the difficulty selection screen.
     */
    // chiamato dal menu (bottone Sudoku)
    public void start() {
        this.scene.setRoot(this.difficultyView);
    }

    // chiamato quando il giocatore sceglie una difficoltà
    private void startGame(final Difficulty difficulty) {
        // creare la griglia (backtracking) può richiedere un po' di tempo:
        // la facciamo su un altro thread, così la finestra non si blocca
        final Thread generator = new Thread(() -> {
            final SudokuGame newGame = new SudokuGame(difficulty);
            // la partita è pronta: torniamo sul thread di JavaFX per mostrarla
            Platform.runLater(() -> showNewGame(newGame));
        });
        // daemon: se si chiude la finestra, questo thread non tiene aperto il programma
        generator.setDaemon(true);
        generator.start();
    }

    // mostra una partita appena creata e fa partire il cronometro
    private void showNewGame(final SudokuGame newGame) {
        this.game = newGame;
        // nuova partita: zero errori, nessun messaggio, nessuna cella scelta
        this.sudokuView.showErrors(0);
        this.sudokuView.showMessage("");
        this.sudokuView.clearSelection();
        // al posto del messaggio di fine partita tornano i numeri da 1 a 9
        this.sudokuView.showNumbers();

        // copia i numeri della partita nella griglia, cella per cella
        for (int row = 0; row < Grid.SIZE; row++) {
            for (int col = 0; col < Grid.SIZE; col++) {
                final Position position = new Position(row, col);
                this.sudokuView.showCell(row, col, this.game.getValue(position), this.game.isFixed(position));
            }
        }

        // mostra la schermata con la griglia
        this.scene.setRoot(this.sudokuView);

        // cronometro da zero
        this.timer.reset();
        this.sudokuView.showTime(0);
        this.timer.start();
    }

    // chiamato dal bottone "Indietro" della partita
    private void leaveGame() {
        // la partita viene abbandonata: fermiamo il cronometro
        this.timer.reset();
        start();
    }

    // chiamato quando il giocatore clicca un numero da 1 a 9
    private void play(final int value) {
        // chiede alla vista quale riga è stata scelta
        final int row = this.sudokuView.getSelectedRow();

        // nessuna cella scelta: non fare niente
        if (row < 0) {
            return;
        }
        // la colonna la chiediamo solo adesso, quando serve davvero
        final int col = this.sudokuView.getSelectedCol();

        // chiede al model di fare la mossa: il model controlla se il numero è giusto
        final MoveResult result = this.game.play(new Position(row, col), value);

        // NOT_ALLOWED (cella fissa o già piena, partita finita): non fare niente
        if (result == MoveResult.NOT_ALLOWED) {
            return;
        }

        if (result == MoveResult.CORRECT) {
            // numero giusto: lo scrive nella cella (arancione, perché non è fisso)
            this.sudokuView.showCell(row, col, value, false);
        } else {
            // numero sbagliato: la cella diventa rossa per un momento e si aggiorna il contatore
            this.sudokuView.showWrongValue(row, col, value);
            this.sudokuView.showErrors(this.game.getErrors());
        }

        // dopo la mossa la partita può essere finita
        if (this.game.getStatus() == GameStatus.WON) {
            endGameWon();
        } else if (this.game.getStatus() == GameStatus.LOST) {
            this.timer.stop();
            // fine partita sotto la griglia: nuova partita o menu
            this.sudokuView.showEndOfGame("Hai perso",
                    "Hai fatto " + SudokuGame.MAX_ERRORS + " errori.",
                    this::start, this.onBackToMenu);
        }
    }

    // il giocatore ha riempito tutta la griglia
    private void endGameWon() {
        this.timer.stop();
        final long seconds = this.timer.getElapsed().toSeconds();
        this.sudokuView.showTime(seconds);

        // il punteggio dipende da difficoltà, tempo ed errori (vedi SudokuScore)
        final int score = SudokuScore.compute(this.game.getDifficulty(), seconds,
                this.game.getErrors(), this.game.getStatus());
        // il nome non lo chiediamo più: usiamo quello scritto nel menu
        saveResult(score, this.game.getMoves(), seconds);

        // fine partita sotto la griglia, con il punteggio: nuova partita o menu
        this.sudokuView.showEndOfGame("Hai vinto!",
                "Punteggio: " + score + " punti   Errori: " + this.game.getErrors() + "/" + SudokuGame.MAX_ERRORS,
                this::start, this.onBackToMenu);
    }

    // salva il risultato nella classifica, usando lo ScoreManager di Chiara
    private void saveResult(final int score, final int moves, final long seconds) {
        final GameRecordImpl record;
        // GameRecordImpl rifiuta un nome vuoto o con la virgola (IllegalArgumentException)
        try {
            record = new GameRecordImpl(this.playerName.get(), score, GameType.SUDOKU, moves, seconds,
                    LocalDateTime.now());
        } catch (final IllegalArgumentException e) {
            LOGGER.log(Level.FINE, "Player name refused", e);
            this.sudokuView.showMessage("Risultato non salvato: scrivi un nome valido nel menu");
            return;
        }

        // scrivere sul file può essere lento: lo facciamo su un altro thread
        final Thread saver = new Thread(() -> {
            // try/catch: il salvataggio su file può fallire (IOException);
            // in quel caso scriviamo l'errore nel log invece di far chiudere il programma
            try {
                this.scoreManager.saveScore(record);
                Platform.runLater(() -> this.sudokuView.showMessage("Risultato salvato!"));
            } catch (final IOException e) {
                LOGGER.log(Level.SEVERE, "Errore durante il salvataggio del punteggio", e);
                Platform.runLater(() -> this.sudokuView.showMessage("Impossibile salvare il risultato"));
            }
        });
        saver.start();
    }

    // un tick può arrivare dopo la fine della partita, quando il cronometro è già fermo:
    // in quel caso non aggiorniamo il tempo
    private void showRunningTime() {
        if (this.timer.isRunning()) {
            this.sudokuView.showTime(this.timer.getElapsed().toSeconds());
        }
    }
}
