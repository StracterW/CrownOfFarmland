package edu.kit.kastel.crownoffarmland.commands;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandArgumentException;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarm;

public class SelectCommand extends Command {
    private static final String COMMAND_NAME = "select";
    private static final String COMMAND_REGEX = "select [a-g][1-7]";;


    private static final int UNICODE_ALPHABET_SHIFT = 'a' - 1;
    private static final int UNICODE_NUMBER_SHIFT = '0';

    public SelectCommand(CommandHandler commandHandler, CrownOfFarm crownOfFarm) {
        super(COMMAND_NAME, COMMAND_REGEX, commandHandler, crownOfFarm);
    }

    public void execute(String[] commandArgument) throws InvalidCommandArgumentException {
        int[] fieldCoordinates = new int[2];
        fieldCoordinates[0] = commandArgument[0].charAt(0) - UNICODE_ALPHABET_SHIFT;
        fieldCoordinates[1] = commandArgument[0].charAt(1) - UNICODE_NUMBER_SHIFT;
        crownOfFarm.setSelectedField(fieldCoordinates);

    }


}
