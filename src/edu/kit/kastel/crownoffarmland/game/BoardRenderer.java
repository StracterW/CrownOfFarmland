package edu.kit.kastel.crownoffarmland.game;

public class BoardRenderer {

    private static final int UNICODE_COLUMN_LABEL_SHIFT = 'A';
    private static final int BOARD_SIZE = 7;
    private static final int BOARD_CHARACTERS_WIDTH_SIZE = 29;
    private static final int BOARD_CHARACTERS_HEIGHT_SIZE = 16;
    private static final int LAST_ROW_INDEX = 15;
    private static final int LAST_COLUMN_INDEX = 7;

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
    private static final String NUMBERING_OFFSET = " ";


    private final char[] symbolSet;
    private static char[][] unselectedBoard = new char[BOARD_SIZE][BOARD_SIZE];




    public BoardRenderer(String symbolSet) {
        this.symbolSet = symbolSet.toCharArray();
        unselectedBoard = createUnselectedBoard();

    }

    public void printBoard(Field[][] fieldBoard, int selectedColumn, int selectedRow) {
        StringBuilder stringBuilderColumnLabel = new StringBuilder();

        for (int row = 0; row < BOARD_SIZE + 1; row++) {
            StringBuilder stringBuilderRowOffset = new StringBuilder();
            StringBuilder stringBuilderInterLineOffset = new StringBuilder();

            stringBuilderInterLineOffset.append(BOARD_SIZE - (row));
            stringBuilderInterLineOffset.append(NUMBERING_OFFSET);
            stringBuilderRowOffset.append(NUMBERING_OFFSET.repeat(2));
            String[] lines = getRenderdRow(row, selectedRow, selectedColumn, fieldBoard);
            System.out.println(stringBuilderRowOffset.toString() + lines[0]);
            System.out.println(stringBuilderInterLineOffset.toString() + lines[1]);
            stringBuilderColumnLabel.append((char)(UNICODE_COLUMN_LABEL_SHIFT + row));
        }
        System.out.println(stringBuilderColumnLabel.toString());

    }
    private String[] getRenderdRow(int row, int selectedRow, int selectedColumn, Field[][] fieldBoard) {
        int selectedRightEdge = selectedColumn + 1;
        int selectedBottomEdge = selectedRow + 1;

        StringBuilder stringBuilderRow = new StringBuilder();
        StringBuilder stringBuilderInterLine = new StringBuilder();
        for (int column = 0; column < BOARD_SIZE + 1; column++) {
            boolean isInsideSelectedField = isInSelectedField(column, row, selectedRightEdge, selectedBottomEdge);
            if (isInsideSelectedField) {
                stringBuilderRow.append(getSelectedSymbol(column - selectedColumn, row- selectedRow, selectedColumn, selectedRow));
                stringBuilderInterLine.append(symbolSet[SELECTED_VERTICAL_LINE]);
                if (column < LAST_COLUMN_INDEX) {
                    stringBuilderRow.append(String.valueOf(symbolSet[SELECTED_HORIZONTAL_LINE]).repeat(3));
                }
            } else {
                stringBuilderRow.append(unselectedBoard[row][column]);
                stringBuilderInterLine.append(symbolSet[VERTICAL_LINE_SYMBOL]);

                if (column < LAST_COLUMN_INDEX) {
                    stringBuilderRow.append(String.valueOf(symbolSet[HORIZONTAl_LINE_SYMBOL]).repeat(3));
                }
            }

            if (column < LAST_COLUMN_INDEX) {
                stringBuilderInterLine.append(getFieldContent(row, column, fieldBoard));
            }

        }
        String[] lines = {stringBuilderRow.toString(), stringBuilderInterLine.toString()};
        return lines;
    }
    private boolean isInSelectedField(int column, int row,int selectedLeftEdge, int selectedTopEdge) {
        int selectedRightEdge = selectedLeftEdge + 1;
        int selectedBottomEdge = selectedTopEdge + 1;
        boolean isInsideHorizontal = column >= selectedLeftEdge && column <= selectedRightEdge;
        boolean isInsideVertical = row >= selectedTopEdge && row <= selectedBottomEdge;

        return isInsideHorizontal && isInsideVertical;
    }

