package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidGameArgumentException;
import edu.kit.kastel.crownoffarmland.model.Coordinate;
import edu.kit.kastel.crownoffarmland.units.Unit;
import edu.kit.kastel.crownoffarmland.units.UnitInformation;

import java.util.ArrayList;
import java.util.List;

public class CrownOfFarm {
    private static final int COORDINATE_SHIFT = 1;
    private Unit[][] unitBoard = new Unit[7][7];
    private int selectedRow = -1;
    private int selectedColumn = -1;
    private static final String FIELD_NOT_SELECTED_ERROR = "ERROR: No Field is selected";
    private static final String MOVE_NOT_ALLOWED_ERROR = "ERROR: the move is not allowed";
    private static final String UNIT_NOT_IN_TEAM_ERROR = "ERROR: The unit %s is not in your team";
    private static final String SELECTED_FIELD_IS_EMPTY_ERROR = "ERROR: the selected field %s is empty";
    private static final String COMMAND_INFORMATION = "Use one of the following commands: select, board, move, flip, block, hand, place, show, yield, state, quit.";
    private final Board board;
    private Team team1;
    private Team team2;
    private Team hasTurn;


    public CrownOfFarm(Board board, Team team1, Team team2) {
        System.out.println(COMMAND_INFORMATION);
        this.board = board;
        this.team1 = team1;
        this.team2 = team2;
        hasTurn = this.team1;
        starterConfiguration();

    }

    private void starterConfiguration() {
        Unit farmerKing1 = team1.getFarmerKing();
        setUnitAt(farmerKing1, farmerKing1.getRowPosition(), farmerKing1.getColumnPosition());
        Unit farmerKing2 = team2.getFarmerKing();
        setUnitAt(farmerKing2, farmerKing2.getRowPosition(), farmerKing2.getColumnPosition());

    }
    private void setUnitAt(Unit unit, int row, int column) {
        unitBoard[row][column] = unit;
    }
    private void unselectField() {
        selectedRow = -1;
        selectedColumn = -1;
    }

    public void setSelectedField(int row, int column) {
        selectedRow = row - COORDINATE_SHIFT;
        selectedColumn = column - COORDINATE_SHIFT;
        printBoard();
    }

    public void printBoard() {
        board.drawBoard(selectedRow, selectedColumn, hasTurn);
    }


    public void yield() {
        team1.setTurn();
        team2.setTurn();
        hasTurn = team1.isTurn() ? team1: team2;
    }
    public List<UnitInformation> getHand() {
        List<UnitInformation> unitInformations = new ArrayList<>();
        for (Unit unit: hasTurn.getOnHand()) {
            unitInformations.add(unit.getInformation());
        }
        return unitInformations;
    }

    private Unit getSelectedUnit(int selectedRow, int selectedColumn) throws InvalidGameArgumentException {
        if (selectedRow == -1 || selectedColumn == -1) {
            throw new InvalidGameArgumentException(FIELD_NOT_SELECTED_ERROR);
        }
        Unit selectedUnit = unitBoard[selectedRow][selectedColumn];
        if (selectedUnit == null) {
            throw new InvalidGameArgumentException(SELECTED_FIELD_IS_EMPTY_ERROR.formatted(Coordinate.toNotation(selectedRow, selectedColumn)));
        }
        return selectedUnit;
    }


    public void moveSelectedUnitTo(int rowPos, int columnPos) throws InvalidGameArgumentException {
        Unit selectedUnit = getSelectedUnit(selectedRow, selectedColumn);
        if ((team1.isTurn() && !team1.isUnitInTeam(selectedUnit) || (team2.isTurn()) && !team2.isUnitInTeam(selectedUnit))) {
            throw new InvalidGameArgumentException(UNIT_NOT_IN_TEAM_ERROR.formatted(selectedUnit.getName()));
        }
        Unit target = unitBoard[rowPos][columnPos];
        if (selectedUnit.isMoveDistanceValid(target, rowPos, columnPos)) {

            if (target == null) {
                unitBoard[rowPos][columnPos] = selectedUnit;
            } else if (target == selectedUnit) {
                System.out.println("Valid move la place");
            } else if (target.getTeam() == selectedUnit.getTeam()) {
                Unit fuesedUnit = selectedUnit.handleMerge(target);
                if (fuesedUnit == null) {
                    System.out.println("invalid move on king");
                } else {
                    unitBoard[rowPos][columnPos] = fuesedUnit;
                    //TODO remove and add from team
                }
            } else {
                DuelData duelData = selectedUnit.handleDuel(target);
                if (duelData.successfulMatch()) {
                    updateGame(duelData);
                } else {
                    System.out.println("invalid move of king"); //TODO king is not allowed to attack/duel
                    return;
                }
            }
        }
        throw new InvalidGameArgumentException(MOVE_NOT_ALLOWED_ERROR);
    }
    private void updateGame(DuelData duelData) {
        duelData.defeatedTeam().takeDamage(duelData.damage());
        //TODO possible to create an new Unit[] array and iterate over nothing
        if (duelData.destroyedUnits() == null) {

        } else {
            for (Unit removeUnit: duelData.destroyedUnits()) {
                duelData.defeatedTeam().removeUnit(removeUnit);
                board.removeUnitAt(removeUnit.getRowPosition(), removeUnit.getColumnPosition());
            }
        }
    }

}
