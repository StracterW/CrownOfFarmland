package edu.kit.kastel.crownoffarmland.units;

import edu.kit.kastel.crownoffarmland.game.Team;
import edu.kit.kastel.crownoffarmland.model.Coordinate;

/**
 * Defines the essential contract for any entity that can be placed on the game board.
 * This interface ensures that all board elements provide basic identity information,
 * team affiliation, and rules for spatial interactions such as movement and placement validation.
 * * @author unvkn
 */
public interface BoardElement {
    /**
     * Returns the full, human-readable name of the board element.
     *
     * @return the name string used for identification and display
     */
    String getName();

    /**
     * Retrieves the team to which this element is currently assigned.
     *
     * @return the owning {@code Team} instance
     */
    Team getTeam();

    /**
     * Indicates whether the element is currently visible or revealed to all players.
     *
     * @return true if the element is revealed, false if it remains hidden or face-down
     */
    boolean isUnitRevealed();

    /**
     * Validates if a target coordinate is within the allowed movement range of this element.
     * The specific logic for "valid distance" depends on the implementation of the element.
     *
     * @param position the target {@code Coordinate} to check against
     * @return true if the move to the specified position is within range, false otherwise
     */
    boolean isMoveDistanceValid(Coordinate position);

    /**
     * Validates if a target coordinate is within the allowed placement range relative to this element.
     * This is typically used to check if new units can be spawned or placed in the vicinity.
     *
     * @param position the target {@code Coordinate} to check for placement validity
     * @return true if placement is allowed at the given coordinate, false otherwise
     */
    boolean isPlaceDistanceValid(Coordinate position);

    /**
     * Updates the revelation status of the element.
     * This method is used to flip elements to their visible side or hide them again.
     *
     * @param revealed true to reveal the element, false to hide it
     */
    void setRevealed(boolean revealed);
}
