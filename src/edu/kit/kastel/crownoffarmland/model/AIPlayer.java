package edu.kit.kastel.crownoffarmland.model;

import edu.kit.kastel.crownoffarmland.game.Board;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarmLand;
import edu.kit.kastel.crownoffarmland.game.DuelInformation;
import edu.kit.kastel.crownoffarmland.game.MergeInformation;
import edu.kit.kastel.crownoffarmland.game.MoveInformation;
import edu.kit.kastel.crownoffarmland.game.MoveResolver;
import edu.kit.kastel.crownoffarmland.game.Team;
import edu.kit.kastel.crownoffarmland.units.FarmerKing;
import edu.kit.kastel.crownoffarmland.units.Unit;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Represents an Artificial Intelligence player for the Crown of Farmland game.
 * The AI evaluates the board state and executes turns including moving the King,
 * placing units, and moving regular units based on weighted scoring heuristics.
 * * @author unvkn
 */
public class AIPlayer {
    private Team team;
    private Board board;
    private FarmerKing farmerKing;
    private CrownOfFarmLand game;
    private FarmerKing enemyFarmerKing;
    private Random randomGenerator;
    private int[] rowPositions = {-1, -1, 0, 1, 1, 1, 0, -1};
    private int[] columnPositions = {0, 1, 1, 1, 0, -1, -1, -1};
    private int[] shortCrossx = {-1, 0, 1, 0};
    private int[] shortCrossy = {0, 1, 0, -1};
    int[] crossRow = new int[]{-1, 0, 1, 0, 0};
    int[] crossColumn = new int[]{0, 1, 0, -1, 0};
    boolean hasCardPlaced;
    private final GameExecutor executor = new GameExecutor();

    /**
     * Constructs a new AIPlayer.
     * * @param team the team controlled by this AI
     *
     * @param farmerKing      the FarmerKing unit of this AI
     * @param randomGenerator generator used for weighted random decisions
     * @param enemyFarmerKing the opponent's FarmerKing unit
     * @param board           the current state of the game board
     */
    public AIPlayer(Team team, FarmerKing farmerKing, Random randomGenerator, FarmerKing enemyFarmerKing, Board board) {
        this.team = team;
        this.farmerKing = farmerKing;
        this.randomGenerator = randomGenerator;
        this.enemyFarmerKing = enemyFarmerKing;
        this.board = board;
    }

    /**
     * Associates the AI with the main game controller.
     * * @param game the game controller instance
     */
    public void setGame(CrownOfFarmLand game) {
        this.game = game;
    }

    /**
     * Gets the team associated with this AI.
     * * @return the team object
     */
    public Team getTeam() {
        return team;
    }

    /**
     * Executes a full turn for the AI, consisting of King movement,
     * card placement, regular unit movement, and ending the turn.
     */
    public void turn() {
        hasCardPlaced = false;
        Coordinate position = farmerKing.getPosition();

        moveKing(position);
        placeCard(position);
        moveRegularUnit(position);
        endOfTurn();
    }

    /**
     * Concludes the AI's turn by yielding. If a card was placed, it yields normally.
     * Otherwise, it chooses a card from the hand to discard based on score.
     */
    private void endOfTurn() {
        if (hasCardPlaced) {
            executor.saveExecute(() -> game.yield(null));
        } else {
            List<Integer> scores = scoreOfHandCards();
            if (scores.size() > 1) {
                RandomWeightCalculator randomCard = new RandomWeightCalculator(scores, randomGenerator, true);
                int index = randomCard.getWeightedRandomSelection() + 1;
                executor.saveExecute(() -> game.yield(index));
            }
            executor.saveExecute(() -> game.yield(0));

        }
    }

