package edu.kit.kastel.crownOfFarmland;

import edu.kit.kastel.crownOfFarmland.commands.CommandHandler;
import edu.kit.kastel.crownOfFarmland.game.GameConfiguration;
import edu.kit.kastel.crownOfFarmland.model.ArgumentsHandler;
import edu.kit.kastel.crownOfFarmland.game.CrownOfFarm;

import java.util.HashMap;
import java.util.Map;

public final class Main {
    private Main() { }

    public static void main(String[] args) {
        Map<String, String> argumentData = ArgumentsHandler.parseArgsToMap(args);
        if (argumentData == null || argumentData.isEmpty()) {
            return;
        }

        GameConfiguration.createGame(argumentData);
        handler.handleUserInput();
    }
}
