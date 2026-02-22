package edu.kit.kastel.crownoffarmland.commands;


import edu.kit.kastel.crownoffarmland.game.CrownOfFarm;

public abstract class Command {
    private String commandName;
    protected CrownOfFarm crownOfFarm;

    public String getCommandName() {
        return commandName;
    }
    protected Command(String commandName, CrownOfFarm crownOfFarm) {
        this.commandName = commandName;
        this.crownOfFarm = crownOfFarm;
    }
    abstract void execute();


}
