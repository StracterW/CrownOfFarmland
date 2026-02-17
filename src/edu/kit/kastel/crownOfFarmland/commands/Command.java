package edu.kit.kastel.crownOfFarmland.commands;


import edu.kit.kastel.crownOfFarmland.model.CrownOfFarm;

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
