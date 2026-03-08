package edu.kit.kastel.crownoffarmland.game;

/**
 * Encapsulates the geometric and symbolic configuration for the game board.
 * This class provides a centralized source of truth for board dimensions,
 * symbol indices, and naming offsets, following object-oriented principles.
 *
 * @author unvkn
 */
public class BoardConfiguration {
    public static final int BOARD_SIZE = 7;
    public static final int BOARD_ROW_SIZE = 8;
    public static final int BOARD_COLUMN_SIZE = 8;
    public static final int ARRAY_LOWER_BOUNDARY = 0;
    public static final int ARRAY_UPPER_BOUNDARY = 6;

    public static final int UNICODE_COLUMN_LABEL_SHIFT = 'A';
    public static final String NUMBERING_OFFSET_SYMBOL = " ";

    public static final String EMPTY_FIELD = " ";
    public static final String SELECTED_INDICATOR = "*";
    public static final String BLOCKING_INDICATOR = "b";
    public static final String TEAM_A_UNIT_SYMBOL = "x";
    public static final String TEAM_B_UNIT_SYMBOL = "y";

    public static final int TOP_LEFT_CORNER = 0;
    public static final int TOP_RIGHT_CORNER = 1;
    public static final int BOTTOM_LEFT_CORNER = 2;
    public static final int BOTTOM_RIGHT_CORNER = 3;
    public static final int TOP_EDGE = 4;
    public static final int RIGHT_EDGE = 5;
    public static final int BOTTOM_EDGE = 6;
    public static final int LEFT_EDGE = 7;
    public static final int HORIZONTAL_LINE = 8;
    public static final int VERTICAL_LINE = 9;
    public static final int CENTER_CROSS = 10;

    public static final int SELECTED_TOP_LEFT_CORNER = 11;
    public static final int SELECTED_TOP_RIGHT_CORNER = 12;
    public static final int SELECTED_BOTTOM_LEFT_CORNER = 13;
    public static final int SELECTED_BOTTOM_RIGHT_CORNER = 14;
    public static final int SELECTED_BOARD_TOP_EDGE_RIGHT = 15;
    public static final int SELECTED_BOARD_TOP_EDGE_LEFT = 16;
    public static final int SELECTED_BOARD_RIGHT_EDGE_BOTTOM = 17;
    public static final int SELECTED_BOARD_RIGHT_EDGE_TOP = 18;
    public static final int SELECTED_BOARD_BOTTOM_EDGE_RIGHT = 19;
    public static final int SELECTED_BOARD_BOTTOM_EDGE_LEFT = 20;
    public static final int SELECTED_BOARD_LEFT_EDGE_BOTTOM = 21;
    public static final int SELECTED_BOARD_LEFT_EDGE_TOP = 22;
    public static final int SELECTED_HORIZONTAL_LINE = 23;
    public static final int SELECTED_VERTICAL_LINE = 24;
    public static final int SELECTED_BOTTOM_RIGHT_CENTER = 25;
    public static final int SELECTED_BOTTOM_LEFT_CENTER = 26;
    public static final int SELECTED_TOP_RIGHT_CENTER = 27;
    public static final int SELECTED_TOP_LEFT_CENTER = 28;

    /**
     * Determines the correct line symbol index based on the grid position.
     * * @param row the current grid row
     *
     * @param col the current grid column
     * @return the index in the symbol set for the grid intersection
     */
    public int getEdgeSymbolIndex(int row, int col) {
        if (row == 0) {
            return chooseSymbolIndex(col, TOP_LEFT_CORNER, TOP_RIGHT_CORNER, TOP_EDGE);
        } else if (row == BOARD_SIZE) {
            return chooseSymbolIndex(col, BOTTOM_LEFT_CORNER, BOTTOM_RIGHT_CORNER, BOTTOM_EDGE);
        } else {
            return chooseSymbolIndex(col, LEFT_EDGE, RIGHT_EDGE, CENTER_CROSS);
        }
    }

    private int chooseSymbolIndex(int col, int first, int last, int between) {
        if (col == 0) return first;
        if (col == BOARD_SIZE) return last;
        return between;
    }
}