    /**
     * Calculates the scores of all cards currently in the AI's hand based
     * on the sum of attack and defense values.
     * * @return a list of card scores
     */
    private List<Integer> scoreOfHandCards() {
        List<Integer> scores = new ArrayList<>();
        for (Unit unit : team.getOnHandCards()) {
            scores.add(unit.getAttackValue() + unit.getDefenseValue());
        }
        return scores;
    }

    /**
     * Sums all positive values in a given list.
     * * @param list the list of integers
     *
     * @return the sum of positive integers
     */
    private int sumOfList(List<Integer> list) {
        int sum = 0;
        for (int value : list) {
            if (value > 0) {
                sum += value;
            }
        }
        return sum;
    }

    /**
     * Orchestrates movement for all regular units belonging to the team
     * that haven't moved yet, evaluating the best move for each.
     * * @param position the reference position (initially the King's position)
     */
    private void moveRegularUnit(Coordinate position) {
        List<Unit> moveableUnits = new ArrayList<>(team.getPlacedUnits());
        moveableUnits.removeIf(unit -> unit == farmerKing || unit.getHasMovedThisTurn());

        while (!moveableUnits.isEmpty()) {

            List<UnitMoveEvaluation> evaluations = new ArrayList<>();
            int maxTotalScore = Integer.MIN_VALUE;

            for (Unit unit : moveableUnits) {
                List<Integer> scores = moveUnits(unit);
                int totalScore = sumOfList(scores);
                evaluations.add(new UnitMoveEvaluation(unit, scores, totalScore));

                if (totalScore > maxTotalScore) {
                    maxTotalScore = totalScore;
                }
            }
            List<UnitMoveEvaluation> bestEvaluations = new ArrayList<>();
            for (UnitMoveEvaluation evaluation : evaluations) {
                if (evaluation.totalScore() == maxTotalScore) {
                    bestEvaluations.add(evaluation);
                }
            }
            UnitMoveEvaluation chosenEvaluation;
            if (bestEvaluations.size() == 1) {
                chosenEvaluation = bestEvaluations.getFirst();
            } else {
                int tieBreakerIndex = randomGenerator.nextInt(bestEvaluations.size());
                chosenEvaluation = bestEvaluations.get(tieBreakerIndex);
            }
            moveableUnits.remove(chosenEvaluation.unit());
            makeMove(chosenEvaluation.unit(), chosenEvaluation.scores());
        }
    }

    /**
     * Executes a move or a block for a specific unit based on calculated scores.
     * * @param unit the unit to move
     *
     * @param moveScores calculated scores for potential moves
     */
    private void makeMove(Unit unit, List<Integer> moveScores) {
        boolean hasPositiveScore = false;
        for (int score : moveScores) {
            if (score > 0) {
                hasPositiveScore = true;
                break;
            }
        }

        game.processSelectedField(unit.getPosition());

        if (!hasPositiveScore) {
            executor.saveExecute(() -> game.setBlock());
        }

        RandomWeightCalculator randomMove = new RandomWeightCalculator(moveScores, randomGenerator, false);
        int selection = randomMove.getWeightedRandomSelection();

        if (selection == 4) {
            executor.saveExecute(() -> game.setBlock());
        } else if (selection == 5) {
            executor.saveExecute(() -> game.moveSelectedUnitTo(unit.getPosition()));
        } else {
            executor.saveExecute(() -> game.moveSelectedUnitTo(new Coordinate(
                    unit.getPosition().row() + crossRow[selection],
                    unit.getPosition().column() + crossColumn[selection]
            )));
        }
    }

    /**
     * Finds the highest attack value among enemy units in adjacent fields.
     * * @param position the position to check around
     *
     * @return the maximum attack value found
     */
    private int maximumAttackAround(Coordinate position) {
        int maximum = 0;
        for (int i = 0; i < shortCrossx.length; i++) {
            Coordinate targetPosition = new Coordinate(position.row() + rowPositions[i], position.column() + columnPositions[i]);
            if (isPositionValid(targetPosition)) {
                Unit targetUnit = board.getUnitAt(targetPosition);
                if (targetUnit != null && !team.isUnitInTeam(targetUnit) && maximum < targetUnit.getAttackValue()) {
                    maximum = targetUnit.getAttackValue();
                }
            }
        }
        return maximum;
    }

