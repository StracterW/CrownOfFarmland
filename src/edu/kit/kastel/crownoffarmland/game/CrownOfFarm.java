package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidGameArgumentException;
import edu.kit.kastel.crownoffarmland.exceptions.InvalidMoveException;
import edu.kit.kastel.crownoffarmland.model.Coordinate;
import edu.kit.kastel.crownoffarmland.units.Unit;
import edu.kit.kastel.crownoffarmland.units.UnitInformation;

import java.util.ArrayList;
import java.util.List;

public class CrownOfFarm {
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
        selectedColumn = 3;
        selectedRow = 6;
        hasTurn = this.team1;
        starterConfiguration();

    }

    private void starterConfiguration() {
        Unit farmerKing1 = team1.getFarmerKing();
        setUnitAt(farmerKing1, farmerKing1.getRow(), farmerKing1.getColumn());
        Unit farmerKing2 = team2.getFarmerKing();
        setUnitAt(farmerKing2, farmerKing2.getRow(), farmerKing2.getColumn());
        team1.pickCard();

    }
    private void setUnitAt(Unit unit, int row, int column) {
        unitBoard[row][column] = unit;
    }
    private void unselectField() {
        selectedRow = -1;
        selectedColumn = -1;
    }

    public void setSelectedField(int row, int column) {
        selectedRow = row;
        selectedColumn = column;
        printBoard();
    }

    public void printBoard() {
        board.drawBoard(unitBoard, selectedRow, selectedColumn, hasTurn);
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


    public MoveInformation moveSelectedUnitTo(int targetRow, int targetColumn) throws InvalidGameArgumentException, InvalidMoveException {
        Unit selectedUnit = getSelectedUnit(selectedRow, selectedColumn);
        if ((team1.isTurn() && !team1.isUnitInTeam(selectedUnit) || (team2.isTurn()) && !team2.isUnitInTeam(selectedUnit))) {
            throw new InvalidGameArgumentException(UNIT_NOT_IN_TEAM_ERROR.formatted(selectedUnit.getName()));
        }
        Unit target = unitBoard[targetRow][targetColumn];
        MoveInformation information = null;
        if (selectedUnit.isMoveDistanceValid(selectedRow, selectedColumn, targetRow, targetColumn)) {

            if (target == null) {
                information = formatMoveInformation(selectedUnit, targetRow, targetColumn, null, null);
                updateGameAfterMove(selectedUnit, targetRow, targetColumn);
            } else if (target == selectedUnit) {
                information = formatMoveInformation(selectedUnit, targetRow, targetColumn, null, null);
            } else if (target.getTeam() == selectedUnit.getTeam()) {
                 MergeInformation mergeInformation = selectedUnit.handleMerge(target);
                information = formatMoveInformation(selectedUnit, targetRow, targetColumn, null, mergeInformation);
                updateGameAfterMerge(mergeInformation);
            } else {
                DuelData duelData = selectedUnit.handleDuel(target);
                information = formatMoveInformation(selectedUnit, targetRow, targetColumn, duelData, null);
                if (duelData.successfulMatch()) {
                    updateGameAfterDuel(duelData);
                }
            }
        } else {
            throw new InvalidGameArgumentException(MOVE_NOT_ALLOWED_ERROR);
        }
        return information;
    }
    private void updateGameAfterMerge(MergeInformation data) {
        if (data.wasSuccessful()) {
            unitBoard[data.initiator().getRow()][data.initiator().getColumn()] = null;
            unitBoard[data.target().getRow()][data.target().getColumn()] = data.fusedUnit();
            Unit[] removeUnits = {data.initiator(), data.target()};
            removeFromTeam(removeUnits);
            return;
        }
        unitBoard[data.target().getRow()][data.target().getColumn()] = null;
        removeFromTeam(new Unit[]{data.target()});
    }
    private void removeFromTeam(Unit[] units) {
        for (Unit unit: units) {
            unit.getTeam().removeUnit(unit);
        }
    }
    private void updateGameAfterDuel(DuelData duelData) {
        duelData.defeatedUnit().getTeam().takeDamage(duelData.damage());
        if (duelData.destroyedUnits() != null) {
            for (Unit removeUnit: duelData.destroyedUnits()) {
                duelData.defeatedUnit().getTeam().removeUnit(removeUnit);
                unitBoard[removeUnit.getRow()][removeUnit.getColumn()] = null;
            }
        }
    }
    private void updateGameAfterMove(Unit selectedUnit, int row, int column) {
        unitBoard[selectedRow][selectedColumn] = null;
        unitBoard[row][column] = selectedUnit;
    }
    private MoveInformation formatMoveInformation(Unit selectedUnit,int targetRow, int targetColumn, DuelData duelInformation, MergeInformation mergeInformation) {
        String targetPosition = Coordinate.toNotation(targetRow, targetColumn);
        return new MoveInformation(selectedUnit, targetPosition, duelInformation, mergeInformation);

    }

}
