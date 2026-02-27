package edu.kit.kastel.crownoffarmland.io;

import edu.kit.kastel.crownoffarmland.game.Team;
import edu.kit.kastel.crownoffarmland.model.VerbosityConfiguration;

public class BoardRenderer {

    private static final int UNICODE_COLUMN_LABEL_SHIFT = 'A';
    private static final int BOARD_SIZE = 7;
    private static final int BOARD_ROW_ARRAY_SHIFT = 6;
    private static final int BOARD_ARRAY_UPPER_BOUNDARY = 6;
    private static final int BOARD_ARRAY_LOWER_BOUNDARY = 0;
    private static final int BOARD_ROW_SIZE = 8;
    private static final int BOARD_COLUMN_SIZE = 8;

    private static final int TOP_LEFT_CORNER_SYMBOL = 0;
    private static final int TOP_RIGHT_CORNER_SYMBOL = 1;
    private static final int BOTTOM_LEFT_CORNER_SYMBOL = 2;
    private static final int BOTTOM_RIGHT_CORNER_SYMBOL = 3;
    private static final int TOP_EDGE_SYMBOL = 4;
    private static final int RIGHT_EDGE_SYMBOL = 5;
    private static final int BOTTOM_EDGE_SYMBOL = 6;
    private static final int LEFT_EDGE_SYMBOL = 7;
    private static final int HORIZONTAl_LINE_SYMBOL = 8;
    private static final int VERTICAL_LINE_SYMBOL = 9;
    private static final int CENTER_SYMBOL = 10;


    private static final int SELECTED_TOP_LEFT_CORNER = 11;
    private static final int SELECTED_TOP_RIGHT_CORNER = 12;
    private static final int SELECTED_BOTTOM_LEFT_CORNER = 13;
    private static final int SELECTED_BOTTOM_RIGHT_CORNER = 14;
    private static final int SELECTED_BOARD_TOP_EDGE_RIGHT_FIELD = 15;
    private static final int SELECTED_BOARD_TOP_EDGE_LEFT_FIELD = 16;
    private static final int SELECTED_BOARD_RIGHT_EDGE_BOTTOM_FIELD = 17;
    private static final int SELECTED_BOARD_RIGHT_EDGE_TOP_FIELD = 18;
    private static final int SELECTED_BOARD_BOTTOM_EDGE_RIGHT_FIELD = 19;
    private static final int SELECTED_BOARD_BOTTOM_EDGE_LEFT_FIELD = 20;
    private static final int SELECTED_BOARD_LEFT_EDGE_BOTTOM_FIELD = 21;
    private static final int SELECTED_BOARD_LEFT_EDGE_TOP_FIELD = 22;

    private static final int SELECTED_HORIZONTAL_LINE = 23;
    private static final int SELECTED_VERTICAL_LINE = 24;
    private static final int SELECTED_BOTTOM_RIGHT_CENTER = 25;
    private static final int SELECTED_BOTTOM_LEFT_CENTER = 26;
    private static final int SELECTED_TOP_RIGHT_CENTER = 27;
    private static final int SELECTED_TOP_LEFT_CENTER = 28;
    private static final String NUMBERING_OFFSET_SYMBOL = " ";
    private static final String EMPTY_FIELD = " ";
    private static final String SELECTED_SYMBOL = "*";
    private static final String BLOCKING_SYMBOL = "b";
    private static final String HAS_TURN_UNIT_SYMBOL = "x";
    private static final String NOT_TURN_UNIT_SYMBOL = "y";
    private static final int NUMBERING_OFFSET = 2;


    private final char[] symbolSet;
    private final VerbosityConfiguration verbosity;
    private static String[] unselectedBoardEdgeTemplate;




    public BoardRenderer(char[] symbolSet, VerbosityConfiguration verbosity) {
        this.verbosity = verbosity;
        this.symbolSet = symbolSet;
        this.unselectedBoardEdgeTemplate = createUnselectedBoard();

    }

