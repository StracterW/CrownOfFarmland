package edu.kit.kastel.crownoffarmland.commands;

import edu.kit.kastel.crownoffarmland.game.CrownOfFarm;
import edu.kit.kastel.crownoffarmland.model.ConfigArguments;

public class BoardCommand extends Command {

    public BoardCommand(CrownOfFarm crownOfFarm) {
        super(ConfigArguments.BOARD_ARGUMENT.getKey(), crownOfFarm);
    }
    public void execute() {
    }

    private void showBoard() {

    }
}
