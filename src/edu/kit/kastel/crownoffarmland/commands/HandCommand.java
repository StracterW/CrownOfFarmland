package edu.kit.kastel.crownoffarmland.commands;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandArgumentException;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarm;

public class HandCommand extends Command{

    private static final String COMMAND_NAME = "hand";
    private static final String COMMAND_REGEX = "hand \\d+";;

    public HandCommand(CommandHandler commandHandler, CrownOfFarm crownOfFarm) {
        super(COMMAND_NAME, COMMAND_REGEX, commandHandler, crownOfFarm);
    }

    public void execute(String[] commandArgument) throws InvalidCommandArgumentException {

    }
}
