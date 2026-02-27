package edu.kit.kastel.crownoffarmland.units;

public record UnitInformation (String qualificator, String role, int attackValue, int defenseValue) {
    public static UnitInformation copyOf(UnitInformation other) {
        return new UnitInformation(other.qualificator(), other.role(), other.attackValue(), other.defenseValue());
    }
}
