package edu.kit.kastel.crownoffarmland.io.commands;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandArgumentException;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarm;
import edu.kit.kastel.crownoffarmland.io.ShowUnit;
import edu.kit.kastel.crownoffarmland.model.Coordinate;
import edu.kit.kastel.crownoffarmland.units.Unit;

public class SelectCommand extends Command {
    private static final String COMMAND_NAME = "select";
    private static final String COMMAND_REGEX = "select [a-g][1-7]";;

    public SelectCommand(CommandHandler commandHandler, CrownOfFarm crownOfFarm) {
        super(COMMAND_NAME, COMMAND_REGEX, commandHandler, crownOfFarm);
    }

    public void execute(String[] commandArgument) throws InvalidCommandArgumentException {
        Coordinate position = Coordinate.parse(commandArgument[0]);
        Unit unit = crownOfFarm.processSelectedField(position);
        crownOfFarm.printBoard();
        ShowUnit.printShowUnit(unit);
    }


}
