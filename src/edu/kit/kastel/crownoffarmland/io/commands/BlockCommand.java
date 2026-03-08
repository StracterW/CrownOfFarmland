package edu.kit.kastel.crownoffarmland.io.commands;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandArgumentException;
import edu.kit.kastel.crownoffarmland.exceptions.InvalidGameArgumentException;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarmLand;

/**
 * Represents the "block" command, allowing a unit to enter a blocking state.
 * This state usually prevents enemy units from passing through or
 * provides defensive advantages.
 *
 * @author unvkn
 */
public class BlockCommand extends Command {
    private static final String COMMAND_NAME = "block";
    private static final String COMMAND_REGEX = "block\\s*";

    /**
     * Constructs a new BlockCommand.
     * * @param commandHandler the handler managing command execution
     *
     * @param crownOfFarmLand the game engine instance
     */
    public BlockCommand(CommandHandler commandHandler, CrownOfFarmLand crownOfFarmLand) {
        super(COMMAND_NAME, COMMAND_REGEX, commandHandler, crownOfFarmLand);
    }

    /**
     * Executes the block command. Attempts to set the currently selected unit
     * to a blocking state. If the action is invalid (e.g., no unit selected
     * or unit cannot block), the error message is printed to the console.
     * * @param commandArguments ignored for this command
     *
     * @throws InvalidCommandArgumentException if the execution fails due to argument issues
     */
    @Override
    public void execute(String[] commandArguments) throws InvalidCommandArgumentException {
        try {
            crownOfFarmLand.setBlock();
        } catch (InvalidGameArgumentException exception) {
            System.out.println(exception.getMessage());
        }
    }
}