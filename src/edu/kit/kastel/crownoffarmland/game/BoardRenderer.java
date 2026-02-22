package edu.kit.kastel.crownoffarmland.game;

import java.util.Map;

public class BoardRenderer {
    private static final int TOP_LEFT_CORNER_SYMBOL = 0;
    private static final int TOP_RIGHT_CORNER_SYMBOL = 1;
    private static final int BOTTOM_LEFT_CORNER_SYMBOL = 2;
    private static final int BOTTOM_RIGHT_CORNER_SYMBOL = 3;
    private static final int TOP_EDGE_SYMBOL = 4;
    private static final int RIGHT_EDGE_SYMBOL = 5;
    private static final int BOTTOM_EDGE_SYMBOL = 6;
    private static final int LEFT_EDGE_SYMBOL = 7;
    private static final int HORIZONTAl_LINE_SYMBOL = 8;
    private static final int VERTICAL_SYMBOL = 9;
    private static final int CENTER_SYMBOL = 10;
    private static final int BOARD_SIZE = 8;
    private static final int BOARD_WIDTH_CHARS = 29;

    private static final int SELECTED_TOP_LEFT_CORNER = 11;
    private static final int SELECTED_TOP_RIGHT_CORNER = 12;
    private static final int SELECTED_BOTTOM_LEFT_CORNER = 13;
    private static final int SELECTED_BOTTOM_RIGHT_CORNER = 14;
    private static final int SELECTED_BOARD_TOP_EDGE_LEFT_FIELD = 16;
    private static final int SELECTED_BOARD_TOP_EDGE_RIGHT_FIELD = 15;
    private static final int SELECTED_BOARD_RIGHT_EDGE_TOP_FIELD = 18;
    private static final int SELECTED_BOARD_RIGHT_EDGE_BOTTOM_FIELD = 17;
    private static final int SELECTED_BOARD_BOTTOM_EDGE_LEFT_FIELD = 20;
    private static final int SELECTED_BOARD_BOTTOM_EDGE_RIGHT_FIELD = 19;
    private static final int SELECTED_BOARD_LEFT_EDGE_TOP_FIELD = 22;
    private static final int SELECTED_BOARD_LEFT_EDGE_BOTTOM_FIELD = 21;

    private static final int SELECTED_LINE_HORIZONTAL = 23;
    private static final int SELECTED_LINE_VERTICAL = 24;
    private static final int SELECTED_TOP_LEFT_CENTER = 28;
    private static final int SELECTED_TOP_RIGHT_CENTER = 27;
    private static final int SELECTED_BOTTOM_LEFT_CENTER = 26;
    private static final int SELECTED_BOTTOM_RIGHT_CENTER = 25;
    private static final String NUMBERING_OFFSET = " ";


    private char[] symbolSet = new char[29];
    private static char[][] unselectedBoard = new char[8][29];
    private static char[][][][] selectedBoard;
    private static String FREE_FIELD = " ";
    private static final Map<Integer, Character> FIELD_ROW = Map.of(
            1, 'A',
            2, 'B',
            3, 'C',
            4, 'D',
            5, 'E',
            6, 'F',
            7, 'G');


    public BoardRenderer(String symbolSet) {
        this.symbolSet = symbolSet.toCharArray();
        unselectedBoard = createUnselectedBoard();
    }

    public void printBoard(Field[][] fieldBoard, int[] selected) {
        int selectedX = selected[0] - 1;
        int selectedY = selected[1] - 1;

        for (int yHeight = 0; yHeight < 8; yHeight++) {
            StringBuilder stringBuilderEdge = new StringBuilder();
            StringBuilder stringBuilderInterline = new StringBuilder();
            stringBuilderEdge.append(NUMBERING_OFFSET.repeat(2));
            if (yHeight < 7) {
                stringBuilderInterline.append(7 - yHeight);
                stringBuilderInterline.append(NUMBERING_OFFSET);
            }

            for (int xWidth = 0; xWidth < 29; xWidth++) {
                if (selectedY <= yHeight && selectedY + 1 >= yHeight && (selectedX + 1) * 4 >= xWidth && selectedX * 4 <= xWidth) {
                    //System.out.println((xWidth - selectedX * 4 )+ "   " +( yHeight - selectedY));

                    stringBuilderEdge.append(getSelectedSymbol(xWidth - selectedX * 4, yHeight - selectedY, selectedX, selectedY));
                    if (xWidth % 4 == 0 && xWidth > selectedY && yHeight < 7) {
                        stringBuilderInterline.append(symbolSet[SELECTED_LINE_VERTICAL]);
                        stringBuilderInterline.append(getFieldContent(yHeight, xWidth, fieldBoard));
                    }
                } else {
                    stringBuilderEdge.append(unselectedBoard[yHeight][xWidth]);
                    if (xWidth % 4 == 0 && yHeight < 7) {
                        stringBuilderInterline.append(symbolSet[9]);
                        stringBuilderInterline.append(getFieldContent(yHeight, xWidth, fieldBoard));
                    }
                }
            }

            System.out.println(stringBuilderEdge);
            System.out.println(stringBuilderInterline);
        }
    }

