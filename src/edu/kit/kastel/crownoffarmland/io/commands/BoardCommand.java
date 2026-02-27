package edu.kit.kastel.crownoffarmland.io.commands;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandArgumentException;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarm;

public class BoardCommand extends Command {
    private static final String COMMAND_NAME = "board";
    private static final String COMMAND_REGEX = "board\\s*";

    public BoardCommand(CommandHandler commandHandler, CrownOfFarm crownOfFarm) {
        super(COMMAND_NAME, COMMAND_REGEX, commandHandler, crownOfFarm);
    }
    public void execute(String[] commandArguments) throws InvalidCommandArgumentException {
        crownOfFarm.printBoard();
    }
}
