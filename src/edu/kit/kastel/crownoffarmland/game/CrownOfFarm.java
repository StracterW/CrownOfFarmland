package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidGameArgumentException;
import edu.kit.kastel.crownoffarmland.exceptions.InvalidMoveException;
import edu.kit.kastel.crownoffarmland.io.ShowUnit;
import edu.kit.kastel.crownoffarmland.io.commands.YieldInformation;
import edu.kit.kastel.crownoffarmland.model.Coordinate;
import edu.kit.kastel.crownoffarmland.units.FarmerKing;
import edu.kit.kastel.crownoffarmland.units.Unit;
import edu.kit.kastel.crownoffarmland.units.UnitInformation;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


public class CrownOfFarm {
    private final Unit[][] unitBoard = new Unit[7][7];
    private int selectedRow = -1;
    private int selectedColumn = -1;
    private static final int MAXIMUM_HAND_CARD_SIZE = 5;
    private static final int ARRAY_INDEX_SHIFT = 1;
    private static final String FIELD_NOT_SELECTED_ERROR = "ERROR: No Field is selected";
    private static final String MOVE_NOT_ALLOWED_ERROR = "ERROR: the move is not allowed";
    private static final String UNIT_NOT_IN_TEAM_ERROR = "ERROR: The unit %s is not in your team";
    private static final String SELECTED_FIELD_IS_EMPTY_ERROR = "ERROR: the selected field %s is empty";
    private static final String CARD_INDEX_OUT_OF_BOUNDS = "ERROR: the index %d is higher than you have cards";
    private static final String FIELD_IS_OCCUPIED_ERROR = "ERROR: the field %s is occupied by the other team";
    private static final String COMMAND_INFORMATION = "Use one of the following commands: select, board, move, flip, block, hand, place, show, yield, state, quit.";
    private static final String UNIT_CANT_BE_FLIPPED_ERROR = "ERROR: the unit can not be flipped";
    private static final String INDEX_REQUIRED_YIELD_ERROR = "Index required when holding 5 cards.";
    private static final String INDEX_NOT_ALLOWED_YIELD_ERROR = "Index allowed only when holding 5 cards.";
    private final Board board;
    private final Team team1;
    private final Team team2;
    private Team hasTurn;
    private boolean hasPlacedUnit = false;
    private final EventManager eventManager = new EventManager();




    public CrownOfFarm(Board board, Team team1, Team team2) {
        System.out.println(COMMAND_INFORMATION);
        this.board = board;
        this.team1 = team1;
        this.team2 = team2;
        selectedColumn = 3;
        selectedRow = 6;
        hasTurn = this.team1;
        starterConfiguration();

    }

    public EventManager getEventManager() {
        return eventManager;
    }
    private void starterConfiguration() {
        Unit farmerKing1 = team1.getFarmerKing();
        setUnitAt(farmerKing1, farmerKing1.getRow(), farmerKing1.getColumn());
        Unit farmerKing2 = team2.getFarmerKing();
        setUnitAt(farmerKing2, farmerKing2.getRow(), farmerKing2.getColumn());
        team1.pickCard();

    }

    public void flipUnit() throws InvalidGameArgumentException {
        Unit selectedUnit = unitBoard[selectedRow][selectedColumn];
        if (selectedUnit == null || selectedUnit.isUnitRevealed()) {
            throw new InvalidGameArgumentException(UNIT_CANT_BE_FLIPPED_ERROR); // check if its already moved in this turn
        }
        selectedUnit.reveal();
        printBoard();
        ShowUnit.printShowUnit(selectedUnit);

    }

    public Unit showSelectedField() {
        return unitBoard[selectedRow][selectedColumn];
    }

    public StateInformation currentStateOfGame() {
        return new StateInformation(team1.getName(), team2.getName(), team1.getHealthValue(), team2.getHealthValue(),
                team1.getNumberHandCards(), team2.getNumberHandCards(), team1.getNumberUnitsOnBoard(), team2.getNumberUnitsOnBoard());
    }

    public Unit setBlock() {
        Unit selectedUnit = unitBoard[selectedRow][selectedColumn];
        if (selectedUnit == null) {
            return null;
        } else {
            selectedUnit.setBlocking(true);
            return selectedUnit;
        }
    }

