package edu.kit.kastel.crownoffarmland.model;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidGameArgumentException;
import edu.kit.kastel.crownoffarmland.exceptions.InvalidMoveException;
import edu.kit.kastel.crownoffarmland.game.Board;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarm;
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

public class AIPlayer {
    private Team team;
    private Board board;
    private FarmerKing farmerKing;
    private CrownOfFarm game;
    private FarmerKing enemyFarmerKing;
    private Random randomGenerator;
    private int[] rowPositions = {-1, -1, 0, 1, 1, 1, 0, -1};
    private int[] columnPositions = {0, 1, 1, 1, 0, -1, -1, -1};
    private int[] shortCrossx = {-1, 0, 1, 0};
    private int[] shortCrossy = {0, 1, 0, -1};
    int[] crossRow = new int[]{-1, 0, 1, 0, 0};
    int[] crossColumn = new int[]{0, 1, 0, -1, 0};
    boolean hasCardPlaced;

    public AIPlayer(Team team, FarmerKing farmerKing, Random randomGenerator, FarmerKing enemyFarmerKing, Board board) {
        this.team = team;
        this.farmerKing = farmerKing;
        this.randomGenerator = randomGenerator;
        this.enemyFarmerKing = enemyFarmerKing;
        this.board = board;
    }

    public void setGame(CrownOfFarm game) {
        this.game = game;
    }

    public Team getTeam() {
        return team;
    }

    public void turn(Unit[][] unitBoard) {
        hasCardPlaced = false;
        Coordinate position = farmerKing.getPosition();

        moveKing(unitBoard, position);
        placeCard(unitBoard, position);
        moveRegularUnit(unitBoard, position);
        endOfTurn();
    }
    private void endOfTurn() {
        try {
            if (hasCardPlaced) {
                game.yield(null);
            } else {
                int index = 0;
                List<Integer> scores = scoreOfHandCards();
                if (scores.size() > 1) {
                    RandomWeightCalculator randomCard = new RandomWeightCalculator(scores, randomGenerator, true);
                    index = randomCard.getWeightedRandomSelection();
                }
                game.yield(index + 1);
            }
        } catch (InvalidGameArgumentException exception) {
            System.out.println(exception.getMessage());
        }
    }
    private List<Integer> scoreOfHandCards() {
        List<Integer> scores = new ArrayList<>();
        for (Unit unit: team.getOnHandCards()) {
            scores.add(unit.getAttackValue() + unit.getDefenseValue());
        }
        return scores;
    }
    private int sumOfList(List<Integer> list) {
        int sum = 0;
        for (int value: list) {
            if (value > 0) {
                sum += value;
            }
        }
        return sum;
    }
    private void moveRegularUnit(Unit[][] unitBoard, Coordinate position) {
        List<Unit> moveableUnits = new ArrayList<>(team.getPlacedUnits());
        moveableUnits.removeIf(unit -> unit == farmerKing || unit.getHasMovedThisTurn());

        while (!moveableUnits.isEmpty()) {

            List<UnitMoveEvaluation> evaluations = new ArrayList<>();
            int maxTotalScore = Integer.MIN_VALUE;

            for (Unit unit : moveableUnits) {
                List<Integer> scores = moveUnits(unitBoard, unit);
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
            makeMove(chosenEvaluation.unit(), chosenEvaluation.scores(), unitBoard);
        }
    }
    private void makeMove(Unit unit,List<Integer> moveScores, Unit[][] unitBoard) {
        boolean hasPositiveScore = false;
        for (int score : moveScores) {
            if (score > 0) {
                hasPositiveScore = true;
                break;
            }
        }

        game.processSelectedField(unit.getPosition());

        if (!hasPositiveScore) {
            try {
                game.setBlock();
            } catch (InvalidGameArgumentException exception) {
                System.out.println(exception.getMessage());
            }
            return;
        }

        RandomWeightCalculator randomMove = new RandomWeightCalculator(moveScores, randomGenerator, false);
        int selection = randomMove.getWeightedRandomSelection();

        try {
            if (selection == 4) {
                game.setBlock();
            } else if (selection == 5) {
                game.moveSelectedUnitTo(unit.getPosition());
            } else {
                Coordinate newPosition = new Coordinate(
                        unit.getPosition().row() + crossRow[selection],
                        unit.getPosition().column() + crossColumn[selection]
                );
                game.moveSelectedUnitTo(newPosition);
            }
        } catch (InvalidGameArgumentException | InvalidMoveException exception) {
            System.out.println(exception.getMessage());
        }
    }
    private int maximumAttackAround(Coordinate position, Unit[][] unitBoard) {
        int maximum = 0;
        for (int i = 0; i < shortCrossx.length; i++) {
            int targetRow = position.row() + rowPositions[i];
            int targetColumn = position.column() + columnPositions[i];
            if (isPositionValid(targetRow, targetColumn)) {
                Unit targetUnit = unitBoard[targetRow][targetColumn];
                if (targetUnit != null && !team.isUnitInTeam(targetUnit) && maximum < targetUnit.getAttackValue()) {
                    maximum = targetUnit.getAttackValue();
                }
            }
        }
        return maximum;
    }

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
        return  maximumScorePosition;
    }

