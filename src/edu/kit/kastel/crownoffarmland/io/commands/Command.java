package edu.kit.kastel.crownoffarmland.io.commands;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandArgumentException;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarmLand;

/**
 * The Command class serves as an abstract base for all executable user actions.
 * It stores the necessary context (game engine and handler) and the regex
 * pattern required to validate the input.
 *
 * @author unvkn
 */
public abstract class Command {
    private final String commandName;
    protected CrownOfFarmLand crownOfFarmLand;
    protected final CommandHandler commandHandler;
    private final String commandRegex;

    /**
     * Returns the unique name of the command.
     *
     * @return the command name
     */
    public String getCommandName() {
        return commandName;
    }

    /**
     * Initializes the command with its identifying name, regex pattern,
     * and the shared game context.
     *
     * @param commandName    the unique identifier for the command
     * @param commandRegex   the regular expression used to match user input
     * @param commandHandler the handler managing the application flow
     * @param crownOfFarmLand    the game logic controller
     */
    protected Command(String commandName, String commandRegex, CommandHandler commandHandler, CrownOfFarmLand crownOfFarmLand) {
        this.commandName = commandName;
        this.crownOfFarmLand = crownOfFarmLand;
        this.commandRegex = commandRegex;
        this.commandHandler = commandHandler;
    }

    /**
     * Executes the specific logic associated with the command.
     *
     * @param commandArguments the arguments extracted from the user input (excluding the command name)
     * @throws InvalidCommandArgumentException if the arguments do not meet the command's requirements
     */
    public abstract void execute(String[] commandArguments) throws InvalidCommandArgumentException;

    /**
     * Returns the regular expression pattern used to recognize this command.
     *
     * @return the regex string
     */
    public final String getCommandRegex() {
        return commandRegex;
    }
}