package edu.kit.kastel.crownoffarmland.units;

/**
 * Represents a data container for unit statistics and identification.
 *
 * @param qualificator the descriptive prefix of the unit
 * @param role         the primary role or type of the unit
 * @param attackValue  the offensive power of the unit
 * @param defenseValue the defensive strength of the unit
 * @author unvkn
 */
public record UnitInformation(String qualificator, String role, int attackValue, int defenseValue) {
    /**
     * Creates a deep copy of the provided unit information.
     *
     * @param other the information object to be copied
     * @return a new instance containing the same values as the original
     */
    public static UnitInformation copyOf(UnitInformation other) {
        return new UnitInformation(other.qualificator(), other.role(), other.attackValue(), other.defenseValue());
    }
}
