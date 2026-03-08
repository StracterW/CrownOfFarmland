package edu.kit.kastel.crownoffarmland;

import edu.kit.kastel.crownoffarmland.model.GameConfiguration;

/**
 * Entry point of the application.
 *
 * @author unvkn
 */
public final class Main {
    /**
     * Prevents instantiation of the main class.
     */
    private Main() {
    }

    /**
     * Starts the game by creating the configuration from command line arguments.
     *
     * @param args the command line arguments used for game setup
     */
    public static void main(String[] args) {
        GameConfiguration.createGame(args);
    }
}