    private void setUnitAt(Unit unit, int row, int column) {
        unitBoard[row][column] = unit;
    }

    private void unselectField() {
        selectedRow = -1;
        selectedColumn = -1;
    }

    public void setSelectedField(int row, int column) {
        selectedRow = row;
        selectedColumn = column;
        printBoard();
    }

    public void printBoard() {
        board.drawBoard(unitBoard, selectedRow, selectedColumn, hasTurn);
    }


    public YieldInformation yield(Integer cardIndex) throws InvalidGameArgumentException {
        int handSize = hasTurn.getOnHandCards().size();
        Unit discarded = null;
        Team current = hasTurn;
        Team next = (current == team1) ? team2 : team1;
        if (handSize == MAXIMUM_HAND_CARD_SIZE && cardIndex == null) {
            throw new InvalidGameArgumentException(INDEX_REQUIRED_YIELD_ERROR);
        }
        if (cardIndex != null && handSize < MAXIMUM_HAND_CARD_SIZE) {
            throw new InvalidGameArgumentException(INDEX_NOT_ALLOWED_YIELD_ERROR);
        }
        if (cardIndex != null) {
            int shiftedIndex = cardIndex - ARRAY_INDEX_SHIFT;
            if (shiftedIndex < 0 || shiftedIndex >= handSize) {
                throw new InvalidGameArgumentException(CARD_INDEX_OUT_OF_BOUNDS.formatted(cardIndex));
            }
            discarded = hasTurn.getHandCardAt(shiftedIndex);
            hasTurn.removeUnitFromHand(discarded);
        }
        unselectField();
        team1.setTurn();
        team2.setTurn();
        hasTurn = team1.isTurn() ? team1 : team2;
        boolean isDeckEmpty = next.isDeckEmpty();
        String winner = isDeckEmpty ? current.getName() : null;

        return new YieldInformation(discarded, current.getName(), next.getName(), isDeckEmpty, winner);
    }

