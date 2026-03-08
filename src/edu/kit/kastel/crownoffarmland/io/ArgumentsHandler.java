package edu.kit.kastel.crownoffarmland.io;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandLineArgumentsException;
import edu.kit.kastel.crownoffarmland.model.ConfigArguments;
import edu.kit.kastel.crownoffarmland.model.VerbosityConfiguration;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The {@code ArgumentsHandler} class is responsible for parsing, extracting, and validating
 * command-line arguments and configuration data required to initialize the game.
 * <p>
 * It ensures that all mandatory parameters—such as random seeds, unit definitions,
 * deck compositions, and board layouts—adhere to the game's structural rules and constraints.
 * </p>
 *
 * @author unvkn
 * @version 1.0
 */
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
    private static final int UNIT_ARGUMENT_DEFENSE_INDEX = 2;
    private static final int UNIT_ARGUMENT_ATTACK_INDEX = 3;
    private static final int NUMBER_UNITS_PER_DECK = 40;
    private static final int NUMBER_BOARD_SYMBOLS = 29;
    private static final int MAXIMUM_TEAM_NAME_LENGTH = 14;

    /**
     * Parses the raw command-line argument strings into a key-value map.
     * <p>
     * Each argument is expected to follow the {@code key=value} format.
     * If an argument contains multiple separators or is malformed, the process fails.
     * </p>
     *
     * @param args the array of command-line arguments provided at startup.
     * @return a {@link Map} containing the parsed arguments, or {@code null} if parsing fails.
     */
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

    /**
     * Validates that all strictly required keys are present in the argument map.
     * <p>
     * This includes checking for the randomizer seed, the units file, and ensuring
     * a valid deck configuration (either a single shared deck or two specific team decks).
     * </p>
     *
     * @param argumentMap the map of parsed arguments to check.
     * @return {@code true} if all necessary data is present and consistent; {@code false} otherwise.
     */
    public static boolean necessaryDataInArguments(Map<String, String> argumentMap) {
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

    /**
     * Extracts and validates the random seed from the argument map.
     *
     * @param argumentMap the map containing game configurations.
     * @param seedKey     the key identifying the random seed.
     * @return the seed as an {@link Integer}, or {@code 0} if an error occurs.
     */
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

    /**
     * Retrieves and validates unit definition data from a file path provided in the arguments.
     * <p>
     * Validates both the formatting of individual unit lines and the total number
     * of units defined.
     * </p>
     *
     * @param argumentMap the map containing the file path for units.
     * @param unitsKey    the key for the unit data file path.
     * @return a {@link List} of unit data strings, or {@code null} if validation fails.
     */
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

    /**
     * Extracts board layout data from a file or provides standard symbols if no key is found.
     *
     * @param argumentMap     the map containing game configurations.
     * @param boardKey        the key for the board layout file path.
     * @param standardSymbols the default fallback symbols.
     * @return a string of board symbols, or {@code null} if the file content is invalid.
     */
    public static String getBoardData(Map<String, String> argumentMap, String boardKey, String standardSymbols) {
        if (argumentMap.containsKey(boardKey)) {
            String boardSymbols = extractOneLinePath(argumentMap, boardKey);
            if (boardSymbols == null) {
                return standardSymbols;
            }
            if (!isBoardContentValid(boardSymbols)) {
                System.out.printf(INVALID_NUMBER_OF_ELEMENTS_ERROR, boardKey, boardSymbols.length(), NUMBER_BOARD_SYMBOLS);
                return null;
            }
            return boardSymbols;
        } else {
            return standardSymbols;
        }
    }

    /**
     * Extracts and validates deck composition, ensuring the total number of units
     * matches the required deck size.
     *
     * @param argumentMap the map containing the deck file path.
     * @param deckKey     the key for the deck file path.
     * @param unitsSize   the expected number of distinct unit types.
     * @return an array of integers representing unit counts, or {@code null} on failure.
     */
    public static int[] getDeckData(Map<String, String> argumentMap, String deckKey, int unitsSize) {
        List<String> deck = extractMultipleLinesPath(argumentMap, deckKey);
        if (deck == null || deck.size() != unitsSize) {
            return null;
        }
        int[] unitsNumbers = new int[NUMBER_UNITS_PER_DECK];

        for (int i = 0; i < unitsSize; i++) {
            try {
                isStringInteger(deck.get(i), deckKey);
                unitsNumbers[i] = Integer.parseInt(deck.get(i));
            } catch (InvalidCommandLineArgumentsException e) {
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

    /**
     * Retrieves the team name from the argument map and validates its length.
     *
     * @param argumentMap     the map of game configurations.
     * @param teamKey         the key for the team name.
     * @param standardSymbols the default name if none is provided.
     * @return the validated team name, or {@code null} if it exceeds allowed length.
     */
    public static String getTeamData(Map<String, String> argumentMap, String teamKey, String standardSymbols) {
        String teamSymbols = argumentMap.remove(teamKey);
        if (teamSymbols == null) {
            return standardSymbols;
        } else if (teamSymbols.length() > MAXIMUM_TEAM_NAME_LENGTH) {
            System.out.printf(INVALID_NUMBER_OF_ELEMENTS_ERROR, teamKey, teamSymbols.length(), MAXIMUM_TEAM_NAME_LENGTH);
            return null;
        }
        return teamSymbols;

    }

    /**
     * Determines the verbosity level for the game output.
     *
     * @param argumentMap  the map of game configurations.
     * @param verbosityKey the key for the verbosity setting.
     * @return the corresponding {@link VerbosityConfiguration}, or the default if not found.
     */
    public static VerbosityConfiguration getVerbosityData(Map<String, String> argumentMap, String verbosityKey) {
        VerbosityConfiguration verbosity = VerbosityConfiguration.searchForString(argumentMap.remove(verbosityKey));
        if (verbosity != null) {
            return verbosity;
        }
        return VerbosityConfiguration.DEFAULT;
    }

    private static boolean isSumOfDeckValid(int[] unitsNumbers) {
        int sumOfUnits = 0;
        for (int unitsNumber : unitsNumbers) {
            sumOfUnits += unitsNumber;
        }
        return sumOfUnits == NUMBER_UNITS_PER_DECK;

    }

    private static boolean isBoardContentValid(String boardSymbols) {
        return boardSymbols.length() == NUMBER_BOARD_SYMBOLS;
    }

    private static boolean isUnitsContentValid(List<String> units) {
        for (String unit : units) {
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
                System.out.printf(INVALID_NUMBER_OF_ELEMENTS_ERROR, unit, unitArguments.length, UNIT_ARGUMENT_LENGTH);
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