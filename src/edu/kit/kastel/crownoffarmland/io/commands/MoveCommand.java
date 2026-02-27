package edu.kit.kastel.crownoffarmland.io.commands;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandArgumentException;
import edu.kit.kastel.crownoffarmland.exceptions.InvalidGameArgumentException;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarm;
import edu.kit.kastel.crownoffarmland.game.MoveInformation;
import edu.kit.kastel.crownoffarmland.model.Coordinate;
import edu.kit.kastel.crownoffarmland.units.Unit;

public class MoveCommand extends Command{
    private static final String COMMAND_NAME = "move";
    private static final String COMMAND_REGEX = "move [a-g][1-7]";;

    public MoveCommand(CommandHandler commandHandler, CrownOfFarm crownOfFarm) {
        super(COMMAND_NAME, COMMAND_REGEX, commandHandler, crownOfFarm);
    }

    public void execute(String[] commandArgument) throws InvalidCommandArgumentException, InvalidGameArgumentException {
        Coordinate position = Coordinate.parse(commandArgument[0]);
        MoveInformation information = crownOfFarm.moveSelectedUnitTo(position.row(), position.column());
        printMoveEvent(information);
        Unit selectedUnit = information.selectedUnit();
        String startPosition = Coordinate.toNotation(selectedUnit.getRow(), selectedUnit.getColumn());
        //String targetPosition = Coordinate.toNotation(information.duelInformation().winnerUnit().getRowPosition(), information.duelInformation().winnerUnit().getColumnPosition());

    }
    private void printMoveEvent(MoveInformation information) {
        Unit selectedUnit = information.selectedUnit();
        String startPosition = Coordinate.toNotation(selectedUnit.getRow(), selectedUnit.getColumn());
        //String targetPosition = Coordinate.toNotation(information.duelInformation().winnerUnit().getRowPosition(), information.duelInformation().winnerUnit().getColumnPosition());

    }

}