    public List<UnitInformation> getHand() {
        List<UnitInformation> unitInformations = new ArrayList<>();
        for (Unit unit : hasTurn.getOnHandCards()) {
            unitInformations.add(unit.getInformation());
        }
        return unitInformations;
    }
    private boolean isPlaceIndicesValid(String[] cardIndices, int indexShift) {
        Set<Integer> seenIndices = new HashSet<>();

        for (String seenIndex : cardIndices) {
            int cardIndex = Integer.parseInt(seenIndex) - indexShift;

            if (!seenIndices.add(cardIndex)) {
                return false;
            }
        }
        return true;
    }
    public PlaceInformation placeCards(String[] cardIndices) throws InvalidGameArgumentException {
        if (!isPlaceIndicesValid(cardIndices, ARRAY_INDEX_SHIFT)) {
            throw new InvalidGameArgumentException("ERROR: Index doppelt aufgeführt");
        }

        Unit targetPositionUnit = unitBoard[selectedRow][selectedColumn];
        if (targetPositionUnit != null && !hasTurn.isUnitInTeam(targetPositionUnit)) {
            throw new InvalidGameArgumentException(FIELD_IS_OCCUPIED_ERROR.formatted(Coordinate.toNotation(selectedRow, selectedColumn)));
        }

        List<String> placedNames = new ArrayList<>();
        List<MergeInformation> mergeInformations = new ArrayList<>();
        boolean hasLimitReached = false;

        for (String indexStr : cardIndices) {
            int cardIndex = Integer.parseInt(indexStr) - ARRAY_INDEX_SHIFT;
            if (cardIndex < 0 || cardIndex >= hasTurn.getOnHandCards().size()) {
                throw new InvalidGameArgumentException(CARD_INDEX_OUT_OF_BOUNDS.formatted(cardIndex + ARRAY_INDEX_SHIFT));
            }
            if (hasTurn.hasReachedUnitLimit()) {
                hasLimitReached = true;
                continue;
            }

            Unit unitToPlace = hasTurn.getHandCardAt(cardIndex);

            if (unitBoard[selectedRow][selectedColumn] == null) {
                updateGameAfterMove(unitToPlace, selectedRow, selectedColumn);
                hasTurn.placeHandCard(unitToPlace, selectedRow, selectedColumn);
                placedNames.add(unitToPlace.getName());
            } else {
                MergeInformation mergeInformation = unitToPlace.handleMerge(unitBoard[selectedRow][selectedColumn]);
                mergeInformations.add(mergeInformation);
                updateGameAfterMerge(mergeInformation);
                placedNames.add(mergeInformation.fusedUnit().getName());
            }

            hasTurn.removeUnitFromHand(unitToPlace);
        }

        eventManager.log(hasTurn.getName() + " placed units on " + Coordinate.toNotation(selectedRow, selectedColumn));

        return new PlaceInformation(hasTurn.getName(), Coordinate.toNotation(selectedRow, selectedColumn),
                placedNames, mergeInformations, hasLimitReached);
    }

//    public PlaceInformation placeCard(String[] cardIndices, int indexShift) throws InvalidGameArgumentException {
//
//        if (!isPlaceIndicesValid(cardIndices, indexShift)) {
//            throw new InvalidGameArgumentException("ERROR: Index doppelt aufgeführt");
//
//        }
//
//        List<String> placedNames = new ArrayList<>();
//        List<Unit> placedUnits = new ArrayList<>();
//        List<MergeInformation> mergeInformations = new ArrayList<>();
//        boolean hasLimitReached = false;
//
//        for (int i = 0; i < cardIndices.length; i++) {
//            int cardIndex = Integer.parseInt(cardIndices[i]) - indexShift;
//            if (hasTurn.getOnHandCards().size() <= cardIndex || hasPlacedUnit || hasTurn.getFarmerKing().isMoveDistanceValid(selectedRow, selectedColumn)) {
//                if (hasTurn.hasReachedUnitLimit()) {
//                    hasLimitReached = true;
//                }
//
//                Unit targetPositionUnit = unitBoard[selectedRow][selectedColumn];
//                if (targetPositionUnit == null) {
//                    Unit unit = hasTurn.getHandCardAt(i);
//                    placedUnits.add(unit);
//                    placedNames.add(unit.getName());
//                    unitBoard[selectedRow][selectedColumn] = unit;
//                    hasTurn.placeHandCard(unit, selectedRow, selectedColumn);
//                } else if (hasTurn.isUnitInTeam(targetPositionUnit)) {
//                    Unit unit = hasTurn.getHandCardAt(i);
//                    placedUnits.add(unit);
//                    placedNames.add(unit.getName());
//                    MergeInformation mergeInformation = unit.handleMerge(targetPositionUnit);
//                    mergeInformations.add(mergeInformation);
//                    updateGameAfterMerge(mergeInformation);
//                    Unit mergedUnit = mergeInformation.fusedUnit();
//                    unitBoard[selectedRow][selectedColumn] = mergedUnit;
//                    placedNames.add(mergedUnit.getName());
//                    hasTurn.placeHandCard(mergedUnit, selectedRow, selectedColumn);
//                } else {
//                    String position = Coordinate.toNotation(selectedRow, selectedColumn);
//                    throw new InvalidGameArgumentException(FIELD_IS_OCCUPIED_ERROR.formatted(position));
//                }
//            } else {
//                throw new InvalidGameArgumentException(CARD_INDEX_OUT_OF_BOUNDS.formatted(cardIndex + indexShift));
//            }
//        }
//        for (Unit unit : placedUnits) {
//            hasTurn.removeUnitFromHand(unit);
//        }
//
//        return new PlaceInformation(
//                hasTurn.getName(),
//                Coordinate.toNotation(selectedRow, selectedColumn),
//                placedNames,
//                mergeInformations,
//                hasLimitReached
//        );
//    }

    private Unit getSelectedUnit(int selectedRow, int selectedColumn) throws InvalidGameArgumentException {
        if (selectedRow == -1 || selectedColumn == -1) {
            throw new InvalidGameArgumentException(FIELD_NOT_SELECTED_ERROR);
        }
        Unit selectedUnit = unitBoard[selectedRow][selectedColumn];
        if (selectedUnit == null) {
            throw new InvalidGameArgumentException(SELECTED_FIELD_IS_EMPTY_ERROR.formatted(Coordinate.toNotation(selectedRow, selectedColumn)));
        }
        return selectedUnit;
    }