    /**
     * Identifies the indices of the highest values in a list.
     * * @param values list of scores
     *
     * @return list of indices containing the maximum score
     */
    private List<Integer> getGreatestIndices(List<Integer> values) {
        List<Integer> maximumScorePosition = new ArrayList<>();
        int maximumScore = Integer.MIN_VALUE;
        for (int i = 0; i < values.size(); i++) {
            int score = values.get(i);
            if (score == maximumScore) {
                maximumScorePosition.add(i);
            } else if (score > maximumScore) {
                maximumScore = score;
                maximumScorePosition = new ArrayList<>();
                maximumScorePosition.add(i);
            }
        }
        return maximumScorePosition;
    }

    /**
     * Generates a list of scores for potential movement directions for a unit,
     * including staying put (blocking or idle).
     * * @param unit the unit to evaluate
     *
     * @return a list of movement scores
     */
    private List<Integer> moveUnits(Unit unit) {
        List<Integer> scores = new ArrayList<>();
        int maximumAttack = maximumAttackAround(unit.getPosition());

        for (int i = 0; i < shortCrossx.length; i++) {
            int targetRow = unit.getPosition().row() + shortCrossx[i];
            int targetColumn = unit.getPosition().column() + shortCrossy[i];
            Coordinate position = new Coordinate(targetRow, targetColumn);
            if (isPositionValid(position)) {
                scores.add(calculateMoveScore(position, unit));
            } else {
                scores.add(Integer.MIN_VALUE);
            }
        }
        scores.add(Math.max(0, (unit.getDefenseValue() - maximumAttack) / 100));
        scores.add(Math.max(0, (unit.getAttackValue() - maximumAttack) / 100));
        return scores;
    }

    /**
     * Attempts to place a card from the hand onto a field adjacent to the King
     * based on board density and card availability.
     * * @param position the King's position
     */
    private void placeCard(Coordinate position) {
        int[] unitsAround = getNumberUnitsAround(position, crossRow, crossColumn, true);
        if (!team.getOnHandCards().isEmpty() || unitsAround[0] + unitsAround[1] < 8) {
            selectField(position);
            executor.saveExecute(() -> game.placeCards(selectHandCard(team.getOnHandCards())));
            hasCardPlaced = true;
        }
    }

    /**
     * Selects a card from the hand to be played, weighted by attack value.
     * * @param handCards the cards currently in hand
     *
     * @return an array containing the index of the selected card as a string
     */
    private Integer[] selectHandCard(List<Unit> handCards) {
        int selection = 0;
        if (handCards.size() > 1) {
            RandomWeightCalculator randomMove = new RandomWeightCalculator(createWeightedHandList(handCards), randomGenerator, false);
            selection = randomMove.getWeightedRandomSelection();
        }
        return new Integer[]{selection + 1};
    }

    /**
     * Creates a weighted list of integers based on the attack values of hand cards.
     * * @param handCards the list of units in hand
     *
     * @return list of attack values for weighting
     */
    private static List<Integer> createWeightedHandList(List<Unit> handCards) {
        List<Integer> weightedHandCards = new ArrayList<>();
        for (Unit handCard : handCards) {
            weightedHandCards.add(handCard.getAttackValue());
        }
        return weightedHandCards;
    }

    /**
     * Calculates the heuristic score of a coordinate for placement, considering
     * distance to enemy King and surrounding units.
     * * @param position the coordinate to evaluate
     *
     * @return the calculated score
     */
    private int calculateScore(Coordinate position) {
        Coordinate enemyKingPosition = board.getPositionOfUnit(enemyFarmerKing);
        int steps = getManhattanDistanceToEnemyKing(position, enemyKingPosition.row(), enemyKingPosition.column());
        int[] numberUnitsAround = getNumberUnitsAround(position, shortCrossx, shortCrossy, true);
        return -steps + 2 * numberUnitsAround[1] - numberUnitsAround[0];
    }

