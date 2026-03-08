package edu.kit.kastel.crownoffarmland.io.commands;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandArgumentException;
import edu.kit.kastel.crownoffarmland.exceptions.InvalidGameArgumentException;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarmLand;
import edu.kit.kastel.crownoffarmland.game.StateInformation;
import edu.kit.kastel.crownoffarmland.io.Output;
import edu.kit.kastel.crownoffarmland.io.ShowUnit;
import edu.kit.kastel.crownoffarmland.units.Unit;

/**
 * Represents the "state" command.
 * Displays comprehensive game state information, including team health,
 * deck status, the current board layout, and details of the selected unit.
 *
 * @author unvkn
 */
public class StateCommand extends Command {
    private static final String COMMAND_NAME = "state";
    private static final String COMMAND_REGEX = "state\\s*";


    /**
     * Constructs a new StateCommand.
     * * @param commandHandler the handler managing command execution context
     *
     * @param crownOfFarmLand the game engine instance
     */
    public StateCommand(CommandHandler commandHandler, CrownOfFarmLand crownOfFarmLand) {
        super(COMMAND_NAME, COMMAND_REGEX, commandHandler, crownOfFarmLand);
    }

    /**
     * Executes the state command. Collects data from the engine and
     * prints the formatted output to the console.
     * * @param commandArgument ignored for this command
     *
     * @throws InvalidCommandArgumentException if arguments are invalid
     */
    @Override
    public void execute(String[] commandArgument) throws InvalidCommandArgumentException {
        try {
            StateInformation currentState = crownOfFarmLand.currentStateOfGame();
            Output.printStateOfTeam(currentState);
            crownOfFarmLand.printBoard();
            Unit unit = crownOfFarmLand.showSelectedField();
            ShowUnit.printShowUnit(unit);
        } catch (InvalidGameArgumentException exception) {
            // Error handling intentionally silent or logged elsewhere
        }
    }

}