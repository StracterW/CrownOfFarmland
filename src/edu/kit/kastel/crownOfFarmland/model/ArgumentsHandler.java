package edu.kit.kastel.crownOfFarmland.model;

import edu.kit.kastel.crownOfFarmland.exceptions.InvalidCommandLineArgumentsException;

import java.sql.ClientInfoStatus;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ArgumentsHandler {
    private static final String MISSING_ARGUMENT_ERROR = "ERROR: '%s' missing";
    private static final String TOO_MANY_ARGUMENT_ERROR = "ERROR: There are too many arguments";
    private static final String INVALID_ARGUMENT_ERROR = "ERROR: Invalid %s";

    private static final String STARTVALUE_RANDOMIZER = "seed";
    private static final String BOARD_PATH = "board";
    private static final String DECK_PATH = "deck";
    private static final String DECK1_PATH = "deck1";
    private static final String DECK2_PATH = "deck2";
    private static final String UNITS_PATH = "units";
    private static final String VERBOSITY = "verbosity"; //TODO
    private static final String TEAM1_SYMBOLS = "team1";
    private static final String TEAM2_SYMBOLS = "team2";

    private static final String PLAYER_STANDARDSYMBOL = "Player";
    private static final String ENEMY_STANDARDSYMBOL = "Enemy";
    private static final int MAXIMUM_UNITS = 80;
    private static final int NUMBER_UNITS_PER_DECK = 40;
    private static final int NUMBER_BOARD_ELEMENTS = 40;

    public static List<String> checkArgs(Map<String, String> argumentMap) {
        List<String> argumentData = new ArrayList<>();
        if (checkKeyExistens(argumentMap, UNITS_PATH) && checkKeyExistens(argumentMap, STARTVALUE_RANDOMIZER)) {
            try {
                String units = FileReader.checkPathValidity(argumentMap.remove(UNITS_PATH));
                if (units.length() <= MAXIMUM_UNITS) {
                    argumentData.add(units);
                } else {
                    return null;
                }
                if (isSeedInteger(argumentMap.get(STARTVALUE_RANDOMIZER))) {
                    argumentData.add(argumentMap.remove(STARTVALUE_RANDOMIZER));
                }
                argumentMap.remove(STARTVALUE_RANDOMIZER);
            } catch (InvalidCommandLineArgumentsException e) {
                System.out.println(e.getMessage());
                return null;
            }
        }
        if (checkKeyExistens(argumentMap, BOARD_PATH)) {
            try {
                String board = FileReader.checkPathValidity(argumentMap.remove(BOARD_PATH));
                if (board.length() == NUMBER_BOARD_ELEMENTS) {
                    argumentData.add(board);
                }
            } catch (InvalidCommandLineArgumentsException e) {
                System.out.println(e.getMessage());
            }
        }
        argumentData.add(argumentMap.remove(VERBOSITY));
        argumentData.add(checkKeyExistens(argumentMap, TEAM2_SYMBOLS) ? argumentMap.remove(TEAM2_SYMBOLS) : ENEMY_STANDARDSYMBOL);
        argumentData.add(checkKeyExistens(argumentMap, TEAM1_SYMBOLS) ? argumentMap.remove(TEAM1_SYMBOLS) : PLAYER_STANDARDSYMBOL);
        List<String> deckData = deckManager(argumentMap);
        if (deckData == null || deckData.isEmpty()) {
            return null;
        }
        argumentData.addAll(deckData);
        return argumentData;

    }
    private static List<String> deckManager(Map<String, String> argumentMap) {
        List<String> deckData = new ArrayList<>();
        if (checkKeyExistens(argumentMap, DECK_PATH)) {
            try {
                String deck = FileReader.checkPathValidity(argumentMap.remove(DECK_PATH));
                if (argumentMap.isEmpty()) { //TODO check number of units per Deck
                    deckData.add(deck);
                    return deckData; // Maybe one step?
                }
                System.out.println(TOO_MANY_ARGUMENT_ERROR);
                return null;

            } catch (InvalidCommandLineArgumentsException e) {
                System.out.println(e.getMessage());
            }
        } else if (checkKeyExistens(argumentMap, DECK1_PATH) && checkKeyExistens(argumentMap, DECK2_PATH)) {
            try {
                deckData.add(FileReader.checkPathValidity(argumentMap.remove(DECK1_PATH)));
                deckData.add(FileReader.checkPathValidity(argumentMap.remove(DECK2_PATH)));
                return deckData;
            } catch (InvalidCommandLineArgumentsException e) {
                System.out.println(e.getMessage());
                return null;
            }
        }
        System.out.println(MISSING_ARGUMENT_ERROR.formatted(DECK_PATH));
        return null;

    }

    private static boolean checkKeyExistens(Map<String, String> argumentMap, String argumentPath) {
        if (!argumentMap.containsKey(argumentPath)) {
            System.out.println(MISSING_ARGUMENT_ERROR.formatted(argumentPath));
            return false;
        }
        return true;
    }

    private static boolean isSeedInteger(String seed) throws InvalidCommandLineArgumentsException {
        try {
            Integer.parseInt(seed);
            return true;
        } catch (NumberFormatException e) {
            throw new InvalidCommandLineArgumentsException(INVALID_ARGUMENT_ERROR.formatted(STARTVALUE_RANDOMIZER));
        }
    }
}