    private List<Integer> moveUnits(Unit[][] unitBoard, Unit unit) {
        List<Integer> scores = new ArrayList<>();
        int maximumAttack = maximumAttackAround(unit.getPosition(), unitBoard);

        for (int i = 0; i < shortCrossx.length; i++) {
            int targetRow = unit.getPosition().row() + shortCrossx[i];
            int targetColumn = unit.getPosition().column() + shortCrossy[i];
            Coordinate position = new Coordinate(targetRow, targetColumn);
            if (isPositionValid(targetRow, targetColumn)) {
                scores.add(calculateMoveScore(position, unitBoard, unit));
            } else {
                scores.add(Integer.MIN_VALUE);
            }
        }
        scores.add(Math.max(0, (unit.getDefenseValue() - maximumAttack) / 100));
        scores.add(Math.max(0, (unit.getAttackValue() - maximumAttack) / 100));
        return scores;
    }
    private void placeCard(Unit[][] unitBoard, Coordinate position) {
        int[] unitsAround = getNumberUnitsAround(position.row(), position.column(), unitBoard, crossRow, crossColumn, true);
        if (!team.getOnHandCards().isEmpty() || unitsAround[0] + unitsAround[1] < 8) {
            selectField(unitBoard, position);
            try {
                game.placeCards(selectHandCard(team.getOnHandCards()));
            } catch (InvalidGameArgumentException exception) {
                System.out.println(exception.getMessage());
            }
            hasCardPlaced = true;
        }
    }

    private String[] selectHandCard(List<Unit> handCards) {
        int selection = 0;
        if (handCards.size() > 1) {
            RandomWeightCalculator randomMove = new RandomWeightCalculator(createWeightedHandList(handCards), randomGenerator, false);
            selection = randomMove.getWeightedRandomSelection();
        }
        return new String[] {String.valueOf(selection + 1)};
    }

    private static List<Integer> createWeightedHandList(List<Unit> handCards) {
        List<Integer> weightedHandCards = new ArrayList<>();
        for (Unit handCard : handCards) {
            weightedHandCards.add(handCard.getAttackValue());
        }
        return weightedHandCards;
    }
    private int calculateScore(int row, int column, Unit[][] unitBoard) {
        Coordinate enemyKingPosition = board.getPositionOfUnit(enemyFarmerKing);
        int steps = getManhattanDistanceToEnemyKing(row, column, enemyKingPosition.row(), enemyKingPosition.column());
        int[] numberUnitsAround = getNumberUnitsAround(row, column, unitBoard, shortCrossx, shortCrossy, true);
        return -steps + 2 * numberUnitsAround[1] - numberUnitsAround[0];
    }


    private int calculateMoveScore(Coordinate position, Unit[][] unitBoard, Unit unit) {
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
            int steps = getManhattanDistanceToEnemyKing(position.row(), position.column(), enemyKingPosition.row(), enemyKingPosition.column());
            int[] numberUnitsAround = getNumberUnitsAround(position.row(), position.column(), unitBoard, shortCrossx, shortCrossy, true);
            score = 10 * steps - numberUnitsAround[1];
        }
        return score;
    }





    private int calculateMoveKingScore(int row, int column, int distance, Unit[][] unitBoard) {
        Unit unit = unitBoard[row][column];
        int fellowPresent = (unit == null || unit == farmerKing) ? 0 : 1;
        int[] numberUnitsAround = getNumberUnitsAround(row, column, unitBoard, rowPositions, columnPositions, false);
        return  numberUnitsAround[0] - 2 * numberUnitsAround[1] - distance - 3 * fellowPresent;
    }
    private void selectField(Unit[][] unitBoard, Coordinate position) {
        List<Integer> scores = new ArrayList<>();
       // System.out.println("select: " + position.toString());
        for (int i = 0; i < rowPositions.length; i++) {
            int targetRow = position.row() + rowPositions[i];
            int targetColumn = position.column() + columnPositions[i];
            if (isPositionValid(targetRow, targetColumn)) {
                Coordinate targetPosition = new Coordinate(targetRow, targetColumn);
                scores.add(calculateScore(targetRow, targetColumn, unitBoard));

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

    private int getManhattanDistanceToEnemyKing(int row, int column, int kingRow, int kingColumn) {
        return Math.abs(row - kingRow) + Math.abs(column - kingColumn);

    }

    private void moveKing(Unit[][] unitBoard, Coordinate position) {
        List<Integer> scores = new ArrayList<>();

        for (int i = 0; i < crossRow.length; i++) {
            int distance = (crossRow[i] == 0 && crossColumn[i] == 0) ? 0 : 1;
            int targetRow = position.row() + crossRow[i];
            int targetColumn = position.column() + crossColumn[i];
            if (isPositionValid(targetRow, targetColumn)) {
                scores.add(calculateMoveKingScore(targetRow, targetColumn, distance, unitBoard));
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

    private void makeKingMove(int positionIndex, Coordinate position) {
        try {
            game.processSelectedField(position);

            Coordinate newPosition = new Coordinate(position.row() + crossRow[positionIndex], position.column() + crossColumn[positionIndex]);
            game.moveSelectedUnitTo(newPosition);
        } catch (InvalidGameArgumentException exception) {
            System.out.println(exception.getMessage());
        }
    }

    private boolean isPositionValid(int row, int column) {
        return row >= 0 && row <= 6 && column >= 0 && column <= 6;
    }

    private int[] getNumberUnitsAround(int row, int column, Unit[][] unitBoard, int[] positionsRow, int[] positionsColumn, boolean kingCounts) {
        int[] numberOfUnits = new int[2];
        for (int i = 0; i < positionsRow.length; i++) {
            int targetRow = row + positionsRow[i];
            int targetColumn = column + positionsColumn[i];
            if (isPositionValid(targetRow, targetColumn)) {
                Unit unit = unitBoard[targetRow][targetColumn];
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
