package edu.kit.kastel.crownoffarmland.io.commands;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandArgumentException;
import edu.kit.kastel.crownoffarmland.exceptions.InvalidGameArgumentException;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarmLand;
import edu.kit.kastel.crownoffarmland.io.ShowUnit;
import edu.kit.kastel.crownoffarmland.units.Unit;

/**
 * Represents the "show" command.
 * Displays detailed information about the unit currently residing
 * on the selected board coordinate.
 *
 * @author unvkn
 */
public class ShowCommand extends Command {
    private static final String COMMAND_NAME = "show";
    private static final String COMMAND_REGEX = "show\\s*";

    /**
     * Constructs a new ShowCommand.
     * * @param commandHandler the handler managing command execution context
     *
     * @param crownOfFarmLand the game engine instance
     */
    public ShowCommand(CommandHandler commandHandler, CrownOfFarmLand crownOfFarmLand) {
        super(COMMAND_NAME, COMMAND_REGEX, commandHandler, crownOfFarmLand);
    }

    /**
     * Executes the show command. Fetches the unit from the selected field
     * and prints its details.
     * * @param commandArgument ignored for this command
     *
     * @throws InvalidCommandArgumentException if arguments are invalid
     */
    @Override
    public void execute(String[] commandArgument) throws InvalidCommandArgumentException {
        try {
            Unit unit = crownOfFarmLand.showSelectedField();
            ShowUnit.printShowUnit(unit);
        } catch (InvalidGameArgumentException exception) {
            System.out.println(exception.getMessage());
        }
    }
}