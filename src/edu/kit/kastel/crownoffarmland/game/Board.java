package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidGameArgumentException;
import edu.kit.kastel.crownoffarmland.io.BoardRenderer;
import edu.kit.kastel.crownoffarmland.model.Coordinate;
import edu.kit.kastel.crownoffarmland.model.VerbosityConfiguration;
import edu.kit.kastel.crownoffarmland.units.Unit;

public class Board {
    private static final String SELECTED_FIELD_IS_EMPTY_ERROR = "ERROR: the selected field %s is empty";
    private final BoardRenderer RENDERER;
    private final Unit[][] unitBoard = new Unit[7][7];
    private static final String FIELD_NOT_SELECTED_ERROR = "ERROR: No Field is selected";

    public Board(String symbolSet, VerbosityConfiguration verbosity) {
        RENDERER = new BoardRenderer(symbolSet.toCharArray(), verbosity);
    }
    public void drawBoard(Coordinate position, Team firstTeam, Team activTeam) {
        RENDERER.printBoard(unitBoard, position, firstTeam, activTeam);
    }
    public Unit[][] getUnitBoard() {
        return unitBoard.clone();
    }
    public void clearField(Coordinate position) {
        if (position == null) {
            return;
        }
        unitBoard[position.row()][position.column()] = null;
    }
    public Coordinate getPositionOfUnit(Unit unit) {
        for (int row = 0; row < unitBoard.length; row++) {
            for (int column = 0; column < unitBoard[row].length; column++) {
                if (unitBoard[row][column] == unit) {
                    return new Coordinate(row, column);
                }
            }
        }
        return null;
    }
    public void setUnitAt(Unit unit, Coordinate position) {
        unitBoard[position.row()][position.column()] = unit;
    }

    public Unit getUnitAt(Coordinate position) {
        return unitBoard[position.row()][position.column()];
    }

    public Unit getSelectedUnit(Coordinate position) throws InvalidGameArgumentException {
        if (!position.isOnBoard()) {
            throw new InvalidGameArgumentException(FIELD_NOT_SELECTED_ERROR);
        }
        Unit selectedUnit = unitBoard[position.row()][position.column()];

        if (selectedUnit == null) {
            throw new InvalidGameArgumentException(SELECTED_FIELD_IS_EMPTY_ERROR.formatted(Coordinate.toNotation(position)));
        }
        return selectedUnit;
    }

}
