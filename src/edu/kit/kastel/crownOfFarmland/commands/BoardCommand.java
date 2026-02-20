package edu.kit.kastel.crownOfFarmland.commands;

import edu.kit.kastel.crownOfFarmland.game.BoardRenderer;
import edu.kit.kastel.crownOfFarmland.game.CrownOfFarm;
import edu.kit.kastel.crownOfFarmland.model.ConfigArguments;

public class BoardCommand extends Command {

    public BoardCommand(CrownOfFarm crownOfFarm) {
        super(ConfigArguments.BOARD_ARGUMENT.getKey(), crownOfFarm);
    }
    public void execute() {
    }

    private void showBoard() {

    }
}
