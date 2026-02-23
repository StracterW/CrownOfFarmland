package edu.kit.kastel.crownoffarmland.game;

public class Board {
    private Field[][] fieldBoard = new Field[7][7];
    private final char[] SYMBOL_SET;
    private final BoardRenderer RENDERER;

    public Board(String symbolSet) {
        SYMBOL_SET = symbolSet.toCharArray();
        fieldBoard = createField();
        RENDERER = new BoardRenderer(symbolSet);
    }
    public void drawBoard(int selectedRow, int selectedColumn) {
        RENDERER.printBoard(fieldBoard, selectedRow, selectedColumn);
    }
    public Field[][] createField() {
        Field[][] fieldBoard = new Field[7][7];
        for (int x = 0; x < 7; x++) {
            for (int y = 0; y < 7; y++) {
                fieldBoard[x][y] = new Field(x, y);
            }
        }
        return fieldBoard;
    }
    public void setUnitAt(Field field, int posX, int posY) {
    }
}
