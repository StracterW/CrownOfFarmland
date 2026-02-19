package edu.kit.kastel.crownOfFarmland.model;

import edu.kit.kastel.crownOfFarmland.exceptions.InvalidCommandLineArgumentsException;

import java.util.HashMap;
import java.util.Map;

public class ArgumentsHandler {
    private static final String KEY_VALUE_SEPARATOR = "=";
    private static final String TOO_MANY_SEPARATORS_ERROR = "ERROR: too many separators";

    private static final String MISSING_ARGUMENT_ERROR = "ERROR: '%s' missing";
    private static final String UNKNOWN_ARGUMENT_ERROR = "ERROR: There are too many arguments";
    private static final String TOO_MANY_DECK_ARGUMENTS_ERROR = "ERROR: There are too many deck arguments";
    private static final String INVALID_ARGUMENT_ERROR = "ERROR: Invalid %s";

    private static final String RANDOMIZER_VALUE = "seed";
    private static final String BOARD_PATH = "board";
    private static final String DECK_PATH = "deck";
    private static final String DECK1_PATH = "deck1";
    private static final String DECK2_PATH = "deck2";
    private static final String UNITS_PATH = "units";
    private static final String VERBOSITY = "verbosity"; //TODO
    private static final String TEAM1_SYMBOLS = "team1";
    private static final String TEAM2_SYMBOLS = "team2";
    private static Map<String, String> data = new HashMap<>();


    private static final String PLAYER_STANDARDSYMBOL = "Player";
    private static final String ENEMY_STANDARDSYMBOL = "Enemy";
    private static final int MAXIMUM_UNITS = 80;
    private static final int NUMBER_UNITS_PER_DECK = 40;
    private static final int NUMBER_BOARD_ELEMENTS = 40;

    public static Map<String, String> parseArgsToMap(String[] args) {
        Map<String, String> argumentMap = new HashMap<>();

        for (String argument : args) {
            String[] assignment = argument.split(KEY_VALUE_SEPARATOR);
            if (assignment.length == 2) {
                argumentMap.put(assignment[0], assignment[1]);
            } else {
                System.out.println(TOO_MANY_SEPARATORS_ERROR);
                return null;
            }
        }
         return processArguments(argumentMap);
    }

    private static Map<String, String> processArguments(Map<String, String> argumentMap) {
        extractRequiredString(argumentMap, ConfigArguments.RANDOMIZER_VALUE.getKey());
        extractRequiredPath(argumentMap, BOARD_PATH);
        extractRequiredPath(argumentMap, UNITS_PATH);
        resolveDeckConfiguration(argumentMap);
        extractPlayerSymbolsOrDefault(argumentMap);
        extractRequiredString(argumentMap, VERBOSITY);

        if (argumentMap.isEmpty()) {
            return data;
        }
        System.out.println(UNKNOWN_ARGUMENT_ERROR);
        return null;
    }
    private static void extractRequiredString(Map<String, String> argumentMap, String key) {
        if (hasRequiredArgument(argumentMap, key)) {
            data.put(key, argumentMap.remove(key));
        }
    }
    private static void extractRequiredPath(Map<String, String> argumentMap, String path) {
        if (hasRequiredArgument(argumentMap, path)) {
            try {
                data.put(path, FileReader.checkPathValidity(argumentMap.remove(path)));
            } catch (InvalidCommandLineArgumentsException e) {
                System.out.println(e.getMessage());
            }
        }
    }
    private static void extractPlayerSymbolsOrDefault(Map<String, String> argumentMap) {
        if (argumentMap.containsKey(TEAM1_SYMBOLS)) {
            data.put(TEAM1_SYMBOLS, argumentMap.remove(TEAM1_SYMBOLS));
        } else {
            data.put(TEAM1_SYMBOLS, PLAYER_STANDARDSYMBOL);
        }
        if (argumentMap.containsKey(TEAM2_SYMBOLS)) {
            data.put(TEAM2_SYMBOLS, argumentMap.remove(TEAM2_SYMBOLS));
        } else {
            data.put(TEAM2_SYMBOLS, ENEMY_STANDARDSYMBOL);
        }
    }
    private static void resolveDeckConfiguration(Map<String, String> argumentMap) {
        boolean conatainsDeck = false;
        if (argumentMap.containsKey(DECK_PATH)) {
            try {
                data.put(DECK_PATH, FileReader.checkPathValidity(argumentMap.remove(DECK_PATH)));
                conatainsDeck = true;
            } catch (InvalidCommandLineArgumentsException e) {
                System.out.println(e.getMessage());
            }
        }
        if (conatainsDeck) {
            if (argumentMap.containsKey(DECK1_PATH) || argumentMap.containsKey(DECK2_PATH)) {
                System.out.println(TOO_MANY_DECK_ARGUMENTS_ERROR);
            }
            return;
        }
        if (argumentMap.containsKey(DECK1_PATH) || argumentMap.containsKey(DECK2_PATH)) {
            try {
                data.put(DECK1_PATH, FileReader.checkPathValidity(argumentMap.remove(DECK1_PATH)));
                data.put(DECK2_PATH, FileReader.checkPathValidity(argumentMap.remove(DECK2_PATH)));
                return;
            } catch (InvalidCommandLineArgumentsException e) {
                System.out.println(e.getMessage());
            }
        }
        System.out.println(MISSING_ARGUMENT_ERROR.formatted(DECK_PATH));
    }

    private static boolean hasRequiredArgument(Map<String, String> argumentMap, String argument) {
        if (!argumentMap.containsKey(argument)) {
            System.out.println(MISSING_ARGUMENT_ERROR.formatted(argument));
            return false;
        }
        return true;
    }

    private static boolean isSeedInteger(String seed) throws InvalidCommandLineArgumentsException {
        try {
            Integer.parseInt(seed);
            return true;
        } catch (NumberFormatException e) {
            throw new InvalidCommandLineArgumentsException(INVALID_ARGUMENT_ERROR.formatted(RANDOMIZER_VALUE));
        }
    }
}
