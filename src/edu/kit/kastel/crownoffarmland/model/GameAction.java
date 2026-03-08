package edu.kit.kastel.crownoffarmland.model;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandArgumentException;
import edu.kit.kastel.crownoffarmland.exceptions.InvalidGameArgumentException;
import edu.kit.kastel.crownoffarmland.exceptions.InvalidMoveException;

/**
 * Represents an action that can be executed within the game context,
 * potentially throwing game-specific checked exceptions
 *
 * @author unvkn.
 */
@FunctionalInterface
public interface GameAction {
    /**
     * Executes the action.
     * * @throws InvalidGameArgumentException if an argument is invalid
     *
     * @throws InvalidMoveException            if the move violates game rules
     * @throws InvalidCommandArgumentException if command parameters are incorrect
     */
    public void execute() throws InvalidGameArgumentException, InvalidMoveException, InvalidCommandArgumentException;


}
