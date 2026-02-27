package edu.kit.kastel.crownoffarmland.io.commands;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandArgumentException;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarm;

public class BlockCommand extends Command {
    private static final String COMMAND_NAME = "block";
    private static final String COMMAND_REGEX = "find \\w+";

    public BlockCommand(CommandHandler commandHandler, CrownOfFarm crownOfFarm) {
        super(COMMAND_NAME, COMMAND_REGEX, commandHandler, crownOfFarm);
    }
    public void execute(String[] commandArguments) throws InvalidCommandArgumentException {

    }

}
