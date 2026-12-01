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
    FOOTER_BUTTON_WIDTH(120);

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
