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

/**
 * The main game controller for "Crown of Farmland."
 * This class manages the game state, turn flow, team interactions, and rules.
 * It handles command execution such as placing units, moving, flipping cards,
 * and managing the transition between the human player and the AI player.
 * * @author unvkn
 */
public class CrownOfFarmLand {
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
    private static BoardController boardController;

    /**
     * Constructs a new CrownOfFarmLand game instance.
     * Initializes the board, teams, and places the Farmer Kings in their starting positions.
     * * @param board The game board where units are placed.
     * @param firstTeam The first team (typically the human player).
     * @param secondTeam The second team (can be human or AI).
     */
    public CrownOfFarmLand(Board board, Team firstTeam, Team secondTeam) {
        System.out.println(COMMAND_INFORMATION);
        this.board = board;
        this.firstTeam = firstTeam;
        this.secondTeam = secondTeam;
        activeTeam = this.firstTeam;
        boardController = new BoardController(board);

        starterConfiguration();

    }

    /**
     * Sets the AI player for the game and links this game instance to the AI.
     * * @param aiPlayer The AI player implementation.
     */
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

    /**
     * Flips the currently selected unit to reveal its attributes.
     * A unit can only be flipped if it is not already revealed and has not moved this turn.
     * * @throws InvalidGameArgumentException if actions are restricted, the field is empty,
     * the unit is already revealed, or the unit has already moved.
     */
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

    /**
     * Returns the unit located on the currently selected field.
     * * @return The {@link Unit} at the selected coordinate, or null if empty.
     * @throws InvalidGameArgumentException if actions are restricted or no field is selected.
     */
    public Unit showSelectedField() throws InvalidGameArgumentException {
        if (turnActionRestricted) {
            throw new InvalidGameArgumentException(COMMAND_NOT_ALLOWED);
        }
        if (selectedField == null) {
            throw new InvalidGameArgumentException(FIELD_NOT_SELECTED_ERROR);
        }
        return board.getSelectedUnit(selectedField);
    }

    /**
     * Collects and returns the current statistics of the game for both teams.
     * * @return A {@link StateInformation} object containing health, deck, and board counts.
     * @throws InvalidGameArgumentException if actions are currently restricted.
     */
    public StateInformation currentStateOfGame() throws InvalidGameArgumentException {
        if (turnActionRestricted) {
            throw new InvalidGameArgumentException(COMMAND_NOT_ALLOWED);
        }
        return new StateInformation(firstTeam.getName(), secondTeam.getName(), firstTeam.getHealthValue(), secondTeam.getHealthValue(),
                firstTeam.getNumberCardsInDeck(), secondTeam.getNumberCardsInDeck(), firstTeam.getNumberUnitsOnBoard(), secondTeam.getNumberUnitsOnBoard());
    }

