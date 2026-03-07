package edu.kit.kastel.crownoffarmland.io.commands;


import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandArgumentException;
import edu.kit.kastel.crownoffarmland.exceptions.InvalidGameArgumentException;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarm;

public abstract class Command {
    private final String commandName;
    protected CrownOfFarm crownOfFarm;
    protected final CommandHandler commandHandler;
    private final String argumentRegex;

    public String getCommandName() {
        return commandName;
    }
    protected Command(String commandName, String argumentRegex, CommandHandler commandHandler, CrownOfFarm crownOfFarm) {
        this.commandName = commandName;
        this.argumentRegex = argumentRegex;
        this.crownOfFarm = crownOfFarm;
        this.commandHandler = commandHandler;

    }
    public boolean argumentsMatch(String argumentsJoin) {
        if (argumentRegex == null || argumentRegex.isEmpty()) {
            return argumentsJoin.isEmpty();
        }
        return argumentsJoin.matches(argumentRegex);
    }
    public abstract void execute(String[] commandArguments) throws InvalidCommandArgumentException, InvalidGameArgumentException;

    public final String getCommandRegex() {
        return argumentRegex;
    }


}