    public void printBoard(Field[][] fieldBoard, int selectedRow, int selectedColumn, Team hasTurn) {

        StringBuilder[] stringBuilderInterLine = getInterLineContent(fieldBoard, selectedRow, selectedColumn, hasTurn);
        StringBuilder stringBuilderColumnLabel = getColumnLabelContent();
        StringBuilder[] stringBuilderCurrentEdges = new StringBuilder[BOARD_ROW_SIZE];
        for (int i = 0; i < BOARD_ROW_SIZE; i++) {
            stringBuilderCurrentEdges[i] = new StringBuilder(unselectedBoardEdgeTemplate[i]);
        }
        if( selectedColumn >= 0 && selectedRow >= 0) {
            replaceSelectedFieldEdge(stringBuilderCurrentEdges, BOARD_ROW_ARRAY_SHIFT - selectedRow, selectedColumn);
            replaceSelectedFieldInterLine(stringBuilderInterLine, BOARD_ROW_ARRAY_SHIFT - selectedRow, selectedColumn);
        }
        for (int row = 0; row < BOARD_ROW_SIZE; row++) {
            if (VerbosityConfiguration.DEFAULT == verbosity) {
                System.out.println(stringBuilderCurrentEdges[row]);
            }

            if (row < BOARD_SIZE) {
                System.out.println(stringBuilderInterLine[row]);
            }
        }
        System.out.println(stringBuilderColumnLabel);


    }
    private void replaceSelectedFieldInterLine(StringBuilder[] stringBuilderInterLine, int row, int column) {
        int columnShiftLeft = (column * 4) + 2;
        int columnShiftRight = columnShiftLeft + 4;
        stringBuilderInterLine[row].setCharAt(columnShiftLeft, symbolSet[SELECTED_VERTICAL_LINE]);
        stringBuilderInterLine[row].setCharAt(columnShiftRight, symbolSet[SELECTED_VERTICAL_LINE]);

    }
    private void replaceSelectedFieldEdge(StringBuilder[] stringBuilderFieldEdge, int row, int column) {
        int columnShiftLeft = (column * 4) + 2;
        int columnShiftRight = columnShiftLeft + 5;
        stringBuilderFieldEdge[row].replace(columnShiftLeft, columnShiftRight, createEdgeToReplace(row, column, 0));
        stringBuilderFieldEdge[row + 1].replace(columnShiftLeft, columnShiftRight, createEdgeToReplace(row, column, 2));

    }
    private String createEdgeToReplace(int row, int column, int shift) {
        StringBuilder stringBuilderUpperReplacement = new StringBuilder();
        stringBuilderUpperReplacement.append(getSelectedFieldSymbol(shift, row, column));
        stringBuilderUpperReplacement.append(String.valueOf(symbolSet[SELECTED_HORIZONTAL_LINE]).repeat(3));
        stringBuilderUpperReplacement.append(getSelectedFieldSymbol(shift + 1, row, column));
        return stringBuilderUpperReplacement.toString();
    }
    private  StringBuilder getColumnLabelContent() {
        StringBuilder stringBuilderColumnLabel = new StringBuilder();
        stringBuilderColumnLabel.append(NUMBERING_OFFSET_SYMBOL.repeat(4));
        for (int column = 0; column < BOARD_SIZE; column++) {
            stringBuilderColumnLabel.append((char) (UNICODE_COLUMN_LABEL_SHIFT + column));
            stringBuilderColumnLabel.append(NUMBERING_OFFSET_SYMBOL.repeat(3));

        }
        return stringBuilderColumnLabel;
    }
    private StringBuilder[] getInterLineContent(Field[][] fieldBoard, int selectedRow, int selctedColumn, Team hasTurn) {
        StringBuilder[] stringBuilderInterLine = new StringBuilder[BOARD_SIZE];
        for (int row = 0; row < BOARD_SIZE; row++) {
            stringBuilderInterLine[row] = new StringBuilder();
            int rowLabel = BOARD_SIZE - row;
            stringBuilderInterLine[row].append(rowLabel);
            stringBuilderInterLine[row].append(NUMBERING_OFFSET_SYMBOL);
            for (int column = 0; column < BOARD_COLUMN_SIZE; column++) {
                stringBuilderInterLine[row].append(symbolSet[VERTICAL_LINE_SYMBOL]);
                if (column < BOARD_SIZE) {
                    boolean isSelected = (selectedRow ==BOARD_ROW_ARRAY_SHIFT - row) && (selctedColumn == column);
                    stringBuilderInterLine[row].append(getFieldContent(fieldBoard[row][column], isSelected, hasTurn));
                }
            }
        }
        return stringBuilderInterLine;
    }

