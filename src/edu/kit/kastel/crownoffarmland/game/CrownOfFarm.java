package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.units.Unit;

public class CrownOfFarm {
    private static final int COORDINATE_SHIFT = 1;
    private Unit[][] unitBoard = new Unit[7][7];
    private int selectedRow = 0;
    private int selectedColumn = 0;
    private final Board board;


    public CrownOfFarm(Board board) {
        this.board = board;
        unselectField();
    }
    private void unselectField() {
        selectedRow = 1;
        selectedColumn = 1;
    }
    public void setSelectedField(int row, int column) {
        selectedRow = row - COORDINATE_SHIFT;
        selectedColumn = column - COORDINATE_SHIFT;
        System.out.println(row + " " + column);
        board.drawBoard(selectedRow,  selectedColumn);
    }

    public void printBoard() {
        board.drawBoard(selectedRow, selectedColumn);
    }
}
