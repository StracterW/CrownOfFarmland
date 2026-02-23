package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.units.Unit;

public class CrownOfFarm {
    private Unit[][] unitBoard = new Unit[7][7];
    private int[] selectedField = new int[2];
    private final Board board;


    public CrownOfFarm(Board board) {
        this.board = board;
        unselectField();
    }
    private void unselectField() {
        selectedField[0] = - 1;
        selectedField[1] = - 1;
    }
    public int[] getSelectedField() {
        return selectedField.clone();
    }
    public void setSelectedField(int[] fieldCoordinates) {
        selectedField[0] = fieldCoordinates[0] - 1;
        selectedField[1] = 7 - fieldCoordinates[1];
    }

    public void printBoard() {
        board.drawBoard(selectedField);
    }
}
