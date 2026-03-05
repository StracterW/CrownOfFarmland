package edu.kit.kastel.crownoffarmland.units;


public class RegularUnit extends Unit {

    private boolean isRevealed = false;

    public RegularUnit(String qualificator, String role, int attackValue, int defenseValue) {
        super(qualificator, role, attackValue, defenseValue, false);
    }

    public boolean isMoveDistanceValid(int selectedRow, int selectedColumn) {
        int row = this.getRow();
        int column = this.getColumn();
        return ((Math.abs(selectedRow - row) == 1 && selectedColumn == column)
                || (selectedRow == row && selectedColumn == column)
                || (selectedRow == row && Math.abs(selectedColumn - column) == 1));
    }

    public boolean isUnitRevealed() {
        return isRevealed;
    }
    public void setRevealed(boolean revealed) {
        isRevealed = revealed;
    }
}
