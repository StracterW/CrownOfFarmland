package edu.kit.kastel.crownoffarmland.io;

import edu.kit.kastel.crownoffarmland.game.YieldInformation;
import edu.kit.kastel.crownoffarmland.model.Coordinate;
import edu.kit.kastel.crownoffarmland.units.Unit;

public class Output {
    private static final String NAME_THE_CURRENT_TEAM_FORMAT = "It is %s's turn!\n";
    private static final String TEAM_DISCARDED_UNIT_FORMAT = "%s discarded %s (%d/%d).\n";
    private static final String NO_CARDS_LEFT_FORMAT = "%s has no cards left in the deck!\n";
    private static final String WINNER_FORMAT = "%s wins!\n";
    private static final String BLOCK_FAILED = "ERROR: the block failed\n";
    private static final String INITIATE_BLOCK = "%s %s blocks!\n";


    public Output() {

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
    public static void printBlockInformation(Unit unit) {
        if (unit == null) {
            System.out.println(BLOCK_FAILED);
        } else {
            String position = Coordinate.toNotation(unit.getPosition());
            System.out.printf(INITIATE_BLOCK, unit.getName(), position);
        }

    }
}
