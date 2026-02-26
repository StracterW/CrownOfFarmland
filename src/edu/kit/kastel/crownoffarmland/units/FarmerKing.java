package edu.kit.kastel.crownoffarmland.units;

public class FarmerKing extends Unit{

    private static final String FARMER_KING_QUALIFIER = "Farmer";
    private static final String FARMER_KING_ROLE = "King";
    private static final int FARMER_KING_ATTACK_VALUE = 0;
    private static final int FARMER_KING_DEFENSE_VALUE = 0;

    public FarmerKing(int rowPosition, int columnPosition) {
        super(FARMER_KING_QUALIFIER, FARMER_KING_ROLE, FARMER_KING_ATTACK_VALUE, FARMER_KING_DEFENSE_VALUE);
        setRowPosition(rowPosition);
        setColumnPosition(columnPosition);

    }

    public void unitInteraction(Unit target, Unit[][] unitBoard, int row, int column) {
        if (target.getTeam() == this.getTeam()) {
        } else {
            handleDuel(target);
        }
    }
    public boolean isMoveDistanceValid(Unit selectedUnit, int row, int column) {
        int selectedRow = selectedUnit.getRowPosition();
        int selectedColumn = selectedUnit.getColumnPosition();
        return (Math.abs(selectedRow - row) <= 1 && Math.abs(selectedColumn - column) <= 1);
    }
}
