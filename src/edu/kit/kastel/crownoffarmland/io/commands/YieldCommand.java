package edu.kit.kastel.crownoffarmland.io.commands;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidGameArgumentException;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarm;
import edu.kit.kastel.crownoffarmland.game.YieldInformation;

public class YieldCommand extends Command{
    private static final String COMMAND_NAME = "yield";
    private static final String COMMAND_REGEX = "yield( [0-5])?\\s*";
    private static final String NAME_THE_CURRENT_TEAM_FORMAT = "It is %s's turn!\n";
    private static final String TEAM_DISCARDED_UNIT_FORMAT = "%s discarded %s (%d/%d).\n";
    private static final String NO_CARDS_LEFT_FORMAT = "%s has no cards left in the deck!\n";
    private static final String WINNER_FORMAT = "%s wins!\n";

    public YieldCommand(CommandHandler commandHandler, CrownOfFarm crownOfFarm) {
        super(COMMAND_NAME, COMMAND_REGEX, commandHandler, crownOfFarm);
    }

    public void execute(String[] commandArgument) throws InvalidGameArgumentException {
        try {
            Integer index = (commandArgument.length > 0) ? Integer.parseInt(commandArgument[0]) : null;
            YieldInformation information = crownOfFarm.yield(index);
            printYieldInformation(information);
            System.out.println("häää yield");
            crownOfFarm.startNextTurn();
        } catch (InvalidGameArgumentException exception) {
            System.out.println(exception.getMessage());
        }

    }
    public static void printYieldInformation(YieldInformation information) {
        if (information.discardedUnit() != null) {
            System.out.printf(TEAM_DISCARDED_UNIT_FORMAT,
                    information.activeTeamName(), information.discardedUnit().getName(),
                    information.discardedUnit().getAttackValue(), information.discardedUnit().getDefenseValue());
        }

        System.out.printf(NAME_THE_CURRENT_TEAM_FORMAT, information.nextTeamName());

        if (information.nextTeamDeckEmpty()) {
            System.out.printf(NO_CARDS_LEFT_FORMAT, information.nextTeamName());
            System.out.printf(WINNER_FORMAT, information.winnerName());
        }
    }
}
