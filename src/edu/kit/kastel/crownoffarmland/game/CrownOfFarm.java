package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidGameArgumentException;
import edu.kit.kastel.crownoffarmland.exceptions.InvalidMoveException;
import edu.kit.kastel.crownoffarmland.io.PrintMoveEvent;
import edu.kit.kastel.crownoffarmland.io.ShowUnit;
import edu.kit.kastel.crownoffarmland.model.AIPlayer;
import edu.kit.kastel.crownoffarmland.model.Coordinate;
import edu.kit.kastel.crownoffarmland.units.Unit;
import edu.kit.kastel.crownoffarmland.units.UnitInformation;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


public class CrownOfFarm {
    private static final int MAXIMUM_HAND_CARD_SIZE = 5;
    private static final int ARRAY_INDEX_SHIFT = 1;
    private static final String COMMAND_INFORMATION = "Use one of the following commands: select, board, move, flip, block, hand, place, show, yield, state, quit.";

    private static final String FIELD_NOT_SELECTED_ERROR = "ERROR: No Field is selected";
    private static final String SELECTED_FIELD_IS_EMPTY_ERROR = "ERROR: the selected field %s is empty";
    private static final String CARD_INDEX_OUT_OF_BOUNDS = "ERROR: the index %d is higher than you have cards";
    private static final String FIELD_IS_OCCUPIED_ERROR = "ERROR: the field %s is occupied by the other team";
    private static final String UNIT_CANT_BE_FLIPPED_ERROR = "ERROR: the unit can not be flipped";
    private static final String INDEX_REQUIRED_YIELD_ERROR = "ERROR: Index required when holding 5 cards.";
    private static final String INDEX_NOT_ALLOWED_YIELD_ERROR = "ERROR: Index allowed only when holding 5 cards.";
    private static final String FIELD_OUT_OF_BOUNDS_ERROR = "ERROR: the field %s is not near your Farmer King";
    private static final String NOT_ALLOWED_TO_BLOCK_ERROR = "ERROR: The Farmer King is not allowed to block";
    private static final String DUBLICATE_INDEX_ERROR = "ERROR: the index %d is listed Twice";
    private static final String COMMAND_NOT_ALLOWED = "ERROR: the command is not allowed";
    private final Unit[][] unitBoard = new Unit[7][7];
    private int selectedRow = -1;
    private int selectedColumn = -1;
    private final Board board;
    private final Team team1;
    private final Team team2;
    private Team activeTeam;
    private boolean turnActionRestricted = false;
    private final GameEventListener gameEventListener = new GameEventListener();
    private AIPlayer aiPlayer;


    public Team getActivePlayer() {
        return activeTeam;
    }

    public CrownOfFarm(Board board, Team team1, Team team2, AIPlayer aiPlayer) {
        System.out.println(COMMAND_INFORMATION);
        this.board = board;
        this.team1 = team1;
        this.team2 = team2;
        activeTeam = this.team1;
        this.aiPlayer = aiPlayer;
        this.aiPlayer.setGame(this);
        starterConfiguration();

    }

    private void starterConfiguration() {
        Unit farmerKing1 = team1.getFarmerKing();
        setUnitAt(farmerKing1, farmerKing1.getRow(), farmerKing1.getColumn());
        Unit farmerKing2 = team2.getFarmerKing();
        setUnitAt(farmerKing2, farmerKing2.getRow(), farmerKing2.getColumn());
        team1.pickCard();

    }
    public Coordinate getPositionOfUnit(Unit unit) {
        for (int row = 0; row < unitBoard.length; row++) {
            for (int column = 0; column < unitBoard[row].length; column++) {
                if (unitBoard[row][column] == unit) {
                    return new Coordinate(row, column);
                }
            }
        }
        return null;
    }
    public void flipUnit() throws InvalidGameArgumentException {
        if (turnActionRestricted) {
            throw new InvalidGameArgumentException(COMMAND_NOT_ALLOWED);
        }
        Unit selectedUnit = unitBoard[selectedRow][selectedColumn];
        if (selectedUnit == null || selectedUnit.isUnitRevealed()) {
            throw new InvalidGameArgumentException(UNIT_CANT_BE_FLIPPED_ERROR);
        }
        if (selectedUnit.getHasMovedThisTurn()) {
            throw new InvalidGameArgumentException(UNIT_CANT_BE_FLIPPED_ERROR);
        }
        selectedUnit.setRevealed(true);

        PrintMoveEvent.printFlip(selectedUnit, Coordinate.toNotation(selectedRow, selectedColumn));
        printBoard();
        ShowUnit.printShowUnit(selectedUnit);

    }

