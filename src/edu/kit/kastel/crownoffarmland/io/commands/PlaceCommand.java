package edu.kit.kastel.crownoffarmland.io.commands;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandArgumentException;
import edu.kit.kastel.crownoffarmland.exceptions.InvalidGameArgumentException;
import edu.kit.kastel.crownoffarmland.exceptions.InvalidMoveException;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarmLand;

/**
 * Command to place cards from the player's hand onto the board.
 * It accepts a variable number of unit indices to be placed according
 * to game rules.
 *
 * @author unvkn
 */
public class PlaceCommand extends Command {
    private static final String COMMAND_NAME = "place";
    private static final String COMMAND_REGEX = "place(\\s+\\d)+";

    /**
     * Constructs a new PlaceCommand.
     * * @param commandHandler the handler managing the command loop
     *
     * @param crownOfFarmLand the game instance
     */
    public PlaceCommand(CommandHandler commandHandler, CrownOfFarmLand crownOfFarmLand) {
        super(COMMAND_NAME, COMMAND_REGEX, commandHandler, crownOfFarmLand);
    }

    /**
     * Executes the placement of cards. Catches exceptions related to
     * invalid moves or game rules and prints their messages.
     * * @param commandArgument array of strings representing indices of cards to place
     *
     * @throws InvalidCommandArgumentException if the input format is fundamentally wrong
     */
    public void execute(String[] commandArgument) throws InvalidCommandArgumentException {
        Integer[] commandValues = new Integer[commandArgument.length];
        for (int i = 0; i < commandArgument.length; i++) {
            commandValues[i] = Integer.parseInt(commandArgument[i]);
        }
        try {
            crownOfFarmLand.placeCards(commandValues);
        } catch (InvalidGameArgumentException | InvalidMoveException exception) {
            System.out.println(exception.getMessage());
        }
    }
}