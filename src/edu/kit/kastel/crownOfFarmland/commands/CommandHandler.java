package edu.kit.kastel.crownOfFarmland.commands;

import edu.kit.kastel.crownOfFarmland.model.CrownOfFarm;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class CommandHandler {
    private static final String COMMAND_NOT_FOUND_ERROR = "ERROR: Command '%s' not recognised by any pattern";
    private final CrownOfFarm crownOfFarm;
    private final Map<String, Command> commands;

    public CommandHandler(CrownOfFarm crownOfFarm) {
        this.crownOfFarm = crownOfFarm;
        this.commands = new HashMap<>();
        this.initCommands();
    }
    public void handleUserInput() {
        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                String input = scanner.nextLine().toLowerCase();
            }
        }
    }

    private void initCommands() {
        this.addCommand(new BlockCommand(crownOfFarm));
    }
    private void addCommand(Command command) {
        this.commands.put(command.getCommandName(), command);

    }
}
