package edu.kit.kastel.crownOfFarmland.commands;

import edu.kit.kastel.crownOfFarmland.model.CrownOfFarm;

public class SelectCommand extends Command {
    private static final String COMMAND_NAME = "select";

    public SelectCommand(CrownOfFarm crownOfFarm) {
        super(COMMAND_NAME, crownOfFarm);
    }
    public void execute() {

    }


}
