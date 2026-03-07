package edu.kit.kastel.crownoffarmland.model;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidGameArgumentException;
import edu.kit.kastel.crownoffarmland.exceptions.InvalidMoveException;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarm;
import edu.kit.kastel.crownoffarmland.game.MoveInformation;
import edu.kit.kastel.crownoffarmland.game.PlaceInformation;
import edu.kit.kastel.crownoffarmland.game.Team;
import edu.kit.kastel.crownoffarmland.game.YieldInformation;
import edu.kit.kastel.crownoffarmland.io.PrintMoveEvent;
import edu.kit.kastel.crownoffarmland.io.PrintPlaceEvent;
import edu.kit.kastel.crownoffarmland.io.ShowUnit;
import edu.kit.kastel.crownoffarmland.io.commands.YieldCommand;
import edu.kit.kastel.crownoffarmland.units.FarmerKing;
import edu.kit.kastel.crownoffarmland.units.Unit;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static edu.kit.kastel.crownoffarmland.io.commands.YieldCommand.printYieldInformation;

public class AIPlayer {
    private final Team team;
    private final FarmerKing farmerKing;
    private CrownOfFarm game;
    private final FarmerKing enemyFarmerKing; // change
    private final Random randomGenerator;
    private final int[] rowPositions = {1,  1,  0, -1, -1, -1,  0,  1};
    private final int[] columnPositions = {0,  1,  1,  1,  0, -1, -1, -1};
    private final int[] crossRow = {0, 0, 1, -1};
    private final int[] crossColumn = {1, -1, 0, 0};
    private int[] crossx = new int[] {0, 1,0,-1,0};
    private int[] crossy = new int[] {1, 0,-1,0,0};
    public AIPlayer(Team team, FarmerKing farmerKing, Random randomGenerator, FarmerKing enemyFarmerKing) {
        this.team = team;
        this.farmerKing = farmerKing;
        this.randomGenerator = randomGenerator;
        this.enemyFarmerKing = enemyFarmerKing;
    }
    public void setGame(CrownOfFarm game) {
        this.game = game;
    }
    public Team getTeam() {
        return team;
    }
    public void turn(Unit[][] unitBoard) {
        int row = farmerKing.getRow();
        int column = farmerKing.getColumn();
        moveKing(unitBoard, row, column);
        if (!team.getOnHandCards().isEmpty()) {
            Coordinate position = placeHandCards(unitBoard, row, column);
            game.processSelectedField(position);
            System.out.println(position.toString());
            try {
                String[] index = selectHandCard(team.getOnHandCards());
                System.out.println(index[0]);
                PlaceInformation information = game.placeCards(index);
                PrintPlaceEvent printPlaceEvent = new PrintPlaceEvent(information);
                printPlaceEvent.printPlacedUnits();
                game.printBoard();
                ShowUnit.printShowUnit(game.showSelectedField());
            } catch (InvalidGameArgumentException exception) {
                System.out.println(exception.getMessage());
            }
        }
        try {
            YieldInformation information = game.yield(null);
            YieldCommand.printYieldInformation(information);
            game.startNextTurn();
        } catch (InvalidGameArgumentException exception) {
            System.out.println(exception.getMessage());
        }
    }
    private String[] selectHandCard(List<Unit> handCards) {
        RandomWeightCalculator randomMove = new RandomWeightCalculator(createWeightedHandList(handCards), randomGenerator);
        return new String[] {String.valueOf(randomMove.getWeightedRandomSelection() + 1)};
    }
    private List<Integer> createWeightedHandList(List<Unit> handcards) {
        List<Integer> weightedHandCards = new ArrayList<>();
        for (int i = 0; i < handcards.size(); i++) {
            weightedHandCards.add(handcards.get(i).getAttackValue());
        }
        return weightedHandCards;
    }
    private Coordinate placeHandCards(Unit[][] unitBoard, int row, int column) {
        List<Integer> maximumScorePosition = new ArrayList<>();
        int maximumScore = -100;
        for (int i = 0; i < rowPositions.length; i++) {
            int targetRow = row + rowPositions[i];
            int targetColumn = column + columnPositions[i];
            if (isPositionValid(targetRow, targetColumn)) {
                Coordinate enemyKingPosition = game.getPositionOfUnit(enemyFarmerKing);
                int steps = getManhattanDistanceToEnemyKing(targetRow, targetColumn, enemyKingPosition.row(), enemyKingPosition.column());
                int[] numberUnitsAround = getNumberUnitsAround(targetRow, targetColumn, unitBoard, crossRow, crossColumn, true);
                int score = -steps + 2 * numberUnitsAround[1] - numberUnitsAround[0];
                Coordinate position = new Coordinate(targetRow, targetColumn);
                System.out.println(position.toString() + " " + score);
                if (score == maximumScore) {
                    maximumScorePosition.add(i);
                } else if (score > maximumScore) {
                    maximumScore = score;
                    maximumScorePosition = new ArrayList<>();
                    maximumScorePosition.add(i);
                }
            }
        }
        int index = 0;
        if (maximumScorePosition.size() != 1) {
            List<Integer> orderedWeight = new ArrayList<>();
            for (int i = 0; i < maximumScorePosition.size(); i++) {
                orderedWeight.add(i);
            }
            RandomWeightCalculator randomMove = new RandomWeightCalculator(orderedWeight, randomGenerator);
            index = maximumScorePosition.get(randomMove.getWeightedRandomSelection());
            System.out.println(index);
        }
        return new Coordinate(row + rowPositions[index], column + columnPositions[index]);
    }
    private int getManhattanDistanceToEnemyKing(int row, int column, int kingRow, int kingColumn) {
        return Math.abs(row - kingRow) + Math.abs(column - kingColumn) - 1;

    }
    private void moveKing(Unit[][] unitBoard, int row, int column) {
        List<Integer> maximumScorePosition = new ArrayList<>();
        int maximumScore = -100;
        for (int i = 0; i < crossx.length; i++) {
            int distance = (crossx[i] == 0 && crossy[i] == 0) ? 0: 1;
            int targetRow = row + crossx[i];
            int targetColumn = column + crossy[i];
            if (isPositionValid(targetRow, targetColumn)) {
                Unit unit = unitBoard[targetRow][targetColumn];
                int fellowPresent = (unit == null || unit == farmerKing) ? 0: 1;
                int[] numberUnitsAround = getNumberUnitsAround(targetRow, targetColumn, unitBoard, rowPositions, columnPositions, false);
                System.out.println(" fell: " + numberUnitsAround[0] + " enemys " + numberUnitsAround[1] + " dist " + distance + " fellowPres  " + fellowPresent);
                int score = numberUnitsAround[0] - 2 * numberUnitsAround[1] - distance - 3 * fellowPresent;
                System.out.println(score);
                if (score == maximumScore) {
                    maximumScorePosition.add(i);
                } else if (score > maximumScore) {
                    maximumScore = score;
                    maximumScorePosition = new ArrayList<>();
                    maximumScorePosition.add(i);
                }
            }
        }

        int index = 0;
        if (maximumScorePosition.size() != 1) {
            List<Integer> orderedWeight = new ArrayList<>();
            for (int i = 0; i < maximumScorePosition.size(); i++) {
                orderedWeight.add(i);
            }
            RandomWeightCalculator randomMove = new RandomWeightCalculator(orderedWeight, randomGenerator);
            index = randomMove.getWeightedRandomSelection();
        }
        makeMove(maximumScorePosition.get(index), row, column);
    }
    private void makeMove(int positionIndex, int row, int column) {
        game.setSelectedField(row, column);
        try {
            MoveInformation information = game.moveSelectedUnitTo(row + crossx[positionIndex], column + crossy[positionIndex]);
            PrintMoveEvent.printMoveEvent(information);
            game.printBoard();
            ShowUnit.printShowUnit(game.getSelectedUnit());
        } catch (InvalidMoveException | InvalidGameArgumentException exception) {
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
        return  numberOfUnits;
    }
}
