package edu.kit.kastel.crownoffarmland.model;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandLineArgumentsException;

import java.util.HashMap;
import java.util.Map;

public class ArgumentsHandler {
    private static final String KEY_VALUE_SEPARATOR = "=";
    private static final String TOO_MANY_SEPARATORS_ERROR = "ERROR: too many separators";

    private static final String MISSING_ARGUMENT_ERROR = "ERROR: '%s' missing";
    private static final String UNKNOWN_ARGUMENT_ERROR = "ERROR: There are too many arguments";
    private static final String TOO_MANY_DECK__ARGUMENTS_ERROR = "ERROR: There are too many deck arguments";
    private static final String INVALID_ARGUMENT_ERROR = "ERROR: Invalid %s";

    private static Map<String, String> data = new HashMap<>();


    private static final String PLAYER_STANDARDSYMBOL = "Player";
    private static final String ENEMY_STANDARDSYMBOL = "Enemy";
    private static final String DECK_STANDARDSYMBOL = "++++++++-|+############=N####";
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
        extractBoardPath(argumentMap, ConfigArguments.BOARD_ARGUMENT.getKey());
        extractRequiredPath(argumentMap, ConfigArguments.UNITS_ARGUMENT.getKey());
        resolveDeckConfiguration(argumentMap);
        extractPlayerSymbolsOrDefault(argumentMap);
        extractRequiredString(argumentMap, ConfigArguments.VERBOSITY.getKey());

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
    private static void extractBoardPath(Map<String, String> argumentMap, String path) {
        if (argumentMap.containsKey(path)) {
            try {
                data.put(path, FileReader.checkPathValidity(argumentMap.remove(path)));
            } catch (InvalidCommandLineArgumentsException e) {
                System.out.println(e.getMessage());
            }
        } else {
            data.put(path, DECK_STANDARDSYMBOL);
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
        String playerSymbols = argumentMap.remove(ConfigArguments.TEAM1_SYMBOLS.getKey());
        data.put(ConfigArguments.TEAM1_SYMBOLS.getKey(), (playerSymbols != null) ? playerSymbols : PLAYER_STANDARDSYMBOL);

        String enemySymbols = argumentMap.remove(ConfigArguments.TEAM2_SYMBOLS.getKey());
        data.put(ConfigArguments.TEAM2_SYMBOLS.getKey(), (enemySymbols != null) ? enemySymbols : ENEMY_STANDARDSYMBOL);
    }
    private static void resolveDeckConfiguration(Map<String, String> argumentMap) {
        boolean conatainsDeck = false;
        String deck1Key = ConfigArguments.DECK1_ARGUMENT.getKey();
        String deck2Key = ConfigArguments.DECK2_ARGUMENT.getKey();
        String deckKey = ConfigArguments.DECK_ARGUMENT.getKey();
        if (argumentMap.containsKey(ConfigArguments.DECK_ARGUMENT.getKey())) {
            try {
                data.put(deckKey, FileReader.checkPathValidity(argumentMap.remove(deckKey)));
                conatainsDeck = true;
            } catch (InvalidCommandLineArgumentsException e) {
                System.out.println(e.getMessage());
            }
        }
        if (conatainsDeck) {
            if (argumentMap.containsKey(deck1Key) || argumentMap.containsKey(deck2Key)) {
                System.out.println(TOO_MANY_DECK__ARGUMENTS_ERROR);
            }
            return;
        }
        if (argumentMap.containsKey(deck1Key) || argumentMap.containsKey(deck2Key)) {
            try {
                data.put(deck1Key, FileReader.checkPathValidity(argumentMap.remove(deck1Key)));
                data.put(deck2Key, FileReader.checkPathValidity(argumentMap.remove(deck2Key)));
                return;
            } catch (InvalidCommandLineArgumentsException e) {
                System.out.println(e.getMessage());
            }
        }
        System.out.println(MISSING_ARGUMENT_ERROR.formatted(deckKey));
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
            throw new InvalidCommandLineArgumentsException(INVALID_ARGUMENT_ERROR.formatted(ConfigArguments.RANDOMIZER_VALUE));
        }
    }
}
