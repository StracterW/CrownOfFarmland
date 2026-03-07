package edu.kit.kastel.crownoffarmland.io.commands;

import edu.kit.kastel.crownoffarmland.game.CrownOfFarm;
import edu.kit.kastel.crownoffarmland.io.GameEventListener;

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
    private static final String INVALID_ARGUMENT_ERROR = "ERROR: Invalid arguments for command '%s'\n";
    private final CrownOfFarm crownOfFarm;
    private final Map<String, Command> commands;
    private final GameEventListener eventListener;
    private boolean running = true;

    public CommandHandler(CrownOfFarm crownOfFarm, GameEventListener eventListener) {
        this.crownOfFarm = crownOfFarm;
        this.commands = new HashMap<>();
        this.eventListener = eventListener;
        //this.initCommands();
    }
    public void handleUserInput() {
        try (Scanner scanner = new Scanner(System.in)) {
            while (running) {
                String input = scanner.nextLine().toLowerCase();
                eventListener.onEventTriggered(input);
                //executeCommand(input);

            }
        }
    }
    public void quit() {
        running = false;
    }
//    private void executeCommand(String inputString) {
//
//        String strippedInput = inputString.strip().replaceAll(COMMAND_DELIMITER_REGEX, COMMAND_DELIMITER_REPLACEMENT);
//        String[] splitCommand = strippedInput.split(COMMAND_DELIMITER_REGEX);
//
//        String commandName = splitCommand[0].toLowerCase();
//        Command command = commands.get(commandName);
//
//        if (command != null) {
//            String[] commandArguments = Arrays.copyOfRange(splitCommand, 1, splitCommand.length);
//
//            String argumentsJoin = String.join(COMMAND_DELIMITER_REPLACEMENT, commandArguments);
//
//            if (command.argumentsMatch(argumentsJoin)) {
//                try {
//                    command.execute(commandArguments);
//                } catch (InvalidCommandArgumentException | InvalidGameArgumentException e) {
//                    System.out.println(e.getMessage());
//                }
//            } else {
//                System.out.printf(INVALID_ARGUMENT_ERROR, commandName);
//            }
//        } else {
//            System.out.printf(COMMAND_NOT_FOUND_ERROR, commandName);
//        }
//    }
//
//    private void initCommands() {
//        this.addCommand(new BlockCommand(this, crownOfFarm));
//        this.addCommand(new SelectCommand(this, crownOfFarm));
//        this.addCommand(new HandCommand(this, crownOfFarm));
//        this.addCommand(new YieldCommand(this, crownOfFarm));
//        this.addCommand(new FlipCommand(this, crownOfFarm));
//        this.addCommand(new MoveCommand(this, crownOfFarm));
//        this.addCommand(new PlaceCommand(this, crownOfFarm));
//        this.addCommand(new BoardCommand(this, crownOfFarm));
//        this.addCommand(new QuitCommand(this, crownOfFarm));
//        this.addCommand(new ShowCommand(this, crownOfFarm));
//        this.addCommand(new StateCommand(this, crownOfFarm));
//    }
//    private void addCommand(Command command) {
//        this.commands.put(command.getCommandName(), command);
//
//    }
}
