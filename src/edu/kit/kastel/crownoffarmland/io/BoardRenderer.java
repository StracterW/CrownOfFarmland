package edu.kit.kastel.crownoffarmland.io;

import edu.kit.kastel.crownoffarmland.game.BoardConfiguration;
import edu.kit.kastel.crownoffarmland.game.Team;
import edu.kit.kastel.crownoffarmland.model.Coordinate;
import edu.kit.kastel.crownoffarmland.model.VerbosityConfiguration;
import edu.kit.kastel.crownoffarmland.units.Unit;

/**
 * Responsible for rendering the game board to the console.
 * Uses a {@link BoardConfiguration} to determine layout and symbol mapping.
 * Supports highlighting a selected field and displaying unit statuses.
 *
 * @author unvkn
 */
public class BoardRenderer {
    private final char[] symbolSet;
    private final VerbosityConfiguration verbosity;
    private final BoardConfiguration config;
    private final String[] unselectedBoardEdgeTemplate;

    /**
     * Constructs a new BoardRenderer with the given symbols and settings.
     * * @param symbolSet the set of characters used for board lines and corners
     *
     * @param verbosity determine output detail levels
     */
    public BoardRenderer(char[] symbolSet, VerbosityConfiguration verbosity) {
        this.verbosity = verbosity;
        this.symbolSet = symbolSet;
        this.config = new BoardConfiguration();
        this.unselectedBoardEdgeTemplate = createUnselectedBoard();
    }

    /**
     * Prints the entire board to the standard output.
     * * @param unitBoard the 2D array of units on the board
     *
     * @param position   the coordinate of the currently selected field (can be null)
     * @param firstTeam  the team categorized as player one
     * @param activeTeam the team whose turn it currently is
     */
    public void printBoard(Unit[][] unitBoard, Coordinate position, Team firstTeam, Team activeTeam) {
        StringBuilder[] stringBuilderInterLine = getInterLineContent(unitBoard, firstTeam, activeTeam);
        StringBuilder stringBuilderColumnLabel = getColumnLabelContent();

        StringBuilder[] stringBuilderCurrentEdges = new StringBuilder[BoardConfiguration.BOARD_ROW_SIZE];
        for (int i = 0; i < BoardConfiguration.BOARD_ROW_SIZE; i++) {
            stringBuilderCurrentEdges[i] = new StringBuilder(unselectedBoardEdgeTemplate[i]);
        }

        if (position != null) {
            replaceSelectedFieldEdge(stringBuilderCurrentEdges, position);
            replaceSelectedFieldInterLine(stringBuilderInterLine, position);
        }

        for (int row = 0; row < BoardConfiguration.BOARD_ROW_SIZE; row++) {
            if (VerbosityConfiguration.DEFAULT == verbosity) {
                System.out.println(stringBuilderCurrentEdges[row]);
            }
            if (row < BoardConfiguration.BOARD_SIZE) {
                System.out.println(stringBuilderInterLine[row]);
            }
        }
        System.out.println(stringBuilderColumnLabel);
    }

    private void replaceSelectedFieldInterLine(StringBuilder[] stringBuilderInterLine, Coordinate position) {
        int columnShiftLeft = (position.column() * 4) + 2;
        int columnShiftRight = columnShiftLeft + 4;
        stringBuilderInterLine[position.row()].setCharAt(columnShiftLeft, symbolSet[BoardConfiguration.SELECTED_VERTICAL_LINE]);
        stringBuilderInterLine[position.row()].setCharAt(columnShiftRight, symbolSet[BoardConfiguration.SELECTED_VERTICAL_LINE]);
    }

    private void replaceSelectedFieldEdge(StringBuilder[] stringBuilderFieldEdge, Coordinate position) {
        int row = position.row();
        int column = position.column();
        int columnShiftLeft = (column * 4) + 2;
        int columnShiftRight = columnShiftLeft + 5;
        stringBuilderFieldEdge[row].replace(columnShiftLeft, columnShiftRight, createEdgeToReplace(row, column, 0));
        stringBuilderFieldEdge[row + 1].replace(columnShiftLeft, columnShiftRight, createEdgeToReplace(row, column, 2));
    }

    private String createEdgeToReplace(int row, int column, int shift) {
        StringBuilder sb = new StringBuilder();
        sb.append(getSelectedFieldSymbol(shift, row, column));
        sb.append(String.valueOf(symbolSet[BoardConfiguration.SELECTED_HORIZONTAL_LINE]).repeat(3));
        sb.append(getSelectedFieldSymbol(shift + 1, row, column));
        return sb.toString();
    }

    private StringBuilder getColumnLabelContent() {
        StringBuilder sb = new StringBuilder();
        sb.append(BoardConfiguration.NUMBERING_OFFSET_SYMBOL.repeat(4));
        for (int column = 0; column < BoardConfiguration.BOARD_SIZE; column++) {
            sb.append((char) (BoardConfiguration.UNICODE_COLUMN_LABEL_SHIFT + column));
            sb.append(BoardConfiguration.NUMBERING_OFFSET_SYMBOL.repeat(3));
        }
        return sb;
    }

