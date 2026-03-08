package edu.kit.kastel.crownoffarmland.io.commands;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidGameArgumentException;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarmLand;

/**
 * Represents the "yield" command in the game.
 * This command allows a player to yield a card from their hand,
 * optionally specifying an index.
 *
 * @author unvkn
 */
public class YieldCommand extends Command {
    private static final String COMMAND_NAME = "yield";
    private static final String COMMAND_REGEX = "yield( [1-5])?\\s*";

    /**
     * Constructs a new YieldCommand.
     * * @param commandHandler the handler managing command execution context
     *
     * @param crownOfFarmLand the game engine instance
     */
    public YieldCommand(CommandHandler commandHandler, CrownOfFarmLand crownOfFarmLand) {
        super(COMMAND_NAME, COMMAND_REGEX, commandHandler, crownOfFarmLand);
    }

    /**
     * Executes the yield logic. Parses the optional index argument and
     * delegates to the game engine.
     * * @param commandArgument array containing the optional yield index
     */
    @Override
    public void execute(String[] commandArgument) {
        try {
            Integer index = (commandArgument.length > 0) ? Integer.parseInt(commandArgument[0]) : null;
            crownOfFarmLand.yield(index);
        } catch (InvalidGameArgumentException exception) {
            System.out.println(exception.getMessage());
        }
    }
}