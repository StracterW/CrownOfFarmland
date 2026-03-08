package edu.kit.kastel.crownoffarmland.io.commands;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandArgumentException;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarmLand;
import edu.kit.kastel.crownoffarmland.io.ShowUnit;
import edu.kit.kastel.crownoffarmland.model.Coordinate;
import edu.kit.kastel.crownoffarmland.units.Unit;

/**
 * Command to select a specific field on the game board.
 * This command parses a coordinate (e.g., 'a1') and updates the game state
 * to reflect the newly selected position.
 *
 * @author unvkn
 */
public class SelectCommand extends Command {
    private static final String COMMAND_NAME = "select";
    private static final String COMMAND_REGEX = "select [a-g][1-7]";

    /**
     * Constructs a new SelectCommand.
     * * @param commandHandler the handler managing the command loop
     *
     * @param crownOfFarmLand the game instance to be modified
     */
    public SelectCommand(CommandHandler commandHandler, CrownOfFarmLand crownOfFarmLand) {
        super(COMMAND_NAME, COMMAND_REGEX, commandHandler, crownOfFarmLand);
    }

    /**
     * Executes the selection logic by parsing the coordinate and
     * requesting the game engine to process the field.
     * * @param commandArgument the array containing the coordinate string
     *
     * @throws InvalidCommandArgumentException if parsing the coordinate fails
     */
    public void execute(String[] commandArgument) throws InvalidCommandArgumentException {
        Coordinate position = Coordinate.parse(commandArgument[0]);
        Unit unit = crownOfFarmLand.processSelectedField(position);
        crownOfFarmLand.printBoard();
        ShowUnit.printShowUnit(unit);
    }
}