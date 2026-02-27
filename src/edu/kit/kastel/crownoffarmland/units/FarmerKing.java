package edu.kit.kastel.crownoffarmland.units;

import edu.kit.kastel.crownoffarmland.game.DuelData;

public class FarmerKing extends Unit {

    private static final String FARMER_KING_QUALIFIER = "Farmer";
    private static final String FARMER_KING_ROLE = "King";
    private static final int FARMER_KING_ATTACK_VALUE = 0;
    private static final int FARMER_KING_DEFENSE_VALUE = 0;

    public FarmerKing(int rowPosition, int columnPosition) {
        super(FARMER_KING_QUALIFIER, FARMER_KING_ROLE, FARMER_KING_ATTACK_VALUE, FARMER_KING_DEFENSE_VALUE, true);
        System.out.println(rowPosition + "  "+ columnPosition);
        setRowPosition(rowPosition);
        setColumnPosition(columnPosition);

    }

    @Override
    public DuelData handleDuel(Unit defender) {
        return new DuelData(false,0, null, null, null);
    }
    public Unit handleMerge(Unit target) {
        return this;
    }
    public boolean isMoveDistanceValid(Unit selectedUnit, int row, int column) {
        int selectedRow = selectedUnit.getRowPosition();
        int selectedColumn = selectedUnit.getColumnPosition();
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
