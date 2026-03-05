package edu.kit.kastel.crownoffarmland.io.commands;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandArgumentException;
import edu.kit.kastel.crownoffarmland.exceptions.InvalidGameArgumentException;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarm;
import edu.kit.kastel.crownoffarmland.io.ShowUnit;
import edu.kit.kastel.crownoffarmland.model.Coordinate;
import edu.kit.kastel.crownoffarmland.units.Unit;

public class BlockCommand extends Command {
    private static final String COMMAND_NAME = "block";
    private static final String COMMAND_REGEX = "block\\s*";
    private static final String BLOCK_FAILED = "ERROR: the block failed\n";
    private static final String INITIATE_BLOCK = "%s %s blocks!\n";

    public BlockCommand(CommandHandler commandHandler, CrownOfFarm crownOfFarm) {
        super(COMMAND_NAME, COMMAND_REGEX, commandHandler, crownOfFarm);
    }
    public void execute(String[] commandArguments) throws InvalidCommandArgumentException {
        try {
            Unit unit = crownOfFarm.setBlock();
            if (unit == null) {
                System.out.println(BLOCK_FAILED);
            } else {
                String position = Coordinate.toNotation(unit.getRow(), unit.getColumn());
                System.out.printf(INITIATE_BLOCK, unit.getName(), position);
            }
            crownOfFarm.printBoard();
            ShowUnit.printShowUnit(unit);
        } catch (InvalidGameArgumentException exception) {
            System.out.println(exception.getMessage());
        }
    }

}
