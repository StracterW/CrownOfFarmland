package edu.kit.kastel.crownoffarmland.model;

/**
 * Represents a functional contract for executing a game command.
 * This interface is designed to be used with lambda expressions or method
 * references, allowing for a decoupled execution of command logic based
 * on an array of string arguments.
 * * @author unvkn
 */
@FunctionalInterface
interface CommandAction {
    /**
     * Executes the logic associated with a specific command.
     *
     * @param args the array of arguments provided for the command execution
     * @throws Exception if an error occurs during the execution of the command action
     */
    void execute(String[] args) throws Exception;
}