    private char getSelectedSymbol(int x, int y, int selectedX, int selectedY) {
        if (x == 0 && y == 0) {
            return getUpperLeftCornerSelectedSymbol(selectedX, selectedY);
        } else if (x == 4 && y == 0) {
            return getUpperRightCornerSelectedSymbol(selectedX, selectedY);
        } else if (x == 0 && y == 1) {
            return getLowerLeftCornerSelectedSymbol(selectedX, selectedY);
        } else if (x == 4 && y == 1) {
            return getLowerRightCornerSelectedSymbol(selectedX, selectedY);
        }
        return symbolSet[SELECTED_LINE_HORIZONTAL];
    }

    private char getUpperLeftCornerSelectedSymbol(int x, int y) {
        if (x == 0 && y == 0) {
            return symbolSet[SELECTED_TOP_LEFT_CORNER];
        } else if (x == 0) {
            return symbolSet[SELECTED_BOARD_LEFT_EDGE_TOP_FIELD];
        } else if (y == 0) {
            return symbolSet[SELECTED_BOARD_TOP_EDGE_LEFT_FIELD];
        }
        return symbolSet[SELECTED_TOP_LEFT_CENTER];
    }

    private char getUpperRightCornerSelectedSymbol(int x, int y) {
        if (x == 6 && y == 0) {
            return symbolSet[SELECTED_TOP_RIGHT_CORNER];
        } else if (x == 6) {
            return symbolSet[SELECTED_BOARD_RIGHT_EDGE_TOP_FIELD];
        } else if (y == 0) {
            return symbolSet[SELECTED_BOARD_TOP_EDGE_RIGHT_FIELD];
        }
        return symbolSet[SELECTED_TOP_RIGHT_CENTER];
    }

    private char getLowerLeftCornerSelectedSymbol(int x, int y) {
        if (x == 0 && y == 6) {
            return symbolSet[SELECTED_BOTTOM_LEFT_CORNER];
        } else if (x == 0) {
            return symbolSet[SELECTED_BOARD_LEFT_EDGE_BOTTOM_FIELD];
        } else if (y == 6) {
            return symbolSet[SELECTED_BOARD_BOTTOM_EDGE_LEFT_FIELD];
        }
        return symbolSet[SELECTED_BOTTOM_LEFT_CENTER];
    }

    private char getLowerRightCornerSelectedSymbol(int x, int y) {
        if (x == 6 && y == 6) {
            return symbolSet[SELECTED_BOTTOM_RIGHT_CORNER];
        } else if (x == 6) {
            return symbolSet[SELECTED_BOARD_RIGHT_EDGE_BOTTOM_FIELD];
        } else if (y == 6) {
            return symbolSet[SELECTED_BOARD_BOTTOM_EDGE_RIGHT_FIELD];
        }
        return symbolSet[SELECTED_BOTTOM_RIGHT_CENTER];
    }

    private String getFieldContent(int x, int y, Field[][] fieldBoard) {
        if (y < 28) {
            int yField = y / 4;
            return fieldBoard[x][yField].toString();
        }
        return "";
    }

    private char[][] createUnselectedBoard() {
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 29; y++) {
                if (y % 4 == 0) {
                    unselectedBoard[x][y] = createEdge(x, y);
                } else {
                    unselectedBoard[x][y] = symbolSet[8];
                }
            }
        }
        return unselectedBoard;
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

}
