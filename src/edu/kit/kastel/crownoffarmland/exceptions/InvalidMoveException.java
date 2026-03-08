package edu.kit.kastel.crownoffarmland.exceptions;

/**
 * Thrown to indicate that a requested move violates the game rules.
 * As a {@link RuntimeException}, this typically represents an illegal action
 * attempted by a unit, such as moving too far or attacking an invalid target.
 *
 * @author unvkn
 */
public class InvalidMoveException extends RuntimeException {
    /**
     * Constructs a new InvalidMoveException with the specified detail message.
     * * @param message the detail message describing the specific rule violation
     */
    public InvalidMoveException(String message) {
        super(message);
    }
}