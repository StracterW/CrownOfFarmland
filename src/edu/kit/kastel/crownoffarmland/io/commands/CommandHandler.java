package edu.kit.kastel.crownoffarmland.io.commands;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandArgumentException;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarmLand;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

/**
 * The CommandHandler class is responsible for managing the lifecycle of user interactions.
 * It initializes available commands, listens for terminal input, and dispatches
 * the input to the corresponding command execution logic based on regex patterns.
 *
 * @author programmieren Team
 * @author unvkn
 */
public class CommandHandler {

    private static final String COMMAND_DELIMITER_REGEX = "\\s+";
    private static final String COMMAND_DELIMITER_REPLACEMENT = " ";
    private static final String COMMAND_NOT_FOUND_ERROR = "ERROR: Command '%s' not recognised by any pattern\n";
    private final CrownOfFarmLand crownOfFarmLand;
    private final Map<String, Command> commands;
    private boolean running = true;

    /**
     * Constructs a new CommandHandler and initializes the supported game commands.
     *
     * @param crownOfFarmLand the main game engine instance to be manipulated by commands
     */
    public CommandHandler(CrownOfFarmLand crownOfFarmLand) {
        this.crownOfFarmLand = crownOfFarmLand;
        this.commands = new HashMap<>();
        this.initCommands();
    }

    /**
     * Starts the continuous loop to read user input from the standard input stream.
     * The loop persists until the {@code quit} method is invoked.
     */
    public void handleUserInput() {
        try (Scanner scanner = new Scanner(System.in)) {
            while (running) {
                if (scanner.hasNextLine()) {
                    String input = scanner.nextLine().toLowerCase();
                    executeCommand(input);
                } else {
                    running = false;
                }
            }
        }
    }

    /**
     * Sets the running state to false, effectively terminating the user input loop.
     */
    public void quit() {
        running = false;
    }

    /**
     * Processes a raw input string, cleans extra whitespace, and attempts to match
     * it against registered command regex patterns.
     *
     * @param inputString the raw string entered by the user
     */
    private void executeCommand(String inputString) {
        String strippedInput = inputString.strip().replaceAll(COMMAND_DELIMITER_REGEX, COMMAND_DELIMITER_REPLACEMENT);
        String[] splitCommand = strippedInput.split(COMMAND_DELIMITER_REGEX);
        String[] commandArguments = Arrays.copyOfRange(splitCommand, 1, splitCommand.length);

        for (Command command : commands.values()) {
            if (strippedInput.matches(command.getCommandRegex())) {
                try {
                    command.execute(commandArguments);
                } catch (InvalidCommandArgumentException e) {
                    System.err.println(e.getMessage());
                }
                return;
            }
        }
        System.out.printf(COMMAND_NOT_FOUND_ERROR.formatted(inputString));
    }

    /**
     * Registers all available game commands into the command map.
     */
    private void initCommands() {
        this.addCommand(new BlockCommand(this, crownOfFarmLand));
        this.addCommand(new SelectCommand(this, crownOfFarmLand));
        this.addCommand(new BoardCommand(this, crownOfFarmLand));
        this.addCommand(new FlipCommand(this, crownOfFarmLand));
        this.addCommand(new HandCommand(this, crownOfFarmLand));
        this.addCommand(new MoveCommand(this, crownOfFarmLand));
        this.addCommand(new PlaceCommand(this, crownOfFarmLand));
        this.addCommand(new QuitCommand(this, crownOfFarmLand));
        this.addCommand(new ShowCommand(this, crownOfFarmLand));
        this.addCommand(new StateCommand(this, crownOfFarmLand));
        this.addCommand(new YieldCommand(this, crownOfFarmLand));
    }

    /**
     * Adds a specific command to the internal command registry.
     *
     * @param command the command object to add
     */
    private void addCommand(Command command) {
        this.commands.put(command.getCommandName(), command);
    }
}