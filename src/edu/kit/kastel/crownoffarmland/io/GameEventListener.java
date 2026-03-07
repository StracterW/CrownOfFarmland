package edu.kit.kastel.crownoffarmland.io;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandArgumentException;
import edu.kit.kastel.crownoffarmland.exceptions.InvalidGameArgumentException;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarm;
import edu.kit.kastel.crownoffarmland.io.commands.BlockCommand;
import edu.kit.kastel.crownoffarmland.io.commands.BoardCommand;
import edu.kit.kastel.crownoffarmland.io.commands.Command;
import edu.kit.kastel.crownoffarmland.io.commands.CommandHandler;
import edu.kit.kastel.crownoffarmland.io.commands.FlipCommand;
import edu.kit.kastel.crownoffarmland.io.commands.HandCommand;
import edu.kit.kastel.crownoffarmland.io.commands.MoveCommand;
import edu.kit.kastel.crownoffarmland.io.commands.PlaceCommand;
import edu.kit.kastel.crownoffarmland.io.commands.QuitCommand;
import edu.kit.kastel.crownoffarmland.io.commands.SelectCommand;
import edu.kit.kastel.crownoffarmland.io.commands.ShowCommand;
import edu.kit.kastel.crownoffarmland.io.commands.StateCommand;
import edu.kit.kastel.crownoffarmland.io.commands.YieldCommand;
import edu.kit.kastel.crownoffarmland.model.CommandArguments;

import java.util.EnumMap;
import java.util.Map;
import java.util.Arrays;

public class GameEventListener {
    private final Map<CommandArguments, Command> commandMap = new EnumMap<>(CommandArguments.class);

    private static final String COMMAND_DELIMITER_REGEX = "\\s+";
    private static final String COMMAND_DELIMITER_REPLACEMENT = " ";
    private static final String COMMAND_NOT_FOUND_ERROR = "ERROR: Command '%s' not recognised by any pattern\n";
    private static final String INVALID_ARGUMENT_ERROR = "ERROR: Invalid arguments for command '%s'\n";
    private CommandHandler commandHandler;
    private final CrownOfFarm crownOfFarm;


    public GameEventListener(CrownOfFarm crownOfFarm) {
        this.crownOfFarm = crownOfFarm;
        initEvents();
    }
    public void setCommandHandler(CommandHandler commandHandler) {
        this.commandHandler = commandHandler;

    }

    private void initEvents() {
        commandMap.put(CommandArguments.BLOCK, new BlockCommand(commandHandler, crownOfFarm));
        commandMap.put(CommandArguments.SELECT, new SelectCommand(commandHandler, crownOfFarm));
        commandMap.put(CommandArguments.BOARD, new BoardCommand(commandHandler, crownOfFarm));
        commandMap.put(CommandArguments.FLIP, new FlipCommand(commandHandler, crownOfFarm));
        commandMap.put(CommandArguments.HAND, new HandCommand(commandHandler, crownOfFarm));
        commandMap.put(CommandArguments.MOVE, new MoveCommand(commandHandler, crownOfFarm));
        commandMap.put(CommandArguments.PLACE, new PlaceCommand(commandHandler, crownOfFarm));
        commandMap.put(CommandArguments.QUIT, new QuitCommand(commandHandler, crownOfFarm));
        commandMap.put(CommandArguments.SHOW, new ShowCommand(commandHandler, crownOfFarm));
        commandMap.put(CommandArguments.STATE, new StateCommand(commandHandler, crownOfFarm));
        commandMap.put(CommandArguments.YIELD, new YieldCommand(commandHandler, crownOfFarm));
    }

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
                    commandToExecute.execute(commandArguments);
                } else {
                    System.out.printf(INVALID_ARGUMENT_ERROR, commandEnum.name());
                }
            }

        } catch (IllegalArgumentException e) {
            System.out.printf(COMMAND_NOT_FOUND_ERROR, inputString);
        } catch (InvalidCommandArgumentException | InvalidGameArgumentException e) {
            System.out.println(e.getMessage());
        }
    }
}