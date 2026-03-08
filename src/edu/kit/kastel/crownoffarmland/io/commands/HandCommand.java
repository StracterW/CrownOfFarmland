package edu.kit.kastel.crownoffarmland.io.commands;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandArgumentException;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarmLand;
import edu.kit.kastel.crownoffarmland.io.Output;
import edu.kit.kastel.crownoffarmland.units.UnitInformation;

import java.util.List;

/**
 * Command to display the current cards held in the player's hand.
 * It retrieves unit information from the game engine and passes it
 * to the output formatter.
 *
 * @author unvkn
 */
public class HandCommand extends Command {

    private static final String COMMAND_NAME = "hand";
    private static final String COMMAND_REGEX = "hand\\s*";

    /**
     * Constructs a new HandCommand.
     * * @param commandHandler the handler managing the command execution loop
     *
     * @param crownOfFarmLand the game instance
     */
    public HandCommand(CommandHandler commandHandler, CrownOfFarmLand crownOfFarmLand) {
        super(COMMAND_NAME, COMMAND_REGEX, commandHandler, crownOfFarmLand);
    }

    /**
     * Executes the hand command. Retrieves the list of units in hand
     * and prints them using the Output utility.
     * * @param commandArgument ignored for this command
     *
     * @throws InvalidCommandArgumentException if execution fails due to argument issues
     */
    public void execute(String[] commandArgument) throws InvalidCommandArgumentException {
        List<UnitInformation> handInformation = crownOfFarmLand.getHand();
        Output.printHand(handInformation);
    }
}