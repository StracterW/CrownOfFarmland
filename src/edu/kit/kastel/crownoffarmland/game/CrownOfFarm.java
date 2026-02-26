package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.model.Coordinate;
import edu.kit.kastel.crownoffarmland.units.Unit;

public class CrownOfFarm {
    private static final int COORDINATE_SHIFT = 1;
    private Unit[][] unitBoard = new Unit[7][7];
    private int selectedRow = 0;
    private int selectedColumn = 0;
    private static final String FIELD_NOT_SELECTED_ERROR = "ERROR: No Field is selected";
    private static final String MOVE_NOT_ALLOWED_ERROR = "ERROR: the move is not allowed";
    private static final String UNIT_NOT_IN_TEAM_ERROR = "ERROR: The unit %s is not in your team";
    private static final String SELECTED_FIELD_IS_EMPTY_ERROR = "ERROR: the selected field %s is empty";
    private static final String COMMAND_INFORMATION = "Use one of the following commands: select, board, move, flip, block, hand, place, show, yield, state, quit.";
    private final Board board;
    private Team team1;
    private Team team2;


    public CrownOfFarm(Board board, Team team1, Team team2) {
        System.out.println(COMMAND_INFORMATION);
        this.board = board;
        this.team1 = team1;
        this.team2 = team2;
        unselectField();
    }

    private void unselectField() {
        selectedRow = -1;
        selectedColumn = -1;
    }

    public void setSelectedField(int row, int column) {
        selectedRow = row - COORDINATE_SHIFT;
        selectedColumn = column - COORDINATE_SHIFT;
        System.out.println(row + " " + column);
        board.drawBoard(selectedRow, selectedColumn);
    }

    public void printBoard() {
        board.drawBoard(selectedRow, selectedColumn);
    }

    private Unit getSelectedUnit(int selectedRow, int selectedColumn) {
        if (selectedRow == -1 || selectedColumn == -1) {
            System.out.println(FIELD_NOT_SELECTED_ERROR);
            return null;
        }
        Unit selectedUnit = unitBoard[selectedRow][selectedColumn];
        if (selectedUnit == null) {
            System.out.printf(SELECTED_FIELD_IS_EMPTY_ERROR, Coordinate.toNotation(selectedRow, selectedColumn));
        }
        return selectedUnit;
    }


    public void moveSelectedUnitTo(int rowPos, int columnPos) {
        Unit selectedUnit = getSelectedUnit(rowPos, columnPos);
        if (selectedUnit == null) {
            return;
        }
        if ((team1.isTurn() && !team1.isUnitInTeam(selectedUnit) || (team2.isTurn()) && !team2.isUnitInTeam(selectedUnit))) {
            System.out.printf(UNIT_NOT_IN_TEAM_ERROR, selectedUnit.getName());
            return;
        }
        if (selectedUnit.isMoveDistanceValid(selectedUnit, rowPos, columnPos)) {
            Unit target = unitBoard[rowPos][columnPos];
            if (target == null) {
                unitBoard[rowPos][columnPos] = selectedUnit;
            } else if (target == selectedUnit) {
                System.out.println("Valid move la place");
            } else {
                selectedUnit.unitInteraction(target, unitBoard, rowPos, columnPos);
            }
        }
        System.out.printf(MOVE_NOT_ALLOWED_ERROR);

    }


}