    /**
     * Sets the selected unit into a "blocking" state, increasing its defensive capabilities.
     * Farmer Kings are not allowed to block.
     * * @throws InvalidGameArgumentException if no field is selected, the unit belongs to the
     * opponent, or the unit is a Farmer King.
     */
    public void setBlock() throws InvalidGameArgumentException {
        if (turnActionRestricted) {
            throw new InvalidGameArgumentException(COMMAND_NOT_ALLOWED);
        }
        if (selectedField == null) {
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

    /**
     * Selects a field on the board for further actions.
     * * @param position The {@link Coordinate} to select.
     * @return The {@link Unit} at that position, if any.
     */
    public Unit processSelectedField(Coordinate position) {
        selectedField = position;
        return board.getUnitAt(position);
    }

    /**
     * Triggers the board to draw itself to the standard output.
     */
    public void printBoard() {
        board.drawBoard(selectedField, firstTeam, activeTeam);
    }

    /**
     * Ends the current player's turn and swaps to the next team.
     * If the player has a full hand (5 cards), they must specify a card index to discard.
     * * @param cardIndex The 1-based index of the card to discard, or null if hand size < 5.
     * @throws InvalidGameArgumentException if the discard index is missing when required,
     * provided when not allowed, or out of hand bounds.
     */
    public void yield(Integer cardIndex) throws InvalidGameArgumentException {
        firstTeam.nextTurn();
        secondTeam.nextTurn();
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
        boolean isDeckEmpty = next.isDeckEmpty();
        String winner = isDeckEmpty ? current.getName() : null;
        unselectField();
        activeTeam = next;
        Output.printYieldInformation(new YieldInformation(discarded, current.getName(), next.getName(), isDeckEmpty, winner));
        startNextTurn();
    }

    /**
     * Checks if the next active team is an AI and triggers the AI turn logic if necessary.
     */
    public void startNextTurn() {
        if (aiPlayer.getTeam() == activeTeam) {
            aiPlayer.turn();
        }
    }

    /**
     * Retrieves information about the units currently in the active team's hand.
     * * @return A list of {@link UnitInformation} representing the cards in hand.
     */
    public List<UnitInformation> getHand() {
        List<UnitInformation> unitInformations = new ArrayList<>();
        for (Unit unit : activeTeam.getOnHandCards()) {
            unitInformations.add(unit.getInformation());
        }
        return unitInformations;
    }

    private int isPlaceIndicesValid(Integer[] cardIndices) {
        Set<Integer> seenIndices = new HashSet<>();

        for (int seenIndex : cardIndices) {
            int cardIndex = seenIndex - ARRAY_INDEX_SHIFT;
            if (!seenIndices.add(cardIndex)) {
                return cardIndex + 1;
            }
        }
        return 0;
    }

    private void validatePlacement(Integer[] cardIndices) throws InvalidGameArgumentException{
        int invalidCardIndex = isPlaceIndicesValid(cardIndices);
        if (invalidCardIndex > 0) {
            throw new InvalidGameArgumentException(DUBLICATE_INDEX_ERROR.formatted(invalidCardIndex));
        }
        if (selectedField.isOutOfBounds()) {
            throw new InvalidGameArgumentException(FIELD_NOT_SELECTED_ERROR);
        }
        if (!activeTeam.getFarmerKing().isPlaceDistanceValid(selectedField)) {
            throw new InvalidGameArgumentException(FIELD_OUT_OF_BOUNDS_ERROR.formatted(Coordinate.toNotation(selectedField)));
        }
        Unit targetPositionUnit = board.getUnitAt(selectedField);
        if (targetPositionUnit != null && !activeTeam.isUnitInTeam(targetPositionUnit)) {
            throw new InvalidGameArgumentException(FIELD_IS_OCCUPIED_ERROR.formatted(Coordinate.toNotation(selectedField)));
        }
        for (int cardIndex : cardIndices) {
            if (cardIndex < 1 || cardIndex > activeTeam.getOnHandCards().size()) {
                throw new InvalidGameArgumentException(CARD_INDEX_OUT_OF_BOUNDS.formatted(cardIndex));
            }
        }
    }

    /**
     * Places one or more units from the player's hand onto the board at the selected field.
     * Handles unit limits and potential merges if the field is already occupied by an ally.
     * * @param cardIndices Array of 1-based indices representing cards in the hand.
     * @throws InvalidGameArgumentException if indices are duplicated, out of bounds,
     * the field is not near the King, or the field is occupied by an enemy.
     */
    public void placeCards(Integer[] cardIndices) throws InvalidGameArgumentException {
        validatePlacement(cardIndices);
        List<String> placedNames = new ArrayList<>();
        List<Unit> placedUnits = new ArrayList<>();
        List<MergeInformation> mergeInformations = new ArrayList<>();
        boolean hasLimitReached = false;

        for (int index : cardIndices) {
            int cardIndex = index - ARRAY_INDEX_SHIFT;
            if (activeTeam.hasReachedUnitLimit()) {
                hasLimitReached = true;
                continue;
            }

            Unit unitToPlace = activeTeam.getHandCardAt(cardIndex);
            placedUnits.add(unitToPlace);
            Unit unitOnField = board.getUnitAt(selectedField);


            if (unitOnField == null) {
                boardController.updateGameAfterMove(unitToPlace, selectedField, selectedField);
                activeTeam.placeHandCard(unitToPlace, selectedField);
                placedNames.add(unitToPlace.getName());
            } else {
                MergeResolver handler = new MergeResolver();
                MergeInformation mergeInformation = handler.handleMerge(unitOnField, unitToPlace);
                if (mergeInformation.wasSuccessful()) {
                    boardController.updateGameAfterMerge(mergeInformation);
                    placedNames.add(mergeInformation.fusedUnit().getName());
                    mergeInformations.add(mergeInformation);
                }
            }


        }
        for (Unit placedUnit : placedUnits) {
            activeTeam.removeUnitFromHand(placedUnit);
        }
        PlaceInformation information = new PlaceInformation(activeTeam.getName(), Coordinate.toNotation(selectedField),
                placedNames, mergeInformations, hasLimitReached);
        PrintPlaceEvent printPlaceEvent = new PrintPlaceEvent(information);
        printPlaceEvent.printPlacedUnits();
        printBoard();
        ShowUnit.printShowUnit(showSelectedField());

    }

    /**
     * Moves the currently selected unit to a new target position.
     * This method resolves duels, merges, or simple movement based on the target field's state.
     * * @param targetPosition The destination {@link Coordinate}.
     * @throws InvalidGameArgumentException if the move is fundamentally invalid.
     * @throws InvalidMoveException if the move violates unit-specific movement rules.
     */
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
            boardController.updateGameAfterDuel(information.duelInformation(), targetPosition, selectedField);
        } else if (information.mergeInformation() != null) {
            boardController.updateGameAfterMerge(information.mergeInformation());
        } else {
            boardController.updateGameAfterMove(actor, targetPosition, selectedField);
        }
        actor.setHasMovedThisTurn(true);
        selectedField = targetPosition;
        PrintMoveEvent.printMoveEvent(information);
        printBoard();
        ShowUnit.printShowUnit(showSelectedField());
    }

}