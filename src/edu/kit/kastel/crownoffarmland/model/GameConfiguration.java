package edu.kit.kastel.crownoffarmland.model;

import edu.kit.kastel.crownoffarmland.commands.CommandHandler;
import edu.kit.kastel.crownoffarmland.game.Board;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarm;
import edu.kit.kastel.crownoffarmland.game.Deck;
import edu.kit.kastel.crownoffarmland.game.Team;

import java.util.List;
import java.util.Map;

public class GameConfiguration {
    private static final String PLAYER_STANDARDSYMBOL = "Player";
    private static final String ENEMY_STANDARDSYMBOL = "Enemy";
    private static final String BOARD_STANDARDSYMBOL = "++++++++-|+############=N####";
    public GameConfiguration() {

    }
    public static void createGame(String[] arguments) {
        Map<String, String> argumentMap = ArgumentsHandler.parseArgsToMap(arguments);
        if (argumentMap == null || argumentMap.isEmpty() || ArgumentsHandler.isInArguments(argumentMap)) {
            return;
        }

        int randomSeed = ArgumentsHandler.getRandomSeed(argumentMap, ConfigArguments.RANDOMIZER_ARGUMENT.getKey());
        String boardSymbols = ArgumentsHandler.getBoardData(argumentMap, ConfigArguments.BOARD_ARGUMENT.getKey(), BOARD_STANDARDSYMBOL);
        if (boardSymbols == null) {
            return;
        }

        List<String> units = ArgumentsHandler.getUnitData(argumentMap, ConfigArguments.UNITS_ARGUMENT.getKey());

        if (randomSeed == 0 || units == null) {
            return;
        }

        String deckKey = ConfigArguments.DECK_ARGUMENT.getKey();
        Deck deck1;
        Deck deck2;
        if (argumentMap.containsKey(deckKey)) {
            int[] deckNumbers = ArgumentsHandler.getDeckData(argumentMap, deckKey, units.size());
            if (deckNumbers == null) {
                return;
            }
            deck1 = new Deck(units, deckNumbers);
            deck2 = new Deck(units, deckNumbers);
        } else {
            int[] deck1Numbers = ArgumentsHandler.getDeckData(argumentMap, ConfigArguments.DECK1_ARGUMENT.getKey(), units.size());
            int[] deck2Numbers = ArgumentsHandler.getDeckData(argumentMap, ConfigArguments.DECK2_ARGUMENT.getKey(), units.size());
            if (deck1Numbers == null || deck2Numbers == null) {
                return;
            }
            deck1 = new Deck(units, deck1Numbers);
            deck2 = new Deck(units, deck2Numbers);
        }
        String team1Key = ConfigArguments.TEAM1_SYMBOLS.getKey();
        String team2Key = ConfigArguments.TEAM2_SYMBOLS.getKey();
        String verbosityKey = ConfigArguments.VERBOSITY_ARGUMENT.getKey();
        String team1Name = ArgumentsHandler.getTeamData(argumentMap, team1Key, PLAYER_STANDARDSYMBOL);
        String team2Name = ArgumentsHandler.getTeamData(argumentMap, team2Key, ENEMY_STANDARDSYMBOL);
        VerbosityConfiguration verbosity = ArgumentsHandler.getVerbosityData(argumentMap,verbosityKey);
        if (team1Name == null || team2Name == null || verbosity == null) {
            return;
        }
        Board board = new Board(boardSymbols, verbosity);
        Team team1 = new Team(team1Name);
        Team team2 = new Team(team2Name);
        CrownOfFarm crownOfFarm = new CrownOfFarm(board);
        CommandHandler handler = new CommandHandler(crownOfFarm);
        handler.handleUserInput();

    }
}
