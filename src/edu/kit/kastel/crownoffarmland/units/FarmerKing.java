package edu.kit.kastel.crownoffarmland.units;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidMoveException;
import edu.kit.kastel.crownoffarmland.game.DuelData;
import edu.kit.kastel.crownoffarmland.game.MergeInformation;
import edu.kit.kastel.crownoffarmland.model.Coordinate;

public class FarmerKing extends Unit {

    private static final String FARMER_KING_QUALIFIER = "Farmer";
    private static final String FARMER_KING_ROLE = "King";
    private static final String INVALID_MOVE_TOO_OPPOSING_TEAM_ERROR = "ERROR: Its not allowed for the Farmer King to duel.";
    private static final int FARMER_KING_ATTACK_VALUE = 0;
    private static final int FARMER_KING_DEFENSE_VALUE = 0;

    public FarmerKing(Coordinate position) {
        super(FARMER_KING_QUALIFIER, FARMER_KING_ROLE, FARMER_KING_ATTACK_VALUE, FARMER_KING_DEFENSE_VALUE, true);
        //System.out.println(rowPosition + "  "+ columnPosition);
        setRowPosition(position.row());
        setColumnPosition(position.column());

    }

    @Override
    public DuelData handleDuel(Unit defender) {
        throw new InvalidMoveException(INVALID_MOVE_TOO_OPPOSING_TEAM_ERROR);
    }
    public MergeInformation handleMerge(Unit target) {
        return new MergeInformation(false, this, target, null);
    }
    public boolean isMoveDistanceValid(int selectedRow, int selectedColumn, int row, int column) {
        return (Math.abs(selectedRow - row) <= 1 && Math.abs(selectedColumn - column) <= 1);
    }

    @Override
    public void onReveal() {

    }
    @Override
    public boolean isRevealed() {
        return true;
    }
}