    private char getSelectedSymbol(int x, int y, int selectedColumn, int selectedRow) {
        if (x == 0 && y == 0) {
            return getSelectedCornerSymbol(selectedColumn, selectedRow, 0, 0,
                    SELECTED_TOP_LEFT_CORNER, SELECTED_BOARD_LEFT_EDGE_TOP_FIELD,
                    SELECTED_BOARD_TOP_EDGE_LEFT_FIELD, SELECTED_TOP_LEFT_CENTER);

        } else if (x == 4 && y == 0) {
            return getSelectedCornerSymbol(selectedColumn, selectedRow, 6, 0,
                    SELECTED_TOP_RIGHT_CORNER, SELECTED_BOARD_RIGHT_EDGE_TOP_FIELD,
                    SELECTED_BOARD_TOP_EDGE_RIGHT_FIELD, SELECTED_TOP_RIGHT_CENTER);

        } else if (x == 0 && y == 1) {
            return getSelectedCornerSymbol(selectedColumn, selectedRow, 0, 6,
                    SELECTED_BOTTOM_LEFT_CORNER, SELECTED_BOARD_LEFT_EDGE_BOTTOM_FIELD,
                    SELECTED_BOARD_BOTTOM_EDGE_LEFT_FIELD, SELECTED_BOTTOM_LEFT_CENTER);

        } else if (x == 4 && y == 1) {
            return getSelectedCornerSymbol(selectedColumn, selectedRow, 6, 6,
                    SELECTED_BOTTOM_RIGHT_CORNER, SELECTED_BOARD_RIGHT_EDGE_BOTTOM_FIELD,
                    SELECTED_BOARD_BOTTOM_EDGE_RIGHT_FIELD, SELECTED_BOTTOM_RIGHT_CENTER);
        }

        return symbolSet[SELECTED_HORIZONTAL_LINE];
    }

    private char getSelectedCornerSymbol(int column, int row, int boundaryRow, int boundaryColumn,
                                 int cornerIndex, int edgeXIndex, int edgeYIndex, int centerIndex) {

        if (column == boundaryRow && row == boundaryColumn) {
            return symbolSet[cornerIndex];
        } else if (column == boundaryRow) {
            return symbolSet[edgeXIndex];
        } else if (row == boundaryColumn) {
            return symbolSet[edgeYIndex];
        }
        return symbolSet[centerIndex];
    }

    private String getFieldContent(int row, int column, Field[][] fieldBoard) {
        return fieldBoard[row][column].toString();
    }

    private char createEdge(int x, int y) {
        if (x == 0) {
            return choosLineSymbol(y, TOP_LEFT_CORNER_SYMBOL, TOP_RIGHT_CORNER_SYMBOL, TOP_EDGE_SYMBOL);
        } else if (x == 7) {
            return choosLineSymbol(y, BOTTOM_LEFT_CORNER_SYMBOL, BOTTOM_RIGHT_CORNER_SYMBOL, BOTTOM_EDGE_SYMBOL);
        } else {
            return choosLineSymbol(y, LEFT_EDGE_SYMBOL, RIGHT_EDGE_SYMBOL, CENTER_SYMBOL);
        }
    }

    private char choosLineSymbol(int y, int first, int last, int between) {
        if (y == 0) {
            return symbolSet[first];
        } else if (y == 28) {
            return symbolSet[last];
        }
        return symbolSet[between];
    }
    private char[][] createUnselectedBoard() {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int column = 0; column < BOARD_SIZE; column++) {
                unselectedBoard[row][column] = createEdge(row, column);
            }
        }
        return unselectedBoard;
    }


}
