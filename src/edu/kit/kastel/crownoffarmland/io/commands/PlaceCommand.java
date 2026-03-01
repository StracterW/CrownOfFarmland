package edu.kit.kastel.crownoffarmland.io.commands;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandArgumentException;
import edu.kit.kastel.crownoffarmland.exceptions.InvalidGameArgumentException;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarm;
import edu.kit.kastel.crownoffarmland.model.Coordinate;
import edu.kit.kastel.crownoffarmland.units.Unit;

import java.util.List;

public class PlaceCommand extends Command{
    private static final String COMMAND_NAME = "place";
    private static final String COMMAND_REGEX = "place(\\s+\\d)+";
    private static final int ARRAY_INDEX_SHIFT = 1;
    private static final String PLACE_CARD_FORMAT = "%s places %s on %s\n";

    public PlaceCommand(CommandHandler commandHandler, CrownOfFarm crownOfFarm) {
        super(COMMAND_NAME, COMMAND_REGEX, commandHandler, crownOfFarm);
    }

    public void execute(String[] commandArgument) throws InvalidCommandArgumentException {
        try {
            List<Unit> placedUnits = crownOfFarm.placeCard(commandArgument, ARRAY_INDEX_SHIFT);
            for (Unit unit : placedUnits) {
                String newPosition = Coordinate.toNotation(unit.getRow(), unit.getColumn());
                System.out.printf(PLACE_CARD_FORMAT, unit.getTeam().getName(), unit.getName(), newPosition);
            }
        }catch (InvalidGameArgumentException exception){
            System.out.println(exception.getMessage());
        }
    }
}
