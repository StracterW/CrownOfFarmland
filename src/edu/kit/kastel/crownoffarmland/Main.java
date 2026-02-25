package edu.kit.kastel.crownoffarmland;

import edu.kit.kastel.crownoffarmland.model.GameConfiguration;
import edu.kit.kastel.crownoffarmland.model.ArgumentsHandler;

import java.util.Map;

public final class Main {
    private Main() { }

    public static void main(String[] args) {
        GameConfiguration.createGame(args);
    }
}
