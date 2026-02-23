package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.commands.CommandHandler;
import edu.kit.kastel.crownoffarmland.model.ConfigArguments;

import java.util.Map;

public class GameConfiguration {
    public GameConfiguration() {

    }
    public static void createGame(Map<String, String> argumentMap) {
        Board board = new Board(argumentMap.get(ConfigArguments.BOARD_ARGUMENT.getKey()));
        int[] notSelected = {0,0};
        board.drawBoard(notSelected);
        CrownOfFarm crownOfFarm = new CrownOfFarm(board);
        CommandHandler handler = new CommandHandler(crownOfFarm);
        handler.handleUserInput();

    }
}