    public Unit showSelectedField() throws InvalidGameArgumentException{
        if (turnActionRestricted) {
            throw new InvalidGameArgumentException(COMMAND_NOT_ALLOWED);
        }
        return unitBoard[selectedRow][selectedColumn];
    }

    public StateInformation currentStateOfGame() throws  InvalidGameArgumentException{
        if (turnActionRestricted) {
            throw new InvalidGameArgumentException(COMMAND_NOT_ALLOWED);
        }
        return new StateInformation(team1.getName(), team2.getName(), team1.getHealthValue(), team2.getHealthValue(),
                team1.getNumberHandCards(), team2.getNumberHandCards(), team1.getNumberUnitsOnBoard(), team2.getNumberUnitsOnBoard());
    }

    public Unit setBlock() throws InvalidGameArgumentException {
        if (turnActionRestricted) {
            throw new InvalidGameArgumentException(COMMAND_NOT_ALLOWED);
        }
        Coordinate position = new Coordinate(selectedRow, selectedColumn);
        Unit selectedUnit = unitBoard[selectedRow][selectedColumn];
        if (selectedUnit == null) {
            return null;
        } else if (!activeTeam.isUnitInTeam(selectedUnit)) {
            throw new InvalidGameArgumentException(FIELD_IS_OCCUPIED_ERROR.formatted(position.toString()));
        } else if (selectedUnit.getTeam().isUnitFarmerKing(selectedUnit)) {
            throw new InvalidGameArgumentException(NOT_ALLOWED_TO_BLOCK_ERROR);
        } else {
            selectedUnit.setHasMovedThisTurn(true);
            selectedUnit.setBlocking(true);
            return selectedUnit;
        }
    }

    private void setUnitAt(Unit unit, int row, int column) {
        unitBoard[row][column] = unit;
    }

    private Unit getUnitAt(Coordinate position) {
        return unitBoard[position.row()][position.column()];
    }

    private void unselectField() {
        selectedRow = -1;
        selectedColumn = -1;
    }

    public void processSelectedField(Coordinate position) {
        setSelectedField(position.row(),position.column());
        printBoard();
        ShowUnit.printShowUnit(unitBoard[position.row()][position.column()]);
    }

    public void setSelectedField(int row, int column) {
        selectedRow = row;
        selectedColumn = column;
    }

    public void printBoard() {
        board.drawBoard(unitBoard, selectedRow, selectedColumn, activeTeam);
    }
    public void startNextTurn() {
        if (aiPlayer.getTeam() == activeTeam) {
            aiPlayer.turn(unitBoard);
        }
    }

    public YieldInformation yield(Integer cardIndex) throws InvalidGameArgumentException {
        int handSize = activeTeam.getOnHandCards().size();
        Unit discarded = null;
        Team current = activeTeam;
        Team next = (current == team1) ? team2 : team1;
        if (handSize == MAXIMUM_HAND_CARD_SIZE && cardIndex == null) {
            turnActionRestricted = true;
            throw new InvalidGameArgumentException(INDEX_REQUIRED_YIELD_ERROR);
        }
        if (cardIndex != null && handSize < MAXIMUM_HAND_CARD_SIZE) {
            turnActionRestricted = true;
            throw new InvalidGameArgumentException(INDEX_NOT_ALLOWED_YIELD_ERROR);
        }
        if (cardIndex != null) {
            int shiftedIndex = cardIndex - ARRAY_INDEX_SHIFT;
            if (shiftedIndex < 0 || shiftedIndex >= handSize) {
                turnActionRestricted = true;
                throw new InvalidGameArgumentException(CARD_INDEX_OUT_OF_BOUNDS.formatted(cardIndex));
            }
            discarded = activeTeam.getHandCardAt(shiftedIndex);
            activeTeam.removeUnitFromHand(discarded);
        }
        turnActionRestricted = false;
        unselectField();
        team1.setTurn();
        team2.setTurn();
        next.pickCard();
        activeTeam.resetUnitMovement();

        boolean isDeckEmpty = next.isDeckEmpty();
        String winner = isDeckEmpty ? current.getName() : null;
        unselectField();
        activeTeam = next;
        return new YieldInformation(discarded, current.getName(), next.getName(), isDeckEmpty, winner);
    }


