package edu.kit.kastel.crownoffarmland.units;

import edu.kit.kastel.crownoffarmland.model.Coordinate;

/**
 * Represents the central leader unit of a team.
 * The Farmer King is a unique unit that is always revealed and cannot participate
 * in duels due to its zero combat values. It serves as the primary hub for placing
 * new units on the board, allowing placements in a 3x3 area around its current position.
 *
 * @author unvkn
 */
public class FarmerKing extends Unit {

    private static final String FARMER_KING_QUALIFIER = "Farmer";
    private static final String FARMER_KING_ROLE = "King";
    private static final String INVALID_MOVE_TOO_OPPOSING_TEAM_ERROR = "ERROR: Its not allowed for the Farmer King to duel.";
    private static final int FARMER_KING_ATTACK_VALUE = 0;
    private static final int FARMER_KING_DEFENSE_VALUE = 0;

    /**
     * Constructs a Farmer King at a specific starting position.
     * This unit is always rendered in uppercase and initialized with zero combat power.
     *
     * @param position the initial {@code Coordinate} on the board
     */
    public FarmerKing(Coordinate position) {
        super(FARMER_KING_QUALIFIER, FARMER_KING_ROLE, FARMER_KING_ATTACK_VALUE, FARMER_KING_DEFENSE_VALUE, true);
        setPosition(position);
    }

    /**
     * Validates the movement distance for the Farmer King.
     * Like regular units, the King can only move to adjacent cross-neighboring fields.
     *
     * @param position the target {@code Coordinate} to move to
     * @return true if the target is a cross-neighbor, false otherwise
     */
    @Override
    public boolean isMoveDistanceValid(Coordinate position) {
        return this.getPosition().isCrossNeighbor(position);
    }

    /**
     * Checks if a target position is within the valid placement range of the Farmer King.
     * The King allows placement on any field within a Chebyshev distance of 1 (the
     * surrounding 8 fields plus its own position).
     *
     * @param targetPosition the {@code Coordinate} where a new unit is to be placed
     * @return true if the target is within the 3x3 area around the King, false otherwise
     */
    @Override
    public boolean isPlaceDistanceValid(Coordinate targetPosition) {
        Coordinate position = this.getPosition();
        return (Math.abs(position.row() - targetPosition.row()) <= 1 && Math.abs(position.column() - targetPosition.column()) <= 1);
    }

    /**
     * Overrides the revelation setter.
     * As the Farmer King is a permanent fixture on the board and always visible,
     * this method performs no action.
     *
     * @param revealed the requested revelation state (ignored)
     */
    @Override
    public void setRevealed(boolean revealed) {
        // Implementation remains empty as the King's status is immutable
    }

    /**
     * Indicates the revelation status of the Farmer King.
     *
     * @return always true, as the King is never hidden
     */
    @Override
    public boolean isUnitRevealed() {
        return true;
    }
}