    /**
     * Evaluates the score of moving a unit to a specific coordinate,
     * considering outcomes like merges, duels, and strategic positioning.
     * * @param position the target coordinate
     *
     * @param unit the moving unit
     * @return the calculated move score
     */
    private int calculateMoveScore(Coordinate position, Unit unit) {
        MoveResolver moveResolver = new MoveResolver(position, unit, board.getUnitAt(position), team);
        MoveInformation information = moveResolver.resolveMove(unit.isBlocking(), unit.getPosition());
        int score;
        MergeInformation mergeInformation = information.mergeInformation();
        DuelInformation duelInformation = information.duelInformation();
        if (mergeInformation != null) {
            int unitStatValue = unit.getAttackValue() + unit.getDefenseValue();
            if (mergeInformation.wasSuccessful()) {
                score = mergeInformation.fusedUnit().getAttackValue() + mergeInformation.fusedUnit().getDefenseValue() - unitStatValue;
            } else {
                score = -unitStatValue;
            }
        } else if (duelInformation != null) {
            Unit targetUnit = duelInformation.defender();
            if (targetUnit.getTeam().isUnitFarmerKing(targetUnit)) {
                score = unit.getAttackValue();
            } else if (duelInformation.defenderWasFlipped()) {
                score = unit.getAttackValue() - 500;
            } else if (targetUnit.isBlocking()) {
                score = unit.getAttackValue() - targetUnit.getDefenseValue();
            } else {
                score = 2 * (unit.getAttackValue() - targetUnit.getAttackValue());

            }
        } else {
            Coordinate enemyKingPosition = board.getPositionOfUnit(enemyFarmerKing);
            int steps = getManhattanDistanceToEnemyKing(position, enemyKingPosition.row(), enemyKingPosition.column());
            int[] numberUnitsAround = getNumberUnitsAround(position, shortCrossx, shortCrossy, true);
            score = 10 * steps - numberUnitsAround[1];
        }
        return score;
    }

    /**
     * Heuristic for King movement, balancing safety (allied units)
     * vs risk (enemy units) and proximity to the goal.
     * * @param position the target coordinate
     *
     * @param distance distance penalty/multiplier
     * @return the calculated score for King movement
     */
    private int calculateMoveKingScore(Coordinate position, int distance) {
        Unit unit = board.getUnitAt(position);
        int fellowPresent = (unit == null || unit == farmerKing) ? 0 : 1;
        int[] numberUnitsAround = getNumberUnitsAround(position, rowPositions, columnPositions, false);
        return numberUnitsAround[0] - 2 * numberUnitsAround[1] - distance - 3 * fellowPresent;
    }

    /**
     * Selects and processes the best adjacent field for card placement.
     * * @param position the current position of the King
     */
    private void selectField(Coordinate position) {
        List<Integer> scores = new ArrayList<>();
        for (int i = 0; i < rowPositions.length; i++) {
            Coordinate targetPosition = new Coordinate(position.row() + rowPositions[i], position.column() + columnPositions[i]);
            if (isPositionValid(targetPosition)) {
                scores.add(calculateScore(targetPosition));

            } else {
                scores.add(Integer.MIN_VALUE);
            }
        }
        List<Integer> maximumScorePosition = getGreatestIndices(scores);
        int index = maximumScorePosition.getFirst();
        if (maximumScorePosition.size() > 1) {
            int i = randomWeightSelection(maximumScorePosition.size());
            index = maximumScorePosition.get(i);
        }
        Coordinate targetPosition = new Coordinate(position.row() + rowPositions[index], position.column() + columnPositions[index]);
        game.processSelectedField(targetPosition);

    }

