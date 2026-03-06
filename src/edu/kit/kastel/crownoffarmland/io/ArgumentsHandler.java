package edu.kit.kastel.crownoffarmland.io;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandLineArgumentsException;
import edu.kit.kastel.crownoffarmland.model.ConfigArguments;
import edu.kit.kastel.crownoffarmland.model.VerbosityConfiguration;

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


    private static final int MAXIMUM_UNITS = 80;
    private static final int UNIT_ARGUMENT_LENGTH = 4;
    private static final int UNIT_ARGUMENT_DEFENSE_INDEX= 2;
    private static final int UNIT_ARGUMENT_ATTACK_INDEX = 3;
    private static final int NUMBER_UNITS_PER_DECK = 40;
    private static final int NUMBER_BOARD_SYMBOLS = 29;
    private static final int MAXIMUM_TEAM_NAME_LENGTH = 14;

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
        return argumentMap;
    }
    public static boolean necessaryDataInArguments(Map <String, String> argumentMap) {
        if (!hasRequiredArgument(argumentMap, ConfigArguments.RANDOMIZER_ARGUMENT.getKey())) {
            System.out.printf(MISSING_ARGUMENT_ERROR, ConfigArguments.RANDOMIZER_ARGUMENT.getKey());
            return false;
        }
        if (!hasRequiredArgument(argumentMap, ConfigArguments.UNITS_ARGUMENT.getKey())) {
            System.out.printf(MISSING_ARGUMENT_ERROR, ConfigArguments.UNITS_ARGUMENT.getKey());
            return false;
        }

        boolean containsDeck = argumentMap.containsKey(ConfigArguments.DECK_ARGUMENT.getKey());
        boolean containsDeck1 = argumentMap.containsKey(ConfigArguments.DECK1_ARGUMENT.getKey());
        boolean containsDeck2 = argumentMap.containsKey(ConfigArguments.DECK2_ARGUMENT.getKey());
        if (containsDeck) {
            if (containsDeck1 || containsDeck2) {
                System.out.println(TOO_MANY_DECK_ARGUMENTS_ERROR);
                return false;
            }

        } else if (!(containsDeck1 && containsDeck2)) {
            System.out.printf(MISSING_ARGUMENT_ERROR, ConfigArguments.DECK_ARGUMENT.getKey());
            return false;
        }
        return true;
    }

    public static Integer getRandomSeed(Map<String, String> argumentMap, String seedKey) {
        try {
            if (!isStringInteger(argumentMap.get(seedKey), seedKey)) {
                return null;
            }
        } catch (InvalidCommandLineArgumentsException e) {
            System.err.println(e.getMessage());
            return 0;
        }
        return Integer.parseInt(argumentMap.remove(seedKey));
    }
    public static List<String> getUnitData(Map<String, String> argumentMap, String unitsKey) {
        List<String> units = extractMultipleLinesPath(argumentMap, unitsKey);
        if (units == null || !isUnitsContentValid(units)) {
            return null;
        } else if (units.size() > MAXIMUM_UNITS) {
            System.out.printf(INVALID_NUMBER_OF_ELEMENTS_ERROR, unitsKey, units.size(), NUMBER_BOARD_SYMBOLS);
            return null;
        }
        return units;
    }

    public static String getBoardData(Map<String, String> argumentMap, String boardKey, String standardSymbols) {
        if (argumentMap.containsKey(boardKey)) {
            String boardSymbols = extractOneLinePath(argumentMap, boardKey);
            if (boardSymbols == null) {
                return standardSymbols;
            }
            if (!isBoardContentValid(boardSymbols)) {
                System.out.printf(INVALID_NUMBER_OF_ELEMENTS_ERROR, boardKey, boardSymbols.length(), NUMBER_BOARD_SYMBOLS );
                return null;
            }
            return boardSymbols;
        } else {
            return standardSymbols;
        }
    }
    public static int[] getDeckData(Map<String, String> argumentMap, String deckKey,int unitsSize) {
        List<String> deck = extractMultipleLinesPath(argumentMap, deckKey);
        if ( deck == null || deck.size() != unitsSize) {
            return null;
        }
        int[] unitsNumbers = new int[NUMBER_UNITS_PER_DECK];

        for (int i = 0; i < unitsSize; i++) {
            try {
                isStringInteger(deck.get(i), deckKey);
                unitsNumbers[i] = Integer.parseInt(deck.get(i));
            } catch(InvalidCommandLineArgumentsException e) {
                System.err.println(e.getMessage());
                return null;
            }
        }
        if (isSumOfDeckValid(unitsNumbers)) {
            return unitsNumbers;
        } else {
            return null;
        }

    }
    public static String getTeamData(Map<String, String> argumentMap, String teamKey, String standardSymbols) {
        String teamSymbols = argumentMap.remove(teamKey);
        if (teamSymbols == null) {
            return standardSymbols;
        } else if(teamSymbols.length() > MAXIMUM_TEAM_NAME_LENGTH) {
            System.out.printf(INVALID_NUMBER_OF_ELEMENTS_ERROR, teamKey, teamSymbols.length(),MAXIMUM_TEAM_NAME_LENGTH);
            return null;
        }
        return teamSymbols;

    }
    public static VerbosityConfiguration getVerbosityData(Map<String, String> argumentMap, String verbosityKey) {
        VerbosityConfiguration verbosity = VerbosityConfiguration.SearchForString(argumentMap.remove(verbosityKey));
        if (verbosity != null) {
            return verbosity;
        }
        return VerbosityConfiguration.DEFAULT;
    }

    private static boolean isSumOfDeckValid(int[] unitsNumbers) {
        int sumOfUnits = 0;
        for (int unitsNumber: unitsNumbers) {
            sumOfUnits += unitsNumber;
        }
        return sumOfUnits == NUMBER_UNITS_PER_DECK;

    }
    private static boolean isBoardContentValid(String boardSymbols) {
        return boardSymbols.length() == NUMBER_BOARD_SYMBOLS;
    }
    private  static  boolean isUnitsContentValid(List<String> units) {
        for (String unit: units) {
            String[] unitArguments = unit.split(UNIT_SEPARATOR);
            String key = ConfigArguments.UNITS_ARGUMENT.getKey();
            if (unitArguments.length == UNIT_ARGUMENT_LENGTH) {

                try {
                    if (!isStringInteger(unitArguments[UNIT_ARGUMENT_ATTACK_INDEX], key) ||
                            !isStringInteger(unitArguments[UNIT_ARGUMENT_DEFENSE_INDEX], key)) {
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

    private static String extractOneLinePath(Map<String, String> argumentMap, String path) {
        try {
            return FileReader.checkPathValidity(argumentMap.remove(path));
        } catch (InvalidCommandLineArgumentsException e) {
            System.out.printf(e.getMessage());
            return null;
        }

    }
    private static List<String> extractMultipleLinesPath(Map<String, String> argumentMap, String path) {
        try {
            return FileReader.checkUnitsPathValidity(argumentMap.remove(path), UNIT_SEPARATOR);
        } catch (InvalidCommandLineArgumentsException e) {
            System.out.printf(e.getMessage());
            return null;
        }
    }

    private static boolean hasRequiredArgument(Map<String, String> argumentMap, String argument) {
        if (!argumentMap.containsKey(argument)) {
            System.out.printf(MISSING_ARGUMENT_ERROR, argument);
            return false;
        }
        return true;
    }

    private static boolean isStringInteger(String content, String key) throws InvalidCommandLineArgumentsException {
        try {
            Integer.parseInt(content);
            return true;
        } catch (NumberFormatException e) {
            throw new InvalidCommandLineArgumentsException(INVALID_ARGUMENT_ERROR.formatted(key));
        }
    }
}
