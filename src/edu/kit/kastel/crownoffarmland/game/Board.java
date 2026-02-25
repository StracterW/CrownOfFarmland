package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.model.VerbosityConfiguration;

public class Board {
    private Field[][] fieldBoard = new Field[7][7];
    private final VerbosityConfiguration VERBOSITY;
    private final BoardRenderer RENDERER;

    public Board(String symbolSet, VerbosityConfiguration verbosity) {
        VERBOSITY = verbosity;
        fieldBoard = createField();
        RENDERER = new BoardRenderer(symbolSet.toCharArray());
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
