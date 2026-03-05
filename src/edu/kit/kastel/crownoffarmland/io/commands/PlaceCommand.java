package edu.kit.kastel.crownoffarmland.io.commands;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandArgumentException;
import edu.kit.kastel.crownoffarmland.exceptions.InvalidGameArgumentException;
import edu.kit.kastel.crownoffarmland.exceptions.InvalidMoveException;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarm;
import edu.kit.kastel.crownoffarmland.game.PlaceInformation;
import edu.kit.kastel.crownoffarmland.io.PrintPlaceEvent;
import edu.kit.kastel.crownoffarmland.io.ShowUnit;
import edu.kit.kastel.crownoffarmland.model.Coordinate;
import edu.kit.kastel.crownoffarmland.units.Unit;

import java.util.List;

public class PlaceCommand extends Command{
    private static final String COMMAND_NAME = "place";
    private static final String COMMAND_REGEX = "place(\\s+\\d)+";

    public PlaceCommand(CommandHandler commandHandler, CrownOfFarm crownOfFarm) {
        super(COMMAND_NAME, COMMAND_REGEX, commandHandler, crownOfFarm);
    }

    public void execute(String[] commandArgument) throws InvalidCommandArgumentException {

        try {
            PlaceInformation information = crownOfFarm.placeCards(commandArgument);
            PrintPlaceEvent printPlaceEvent = new PrintPlaceEvent(information);
            printPlaceEvent.printPlacedUnits();
            crownOfFarm.printBoard();
            ShowUnit.printShowUnit(crownOfFarm.showSelectedField());

        } catch (InvalidGameArgumentException | InvalidMoveException exception) {
            System.out.println(exception.getMessage());
        }
    }
}