    /**
     * Calculates the Manhattan distance between a position and the enemy King.
     * * @param position the current coordinate
     *
     * @param kingRow    enemy King's row
     * @param kingColumn enemy King's column
     * @return the Manhattan distance
     */
    private int getManhattanDistanceToEnemyKing(Coordinate position, int kingRow, int kingColumn) {
        return Math.abs(position.row() - kingRow) + Math.abs(position.column() - kingColumn);

    }

    /**
     * Evaluates and executes the movement for the FarmerKing unit.
     * * @param position the King's current position
     */
    private void moveKing(Coordinate position) {
        List<Integer> scores = new ArrayList<>();

        for (int i = 0; i < crossRow.length; i++) {
            int distance = (crossRow[i] == 0 && crossColumn[i] == 0) ? 0 : 1;
            Coordinate targetPosition = new Coordinate(position.row() + crossRow[i], position.column() + crossColumn[i]);
            if (isPositionValid(targetPosition)) {
                scores.add(calculateMoveKingScore(targetPosition, distance));
            } else {
                scores.add(Integer.MIN_VALUE);
            }
        }
        List<Integer> maximumScorePosition = getGreatestIndices(scores);
        int positionIndex = maximumScorePosition.getFirst();
        if (maximumScorePosition.size() > 1) {
            positionIndex = maximumScorePosition.get(randomWeightSelection(maximumScorePosition.size()));
        }
        makeKingMove(positionIndex, position);
    }

    /**
     * Helper to select a random index given a size, used for tie-breaking.
     * * @param size number of choices
     *
     * @return the selected index
     */
    private int randomWeightSelection(int size) {
        if (size == 1) {
            return 0;
        }
        List<Integer> orderedWeight = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            orderedWeight.add(1);
        }
        RandomWeightCalculator randomMove = new RandomWeightCalculator(orderedWeight, randomGenerator, false);
        return randomMove.getWeightedRandomSelection();
    }

    /**
     * Communicates the chosen King movement to the game controller.
     * * @param positionIndex index corresponding to the chosen direction
     *
     * @param position the King's current position
     */
    private void makeKingMove(int positionIndex, Coordinate position) {
        executor.saveExecute(() -> game.processSelectedField(position));
        executor.saveExecute(() -> game.moveSelectedUnitTo(new Coordinate(position.row() + crossRow[positionIndex], position.column() + crossColumn[positionIndex])));
    }

    /**
     * Checks if a coordinate is within the board's boundaries (7x7).
     * * @param position the coordinate to check
     *
     * @return true if valid, false otherwise
     */
    private boolean isPositionValid(Coordinate position) {
        int row = position.row();
        int column = position.column();
        return row >= 0 && row <= 6 && column >= 0 && column <= 6;
    }

    /**
     * Counts the number of allied and enemy units in specified relative directions.
     * * @param position the origin position
     *
     * @param positionsRow    relative row offsets
     * @param positionsColumn relative column offsets
     * @param kingCounts      whether the King unit should be included in the count
     * @return an array where index 0 is allied count and index 1 is enemy count
     */
    private int[] getNumberUnitsAround(Coordinate position, int[] positionsRow, int[] positionsColumn, boolean kingCounts) {
        int[] numberOfUnits = new int[2];
        for (int i = 0; i < positionsRow.length; i++) {
            Coordinate targetPosition = new Coordinate(position.row() + positionsRow[i], position.column() + positionsColumn[i]);
            if (isPositionValid(targetPosition)) {
                Unit unit = board.getUnitAt(targetPosition);
                if (unit != null && (unit != farmerKing || kingCounts)) {
                    if (team.isUnitInTeam(unit)) {
                        numberOfUnits[0] += 1;
                    } else {
                        numberOfUnits[1] += 1;
                    }
                }
            }
        }
        return numberOfUnits;
    }


}