    public List<UnitInformation> getHand() {
        List<UnitInformation> unitInformations = new ArrayList<>();
        for (Unit unit : activeTeam.getOnHandCards()) {
            unitInformations.add(unit.getInformation());
        }
        return unitInformations;
    }
    private int isPlaceIndicesValid(String[] cardIndices) {
        Set<Integer> seenIndices = new HashSet<>();

        for (String seenIndex : cardIndices) {
            int cardIndex = Integer.parseInt(seenIndex) - ARRAY_INDEX_SHIFT;

            if (!seenIndices.add(cardIndex)) {
                return cardIndex + 1;
            }
        }
        return 0;
    }
    public PlaceInformation placeCards(String[] cardIndices) throws InvalidGameArgumentException {
        int invalidCardIndex = isPlaceIndicesValid(cardIndices);
        if (invalidCardIndex > 0) {
            throw new InvalidGameArgumentException(DUBLICATE_INDEX_ERROR.formatted(invalidCardIndex));
        }
        if (selectedRow == -1 || selectedColumn == -1) {
            throw new InvalidGameArgumentException(FIELD_NOT_SELECTED_ERROR);
        }
        if (!activeTeam.getFarmerKing().isMoveDistanceValid(selectedRow, selectedColumn)) {
            throw new InvalidGameArgumentException(FIELD_OUT_OF_BOUNDS_ERROR.formatted(Coordinate.toNotation(selectedRow, selectedColumn)));
        }
        Unit targetPositionUnit = unitBoard[selectedRow][selectedColumn];
        if (targetPositionUnit != null && !activeTeam.isUnitInTeam(targetPositionUnit)) {
            throw new InvalidGameArgumentException(FIELD_IS_OCCUPIED_ERROR.formatted(Coordinate.toNotation(selectedRow, selectedColumn)));
        }


        List<String> placedNames = new ArrayList<>();
        List<Unit> placedUnits = new ArrayList<>();
        List<MergeInformation> mergeInformations = new ArrayList<>();
        boolean hasLimitReached = false;
        Coordinate startPosition =  new Coordinate(selectedRow, selectedColumn);

        for (String indexStr : cardIndices) {

            int cardIndex = Integer.parseInt(indexStr) - ARRAY_INDEX_SHIFT;
            if (cardIndex < 0 || cardIndex >= activeTeam.getOnHandCards().size()) {
                throw new InvalidGameArgumentException(CARD_INDEX_OUT_OF_BOUNDS.formatted(cardIndex + ARRAY_INDEX_SHIFT));
            }
            if (activeTeam.hasReachedUnitLimit()) {
                hasLimitReached = true;
                continue;
            }

            Unit unitToPlace = activeTeam.getHandCardAt(cardIndex);
            placedUnits.add(unitToPlace);
            Unit unitOnField = unitBoard[selectedRow][selectedColumn];


            if (unitOnField == null) {
                updateGameAfterMove(unitToPlace, startPosition);
                activeTeam.placeHandCard(unitToPlace, selectedRow, selectedColumn);
                placedNames.add(unitToPlace.getName());
            } else {
                MergeResolver handler = new MergeResolver();
                MergeInformation mergeInformation = handler.handleMerge(unitOnField, unitToPlace);
                if (mergeInformation.wasSuccessful()) {
                    updateGameAfterMerge(mergeInformation);
                    placedNames.add(mergeInformation.fusedUnit().getName());
                    mergeInformations.add(mergeInformation);
                }
            }


        }
        for (Unit placedUnit: placedUnits) {
            activeTeam.removeUnitFromHand(placedUnit);
        }
        gameEventListener.log(activeTeam.getName() + " placed units on " + Coordinate.toNotation(selectedRow, selectedColumn));

        return new PlaceInformation(activeTeam.getName(), Coordinate.toNotation(selectedRow, selectedColumn),
                placedNames, mergeInformations, hasLimitReached);
    }

