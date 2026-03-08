package edu.kit.kastel.crownoffarmland.io.commands;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandArgumentException;
import edu.kit.kastel.crownoffarmland.exceptions.InvalidGameArgumentException;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarm;
import edu.kit.kastel.crownoffarmland.game.StateInformation;
import edu.kit.kastel.crownoffarmland.io.ShowUnit;
import edu.kit.kastel.crownoffarmland.units.Unit;

public class StateCommand extends Command{
    private static final String COMMAND_NAME = "state";
    private static final String COMMAND_REGEX = "state\\s*";
    private static final int FARMER_KING = 1;

    public static final int STATE_LINE_WIDTH = 31;

    public static final String HEALTH_VALUES_FORMAT = "%s/8000 LP";
    public static final String CARDS_IN_DECK_FORMAT = "DC: %s/40";
    public static final String CARDS_ON_BOARD_FORMAT = "BC: %s/5";
    public static final String STATE_SEPARATOR = " ";
    public static final String LINE_FORMATTER = "  ";

    public StateCommand(CommandHandler commandHandler, CrownOfFarm crownOfFarm) {
        super(COMMAND_NAME, COMMAND_REGEX, commandHandler, crownOfFarm);
    }

    public void execute(String[] commandArgument) throws InvalidCommandArgumentException {
        try {
            StateInformation currentState = crownOfFarm.currentStateOfGame();
            printStateOfTeam(currentState);
            crownOfFarm.printBoard();
            Unit unit = crownOfFarm.showSelectedField();
            ShowUnit.printShowUnit(unit);
        } catch (InvalidGameArgumentException exception) {
            //System.out.println(exception.getMessage());
        }


    }
    private void printStateOfTeam(StateInformation state) {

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
    private String formateStateLine(String team1Information, String team2Information) {
        int spaceFormaterSize = STATE_LINE_WIDTH - team1Information.length() - team2Information.length() - LINE_FORMATTER.length();
        return LINE_FORMATTER +  team1Information + STATE_SEPARATOR.repeat(spaceFormaterSize) + team2Information;
    }
}
