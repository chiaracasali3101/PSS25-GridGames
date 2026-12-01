package it.unibo.gridgames.view.fifteen;

import it.unibo.gridgames.model.fifteen.Direction;
import java.time.Duration;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * The screen of the Game of Fifteen, as seen by its controller.
 *
 * <p>The view shows what it is told and reports the user input and the closing of the window,
 * without taking game decisions.
 * All the methods must be called on the thread of the graphical toolkit.
 */
public interface FifteenView {

    /**
     * Brings this screen to the foreground.
     */
    void show();

    /**
     * Draws the board.
     *
     * @param tiles the tiles, indexed by row and then by column
     */
    void showBoard(int[][] tiles);

    /**
     * Shows the number of moves made.
     *
     * @param moves the move count
     */
    void showMoves(int moves);

    /**
     * Shows the time spent playing.
     *
     * @param elapsed the elapsed time
     */
    void showTime(Duration elapsed);

    /**
     * Tells the user that the game is won.
     */
    void showVictory();

    /**
     * Tells the user that the requested move is not possible, without interrupting the game.
     *
     * <p>The notice lasts until the board is drawn again.
     */
    void showIllegalMove();

    /**
     * Asks the user for a name to save the result under.
     *
     * <p>The user can decline, in which case the action is never called.
     *
     * @param listener the action called at most once, which receives the name entered
     */

    // finestra per inserire il nome a fine partita
    void askPlayerName(Consumer<String> listener);

    /**
     * Tells the user that the name entered cannot be used.
     */
    void showInvalidPlayerName();

    /**
     * Tells the user that the result could not be saved.
     */
    void showSaveError();

    // metodi per collegare i comandi dell'utente al controller

    /**
     * Sets the action called when the user selects a tile.
     *
     * @param listener the action, which receives the row and the column of the tile
     */
    void onTileSelected(BiConsumer<Integer, Integer> listener);

    /**
     * Sets the action called when the user asks to slide a tile towards a direction.
     *
     * @param listener the action, which receives the direction
     */
    void onDirectionSelected(Consumer<Direction> listener);

    /**
     * Sets the action called when the user asks for a new game.
     *
     * @param listener the action
     */
    void onNewGameSelected(Runnable listener);

    /**
     * Sets the action called when the user asks to leave the game.
     *
     * @param listener the action
     */
    void onBackSelected(Runnable listener);

    /**
     * Sets the action called when the window of the application is closed.
     *
     * @param listener the action
     */

    // serve al controller per fermare il cronometro quando si chiude l'applicazione
    void onWindowClosed(Runnable listener);
}
