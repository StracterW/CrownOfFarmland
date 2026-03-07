package edu.kit.kastel.crownoffarmland.io.commands;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidGameArgumentException;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarm;

public class YieldCommand extends Command{
    private static final String COMMAND_NAME = "yield";
    private static final String COMMAND_REGEX = "yield( [1-5])?\\s*";


    public YieldCommand(CommandHandler commandHandler, CrownOfFarm crownOfFarm) {
        super(COMMAND_NAME, COMMAND_REGEX, commandHandler, crownOfFarm);
    }

    public void execute(String[] commandArgument) {
        try {
            Integer index = (commandArgument.length > 0) ? Integer.parseInt(commandArgument[0]) : null;
            crownOfFarm.yield(index);
        } catch (InvalidGameArgumentException exception) {
            System.out.println(exception.getMessage());
        }

    }
}
