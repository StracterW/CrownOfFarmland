package edu.kit.kastel.crownoffarmland.io.commands;

import edu.kit.kastel.crownoffarmland.game.CrownOfFarmLand;

/**
 * Command to terminate the game and exit the application.
 *
 * @author Programmieren Team
 * @author unvkn
 */
public class QuitCommand extends Command {
    private static final String COMMAND_NAME = "quit";

    /**
     * Creates a new quit command object.
     * * @param commandHandler The command handler responsible for the loop
     *
     * @param crownOfFarmLand the game instance
     */
    public QuitCommand(CommandHandler commandHandler, CrownOfFarmLand crownOfFarmLand) {
        super(COMMAND_NAME, COMMAND_NAME, commandHandler, crownOfFarmLand);
    }

    /**
     * Signals the command handler to stop execution.
     * * @param commandArguments ignored for this command
     */
    @Override
    public void execute(String[] commandArguments) {
        this.commandHandler.quit();
    }
}