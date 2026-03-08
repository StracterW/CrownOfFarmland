package edu.kit.kastel.crownoffarmland.io.commands;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandArgumentException;
import edu.kit.kastel.crownoffarmland.exceptions.InvalidGameArgumentException;
import edu.kit.kastel.crownoffarmland.exceptions.InvalidMoveException;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarmLand;
import edu.kit.kastel.crownoffarmland.model.Coordinate;

/**
 * Command to move a currently selected unit to a new target coordinate.
 * This command parses the target position and delegates the movement logic
 * to the game engine.
 *
 * @author unvkn
 */
public class MoveCommand extends Command {
    private static final String COMMAND_NAME = "move";
    private static final String COMMAND_REGEX = "move [a-g][1-7]";

    /**
     * Constructs a new MoveCommand.
     * * @param commandHandler the handler managing the command execution loop
     *
     * @param crownOfFarmLand the game instance
     */
    public MoveCommand(CommandHandler commandHandler, CrownOfFarmLand crownOfFarmLand) {
        super(COMMAND_NAME, COMMAND_REGEX, commandHandler, crownOfFarmLand);
    }

    /**
     * Executes the move logic by parsing the target coordinate and
     * attempting to move the selected unit.
     * * @param commandArgument array containing the target coordinate string
     *
     * @throws InvalidCommandArgumentException if coordinate parsing fails
     */
    public void execute(String[] commandArgument) throws InvalidCommandArgumentException {
        Coordinate position = Coordinate.parse(commandArgument[0]);
        try {
            crownOfFarmLand.moveSelectedUnitTo(position);
        } catch (InvalidMoveException | InvalidGameArgumentException exception) {
            System.out.println(exception.getMessage());
        }
    }
}