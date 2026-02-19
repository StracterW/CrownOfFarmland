package edu.kit.kastel.crownOfFarmland.model;

public enum ConfigArguments {
    STARTVALUE_RANDOMIZER("seed"),
    BOARD_PATH("board"),
    UNITS_PATH("units"),
    DECK_PATH("deck"),
    DECK1_PATH("deck1"),
    DECK2_PATH("deck2"),
    TEAM1_SYMBOLS("team1"),
    TEAM2_SYMBOLS("team2"),
    VERBOSITY("verbosity");

    private final String key;

    ConfigArguments(String key) {
        this.key = key;
    }

    public String getKey() {
        return key;
    }

    // Hilfsmethode, um ein Enum aus einem String-Key zu finden
    public static ConfigArguments SearchForString(String key) {
        for (ConfigArguments argument : values()) {
            if (argument.getKey().equalsIgnoreCase(key)) {
                return argument;
            }
        }
        return null;
    }
}

