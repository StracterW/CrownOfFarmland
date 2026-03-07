package edu.kit.kastel.crownoffarmland.io.commands;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandArgumentException;
import edu.kit.kastel.crownoffarmland.exceptions.InvalidGameArgumentException;
import edu.kit.kastel.crownoffarmland.exceptions.InvalidMoveException;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarm;

public class PlaceCommand extends Command{
    private static final String COMMAND_NAME = "place";
    private static final String COMMAND_REGEX = "place(\\s+\\d)+";

    public PlaceCommand(CommandHandler commandHandler, CrownOfFarm crownOfFarm) {
        super(COMMAND_NAME, COMMAND_REGEX, commandHandler, crownOfFarm);
    }

    public void execute(String[] commandArgument) throws InvalidCommandArgumentException {

        try {
        crownOfFarm.placeCards(commandArgument);
        } catch (InvalidGameArgumentException | InvalidMoveException exception) {
            System.out.println(exception.getMessage());
        }
    }
}