    public MoveInformation moveSelectedUnitTo(int targetRow, int targetColumn)
            throws InvalidGameArgumentException, InvalidMoveException {

        Unit selectedUnit = getSelectedUnit(selectedRow, selectedColumn);

        if (hasTurn != selectedUnit.getTeam()) {
            throw new InvalidGameArgumentException(UNIT_NOT_IN_TEAM_ERROR.formatted(selectedUnit.getName()));
        }

        Unit target = unitBoard[targetRow][targetColumn];

        if (selectedUnit.getTeam().isUnitFarmerKing(selectedUnit) && target != null && target.getTeam() != selectedUnit.getTeam()) {
            throw new InvalidMoveException("ERROR: Farmer King cannot initiate a duel.");
        }
        if (target != null && target.getTeam().isUnitFarmerKing(target) && target.getTeam() == selectedUnit.getTeam() && target != selectedUnit) {
            throw new InvalidMoveException("ERROR: Cannot move onto own Farmer King.");
        }

        if (!selectedUnit.isMoveDistanceValid(targetRow, targetColumn)) {
            throw new InvalidMoveException(MOVE_NOT_ALLOWED_ERROR);
        }

        boolean wasBlocking = selectedUnit.isBlocking();
        if (wasBlocking) {
            selectedUnit.setBlocking(false);
        }

        MoveInformation info;
        String targetNotation = Coordinate.toNotation(targetRow, targetColumn);
        String startNotation = Coordinate.toNotation(selectedRow, selectedColumn);

        if (target == null || target == selectedUnit) {
            updateGameAfterMove(selectedUnit, targetRow, targetColumn);
            info = new MoveInformation(selectedUnit, wasBlocking, targetNotation, startNotation, null, null);
        } else if (target.getTeam() == selectedUnit.getTeam()) {
            if (selectedUnit instanceof FarmerKing) {

                removeFromTeam(new Unit[]{target});
                updateGameAfterMove(selectedUnit, targetRow, targetColumn);
                info = new MoveInformation(selectedUnit, wasBlocking, targetNotation, startNotation, null, null);
            } else {
                MergeInformation mInfo = selectedUnit.handleMerge(target);
                updateGameAfterMerge(mInfo);
                info = new MoveInformation(selectedUnit, wasBlocking, targetNotation, startNotation, null, mInfo);
            }
        } else {
            DuelData dualInformation = selectedUnit.handleDuel(target);
            updateGameAfterDuel(dualInformation);
            info = new MoveInformation(selectedUnit, wasBlocking, targetNotation, startNotation, dualInformation, null);
        }

        this.selectedRow = targetRow;
        this.selectedColumn = targetColumn;
        eventManager.log(hasTurn.getName() + " moved " + selectedUnit.getName() + " to " + targetNotation);

        return info;
    }
    private void updateGameAfterMerge(MergeInformation data) {
        if (data.wasSuccessful()) {
            unitBoard[data.initiator().getRow()][data.initiator().getColumn()] = null;
            unitBoard[data.target().getRow()][data.target().getColumn()] = data.fusedUnit();
            hasTurn.placeHandCard(data.fusedUnit(), selectedRow, selectedColumn);
            Unit[] removeUnits = {data.initiator(), data.target()};
            removeFromTeam(removeUnits);
            return;
        }
        unitBoard[data.target().getRow()][data.target().getColumn()] = null;
        removeFromTeam(new Unit[]{data.target()});
    }

    private void removeFromTeam(Unit[] units) {
        for (Unit unit : units) {
            unit.getTeam().removeUnit(unit);
        }
    }

    private void updateGameAfterDuel(DuelData duelData) {
        duelData.defeatedUnit().getTeam().takeDamage(duelData.damage());
        if (duelData.destroyedUnits() != null) {
            for (Unit removeUnit : duelData.destroyedUnits()) {
                duelData.defeatedUnit().getTeam().removeUnit(removeUnit);
                unitBoard[removeUnit.getRow()][removeUnit.getColumn()] = null;
            }
        }
    }

    private void updateGameAfterMove(Unit selectedUnit, int row, int column) {
        selectedUnit.setRowPosition(row);
        selectedUnit.setColumnPosition(column);
        unitBoard[selectedRow][selectedColumn] = null;
        unitBoard[row][column] = selectedUnit;
    }

}
