package edu.kit.kastel.crownoffarmland.io.commands;


import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandArgumentException;
import edu.kit.kastel.crownoffarmland.exceptions.InvalidGameArgumentException;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarm;

public abstract class Command {
    private final String commandName;
    protected CrownOfFarm crownOfFarm;
    protected final CommandHandler commandHandler;

    private final String commandRegex;

    public String getCommandName() {
        return commandName;
    }
    protected Command(String commandName, String commandRegex, CommandHandler commandHandler, CrownOfFarm crownOfFarm) {
        this.commandName = commandName;
        this.crownOfFarm = crownOfFarm;
        this.commandRegex = commandRegex;
        this.commandHandler = commandHandler;

    }
    abstract void execute(String[] commandArguments) throws InvalidCommandArgumentException, InvalidGameArgumentException;

    public final String getCommandRegex() {
        return commandRegex;
    }


}
