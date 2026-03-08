package edu.kit.kastel.crownoffarmland.io.commands;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandArgumentException;
import edu.kit.kastel.crownoffarmland.exceptions.InvalidGameArgumentException;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarmLand;

/**
 * Represents the "flip" command in the game.
 * This command allows a player to flip the currently selected unit,
 * typically changing its orientation or state on the board.
 *
 * @author unvkn
 */
public class FlipCommand extends Command {
    private static final String COMMAND_NAME = "flip";
    private static final String COMMAND_REGEX = "flip\\s*";

    /**
     * Constructs a new FlipCommand.
     *
     * @param commandHandler the handler managing the command execution loop
     * @param crownOfFarmLand    the game instance
     */
    public FlipCommand(CommandHandler commandHandler, CrownOfFarmLand crownOfFarmLand) {
        super(COMMAND_NAME, COMMAND_REGEX, commandHandler, crownOfFarmLand);
    }

    /**
     * Executes the flip command. Attempts to flip the selected unit
     * through the game engine and prints an error message to the
     * standard error stream if the action is invalid.
     *
     * @param commandArgument ignored for this command
     * @throws InvalidCommandArgumentException if execution fails due to argument issues
     */
    @Override
    public void execute(String[] commandArgument) throws InvalidCommandArgumentException {
        try {
            crownOfFarmLand.flipUnit();
        } catch (InvalidGameArgumentException exception) {
            System.err.println(exception.getMessage());
        }
    }
}