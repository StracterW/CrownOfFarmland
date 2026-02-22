package edu.kit.kastel.crownoffarmland.model;

public enum ConfigArguments {
    RANDOMIZER_VALUE("seed"),
    BOARD_ARGUMENT("board"),
    UNITS_ARGUMENT("units"),
    DECK_ARGUMENT("deck"),
    DECK1_ARGUMENT("deck1"),
    DECK2_ARGUMENT("deck2"),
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