    public Unit getSelectedUnit() throws InvalidGameArgumentException {
        if (selectedRow == -1 || selectedColumn == -1) {
            throw new InvalidGameArgumentException(FIELD_NOT_SELECTED_ERROR);
        }
        Unit selectedUnit = unitBoard[selectedRow][selectedColumn];
        if (selectedUnit == null) {
            throw new InvalidGameArgumentException(SELECTED_FIELD_IS_EMPTY_ERROR.formatted(Coordinate.toNotation(selectedRow, selectedColumn)));
        }
        return selectedUnit;
    }
    public MoveInformation moveSelectedUnitTo(int targetRow, int targetColumn) throws InvalidGameArgumentException, InvalidMoveException {

        Coordinate targetPosition = new Coordinate(targetRow, targetColumn);
        Coordinate startPosition = new Coordinate(selectedRow, selectedColumn);
        Unit actor = getSelectedUnit();
        Unit target = getUnitAt(targetPosition);
        MoveResolver moveResolver = new MoveResolver(targetRow, targetColumn, actor, target, activeTeam);

        moveResolver.checkLegalMove();

        boolean wasBlocking = actor.isBlocking();
        if (wasBlocking) {
            actor.setBlocking(false);
        }

        MoveInformation information = moveResolver.resolveMove(wasBlocking, startPosition);
        if (information.duelInformation() != null) {
            updateGameAfterDuel(information.duelInformation(), targetPosition);
        } else if (information.mergeInformation() != null) {
            updateGameAfterMerge(information.mergeInformation());
        } else {
            updateGameAfterMove(actor, targetPosition);
        }
        actor.setHasMovedThisTurn(true);
        setSelectedField(targetRow, targetColumn);
        return information;
    }


    private void removeUnitFromGame(Unit unit) {
        if (unit == null) {
            return;
        }
        unitBoard[unit.getRow()][unit.getColumn()] = null;
        unit.getTeam().removeUnit(unit);
    }

    private void placeUnitOnBoard(Unit unit, int row, int column) {
        System.out.println(row + "  " + column);
        unitBoard[row][column] = unit;
        unit.setRowPosition(row);
        unit.setColumnPosition(column);

        if (!unit.getTeam().isUnitInTeam(unit)) {
            unit.getTeam().placeUnit(unit);
        }
    }
    private void updateGameAfterMerge(MergeInformation data) {
        if (data.wasSuccessful()) {
            removeUnitFromGame(data.initiator());
            removeUnitFromGame(data.target());
            placeUnitOnBoard(data.fusedUnit(), data.initiator().getRow(), data.initiator().getColumn());
        } else {
            removeUnitFromGame(data.target());
        }
    }
    private void updateGameAfterDuel(DuelInformation information, Coordinate targetPosition) {
        if (information.defenderTookDamage()) information.defender().getTeam().takeDamage(information.defenderTeamDamage());
        if (information.attackerTookDamage()) information.attacker().getTeam().takeDamage(information.attackerTeamDamage());

        if (information.defenderEliminated()) {
            removeUnitFromGame(information.defender());
        }
        if (information.attackerEliminated()) {
            removeUnitFromGame(information.attacker());
        }

        if (!information.attackerEliminated() && information.defenderEliminated() && information.attacker().getAttackValue() > information.defender().getAttackValue()) {
            updateGameAfterMove(information.attacker(), targetPosition);
        }
    }
    private void updateGameAfterMove(Unit selectedUnit, Coordinate targetPosition) {
        selectedUnit.setRowPosition(targetPosition.row());
        selectedUnit.setColumnPosition(targetPosition.column());
        unitBoard[selectedRow][selectedColumn] = null;
        unitBoard[targetPosition.row()][targetPosition.column()] = selectedUnit;
    }


}
