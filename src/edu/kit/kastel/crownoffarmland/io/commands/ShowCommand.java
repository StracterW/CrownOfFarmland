package edu.kit.kastel.crownoffarmland.io.commands;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandArgumentException;
import edu.kit.kastel.crownoffarmland.exceptions.InvalidGameArgumentException;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarm;
import edu.kit.kastel.crownoffarmland.io.ShowUnit;
import edu.kit.kastel.crownoffarmland.units.Unit;

public class ShowCommand extends Command {
    private static final String COMMAND_NAME = "show";
    private static final String COMMAND_REGEX = "show\\s*";


    public ShowCommand(CommandHandler commandHandler, CrownOfFarm crownOfFarm) {
        super(COMMAND_NAME, COMMAND_REGEX, commandHandler, crownOfFarm);
    }

    public void execute(String[] commandArgument) throws InvalidCommandArgumentException {
        try {
            Unit unit = crownOfFarm.showSelectedField();
            ShowUnit.printShowUnit(unit);
        } catch (InvalidGameArgumentException exception){
            System.out.println(exception.getMessage());
        }
    }
}