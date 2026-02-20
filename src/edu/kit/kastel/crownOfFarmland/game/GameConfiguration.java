package edu.kit.kastel.crownOfFarmland.game;

import edu.kit.kastel.crownOfFarmland.commands.CommandHandler;
import edu.kit.kastel.crownOfFarmland.model.ConfigArguments;

import java.util.Map;

public class GameConfiguration {
    public GameConfiguration() {

    }
    public static void createGame(Map<String, String> argumentMap) {
        Board board = new Board(argumentMap.get(ConfigArguments.BOARD_ARGUMENT.getKey()));
        board.drawBoard();
        CrownOfFarm crownOfFarm = new CrownOfFarm();
        CommandHandler handler = new CommandHandler(crownOfFarm);
        handler.handleUserInput();

    }
}
