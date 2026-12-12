package it.unibo.gridgames.controller;

/** 
 * ControllerConstants defines constants used for UI layout and styling.
 */

public enum ControllerConstants {

    /** Default initial window width in pixels. */
    WINDOW_WIDTH(800),
    /** Default initial window height in pixels. */
    WINDOW_HEIGHT(700),
    /** Minimum allowed window dimension in pixels. */
    WINDOW_MIN_SIZE(400),
    /** Maximum number of top scores displayed in the leaderboard. */
    MAX_SIZE(5);
    private final int value;

    ControllerConstants(final int value) {
        this.value = value;
    }

    /**
     * Returns the integer value associated with the controller constants.
     * 
     * @return value 
     */
    public int getValue() {
        return value;
    }
}
