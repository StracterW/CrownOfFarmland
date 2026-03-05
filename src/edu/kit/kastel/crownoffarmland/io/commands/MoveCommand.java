package edu.kit.kastel.crownoffarmland.io.commands;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandArgumentException;
import edu.kit.kastel.crownoffarmland.exceptions.InvalidGameArgumentException;
import edu.kit.kastel.crownoffarmland.exceptions.InvalidMoveException;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarm;
import edu.kit.kastel.crownoffarmland.game.MoveInformation;
import edu.kit.kastel.crownoffarmland.io.PrintMoveEvent;
import edu.kit.kastel.crownoffarmland.io.ShowUnit;
import edu.kit.kastel.crownoffarmland.model.Coordinate;

public class MoveCommand extends Command{
    private static final String COMMAND_NAME = "move";
    private static final String COMMAND_REGEX = "move [a-g][1-7]";


    public MoveCommand(CommandHandler commandHandler, CrownOfFarm crownOfFarm) {
        super(COMMAND_NAME, COMMAND_REGEX, commandHandler, crownOfFarm);
    }

    public void execute(String[] commandArgument) throws InvalidCommandArgumentException, InvalidGameArgumentException {
        Coordinate position = Coordinate.parse(commandArgument[0]);
        try {
            MoveInformation information = crownOfFarm.moveSelectedUnitTo(position.row(), position.column());
            PrintMoveEvent.printMoveEvent(information);
            crownOfFarm.printBoard();
            ShowUnit.printShowUnit(crownOfFarm.getSelectedUnit());
        } catch (InvalidMoveException exception) {
            System.out.println(exception.getMessage());
        }

    }

}
