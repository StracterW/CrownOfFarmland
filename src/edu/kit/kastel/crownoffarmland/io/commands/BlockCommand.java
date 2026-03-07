package edu.kit.kastel.crownoffarmland.io.commands;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandArgumentException;
import edu.kit.kastel.crownoffarmland.exceptions.InvalidGameArgumentException;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarm;

public class BlockCommand extends Command {
    private static final String COMMAND_NAME = "block";
    private static final String COMMAND_REGEX = "block\\s*";


    public BlockCommand(CommandHandler commandHandler, CrownOfFarm crownOfFarm) {
        super(COMMAND_NAME, COMMAND_REGEX, commandHandler, crownOfFarm);
    }
    public void execute(String[] commandArguments) throws InvalidCommandArgumentException {
        try {
            crownOfFarm.setBlock();
        } catch (InvalidGameArgumentException exception) {
            System.out.println(exception.getMessage());
        }
    }

}
