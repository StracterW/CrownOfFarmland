package edu.kit.kastel.crownOfFarmland;

import edu.kit.kastel.crownOfFarmland.commands.CommandHandler;
import edu.kit.kastel.crownOfFarmland.model.ArgumentsHandler;
import edu.kit.kastel.crownOfFarmland.model.CrownOfFarm;

import java.util.HashMap;
import java.util.Map;

public final class Main {
    private static final String KEY_VALUE_SEPARATOR = "=";
    private static final String TOO_MANY_SEPARATORS_ERROR = "ERROR: too many separators";


    private Main() { }

    public static void main(String[] args) {
        Map<String,String> argumentMap = getArgs(args);
        if (argumentMap.size() >= 3) {
            ArgumentsHandler argumentsHandler = new ArgumentsHandler();
            CrownOfFarm crownOfFarm = new CrownOfFarm();
            CommandHandler handler = new CommandHandler(crownOfFarm);
            handler.handleUserInput();
        }
    }
    private static Map<String, String> getArgs(String[] args) {
        Map<String, String> argumentMap = new HashMap<>();

        for (String argument : args) {
            String[] assignment = argument.split(KEY_VALUE_SEPARATOR);
            if (assignment.length == 2) {
                argumentMap.put(assignment[0], assignment[1]);
            } else {
                System.out.println(TOO_MANY_SEPARATORS_ERROR);
                return new HashMap<>();
            }
        }
        return argumentMap;
    }
}
