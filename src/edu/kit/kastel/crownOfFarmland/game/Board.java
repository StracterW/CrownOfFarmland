package edu.kit.kastel.crownOfFarmland.game;

import edu.kit.kastel.crownOfFarmland.units.Unit;

public class Board {
    private int[] selected = new int[2];
    private Unit[][] unitBoard = new Unit[7][7];
    private final char[] SYMBOL_SET;
    private final BoardRenderer RENDERER;

    public Board(String symbolSet) {
        SYMBOL_SET = symbolSet.toCharArray();
        RENDERER = new BoardRenderer(symbolSet);
    }
    public void drawBoard() {
        RENDERER.boardToString(unitBoard);
    }
    public Unit getUnitAt(int posX, int posY) {
        return unitBoard[posX][posY];
    }
    public void setUnitAt(Unit unit, int posX, int posY) {
        unitBoard[posX][posY] = unit;
    }
    public void selectField(int posX, int posY) {
        selected[0] = posX;
        selected[1] = posY;
    }
}
