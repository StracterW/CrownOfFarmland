package edu.kit.kastel.crownoffarmland.units;


import edu.kit.kastel.crownoffarmland.model.Coordinate;

/**
 * Represents a standard combat unit within the game.
 * Regular units have a hidden state by default and can be revealed during specific
 * game actions. Their movement is restricted to cross-neighboring fields, and
 * they typically cannot serve as a source for placing new units.
 * * @author unvkn
 */
public class RegularUnit extends Unit {

    private boolean isRevealed = false;

    /**
     * Constructs a new regular unit with the specified combat statistics.
     * Regular units are initialized with lowercase representation by default.
     *
     * @param qualificator the descriptive prefix of the unit
     * @param role         the functional type of the unit
     * @param attackValue  the offensive strength used in duels
     * @param defenseValue the defensive strength used for protection
     */
    public RegularUnit(String qualificator, String role, int attackValue, int defenseValue) {
        super(qualificator, role, attackValue, defenseValue, false);
    }

    /**
     * Determines if the specified position is a valid destination for a move.
     * For regular units, a move is valid only if the target position is a direct
     * cross-neighbor (up, down, left, or right) of the current position.
     *
     * @param position the {@code Coordinate} of the destination field
     * @return true if the destination is a cross-neighbor, false otherwise
     */
    @Override
    public boolean isMoveDistanceValid(Coordinate position) {
        return this.getPosition().isCrossNeighbor(position);
    }

    /**
     * Determines if a new unit can be placed at the specified position relative to this unit.
     * Regular units do not possess the ability to spawn or place other units.
     *
     * @param position the target {@code Coordinate} for placement
     * @return false, as regular units cannot validate placement distances
     */
    @Override
    public boolean isPlaceDistanceValid(Coordinate position) {
        return false;
    }

    /**
     * Checks if this regular unit is currently revealed.
     *
     * @return true if the unit is visible, false if it is hidden
     */
    @Override
    public boolean isUnitRevealed() {
        return isRevealed;
    }

    /**
     * Updates the revelation status of this regular unit.
     *
     * @param revealed true to set the unit to visible, false to hide it
     */
    @Override
    public void setRevealed(boolean revealed) {
        isRevealed = revealed;
    }
}
