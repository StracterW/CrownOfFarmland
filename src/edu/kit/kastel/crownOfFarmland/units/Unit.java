package edu.kit.kastel.crownOfFarmland.units;

public record Unit(String qualificator, String role, int attackValue, int defenseValue) {
    private static final String UNIT_DETAILS_FORMATTED = "%s %s (%d/%d)";
    private static final String FULL_NAME_FORMATTED = "%s %s";

    public String getName() {
        return FULL_NAME_FORMATTED.formatted(qualificator, role);
    }
    public String toString() {
        return UNIT_DETAILS_FORMATTED.formatted(qualificator, role, attackValue, defenseValue);
    }
}
