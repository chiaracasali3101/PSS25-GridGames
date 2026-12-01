package it.unibo.gridgames.view;

/**
 * UIConstants defines constants used for UI layout and styling.
 */

public enum UIConstants {
    MARGIN_TOP(30),
    MARGIN_BOTTOM(20),
    FONT_SIZE_TITLE(36),
    GRID_SIZE(10),
    BUTTON_BACK(15),
    BUTTON_WIDTH(160),
    CELL_SIZE(45),
    /** Side of a tile of the Game of Fifteen. */
    TILE_SIZE(60),
    /** Space between the tiles of the Game of Fifteen. */
    TILE_SPACING(5),
    /** Width of the buttons under the board of the Game of Fifteen, the same as in 2048. */
    FOOTER_BUTTON_WIDTH(120),
    GRID_CELL_PERCENT(50),
    GRID_WIDTH_RATIO(0.35),
    GRID_HEIGHT_RATIO(0.25),
    MENU_BTN_MAX_WIDTH(200),
    MENU_BTN_MAX_HEIGHT(60),
    MENU_BTN_MIN_WIDTH(130),
    MENU_BTN_MIN_HEIGHT(45),
    GAME_BTN_WIDTH(150),
    GAME_BTN_HEIGHT(38);

    private final int value;

    UIConstants(final double value) {
        this.value = (int) value;
    }

    /**
     * Returns the integer value associated with the UI constant.
     *
     * @return value
     */
    public int getValue() {
        return value;
    }
}
