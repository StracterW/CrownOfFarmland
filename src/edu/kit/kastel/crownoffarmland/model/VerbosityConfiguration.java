package edu.kit.kastel.crownoffarmland.model;

/**
 * Defines the available verbosity levels for the game's output.
 * This configuration determines whether the game provides detailed (default)
 * or condensed (reduced) information during execution. It maps specific
 * string keys to predefined verbosity states.
 * * @author unvkn
 */
public enum VerbosityConfiguration {
    /**
     * The default output mode, typically providing comprehensive and detailed information.
     */
    DEFAULT("all"),

    /**
     * The reduced output mode, providing essential information in a compact format.
     */
    REDUCED("compact");

    private final String key;

    /**
     * Constructs a verbosity configuration with a specific identifier key.
     *
     * @param key the string identifier used to trigger this configuration
     */
    VerbosityConfiguration(String key) {
        this.key = key;
    }

    /**
     * Retrieves the string key associated with this verbosity configuration.
     *
     * @return the identification key as a string
     */
    public String getKey() {
        return key;
    }

    /**
     * Searches for a matching verbosity configuration based on a provided string key.
     * The search is performed case-insensitively. If no matching configuration
     * is found, the method returns null.
     *
     * @param key the string key to search for
     * @return the matching {@code VerbosityConfiguration}, or null if no match exists
     */
    public static VerbosityConfiguration searchForString(String key) {
        for (VerbosityConfiguration argument : values()) {
            if (argument.getKey().equalsIgnoreCase(key)) {
                return argument;
            }
        }
        return null;
    }

}