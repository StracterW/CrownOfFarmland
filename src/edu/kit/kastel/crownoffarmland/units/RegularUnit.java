package edu.kit.kastel.crownoffarmland.units;


import edu.kit.kastel.crownoffarmland.model.Coordinate;

public class RegularUnit extends Unit {

    private boolean isRevealed = false;

    public RegularUnit(String qualificator, String role, int attackValue, int defenseValue) {
        super(qualificator, role, attackValue, defenseValue, false);
    }

    public boolean isMoveDistanceValid(Coordinate position) {
        return this.getPosition().isCrossNeighbor(position);
    }
    public boolean isPlaceDistanceValid(Coordinate position) {
        return false;
    }

    public boolean isUnitRevealed() {
        return isRevealed;
    }
    public void setRevealed(boolean revealed) {
        isRevealed = revealed;
    }
}
