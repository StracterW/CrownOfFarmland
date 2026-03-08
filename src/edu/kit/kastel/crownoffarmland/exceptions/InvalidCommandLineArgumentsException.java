package edu.kit.kastel.crownoffarmland.exceptions;

/**
 * Checked exception thrown when the arguments passed during the application
 * startup (via the command line) are malformed or missing required information.
 *
 * @author unvkn
 */
public class InvalidCommandLineArgumentsException extends Exception {
    /**
     * Constructs a new InvalidCommandLineArgumentsException with the specified detail message.
     * * @param message the detail message describing the startup argument error
     */
    public InvalidCommandLineArgumentsException(String message) {
        super(message);
    }
}