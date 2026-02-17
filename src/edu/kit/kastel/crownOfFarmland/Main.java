package edu.kit.kastel.crownOfFarmland;

import edu.kit.kastel.crownOfFarmland.commands.CommandHandler;
import edu.kit.kastel.crownOfFarmland.model.CrownOfFarm;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public final class Main {
    private static final String KEY_VALUE_SEPARATOR = "=";
    private static final String MISSING_ARGUMENT_ERROR = "ERROR: '%s' missing";
    private static final String INVALID_ARGUMENT_ERROR = "ERROR: Invalid %s";
    private static final String STARTVALUE_RANDOMIZER = "seed";
    private static final String BOARD_PATH = "board";

    private Main() { }

    public static void main(String[] args) {
        checkArgs(args);
        CrownOfFarm crownOfFarm = new CrownOfFarm();
        CommandHandler handler = new CommandHandler(crownOfFarm);
        handler.handleUserInput();
    }
    private static void checkArgs(String[] args) {
        Map<String,String> argumentMap = new HashMap<>;

        for (String argument : args) {
            String[] assignment = argument.split(KEY_VALUE_SEPARATOR);
            if (assignment.length == 2) {
                argumentMap.put(assignment[0], assignment[1]);
            } else {
                System.out.println("ERROR: too many separators ");
            }
        }
    }
    private static void checkSeed(Map<String, String> argumentMap) {
        if (!argumentMap.containsKey(STARTVALUE_RANDOMIZER)) {
            System.out.println(MISSING_ARGUMENT_ERROR.formatted(STARTVALUE_RANDOMIZER));
            return;
        }

        try {
            int seed = Integer.parseInt(argumentMap.get(STARTVALUE_RANDOMIZER));
        } catch (NumberFormatException e) {
            System.out.println(INVALID_ARGUMENT_ERROR.formatted(STARTVALUE_RANDOMIZER));
        }
    }
    private static void checkBoard(Map<String,String> argumentMap) {
        if(!argumentMap.containsKey())
    }
}
