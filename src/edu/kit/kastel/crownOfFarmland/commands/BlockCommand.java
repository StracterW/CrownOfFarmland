package edu.kit.kastel.crownOfFarmland.commands;

import edu.kit.kastel.crownOfFarmland.model.CrownOfFarm;

public class BlockCommand extends Command {
    private static final String COMMAND_NAME = "block";

    public BlockCommand(CrownOfFarm crownOfFarm) {
        super(COMMAND_NAME, crownOfFarm);
    }
    public void execute() {

    }

}
