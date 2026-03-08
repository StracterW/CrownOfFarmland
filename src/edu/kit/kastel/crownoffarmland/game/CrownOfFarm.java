package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidGameArgumentException;
import edu.kit.kastel.crownoffarmland.exceptions.InvalidMoveException;
import edu.kit.kastel.crownoffarmland.io.Output;
import edu.kit.kastel.crownoffarmland.io.PrintMoveEvent;
import edu.kit.kastel.crownoffarmland.io.PrintPlaceEvent;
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
    private static final String CARD_INDEX_OUT_OF_BOUNDS = "ERROR: the index %d is higher than you have cards";
    private static final String FIELD_IS_OCCUPIED_ERROR = "ERROR: the field %s is occupied by the other team";
    private static final String UNIT_CANT_BE_FLIPPED_ERROR = "ERROR: the unit can not be flipped";
    private static final String INDEX_REQUIRED_YIELD_ERROR = "ERROR: Index required when holding 5 cards.";
    private static final String INDEX_NOT_ALLOWED_YIELD_ERROR = "ERROR: Index allowed only when holding 5 cards.";
    private static final String FIELD_OUT_OF_BOUNDS_ERROR = "ERROR: the field %s is not near your Farmer King";
    private static final String NOT_ALLOWED_TO_BLOCK_ERROR = "ERROR: The Farmer King is not allowed to block";
    private static final String DUBLICATE_INDEX_ERROR = "ERROR: the index %d is listed Twice";
    private static final String COMMAND_NOT_ALLOWED = "ERROR: the command is not allowed";
    private Coordinate selectedField = null;
    private final Board board;
    private final Team firstTeam;
    private final Team secondTeam;
    private Team activeTeam;
    private boolean turnActionRestricted = false;
    private AIPlayer aiPlayer;

    public CrownOfFarm(Board board, Team firstTeam, Team secondTeam) {
        System.out.println(COMMAND_INFORMATION);
        this.board = board;
        this.firstTeam = firstTeam;
        this.secondTeam = secondTeam;
        activeTeam = this.firstTeam;

        starterConfiguration();

    }
    public void setAiPlayer(AIPlayer aiPlayer) {
        this.aiPlayer = aiPlayer;
        this.aiPlayer.setGame(this);
    }

    private void starterConfiguration() {
        Unit farmerKing1 = firstTeam.getFarmerKing();
        board.setUnitAt(farmerKing1, farmerKing1.getPosition());
        Unit farmerKing2 = secondTeam.getFarmerKing();
        board.setUnitAt(farmerKing2, farmerKing2.getPosition());
        firstTeam.pickCard();

    }

    public void flipUnit() throws InvalidGameArgumentException {
        if (turnActionRestricted) {
            throw new InvalidGameArgumentException(COMMAND_NOT_ALLOWED);
        }
        Unit selectedUnit = board.getSelectedUnit(selectedField);
        if (selectedUnit == null || selectedUnit.isUnitRevealed()) {
            throw new InvalidGameArgumentException(UNIT_CANT_BE_FLIPPED_ERROR);
        }
        if (selectedUnit.getHasMovedThisTurn()) {
            throw new InvalidGameArgumentException(UNIT_CANT_BE_FLIPPED_ERROR);
        }
        selectedUnit.setRevealed(true);

        PrintMoveEvent.printFlip(selectedUnit, Coordinate.toNotation(selectedField));
        printBoard();
        ShowUnit.printShowUnit(selectedUnit);

    }

    public Unit showSelectedField() throws InvalidGameArgumentException{
        if (turnActionRestricted) {
            throw new InvalidGameArgumentException(COMMAND_NOT_ALLOWED);
        }
        if (selectedField == null) {
            throw new InvalidGameArgumentException(FIELD_NOT_SELECTED_ERROR);
        }
        return board.getSelectedUnit(selectedField);
    }

    public StateInformation currentStateOfGame() throws  InvalidGameArgumentException{
        if (turnActionRestricted) {
            throw new InvalidGameArgumentException(COMMAND_NOT_ALLOWED);
        }
        return new StateInformation(firstTeam.getName(), secondTeam.getName(), firstTeam.getHealthValue(), secondTeam.getHealthValue(),
                firstTeam.getNumberCardsInDeck(), secondTeam.getNumberCardsInDeck(), firstTeam.getNumberUnitsOnBoard(), secondTeam.getNumberUnitsOnBoard());
    }

    public void setBlock() throws InvalidGameArgumentException {
        if (turnActionRestricted) {
            throw new InvalidGameArgumentException(COMMAND_NOT_ALLOWED);
        }
        if(selectedField == null) {
            throw new InvalidGameArgumentException(FIELD_NOT_SELECTED_ERROR);
        }
        Unit selectedUnit = board.getUnitAt(selectedField);
        if (!activeTeam.isUnitInTeam(selectedUnit)) {
            throw new InvalidGameArgumentException(FIELD_IS_OCCUPIED_ERROR.formatted(selectedField.toString()));
        } else if (selectedUnit.getTeam().isUnitFarmerKing(selectedUnit)) {
            throw new InvalidGameArgumentException(NOT_ALLOWED_TO_BLOCK_ERROR);
        } else {
            selectedUnit.setHasMovedThisTurn(true);
            selectedUnit.setBlocking(true);
        }
        Output.printBlockInformation(selectedUnit);
        printBoard();
        ShowUnit.printShowUnit(selectedUnit);
    }

    private void unselectField() {
        selectedField = null;
    }

    public Unit processSelectedField(Coordinate position) {
        selectedField = position;
        return board.getUnitAt(position);
    }

    public void printBoard() {
        board.drawBoard(selectedField, firstTeam, activeTeam);
    }
    public void startNextTurn() {
        if (aiPlayer.getTeam() == activeTeam) {
            aiPlayer.turn(board.getUnitBoard());
        }
    }

    public void yield(Integer cardIndex) throws InvalidGameArgumentException {
        int handSize = activeTeam.getOnHandCards().size();
        Unit discarded = null;
        Team current = activeTeam;
        Team next = (current == firstTeam) ? secondTeam : firstTeam;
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
        firstTeam.setTurn();
        secondTeam.setTurn();
        next.pickCard();
        activeTeam.resetUnitMovement();

        boolean isDeckEmpty = next.isDeckEmpty();
        String winner = isDeckEmpty ? current.getName() : null;
        unselectField();
        activeTeam = next;
        Output.printYieldInformation(new YieldInformation(discarded, current.getName(), next.getName(), isDeckEmpty, winner));
        startNextTurn();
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
    public void placeCards(String[] cardIndices) throws InvalidGameArgumentException {
        int invalidCardIndex = isPlaceIndicesValid(cardIndices);
        if (invalidCardIndex > 0) {
            throw new InvalidGameArgumentException(DUBLICATE_INDEX_ERROR.formatted(invalidCardIndex));
        }
        if (!selectedField.isOnBoard()) {
            throw new InvalidGameArgumentException(FIELD_NOT_SELECTED_ERROR);
        }
        if (!activeTeam.getFarmerKing().isPlaceDistanceValid(selectedField)) {
            throw new InvalidGameArgumentException(FIELD_OUT_OF_BOUNDS_ERROR.formatted(Coordinate.toNotation(selectedField)));
        }
        Unit targetPositionUnit = board.getUnitAt(selectedField);
        if (targetPositionUnit != null && !activeTeam.isUnitInTeam(targetPositionUnit)) {
            throw new InvalidGameArgumentException(FIELD_IS_OCCUPIED_ERROR.formatted(Coordinate.toNotation(selectedField)));
        }


        List<String> placedNames = new ArrayList<>();
        List<Unit> placedUnits = new ArrayList<>();
        List<MergeInformation> mergeInformations = new ArrayList<>();
        boolean hasLimitReached = false;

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
            Unit unitOnField = board.getUnitAt(selectedField);


            if (unitOnField == null) {
                updateGameAfterMove(unitToPlace, selectedField);
                activeTeam.placeHandCard(unitToPlace, selectedField);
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
        PlaceInformation information = new PlaceInformation(activeTeam.getName(), Coordinate.toNotation(selectedField),
                placedNames, mergeInformations, hasLimitReached);
        PrintPlaceEvent printPlaceEvent = new PrintPlaceEvent(information);
        printPlaceEvent.printPlacedUnits();
        printBoard();
        ShowUnit.printShowUnit(showSelectedField());

    }


    public void moveSelectedUnitTo(Coordinate targetPosition) throws InvalidGameArgumentException, InvalidMoveException {

        Unit actor = board.getSelectedUnit(selectedField);
        Unit target = board.getUnitAt(targetPosition);
        MoveResolver moveResolver = new MoveResolver(targetPosition, actor, target, activeTeam);

        moveResolver.checkLegalMove();

        boolean wasBlocking = actor.isBlocking();
        if (wasBlocking) {
            actor.setBlocking(false);
        }

        MoveInformation information = moveResolver.resolveMove(wasBlocking, selectedField);
        if (information.duelInformation() != null) {
            actor.setRevealed(true);
            target.setRevealed(true);
            updateGameAfterDuel(information.duelInformation(), targetPosition);
        } else if (information.mergeInformation() != null) {
            updateGameAfterMerge(information.mergeInformation());
        } else {
            updateGameAfterMove(actor, targetPosition);
        }
        actor.setHasMovedThisTurn(true);
        selectedField = targetPosition;
        PrintMoveEvent.printMoveEvent(information);
        printBoard();
        ShowUnit.printShowUnit(showSelectedField());
    }


    private void removeUnitFromGame(Unit unit) {
        if (unit == null) {
            return;
        }
        board.clearField(unit.getPosition());
        unit.getTeam().removeUnit(unit);
    }

    private void placeUnitOnBoard(Unit unit, Coordinate position) {
        board.setUnitAt(unit, position);
        unit.setPosition(position);

        if (!unit.getTeam().isUnitInTeam(unit)) {
            unit.getTeam().placeUnit(unit);
        }
    }
    private void updateGameAfterMerge(MergeInformation data) {
        if (data.wasSuccessful()) {
            removeUnitFromGame(data.initiator());
            removeUnitFromGame(data.target());
            placeUnitOnBoard(data.fusedUnit(), data.initiator().getPosition());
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
        selectedUnit.setPosition(targetPosition);
        board.clearField(selectedField);
        board.setUnitAt(selectedUnit, targetPosition);
    }
}