    private StringBuilder[] getInterLineContent(Unit[][] unitBoard, Team firstTeam, Team activeTeam) {
        StringBuilder[] stringBuilderInterLine = new StringBuilder[BoardConfiguration.BOARD_SIZE];
        for (int row = 0; row < BoardConfiguration.BOARD_SIZE; row++) {
            stringBuilderInterLine[row] = new StringBuilder();
            int rowLabel = BoardConfiguration.BOARD_SIZE - row;
            stringBuilderInterLine[row].append(rowLabel).append(BoardConfiguration.NUMBERING_OFFSET_SYMBOL);
            for (int column = 0; column < BoardConfiguration.BOARD_COLUMN_SIZE; column++) {
                stringBuilderInterLine[row].append(symbolSet[BoardConfiguration.VERTICAL_LINE]);
                if (column < BoardConfiguration.BOARD_SIZE) {
                    Unit unit = unitBoard[row][column];
                    boolean isFirstPlayer = firstTeam.isUnitInTeam(unit);
                    boolean hasTurn = activeTeam.isUnitInTeam(unit);
                    stringBuilderInterLine[row].append(getFieldContent(unit, isFirstPlayer, hasTurn));
                }
            }
        }
        return stringBuilderInterLine;
    }

    private char getSelectedFieldSymbol(int corner, int selectedRow, int selectedCol) {
        return switch (corner) {
            case 0 ->
                    getSelectedCornerSymbol(selectedCol, selectedRow, BoardConfiguration.ARRAY_LOWER_BOUNDARY, BoardConfiguration.ARRAY_LOWER_BOUNDARY,
                            BoardConfiguration.SELECTED_TOP_LEFT_CORNER, BoardConfiguration.SELECTED_BOARD_LEFT_EDGE_TOP,
                            BoardConfiguration.SELECTED_BOARD_TOP_EDGE_LEFT, BoardConfiguration.SELECTED_TOP_LEFT_CENTER);
            case 1 ->
                    getSelectedCornerSymbol(selectedCol, selectedRow, BoardConfiguration.ARRAY_UPPER_BOUNDARY, BoardConfiguration.ARRAY_LOWER_BOUNDARY,
                            BoardConfiguration.SELECTED_TOP_RIGHT_CORNER, BoardConfiguration.SELECTED_BOARD_RIGHT_EDGE_TOP,
                            BoardConfiguration.SELECTED_BOARD_TOP_EDGE_RIGHT, BoardConfiguration.SELECTED_TOP_RIGHT_CENTER);
            case 2 ->
                    getSelectedCornerSymbol(selectedCol, selectedRow, BoardConfiguration.ARRAY_LOWER_BOUNDARY, BoardConfiguration.ARRAY_UPPER_BOUNDARY,
                            BoardConfiguration.SELECTED_BOTTOM_LEFT_CORNER, BoardConfiguration.SELECTED_BOARD_LEFT_EDGE_BOTTOM,
                            BoardConfiguration.SELECTED_BOARD_BOTTOM_EDGE_LEFT, BoardConfiguration.SELECTED_BOTTOM_LEFT_CENTER);
            case 3 ->
                    getSelectedCornerSymbol(selectedCol, selectedRow, BoardConfiguration.ARRAY_UPPER_BOUNDARY, BoardConfiguration.ARRAY_UPPER_BOUNDARY,
                            BoardConfiguration.SELECTED_BOTTOM_RIGHT_CORNER, BoardConfiguration.SELECTED_BOARD_RIGHT_EDGE_BOTTOM,
                            BoardConfiguration.SELECTED_BOARD_BOTTOM_EDGE_RIGHT, BoardConfiguration.SELECTED_BOTTOM_RIGHT_CENTER);
            default -> symbolSet[BoardConfiguration.SELECTED_HORIZONTAL_LINE];
        };
    }

    private char getSelectedCornerSymbol(int col, int row, int boundaryCol, int boundaryRow,
                                         int corner, int edgeRow, int edgeCol, int center) {
        if (col == boundaryCol && row == boundaryRow) return symbolSet[corner];
        if (col == boundaryCol) return symbolSet[edgeRow];
        if (row == boundaryRow) return symbolSet[edgeCol];
        return symbolSet[center];
    }

    private String getFieldContent(Unit unit, boolean isFirstPlayer, boolean hasTurn) {
        if (unit == null) return BoardConfiguration.EMPTY_FIELD.repeat(3);

        StringBuilder sb = new StringBuilder();
        sb.append((!unit.getHasMovedThisTurn() && hasTurn) ? BoardConfiguration.SELECTED_INDICATOR : BoardConfiguration.EMPTY_FIELD);

        String unitSymbol = isFirstPlayer ? BoardConfiguration.TEAM_A_UNIT_SYMBOL : BoardConfiguration.TEAM_B_UNIT_SYMBOL;
        sb.append(unit.isInUpperCase() ? unitSymbol.toUpperCase() : unitSymbol);
        sb.append(unit.isBlocking() ? BoardConfiguration.BLOCKING_INDICATOR : BoardConfiguration.EMPTY_FIELD);

        return sb.toString();
    }

    private String[] createUnselectedBoard() {
        String[] template = new String[BoardConfiguration.BOARD_ROW_SIZE];
        for (int row = 0; row < BoardConfiguration.BOARD_ROW_SIZE; row++) {
            StringBuilder sb = new StringBuilder();
            sb.append(BoardConfiguration.NUMBERING_OFFSET_SYMBOL.repeat(2));
            for (int col = 0; col < BoardConfiguration.BOARD_COLUMN_SIZE; col++) {
                sb.append(symbolSet[config.getEdgeSymbolIndex(row, col)]);
                if (col < BoardConfiguration.BOARD_SIZE) {
                    sb.append(String.valueOf(symbolSet[BoardConfiguration.HORIZONTAL_LINE]).repeat(3));
                }
            }
            template[row] = sb.toString();
        }
        return template;
    }
}