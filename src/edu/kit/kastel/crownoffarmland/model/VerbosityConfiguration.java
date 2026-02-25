package edu.kit.kastel.crownoffarmland.model;

public enum VerbosityConfiguration {
    DEFAULT("all"),
    REDUCED("compact");

    private final String key;

    VerbosityConfiguration(String key) {
        this.key = key;
    }

    public String getKey() {
        return key;
    }

    public static VerbosityConfiguration SearchForString(String key) {
        for (VerbosityConfiguration argument : values()) {
            if (argument.getKey().equalsIgnoreCase(key)) {
                return argument;
            }
        }
        return null;
    }

}
