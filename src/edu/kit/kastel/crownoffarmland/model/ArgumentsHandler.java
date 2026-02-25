package edu.kit.kastel.crownoffarmland.model;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandArgumentException;
import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandLineArgumentsException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ArgumentsHandler {
    private static final String UNIT_SEPARATOR = ";";
    private static final String KEY_VALUE_SEPARATOR = "=";
    private static final String TOO_MANY_SEPARATORS_ERROR = "ERROR: too many separators\n";

    private static final String MISSING_ARGUMENT_ERROR = "ERROR: '%s' missing\n";
    private static final String UNKNOWN_ARGUMENT_ERROR = "ERROR: There are too many arguments\n";
    private static final String TOO_MANY_DECK_ARGUMENTS_ERROR = "ERROR: There are too many deck arguments\n";
    private static final String INVALID_ARGUMENT_ERROR = "ERROR: Invalid %s \n";
    private static final String INVALID_NUMBER_OF_ELEMENTS_ERROR = "ERROR: %s has %d elements, %d are allowed \n";
    private static final String INVALID_CONTENT_ERROR = "ERROR: the content of %s is invalid \n";

    private static Map<String, String> data = new HashMap<>();


    private static boolean isDeckUsed = false;
    private static final String PLAYER_STANDARDSYMBOL = "Player";
    private static final String ENEMY_STANDARDSYMBOL = "Enemy";
    private static final String BOARD_STANDARDSYMBOL = "++++++++-|+############=N####";
    private static final int MAXIMUM_UNITS = 80;
    private static final int UNIT_ARGUMENT_LENGTH = 4;
    private static final int UNIT_ARGUMENT_DEFENSE_INDEX= 2;
    private static final int UNIT_ARGUMENT_ATTACK_INDEX = 3;
    private static final int NUMBER_UNITS_PER_DECK = 40;
    private static final int NUMBER_BOARD_SYMBOLS = 29;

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
        if (isInArguments(argumentMap)) {

            return processArguments(argumentMap);
        }
        return null;
    }
    private static boolean isInArguments(Map <String, String> argumentMap) {
        if (!isKeyInArguments(argumentMap, ConfigArguments.RANDOMIZER_VALUE.getKey())) {
            System.out.printf(MISSING_ARGUMENT_ERROR, ConfigArguments.RANDOMIZER_VALUE.getKey());
            return false;
        }
        if (!isKeyInArguments(argumentMap, ConfigArguments.UNITS_ARGUMENT.getKey())) {
            System.out.printf(MISSING_ARGUMENT_ERROR, ConfigArguments.UNITS_ARGUMENT.getKey());
            return false;
        }

        boolean containsDeck = isKeyInArguments(argumentMap, ConfigArguments.DECK_ARGUMENT.getKey());
        boolean containsDeck1 = isKeyInArguments(argumentMap, ConfigArguments.DECK1_ARGUMENT.getKey());
        boolean containsDeck2 = isKeyInArguments(argumentMap, ConfigArguments.DECK2_ARGUMENT.getKey());
        if (containsDeck) {
            if (containsDeck1 || containsDeck2) {
                System.out.println(TOO_MANY_DECK_ARGUMENTS_ERROR);
                return false;
            }
            isDeckUsed = true;

        } else if (!(containsDeck1 && containsDeck2)) {
            System.out.printf(MISSING_ARGUMENT_ERROR, ConfigArguments.DECK_ARGUMENT.getKey());
            return false;
        }
        return true;
    }


    private static Map<String, String> processArguments(Map<String, String> argumentMap) {

        try {
            if (!isStringInteger(argumentMap.get(ConfigArguments.RANDOMIZER_VALUE.getKey()), ConfigArguments.RANDOMIZER_VALUE.getKey())) {
                return  null;
            }
        } catch (InvalidCommandLineArgumentsException e) {
            System.err.println(e.getMessage());
        }
        data.put(ConfigArguments.RANDOMIZER_VALUE.getKey(), argumentMap.remove(ConfigArguments.RANDOMIZER_VALUE.getKey()));
        if (isKeyInArguments(argumentMap, ConfigArguments.BOARD_ARGUMENT.getKey())) {
            extractRequiredPath(argumentMap, ConfigArguments.BOARD_ARGUMENT.getKey());
            String boardSymbols = data.get(ConfigArguments.BOARD_ARGUMENT.getKey());
            if (!isBoardContentValid(boardSymbols)) {
                System.out.printf(INVALID_NUMBER_OF_ELEMENTS_ERROR, ConfigArguments.BOARD_ARGUMENT.getKey(), boardSymbols.length(), NUMBER_BOARD_SYMBOLS );
                return null;
            }
        } else {
            data.put(ConfigArguments.BOARD_ARGUMENT.getKey(), BOARD_STANDARDSYMBOL);
        }


        List<String> units = extractRequiredUnitsPath(argumentMap, ConfigArguments.UNITS_ARGUMENT.getKey());
        if (units == null) {
            return null;
        }
        if (units.size() > MAXIMUM_UNITS) {
            System.out.printf(INVALID_NUMBER_OF_ELEMENTS_ERROR, ConfigArguments.BOARD_ARGUMENT.getKey(), units.size(), NUMBER_BOARD_SYMBOLS );
            return null;
        } else if (!isUnitsContentValid(units)) {
            return null;
        }

        if (isDeckUsed){
            extractRequiredPath(argumentMap, ConfigArguments.DECK_ARGUMENT.getKey());
        } else {
            extractRequiredPath(argumentMap, ConfigArguments.DECK1_ARGUMENT.getKey());
            extractRequiredPath(argumentMap, ConfigArguments.DECK2_ARGUMENT.getKey());
        }

        extractPlayerSymbolsOrDefault(argumentMap);
        if (isKeyInArguments(argumentMap, ConfigArguments.VERBOSITY.getKey())) {
            data.put(ConfigArguments.VERBOSITY.getKey(), argumentMap.remove(ConfigArguments.VERBOSITY.getKey()));
        }

        if (argumentMap.isEmpty()) {
            return data;
        }
        System.out.printf(UNKNOWN_ARGUMENT_ERROR);
        return null;
    }
    private static boolean isBoardContentValid(String boardSymbols) {
        return boardSymbols.length() == NUMBER_BOARD_SYMBOLS;
    }
    private static boolean isKeyInArguments (Map<String, String> argumentMap, String key) {
        return (hasRequiredArgument(argumentMap, key));
    }
    private  static  boolean isUnitsContentValid(List<String> units) {
        for (String unit: units) {
            String[] unitArguments = unit.split(UNIT_SEPARATOR);
            String key = ConfigArguments.UNITS_ARGUMENT.getKey();
            if (unitArguments.length == UNIT_ARGUMENT_LENGTH) {

                try {
                    if (!isStringInteger(unitArguments[UNIT_ARGUMENT_ATTACK_INDEX], key) ||
                            isStringInteger(unitArguments[UNIT_ARGUMENT_DEFENSE_INDEX], key)) {
                        return false;
                    }
                } catch (InvalidCommandLineArgumentsException e) {
                    System.err.println(e.getMessage());
                    return false;
                }
            } else {
                System.out.printf(INVALID_NUMBER_OF_ELEMENTS_ERROR,unit,unitArguments.length, UNIT_ARGUMENT_LENGTH);
                return false;
            }


        }
        return true;
    }

    private static void extractRequiredPath(Map<String, String> argumentMap, String path) {
        try {
            data.put(path, FileReader.checkPathValidity(argumentMap.remove(path)));
        } catch (InvalidCommandLineArgumentsException e) {
            System.out.printf(e.getMessage());
        }
    }
    private static List<String> extractRequiredUnitsPath(Map<String, String> argumentMap, String path) {
        try {
            return FileReader.checkUnitsPathValidity(argumentMap.remove(path), UNIT_SEPARATOR);
        } catch (InvalidCommandLineArgumentsException e) {
            System.out.printf(e.getMessage());
            return null;
        }
    }
    private static void extractPlayerSymbolsOrDefault(Map<String, String> argumentMap) {
        String playerSymbols = argumentMap.remove(ConfigArguments.TEAM1_SYMBOLS.getKey());
        data.put(ConfigArguments.TEAM1_SYMBOLS.getKey(), (playerSymbols != null) ? playerSymbols : PLAYER_STANDARDSYMBOL);

        String enemySymbols = argumentMap.remove(ConfigArguments.TEAM2_SYMBOLS.getKey());
        data.put(ConfigArguments.TEAM2_SYMBOLS.getKey(), (enemySymbols != null) ? enemySymbols : ENEMY_STANDARDSYMBOL);
    }

    private static boolean hasRequiredArgument(Map<String, String> argumentMap, String argument) {
        if (!argumentMap.containsKey(argument)) {
            System.out.printf(MISSING_ARGUMENT_ERROR, argument);
            return false;
        }
        return true;
    }

    private static boolean isStringInteger(String seed, String key) throws InvalidCommandLineArgumentsException {
        try {
            Integer.parseInt(seed);
            return true;
        } catch (NumberFormatException e) {
            throw new InvalidCommandLineArgumentsException(INVALID_ARGUMENT_ERROR.formatted(key));
        }
    }
}
