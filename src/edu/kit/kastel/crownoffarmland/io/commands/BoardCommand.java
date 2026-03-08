package edu.kit.kastel.crownoffarmland.io.commands;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandArgumentException;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarmLand;

/**
 * Represents the "board" command, which triggers the visual output of the current
 * game board state.
 *
 * @author unvkn
 */
public class BoardCommand extends Command {
    private static final String COMMAND_NAME = "board";
    private static final String COMMAND_REGEX = "board\\s*";

    /**
     * Constructs a new BoardCommand.
     * * @param commandHandler the handler managing command execution
     *
     * @param crownOfFarmLand the game engine instance
     */
    public BoardCommand(CommandHandler commandHandler, CrownOfFarmLand crownOfFarmLand) {
        super(COMMAND_NAME, COMMAND_REGEX, commandHandler, crownOfFarmLand);
    }

    /**
     * Executes the board command by requesting the game engine to print
     * the current board layout to the console.
     * * @param commandArguments ignored for this command
     *
     * @throws InvalidCommandArgumentException if the execution fails due to argument issues
     */
    @Override
    public void execute(String[] commandArguments) throws InvalidCommandArgumentException {
        crownOfFarmLand.printBoard();
    }
}