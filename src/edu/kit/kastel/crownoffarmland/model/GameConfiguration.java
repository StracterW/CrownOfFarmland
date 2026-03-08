package edu.kit.kastel.crownoffarmland.model;

import edu.kit.kastel.crownoffarmland.game.Board;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarmLand;
import edu.kit.kastel.crownoffarmland.game.Deck;
import edu.kit.kastel.crownoffarmland.game.Team;
import edu.kit.kastel.crownoffarmland.io.ArgumentsHandler;
import edu.kit.kastel.crownoffarmland.io.commands.CommandHandler;
import edu.kit.kastel.crownoffarmland.units.FarmerKing;

import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Handles the initial setup and assembly of all game-related components.
 * This class serves as a factory and orchestrator that parses command-line arguments,
 * initializes game logic, creates players and teams, and finally starts the
 * command-handling loop. It ensures that all necessary data is present and valid
 * before the game state is instantiated.
 * * @author unvkn
 */
public class GameConfiguration {
    private static final String PLAYER_STANDARD_SYMBOL = "Player";
    private static final String ENEMY_STANDARD_SYMBOL = "Enemy";
    private static final Coordinate FARMER_KING1_START_POSITION = new Coordinate(6, 3);
    private static final Coordinate FARMER_KING2_START_POSITION = new Coordinate(0, 3);
    private static final String BOARD_STANDARD_SYMBOL = "++++++++-|+############=N####";

    /**
     * Constructs a new GameConfiguration instance.
     * This constructor is currently empty as all game creation logic is handled
     * statically via the {@link #createGame(String[])} method.
     */
    public GameConfiguration() {

    }

    /**
     * Initializes and starts a new game session based on the provided arguments.
     * This method orchestrates the entire startup sequence:
     * <ul>
     * <li>Parses input arguments into a configuration map.</li>
     * <li>Sets up the random number generator using a seed.</li>
     * <li>Initializes the board, decks, and teams.</li>
     * <li>Spawns the {@link FarmerKing} for both players.</li>
     * <li>Connects the AI player and the command handler to the game logic.</li>
     * </ul>
     * If any critical configuration step fails (e.g., missing data or invalid formats),
     * the method returns early without starting the game.
     *
     * @param arguments the array of command-line arguments passed to the application
     */
    public static void createGame(String[] arguments) {
        Map<String, String> argumentMap = ArgumentsHandler.parseArgsToMap(arguments);
        if (argumentMap == null || !ArgumentsHandler.necessaryDataInArguments(argumentMap)) {
            return;
        }
        Integer randomSeed = ArgumentsHandler.getRandomSeed(argumentMap, ConfigArguments.RANDOMIZER_ARGUMENT.getKey());
        if (randomSeed == null) {
            return;
        }
        Random randomGenerator = new Random(randomSeed);

        String boardSymbols = ArgumentsHandler.getBoardData(argumentMap, ConfigArguments.BOARD_ARGUMENT.getKey(), BOARD_STANDARD_SYMBOL);
        if (boardSymbols == null) {
            return;
        }

        List<String> units = ArgumentsHandler.getUnitData(argumentMap, ConfigArguments.UNITS_ARGUMENT.getKey());

        if (units == null) {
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
            deck1 = new Deck(units, deckNumbers, randomGenerator);
            deck2 = new Deck(units, deckNumbers, randomGenerator);
        } else {
            int[] deck1Numbers = ArgumentsHandler.getDeckData(argumentMap, ConfigArguments.DECK1_ARGUMENT.getKey(), units.size());
            int[] deck2Numbers = ArgumentsHandler.getDeckData(argumentMap, ConfigArguments.DECK2_ARGUMENT.getKey(), units.size());
            if (deck1Numbers == null || deck2Numbers == null) {
                return;
            }
            deck1 = new Deck(units, deck1Numbers, randomGenerator);
            deck2 = new Deck(units, deck2Numbers, randomGenerator);
        }

        String team1Name = ArgumentsHandler.getTeamData(argumentMap, ConfigArguments.TEAM1_SYMBOLS.getKey(), PLAYER_STANDARD_SYMBOL);
        String team2Name = ArgumentsHandler.getTeamData(argumentMap, ConfigArguments.TEAM2_SYMBOLS.getKey(), ENEMY_STANDARD_SYMBOL);
        VerbosityConfiguration verbosity = ArgumentsHandler.getVerbosityData(argumentMap, ConfigArguments.VERBOSITY_ARGUMENT.getKey());
        if (team1Name == null || team2Name == null || verbosity == null) {
            return;
        }
        Board board = new Board(boardSymbols, verbosity);
        FarmerKing farmerKing1 = new FarmerKing(FARMER_KING1_START_POSITION);
        FarmerKing farmerKing2 = new FarmerKing(FARMER_KING2_START_POSITION);
        Team team1 = new Team(team1Name, deck1, true, farmerKing1);
        Team team2 = new Team(team2Name, deck2, false, farmerKing2);

        CrownOfFarmLand crownOfFarmLand = new CrownOfFarmLand(board, team1, team2);
        CommandHandler handler = new CommandHandler(crownOfFarmLand);
        AIPlayer aiPlayer = new AIPlayer(team2, farmerKing2, randomGenerator, farmerKing1, board);
        crownOfFarmLand.setAiPlayer(aiPlayer);


        handler.handleUserInput();

    }
}