    private char getSelectedFieldSymbol(int corner, int selectedRow, int selectedColumn) {
        return switch (corner) {
            case 0 -> getSelectedCornerSymbol(selectedColumn, selectedRow, BOARD_ARRAY_LOWER_BOUNDARY, BOARD_ARRAY_LOWER_BOUNDARY,
                    SELECTED_TOP_LEFT_CORNER, SELECTED_BOARD_LEFT_EDGE_TOP_FIELD,
                    SELECTED_BOARD_TOP_EDGE_LEFT_FIELD, SELECTED_TOP_LEFT_CENTER);

            case 1 -> getSelectedCornerSymbol(selectedColumn, selectedRow, BOARD_ARRAY_UPPER_BOUNDARY, BOARD_ARRAY_LOWER_BOUNDARY,
                    SELECTED_TOP_RIGHT_CORNER, SELECTED_BOARD_RIGHT_EDGE_TOP_FIELD,
                    SELECTED_BOARD_TOP_EDGE_RIGHT_FIELD, SELECTED_TOP_RIGHT_CENTER);

            case 2 -> getSelectedCornerSymbol(selectedColumn, selectedRow, BOARD_ARRAY_LOWER_BOUNDARY, BOARD_ARRAY_UPPER_BOUNDARY,
                    SELECTED_BOTTOM_LEFT_CORNER, SELECTED_BOARD_LEFT_EDGE_BOTTOM_FIELD,
                    SELECTED_BOARD_BOTTOM_EDGE_LEFT_FIELD, SELECTED_BOTTOM_LEFT_CENTER);

            case 3 -> getSelectedCornerSymbol(selectedColumn, selectedRow, BOARD_ARRAY_UPPER_BOUNDARY, BOARD_ARRAY_UPPER_BOUNDARY,
                    SELECTED_BOTTOM_RIGHT_CORNER, SELECTED_BOARD_RIGHT_EDGE_BOTTOM_FIELD,
                    SELECTED_BOARD_BOTTOM_EDGE_RIGHT_FIELD, SELECTED_BOTTOM_RIGHT_CENTER);
            default -> symbolSet[SELECTED_HORIZONTAL_LINE];
        };

    }

    private char getSelectedCornerSymbol(int column, int row, int boundaryRow, int boundaryColumn,
                                 int cornerIndex, int edgeIndexRow, int edgeIndexColumn, int centerIndex) {

        if (column == boundaryRow && row == boundaryColumn) {
            return symbolSet[cornerIndex];
        } else if (column == boundaryRow) {
            return symbolSet[edgeIndexRow];
        } else if (row == boundaryColumn) {
            return symbolSet[edgeIndexColumn];
        }
        return symbolSet[centerIndex];
    }

    private String getFieldContent(Field field, boolean isSelected, Team hasTurn) {
        StringBuilder stringBuilderFieldContent = new StringBuilder();
        if (field.getCurrentUnit() == null) {
            return EMPTY_FIELD.repeat(3);
        }
        if (isSelected) {
            stringBuilderFieldContent.append(SELECTED_SYMBOL);
        } else {
            stringBuilderFieldContent.append(EMPTY_FIELD);
        }
        String unitSymbol = hasTurn.isUnitInTeam(field.getCurrentUnit()) ? HAS_TURN_UNIT_SYMBOL: NOT_TURN_UNIT_SYMBOL;
        if (field.getCurrentUnit().isInUpperCase()) {
            stringBuilderFieldContent.append(unitSymbol.toUpperCase());
        } else {
            stringBuilderFieldContent.append(unitSymbol);
        }
        if (field.getCurrentUnit().isBlocking()) {
            stringBuilderFieldContent.append(BLOCKING_SYMBOL);
        } else {
            stringBuilderFieldContent.append(EMPTY_FIELD);
        }
        return stringBuilderFieldContent.toString();

    }

    private char createEdge(int row, int column) {
        return switch (row) {
            case 0 -> choosLineSymbol(column, TOP_LEFT_CORNER_SYMBOL, TOP_RIGHT_CORNER_SYMBOL, TOP_EDGE_SYMBOL);
            case BOARD_SIZE -> choosLineSymbol(column, BOTTOM_LEFT_CORNER_SYMBOL, BOTTOM_RIGHT_CORNER_SYMBOL, BOTTOM_EDGE_SYMBOL);
            default -> choosLineSymbol(column, LEFT_EDGE_SYMBOL, RIGHT_EDGE_SYMBOL, CENTER_SYMBOL);
        };
    }

    private char choosLineSymbol(int column, int first, int last, int between) {
        return switch (column) {
            case 0 -> symbolSet[first];
            case BOARD_SIZE -> symbolSet[last];
            default -> symbolSet[between];
        };
    }
    private String[] createUnselectedBoard() {
        String[] templateUnselectedEdges = new String[BOARD_ROW_SIZE];
        for (int row = 0; row < BOARD_ROW_SIZE; row++) {

            StringBuilder stringBuilderUnselectedEdges = new StringBuilder();
            stringBuilderUnselectedEdges.append(NUMBERING_OFFSET_SYMBOL.repeat(2));

            for (int column = 0; column < BOARD_COLUMN_SIZE; column++) {
                stringBuilderUnselectedEdges.append(createEdge(row, column));
                if (column < BOARD_SIZE) {
                    stringBuilderUnselectedEdges.append(String.valueOf(symbolSet[HORIZONTAl_LINE_SYMBOL]).repeat(3));
                }
            }
            templateUnselectedEdges[row] = stringBuilderUnselectedEdges.toString();
        }
        return templateUnselectedEdges;
    }
}
