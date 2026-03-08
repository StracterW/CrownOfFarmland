package edu.kit.kastel.crownoffarmland.exceptions;

/**
 * Checked exception thrown when an argument provided to a game logic method
 * is invalid or inconsistent with the current game state.
 *
 * @author unvkn
 */
public class InvalidGameArgumentException extends Exception {
    /**
     * Constructs a new InvalidGameArgumentException with the specified detail message.
     * * @param message the detail message explaining why the game argument is invalid
     */
    public InvalidGameArgumentException(String message) {
        super(message);
    }
}