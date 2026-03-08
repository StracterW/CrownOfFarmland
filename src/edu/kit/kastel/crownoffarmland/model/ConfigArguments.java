package edu.kit.kastel.crownoffarmland.model;

/**
 * Defines the keys used to identify specific game configuration parameters.
 * This enum maps human-readable constants to the string keys expected in
 * command-line arguments or configuration maps. It covers all aspects of
 * the game setup, including randomization, board layout, unit definitions,
 * deck compositions, and team names.
 * * @author unvkn
 */
public enum ConfigArguments {
    /**
     * The key for the random seed used to initialize the game's random number generator.
     */
    RANDOMIZER_ARGUMENT("seed"),

    /**
     * The key for the initial board state or layout string.
     */
    BOARD_ARGUMENT("board"),

    /**
     * The key for the list or definition of available units in the game.
     */
    UNITS_ARGUMENT("units"),

    /**
     * The key for a single deck configuration used by both teams.
     */
    DECK_ARGUMENT("deck"),

    /**
     * The key for the specific deck configuration of the first team.
     */
    DECK1_ARGUMENT("deck1"),

    /**
     * The key for the specific deck configuration of the second team.
     */
    DECK2_ARGUMENT("deck2"),

    /**
     * The key for the symbols or name associated with team one.
     */
    TEAM1_SYMBOLS("team1"),

    /**
     * The key for the symbols or name associated with team two.
     */
    TEAM2_SYMBOLS("team2"),

    /**
     * The key for the verbosity setting (e.g., "all" or "compact").
     */
    VERBOSITY_ARGUMENT("verbosity");

    private final String key;

    /**
     * Constructs a configuration argument with its associated string key.
     *
     * @param key the string identifier for the configuration parameter
     */
    ConfigArguments(String key) {
        this.key = key;
    }

    /**
     * Returns the string key of the configuration argument.
     *
     * @return the identification key as a string
     */
    public String getKey() {
        return key;
    }
}