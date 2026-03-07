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
import edu.kit.kastel.crownoffarmland.game.YieldInformation;
import edu.kit.kastel.crownoffarmland.io.GameEventListener;
import edu.kit.kastel.crownoffarmland.io.commands.YieldCommand;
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
    private GameEventListener eventListener;
    private Random randomGenerator;
    private int[] rowPositions = {-1, -1, 0, 1, 1, 1, 0, -1};
    private int[] columnPositions = {0, 1, 1, 1, 0, -1, -1, -1};
    private int[] shortCrossx = {-1, 0, 1, 0};
    private int[] shortCrossy = {0, 1, 0, -1};
    int[] crossRow = new int[]{-1, 0, 1, 0, 0};
    int[] crossColumn = new int[]{0, 1, 0, -1, 0};

    public AIPlayer(Team team, FarmerKing farmerKing, Random randomGenerator, FarmerKing enemyFarmerKing, Board board, GameEventListener eventListener) {
        this.team = team;
        this.farmerKing = farmerKing;
        this.randomGenerator = randomGenerator;
        this.enemyFarmerKing = enemyFarmerKing;
        this.board = board;
        this.eventListener = eventListener;
    }

    public void setGame(CrownOfFarm game) {
        this.game = game;
    }

    public Team getTeam() {
        return team;
    }

    public void turn(Unit[][] unitBoard) {
        Coordinate position = farmerKing.getPosition();
        eventListener.onEventTriggered("hand" );

        moveKing(unitBoard, position);
        placeCard(unitBoard, position);
        moveRegularUniti(unitBoard, position);
        try {
            YieldInformation information = game.yield(null);
            YieldCommand.printYieldInformation(information);
            game.startNextTurn();
        } catch (InvalidGameArgumentException exception) {
            System.out.println(exception.getMessage());
        }
    }
    private int sumOfList(List<Integer> list) {
        int sum = 0;
        for (int value: list) {
            sum += value;
        }
        return sum;
    }
    private void moveRegularUniti(Unit[][] unitBoard, Coordinate position) {
        List<Unit> moveableUnits = team.getPlacedUnits();
        while (!moveableUnits.isEmpty()) {
            moveableUnits = team.getPlacedUnits();
            List<Integer> scores = new ArrayList<>();
            for (Unit unit : moveableUnits) {
                if (unit == farmerKing || unit.getHasMovedThisTurn()) {
                    moveableUnits.remove(unit);
                } else {
                    scores.add(sumOfList(moveUnits(unitBoard, unit)));
                }
            }

            List<Integer> maximumScorePosition = getGreatestIndices(scores);
            int i = randomWeightSelection(maximumScorePosition.size());
            int index = maximumScorePosition.get(i);
            makeMove(moveableUnits.get(index), unitBoard);
        }

    }
    private void makeMove(Unit unit, Unit[][] unitBoard) {
        List<Integer> moveScores = moveUnits(unitBoard, unit);
        List<Integer> greatestScore = getGreatestIndices(moveScores);
        int i = randomWeightSelection(greatestScore.size());
        int index = greatestScore.get(i);

        eventListener.onEventTriggered("select " + unit.getPosition().toString());
        Coordinate newPosition;
        if (index == 5 || greatestScore.getFirst() < 0) {
            eventListener.onEventTriggered("block");
        } else if (index == 4) {
            eventListener.onEventTriggered("move " + unit.getPosition().toString());
        } else {
            newPosition = new Coordinate(unit.getPosition().row() + crossRow[index], unit.getPosition().column() + crossColumn[index]);
            eventListener.onEventTriggered("move " + newPosition.toString());
        }

    }
    private int maximumAttackAround(Coordinate position, Unit[][] unitBoard) {
        int maximum = 0;
        for (int i = 0; i < shortCrossx.length; i++) {
            int targetRow = position.row()+ rowPositions[i];
            int targetColumn = position.column() + columnPositions[i];
            Unit targetUnit = unitBoard[targetRow][targetColumn];
            if (targetUnit !=  null && team.isUnitInTeam(targetUnit) && maximum < targetUnit.getAttackValue()) {
                maximum = targetUnit.getAttackValue();
            }
        }
        return maximum;
    }

    private List<Integer> getGreatestIndices(List<Integer> values) {
        List<Integer> maximumScorePosition = new ArrayList<>();
        int maximumScore = -100;
        for (int i = 0; i < values.size(); i++) {
            int score = values.get(i);
            if (score == maximumScore) {
                maximumScorePosition.add(i);
            } else if (score > maximumScore) {
                maximumScore = score;
                maximumScorePosition = new ArrayList<>(i);
            }
        }
        return  maximumScorePosition;
    }

    private List<Integer> moveUnits(Unit[][] unitBoard, Unit unit) {
        List<Integer> scores = new ArrayList<>();
        int maximumAttack = maximumAttackAround(unit.getPosition(), unitBoard);
        scores.add(Math.max(0, (unit.getDefenseValue() - maximumAttack) / 100));
        scores.add(Math.max(0, maximumAttack));
        for (int i = 0; i < shortCrossx.length; i++) {
            int targetRow = unit.getPosition().row() + rowPositions[i];
            int targetColumn = unit.getPosition().column() + columnPositions[i];
            Coordinate position = new Coordinate(targetRow, targetColumn);
            if (isPositionValid(targetRow, targetColumn)) {
                scores.add(calculateMoveScore(position, unitBoard, unit));
            }
        }
        return scores;
    }
    private void placeCard(Unit[][] unitBoard, Coordinate position) {
        int[] unitsAround = getNumberUnitsAround(position.row(), position.column(), unitBoard, crossRow, crossColumn, true);
        if (!team.getOnHandCards().isEmpty() || unitsAround[0] + unitsAround[1] < 8) {
            selectField(unitBoard, position);
            eventListener.onEventTriggered("place " + selectHandCard(team.getOnHandCards()));
        }
    }

    private String selectHandCard(List<Unit> handCards) {
        RandomWeightCalculator randomMove = new RandomWeightCalculator(createWeightedHandList(handCards), randomGenerator);
        int selection = randomMove.getWeightedRandomSelection();
        System.out.println(selection);
        return String.valueOf(selection + 1);
    }

    private List<Integer> createWeightedHandList(List<Unit> handCards) {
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
        int score = 0;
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
            } else if (targetUnit.isBlocking()) { //ka obs noch blockt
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
        System.out.println(" fell: " + numberUnitsAround[0] + " enemys " + numberUnitsAround[1] + " dist " + distance + " fellowPres  " + fellowPresent);
        return  numberUnitsAround[0] - 2 * numberUnitsAround[1] - distance - 3 * fellowPresent;
    }
    private void selectField(Unit[][] unitBoard, Coordinate position) {
        List<Integer> scores = new ArrayList<>();
        for (int i = 0; i < rowPositions.length; i++) {
            int targetRow = position.row() + rowPositions[i];
            int targetColumn = position.column() + columnPositions[i];
            if (isPositionValid(targetRow, targetColumn)) {
                scores.add(calculateScore(targetRow, targetColumn, unitBoard));

                //Coordinate targetPosition = new Coordinate(targetRow, targetColumn);
                //System.out.println(targetPosition.toString() + " " + score); // nur für print
            }
        }
        List<Integer> maximumScorePosition = getGreatestIndices(scores);
        int i = randomWeightSelection(maximumScorePosition.size());
        int index = maximumScorePosition.get(i);
        //System.out.println(index);
        Coordinate targetPosition = new Coordinate(position.row() + rowPositions[index], position.column() + columnPositions[index]);
        eventListener.onEventTriggered("select " + targetPosition.toString());
        System.out.println(targetPosition.toString());
    }

    private int getManhattanDistanceToEnemyKing(int row, int column, int kingRow, int kingColumn) {
        return Math.abs(row - kingRow) + Math.abs(column - kingColumn) - 1;

    }

    private void moveKing(Unit[][] unitBoard, Coordinate position) {
        List<Integer> scores = new ArrayList<>();

        for (int i = 0; i < crossRow.length; i++) {
            int distance = (crossRow[i] == 0 && crossColumn[i] == 0) ? 0 : 1;
            int targetRow = position.row() + crossRow[i];
            int targetColumn = position.column() + crossColumn[i];
            if (isPositionValid(targetRow, targetColumn)) {
                scores.add(calculateMoveKingScore(targetRow, targetColumn, distance, unitBoard));
            }
        }
        List<Integer> maximumScorePosition = getGreatestIndices(scores);
        int positionIndex = maximumScorePosition.get(randomWeightSelection(maximumScorePosition.size()));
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
        RandomWeightCalculator randomMove = new RandomWeightCalculator(orderedWeight, randomGenerator);
        return randomMove.getWeightedRandomSelection();
    }

    private void makeKingMove(int positionIndex, Coordinate position) {
        eventListener.onEventTriggered("select " + position.toString());
        Coordinate newPosition = new Coordinate(position.row() + crossRow[positionIndex], position.column() + crossColumn[positionIndex]);
        eventListener.onEventTriggered("move " + newPosition.toString());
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
