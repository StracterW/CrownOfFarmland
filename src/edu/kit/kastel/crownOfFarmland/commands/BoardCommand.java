package edu.kit.kastel.crownOfFarmland.commands;

import edu.kit.kastel.crownOfFarmland.model.CrownOfFarm;

public class BoardCommand extends Command {
    private static final String COMMAND_NAME = "board";

    public BoardCommand(CrownOfFarm crownOfFarm) {
        super(COMMAND_NAME, crownOfFarm);
    }
    public void execute() {

    }

    private void showBoard() {

    }
}
