package edu.kit.kastel.crownoffarmland;

import edu.kit.kastel.crownoffarmland.game.GameConfiguration;
import edu.kit.kastel.crownoffarmland.model.ArgumentsHandler;

import java.util.Map;

public final class Main {
    private Main() { }

    public static void main(String[] args) {
        Map<String, String> argumentData = ArgumentsHandler.parseArgsToMap(args);
        if (argumentData == null || argumentData.isEmpty()) {
            return;
        }

        GameConfiguration.createGame(argumentData);
    }
}
