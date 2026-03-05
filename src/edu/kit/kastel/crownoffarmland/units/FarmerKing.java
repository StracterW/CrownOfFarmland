package edu.kit.kastel.crownoffarmland.units;

import edu.kit.kastel.crownoffarmland.model.Coordinate;

public class FarmerKing extends Unit {

    private static final String FARMER_KING_QUALIFIER = "Farmer";
    private static final String FARMER_KING_ROLE = "King";
    private static final String INVALID_MOVE_TOO_OPPOSING_TEAM_ERROR = "ERROR: Its not allowed for the Farmer King to duel.";
    private static final int FARMER_KING_ATTACK_VALUE = 0;
    private static final int FARMER_KING_DEFENSE_VALUE = 0;

    public FarmerKing(Coordinate position) {
        super(FARMER_KING_QUALIFIER, FARMER_KING_ROLE, FARMER_KING_ATTACK_VALUE, FARMER_KING_DEFENSE_VALUE, true);
        setRowPosition(position.row());
        setColumnPosition(position.column());

    }
    public boolean isMoveDistanceValid(int selectedRow, int selectedColumn) {
        return (Math.abs(selectedRow - this.getRow()) <= 1 && Math.abs(selectedColumn - this.getColumn()) <= 1);
    }

    @Override
    public void setRevealed(boolean revealed) {
        // braucht man nicht ändern
    }
    @Override
    public boolean isUnitRevealed() {
        return true;
    }
}
