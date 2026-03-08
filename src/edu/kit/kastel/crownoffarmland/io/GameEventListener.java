package edu.kit.kastel.crownoffarmland.io;

import edu.kit.kastel.crownoffarmland.game.CrownOfFarmLand;
import edu.kit.kastel.crownoffarmland.io.commands.*;
import edu.kit.kastel.crownoffarmland.model.CommandArguments;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;

/**
 * Orchestrates the processing of game events and user commands.
 * This class maintains a registry of available commands and is responsible for
 * parsing raw input strings, validating them against defined regular expressions,
 * and delegating execution to the appropriate {@link Command} implementation.
 *
 * @author unvkn
 */
public class GameEventListener {
    private final Map<CommandArguments, Command> commandMap = new EnumMap<>(CommandArguments.class);

    private static final String COMMAND_DELIMITER_REGEX = "\\s+";
    private static final String COMMAND_DELIMITER_REPLACEMENT = " ";
    private static final String COMMAND_NOT_FOUND_ERROR = "ERROR: Command '%s' not recognised by any pattern\n";
    private static final String INVALID_ARGUMENT_ERROR = "ERROR: Invalid arguments for command '%s'\n";
    private CommandHandler commandHandler;
    private final CrownOfFarmLand crownOfFarmLand;

    /**
     * Constructs a new listener and initializes the internal command registry.
     *
     * @param crownOfFarmLand the main game controller instance used to provide context for commands
     */
    public GameEventListener(CrownOfFarmLand crownOfFarmLand) {
        this.crownOfFarmLand = crownOfFarmLand;
        initEvents();
    }

    /**
     * Sets the command handler used for managing the command execution flow.
     *
     * @param commandHandler the handler to be assigned
     */
    public void setCommandHandler(CommandHandler commandHandler) {
        this.commandHandler = commandHandler;
    }

    /**
     * Populates the internal command map with concrete command implementations.
     * This method maps {@link CommandArguments} enums to their respective logic classes.
     */
    private void initEvents() {
        commandMap.put(CommandArguments.BLOCK, new BlockCommand(commandHandler, crownOfFarmLand));
        commandMap.put(CommandArguments.SELECT, new SelectCommand(commandHandler, crownOfFarmLand));
        commandMap.put(CommandArguments.BOARD, new BoardCommand(commandHandler, crownOfFarmLand));
        commandMap.put(CommandArguments.FLIP, new FlipCommand(commandHandler, crownOfFarmLand));
        commandMap.put(CommandArguments.HAND, new HandCommand(commandHandler, crownOfFarmLand));
        commandMap.put(CommandArguments.MOVE, new MoveCommand(commandHandler, crownOfFarmLand));
        commandMap.put(CommandArguments.PLACE, new PlaceCommand(commandHandler, crownOfFarmLand));
        commandMap.put(CommandArguments.QUIT, new QuitCommand(commandHandler, crownOfFarmLand));
        commandMap.put(CommandArguments.SHOW, new ShowCommand(commandHandler, crownOfFarmLand));
        commandMap.put(CommandArguments.STATE, new StateCommand(commandHandler, crownOfFarmLand));
        commandMap.put(CommandArguments.YIELD, new YieldCommand(commandHandler, crownOfFarmLand));
    }

    /**
     * Processes an incoming raw input string as a game event.
     * The method strips leading/trailing whitespace, normalizes internal spaces,
     * and attempts to identify a matching command. If found, it validates the
     * arguments against the command's regex pattern.
     *
     * @param inputString the raw string input from the user or system
     */
    public void onEventTriggered(String inputString) {
        if (inputString == null || inputString.isBlank()) return;

        String strippedInput = inputString.strip().replaceAll(COMMAND_DELIMITER_REGEX, COMMAND_DELIMITER_REPLACEMENT).toLowerCase();
        String[] splitCommand = strippedInput.split(COMMAND_DELIMITER_REPLACEMENT);
        String[] commandArguments = Arrays.copyOfRange(splitCommand, 1, splitCommand.length);

        try {
            CommandArguments commandEnum = CommandArguments.valueOf(splitCommand[0].toUpperCase());

            Command commandToExecute = commandMap.get(commandEnum);

            if (commandToExecute != null) {
                if (strippedInput.matches(commandToExecute.getCommandRegex())) {
                    // Logic for command execution is currently handled externally or commented out
                } else {
                    System.out.printf(INVALID_ARGUMENT_ERROR, commandEnum.name());
                }
            }

        } catch (IllegalArgumentException e) {
            System.out.printf(COMMAND_NOT_FOUND_ERROR, inputString);
        }
    }
}