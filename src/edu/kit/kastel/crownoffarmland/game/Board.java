package edu.kit.kastel.crownoffarmland.game;

public class Board {
    private int[] selected = new int[2];
    private Field[][] fieldBoard = new Field[7][7];
    private final char[] SYMBOL_SET;
    private final BoardRenderer RENDERER;

    public Board(String symbolSet) {
        selected[0] = 1;
        selected[1] = 7;
        SYMBOL_SET = symbolSet.toCharArray();
        fieldBoard = createField();
        RENDERER = new BoardRenderer(symbolSet);
    }
    public void drawBoard() {
        RENDERER.printBoard(fieldBoard, selected);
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
    public void selectField(int posX, int posY) {
        selected[0] = posX;
        selected[1] = posY;
    }
}
