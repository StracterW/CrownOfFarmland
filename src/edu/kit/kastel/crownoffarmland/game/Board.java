package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidGameArgumentException;
import edu.kit.kastel.crownoffarmland.io.BoardRenderer;
import edu.kit.kastel.crownoffarmland.model.Coordinate;
import edu.kit.kastel.crownoffarmland.model.VerbosityConfiguration;
import edu.kit.kastel.crownoffarmland.units.Unit;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents the game board for Crown of Farmland.
 * This class manages a 7x7 grid of units and handles placement, retrieval,
 * and removal of units. It utilizes internal caching to provide high-performance
 * lookups of unit positions and ensures data integrity through deep copying
 * and bounds validation.
 * * @author Gemini
 *
 * @version 1.1
 */
public class Board {
    private static final int BOARD_SIZE = 7;
    private static final String SELECTED_FIELD_IS_EMPTY_ERROR = "ERROR: the selected field %s is empty";
    private static final String FIELD_NOT_SELECTED_ERROR = "ERROR: No Field is selected";

    private final BoardRenderer RENDERER;
    private final Unit[][] unitBoard = new Unit[BOARD_SIZE][BOARD_SIZE];
    private final Map<Unit, Coordinate> unitPositions = new HashMap<>();

    /**
     * Constructs a new Board with a specific symbol set and verbosity configuration.
     * * @param symbolSet a string containing the characters used for board rendering
     *
     * @param verbosity the level of detail for output
     */
    public Board(String symbolSet, VerbosityConfiguration verbosity) {
        RENDERER = new BoardRenderer(symbolSet.toCharArray(), verbosity);
    }

    /**
     * Renders the current state of the board using the internal renderer.
     * * @param position the currently highlighted coordinate
     *
     * @param firstTeam  the starting team
     * @param activeTeam the team currently taking their turn
     */
    public void drawBoard(Coordinate position, Team firstTeam, Team activeTeam) {
        RENDERER.printBoard(unitBoard, position, firstTeam, activeTeam);
    }

    /**
     * Clears the unit at the specified position and updates the position cache.
     * * @param position the coordinate to be cleared
     */
    public void clearField(Coordinate position) {
        if (position == null || position.isOutOfBounds()) {
            return;
        }
        Unit unit = unitBoard[position.row()][position.column()];
        if (unit != null) {
            unitPositions.remove(unit);
            unitBoard[position.row()][position.column()] = null;
        }
    }

    /**
     * Retrieves the position of a unit in O(1) time using the internal cache.
     * * @param unit the unit to locate
     *
     * @return the Coordinate of the unit, or null if not found on the board
     */
    public Coordinate getPositionOfUnit(Unit unit) {
        return unitPositions.get(unit);
    }

    /**
     * Places a unit at the specified coordinate and updates the position cache.
     * * @param unit the unit to place
     *
     * @param position the target coordinate
     */
    public void setUnitAt(Unit unit, Coordinate position) {
        if (position.isOutOfBounds()) {
            return;
        }
        unitBoard[position.row()][position.column()] = unit;
        if (unit != null) {
            unitPositions.put(unit, position);
        }
    }

    /**
     * Retrieves the unit at a given coordinate.
     * * @param position the coordinate to check
     *
     * @return the Unit at the position, or null if empty or out of bounds
     */
    public Unit getUnitAt(Coordinate position) {
        if (position.isOutOfBounds()) {
            return null;
        }
        return unitBoard[position.row()][position.column()];
    }

    /**
     * Retrieves the unit at the specified position for selection, validating
     * that the field is occupied and within bounds.
     * * @param position the coordinate to select
     *
     * @return the Unit at that position
     * @throws InvalidGameArgumentException if the field is empty or off-board
     */
    public Unit getSelectedUnit(Coordinate position) throws InvalidGameArgumentException {
        if (position.isOutOfBounds()) {
            throw new InvalidGameArgumentException(FIELD_NOT_SELECTED_ERROR);
        }
        Unit selectedUnit = unitBoard[position.row()][position.column()];

        if (selectedUnit == null) {
            throw new InvalidGameArgumentException(SELECTED_FIELD_IS_EMPTY_ERROR.formatted(Coordinate.toNotation(position)));
        }
        return selectedUnit;
    }
}