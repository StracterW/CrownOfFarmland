package edu.kit.kastel.crownoffarmland.io;

import edu.kit.kastel.crownoffarmland.game.StateInformation;
import edu.kit.kastel.crownoffarmland.game.YieldInformation;
import edu.kit.kastel.crownoffarmland.model.Coordinate;
import edu.kit.kastel.crownoffarmland.units.Unit;
import edu.kit.kastel.crownoffarmland.units.UnitInformation;

import java.util.List;

/**
 * Provides static utility methods for general game status announcements.
 * This class is responsible for informing players about turn changes, deck statuses,
 * game-winning conditions, and the success or failure of tactical actions like blocking.
 *
 * @author unvkn
 */
public class Output {
    private static final String NAME_THE_CURRENT_TEAM_FORMAT = "It is %s's turn!\n";
    private static final String TEAM_DISCARDED_UNIT_FORMAT = "%s discarded %s (%d/%d).\n";
    private static final String NO_CARDS_LEFT_FORMAT = "%s has no cards left in the deck!\n";
    private static final String WINNER_FORMAT = "%s wins!\n";
    private static final String BLOCK_FAILED = "ERROR: the block failed\n";
    private static final String INITIATE_BLOCK = "%s %s blocks!\n";

    private static final int FARMER_KING = 1;
    public static final int STATE_LINE_WIDTH = 31;

    public static final String HEALTH_VALUES_FORMAT = "%s/8000 LP";
    public static final String CARDS_IN_DECK_FORMAT = "DC: %s/40";
    public static final String CARDS_ON_BOARD_FORMAT = "BC: %s/5";
    public static final String STATE_SEPARATOR = " ";
    public static final String LINE_FORMATTER = "  ";

    private static final String INDEX_WRAPPER_OPEN = "[";
    private static final String INDEX_WRAPPER_CLOSE = "]";
    private static final String ATTACK_WRAPPER_OPEN = "(";
    private static final String DEFENCE_WRAPPER_CLOSE = ")";
    private static final String COMBATS_STATS_DELIMITER = "/";
    private static final String STATS_DELIMITER = " ";
    private static final String NAME_DELIMITER = " ";
    private static final int INDEX_SHIFT = 1;

    /**
     * Constructs a new Output instance.
     * This constructor remains public but the class is primarily used through its static members.
     */
    public Output() {

    }

    /**
     * Prints comprehensive information regarding a turn transition (yield).
     * This includes reporting which unit was discarded by the active player,
     * announcing the next team, and checking if the next player's deck is empty,
     * which might trigger a victory condition.
     *
     * @param information the {@link YieldInformation} containing data about the turn handover
     */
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

    /**
     * Prints the outcome of a block action to the console.
     * If the unit is null, an error message is displayed indicating the block failed.
     * Otherwise, it announces which unit at which coordinate has entered the blocking stance.
     *
     * @param unit the {@link Unit} that is attempting to block, or null if the action is invalid
     */
    public static void printBlockInformation(Unit unit) {
        if (unit == null) {
            System.out.println(BLOCK_FAILED);
        } else {
            String position = Coordinate.toNotation(unit.getPosition());
            System.out.printf(INITIATE_BLOCK, unit.getName(), position);
        }
    }


    /**
     * Prints the side-by-side comparison of team metrics (Health, Deck, Board).
     * * @param state the current state information container
     */
    public static void printStateOfTeam(StateInformation state) {
        System.out.println(formateStateLine(state.team1Name(), state.team2Name()));

        String healthValue1 = HEALTH_VALUES_FORMAT.formatted(state.team1HealthValue());
        String healthValue2 = HEALTH_VALUES_FORMAT.formatted(state.team2HealthValue());
        System.out.println(formateStateLine(healthValue1, healthValue2));

        String cardsInDeck1 = CARDS_IN_DECK_FORMAT.formatted(state.team1CardsInDeck());
        String cardsInDeck2 = CARDS_IN_DECK_FORMAT.formatted(state.team2CardsInDeck());
        System.out.println(formateStateLine(cardsInDeck1, cardsInDeck2));

        String cardsOnBoard1 = CARDS_ON_BOARD_FORMAT.formatted(state.team1CardsOnBoard() - FARMER_KING);
        String cardsOnBoard2 = CARDS_ON_BOARD_FORMAT.formatted(state.team2CardsOnBoard() - FARMER_KING);
        System.out.println(formateStateLine(cardsOnBoard1, cardsOnBoard2));
    }

    /**
     * Formats a single line of state information with specific padding to align columns.
     * * @param team1Information text for team 1
     *
     * @param team2Information text for team 2
     * @return a formatted string of fixed width
     */
    private static String formateStateLine(String team1Information, String team2Information) {
        int spaceFormaterSize = STATE_LINE_WIDTH - team1Information.length() - team2Information.length() - LINE_FORMATTER.length();
        return LINE_FORMATTER + team1Information + STATE_SEPARATOR.repeat(spaceFormaterSize) + team2Information;
    }

    /**
     * Iterates through the provided list of unit information and prints
     * the player's hand to the console in a formatted manner.
     * Each entry includes its index, unit name/qualificator, role,
     * and combat statistics (attack and defense values).
     *
     * @param handInformation a list containing the data of units currently in the hand
     */
    public static void printHand(List<UnitInformation> handInformation) {
        for (int index = 0; index < handInformation.size(); index++) {
            UnitInformation info = handInformation.get(index);
            StringBuilder stringBuilderInformation = new StringBuilder();
            stringBuilderInformation.append(INDEX_WRAPPER_OPEN + (index + INDEX_SHIFT) + INDEX_WRAPPER_CLOSE);
            stringBuilderInformation.append(STATS_DELIMITER + info.qualificator() + NAME_DELIMITER + info.role() + STATS_DELIMITER);
            stringBuilderInformation.append(ATTACK_WRAPPER_OPEN + info.attackValue() + COMBATS_STATS_DELIMITER + info.defenseValue() + DEFENCE_WRAPPER_CLOSE);
            System.out.println(stringBuilderInformation);
        }
    }

}