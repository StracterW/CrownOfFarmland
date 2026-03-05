package edu.kit.kastel.crownoffarmland.io.commands;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandArgumentException;
import edu.kit.kastel.crownoffarmland.exceptions.InvalidGameArgumentException;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarm;

public class FlipCommand extends Command{
    private static final String COMMAND_NAME = "flip";
    private static final String COMMAND_REGEX = "flip\\s*";

    public FlipCommand(CommandHandler commandHandler, CrownOfFarm crownOfFarm) {
        super(COMMAND_NAME, COMMAND_REGEX, commandHandler, crownOfFarm);
    }

    public void execute(String[] commandArgument) throws InvalidCommandArgumentException {
        try {
            crownOfFarm.flipUnit();
        } catch (InvalidGameArgumentException exception) {
            System.err.println(exception.getMessage());
        }
    }
}
