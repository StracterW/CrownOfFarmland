package edu.kit.kastel.crownoffarmland.io.commands;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandArgumentException;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarm;
import edu.kit.kastel.crownoffarmland.model.Coordinate;

public class SelectCommand extends Command {
    private static final String COMMAND_NAME = "select";
    private static final String COMMAND_REGEX = "select [a-g][1-7]";;


    private static final int UNICODE_ALPHABET_SHIFT = 'a' - 1;
    private static final int UNICODE_NUMBER_SHIFT = '0';

    public SelectCommand(CommandHandler commandHandler, CrownOfFarm crownOfFarm) {
        super(COMMAND_NAME, COMMAND_REGEX, commandHandler, crownOfFarm);
    }

    public void execute(String[] commandArgument) throws InvalidCommandArgumentException {
        Coordinate position = Coordinate.parse(commandArgument);
        crownOfFarm.setSelectedField(position.row(), position.column());

    }


}
