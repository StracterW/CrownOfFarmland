package edu.kit.kastel.crownoffarmland.model;

public enum ConfigArguments {
    RANDOMIZER_ARGUMENT("seed"),
    BOARD_ARGUMENT("board"),
    UNITS_ARGUMENT("units"),
    DECK_ARGUMENT("deck"),
    DECK1_ARGUMENT("deck1"),
    DECK2_ARGUMENT("deck2"),
    TEAM1_SYMBOLS("team1"),
    TEAM2_SYMBOLS("team2"),
    VERBOSITY_ARGUMENT("verbosity");

    private final String key;

    ConfigArguments(String key) {
        this.key = key;
    }

    public String getKey() {
        return key;
    }

    public static ConfigArguments SearchForString(String key) {
        for (ConfigArguments argument : values()) {
            if (argument.getKey().equalsIgnoreCase(key)) {
                return argument;
            }
        }
        return null;
    }
}

