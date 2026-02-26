package edu.kit.kastel.crownoffarmland.units;

public class RegularUnit extends Unit {

    private final String qualificator = "Farmer";
    private final String role = "King";
    public RegularUnit(String qualificator, String role, int attackValue, int defenseValue) {
        super(qualificator, role, attackValue, defenseValue);
    }
    public void unitInteraction(Unit target) {
        if (target.getTeam() == this.getTeam()) {
            handleMerge(target);
        } else {
            handleDuel(target);
        }
    }
    private void handleMerge(Unit target) {

    }
    private void handleDuel(Unit target) {

    }
    public boolean isMoveDistanceValid(Unit selectedUnit,Unit[][] unitBoard, int row, int column) {
        int selectedRow = selectedUnit.getRowPosition();
        int selectedColumn = selectedUnit.getColumnPosition();
        return ((Math.abs(selectedRow - row) == 1 && selectedColumn == column) || (selectedRow == row && selectedColumn == column)
                || (selectedRow == row && Math.abs(selectedColumn - column) == 1));
    }
}
