package edu.kit.kastel.crownoffarmland.io.commands;

import edu.kit.kastel.crownoffarmland.game.CrownOfFarm;


/**
 * @Programmieren Team
 */
public class QuitCommand extends Command{
    private static final String COMMAND_NAME = "quit";

    /**
     * Creates a new quit command object.
     * @param commandHandler The command handler
     * @param crownOfFarm the game
     */
    public QuitCommand(CommandHandler commandHandler, CrownOfFarm crownOfFarm) {
        super(COMMAND_NAME, COMMAND_NAME, commandHandler, crownOfFarm);
    }

    @Override
    public void execute(String[] commandArguments) {
        this.commandHandler.quit();
    }

}
