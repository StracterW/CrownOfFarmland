package edu.kit.kastel.crownoffarmland.exceptions;

/**
 * Checked exception thrown when the arguments provided to a command do not match
 * the expected format, count, or type requirements.
 *
 * @author unvkn
 */
public class InvalidCommandArgumentException extends Exception {

    /**
     * Constructs a new InvalidCommandArgumentException with the specified detail message.
     *
     * @param message the detail message explaining the cause of the exception
     */
    public InvalidCommandArgumentException(String message) {
        super(message);
    }
}