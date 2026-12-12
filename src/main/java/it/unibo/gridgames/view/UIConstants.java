package it.unibo.gridgames.view;

/**
 * UIConstants defines constants used for UI layout and styling.
 */

public enum UIConstants {
    /** Top margin spacing in pixels. */
    MARGIN_TOP(30),
    /** Bottom margin spacing in pixels. */
    MARGIN_BOTTOM(20),
    /** Font size for main titles in pixels. */
    FONT_SIZE_TITLE(36),
    /** Grid spacing gap in pixels. */
    GRID_SIZE(10),
    /** Spacing or size value for back buttons in pixels. */
    BUTTON_BACK(15),
    /** Default width for standard buttons in pixels. */
    BUTTON_WIDTH(160),
    /** Default size of a single board cell in pixels. */
    CELL_SIZE(45),
    /** Side of a tile of the Game of Fifteen. */
    TILE_SIZE(60),
    /** Space between the tiles of the Game of Fifteen. */
    TILE_SPACING(5),
    /** Default width for footer buttons in pixels. */
    FOOTER_BUTTON_WIDTH(120),
    /** Percentage size of a grid cell. */
    GRID_CELL_PERCENT(50),
    /** Width ratio used to scale the game grid relative to the window. */
    GRID_WIDTH_RATIO(0.35),
    /** Height ratio used to scale the game grid relative to the window. */
    GRID_HEIGHT_RATIO(0.25),
    /** Maximum width for main menu buttons in pixels. */
    MENU_BTN_MAX_WIDTH(200),
    /** Maximum height for main menu buttons in pixels. */
    MENU_BTN_MAX_HEIGHT(60),
    /** Minimum width for main menu buttons in pixels. */
    MENU_BTN_MIN_WIDTH(130),
    /** Minimum height for main menu buttons in pixels. */
    MENU_BTN_MIN_HEIGHT(45),
    /** Standard width for in-game control buttons in pixels. */
    GAME_BTN_WIDTH(150),
    /** Standard height for in-game control buttons in pixels. */
    GAME_BTN_HEIGHT(38),
    /** Vertical margin for leaderboard lists and containers in pixels. */
    LIST_VERTICAL_MARGIN(10.0),
    /** Horizontal margin for leaderboard lists and containers in pixels. */
    LIST_HORIZONTAL_MARGIN(20.0),
    /** Spacing for the top container in the leaderboard view in pixels. */
    TOP_BOX_SPACING(10.0),
    /** Maximum height for the score trend chart in pixels. */
    CHART_MAX_HEIGHT(240);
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
