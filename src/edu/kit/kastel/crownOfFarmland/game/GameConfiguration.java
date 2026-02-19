package edu.kit.kastel.crownOfFarmland.game;

import edu.kit.kastel.crownOfFarmland.commands.CommandHandler;

import java.util.Map;

public class GameConfiguration {
    public GameConfiguration() {

    }
    public static void createGame(Map<String, String> argumentMap) {
        Board board = new Board(argumentMap.get());
        CrownOfFarm crownOfFarm = new CrownOfFarm();
        CommandHandler handler = new CommandHandler(crownOfFarm);
    }
}
