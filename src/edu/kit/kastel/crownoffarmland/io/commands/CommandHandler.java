package edu.kit.kastel.crownoffarmland.io.commands;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandArgumentException;
import edu.kit.kastel.crownoffarmland.exceptions.InvalidGameArgumentException;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarm;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

/**
 * @author programmieren Team
 * @author unvkn
 */

public class CommandHandler {
    private static final String COMMAND_DELIMITER_REGEX = "\\s+";
    private static final String COMMAND_DELIMITER_REPLACEMENT = " ";
    private static final String COMMAND_NOT_FOUND_ERROR = "ERROR: Command '%s' not recognised by any pattern\n";
    private final CrownOfFarm crownOfFarm;
    private final Map<String, Command> commands;
    private boolean running = true;

    public CommandHandler(CrownOfFarm crownOfFarm) {
        this.crownOfFarm = crownOfFarm;
        this.commands = new HashMap<>();
        this.initCommands();
    }
    public void handleUserInput() {
        try (Scanner scanner = new Scanner(System.in)) {
            while (running) {
                String input = scanner.nextLine().toLowerCase();
                executeCommand(input);

            }
        }
    }
    public void quit() {
        running = false;
    }
    private void executeCommand(String inputString) {

        String strippedInput = inputString.strip().replaceAll(COMMAND_DELIMITER_REGEX, COMMAND_DELIMITER_REPLACEMENT);
        String[] splitCommand = strippedInput.split(COMMAND_DELIMITER_REGEX);
        String[] commandArguments = Arrays.copyOfRange(splitCommand, 1, splitCommand.length);

        for (Command command : commands.values()) {
            if (strippedInput.matches(command.getCommandRegex())) {
                try {
                    command.execute(commandArguments);
                } catch (InvalidCommandArgumentException | InvalidGameArgumentException exception) {
                    System.out.println(exception.getMessage());
                }
                return;
            }
        }
        System.out.printf(COMMAND_NOT_FOUND_ERROR.formatted(inputString));
    }

    private void initCommands() {
        this.addCommand(new BlockCommand(this, crownOfFarm));
        this.addCommand(new SelectCommand(this, crownOfFarm));
        this.addCommand(new HandCommand(this, crownOfFarm));
        this.addCommand(new YieldCommand(this, crownOfFarm));
        this.addCommand(new FlipCommand(this, crownOfFarm));
        this.addCommand(new MoveCommand(this, crownOfFarm));
        this.addCommand(new PlaceCommand(this, crownOfFarm));
        this.addCommand(new BoardCommand(this, crownOfFarm));
        this.addCommand(new QuitCommand(this, crownOfFarm));
        this.addCommand(new ShowCommand(this, crownOfFarm));
        this.addCommand(new StateCommand(this, crownOfFarm));
    }
    private void addCommand(Command command) {
        this.commands.put(command.getCommandName(), command);

    }
}
