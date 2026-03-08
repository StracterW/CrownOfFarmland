package edu.kit.kastel.crownoffarmland.io;

import edu.kit.kastel.crownoffarmland.units.Unit;

/**
 * Utility class for displaying detailed information about a unit on the game board.
 * It formats the output for the console, ensuring that obscured units (not revealed)
 * do not leak sensitive information like names or stats when viewed by an opponent.
 * * @author unvkn
 */
public class ShowUnit {
    private static final String EMPTY_FIELD = "<no unit>\n";
    private static final String SELECTED_REGULAR_UNIT = "%s (Team %s)\n";
    private static final String SELECTED_FARMER_KING = "%s's Farmer King\n";
    private static final String ATTACK_VALUE_OF_UNIT = "ATK: %s\n";
    private static final String DEFENSE_VALUE_OF_UNIT = "DEF: %s\n";

    /**
     * Placeholder for unit information that is currently hidden from the active player.
     */
    public static final String OBSCURED_UNIT_MARKER = "???";

    /**
     * Prints the details of a specified unit to the standard output.
     * If the unit is null, it prints an "empty field" message.
     * If the unit is a Farmer King, it prints a specific King message.
     * If a regular unit is not revealed and belongs to the opponent, its details are obscured.
     *
     * @param unit the unit whose information should be displayed
     */
    public static void printShowUnit(Unit unit) {
        if (unit == null) {
            System.out.print(EMPTY_FIELD);
        } else if (unit.getTeam().isUnitFarmerKing(unit)) {
            System.out.printf(SELECTED_FARMER_KING, unit.getTeam().getName());
        } else if (!unit.getTeam().isTurn() && !unit.isUnitRevealed()) {
            printUnitInformation(OBSCURED_UNIT_MARKER, unit.getTeam().getName(), OBSCURED_UNIT_MARKER, OBSCURED_UNIT_MARKER);
        } else {
            printUnitInformation(unit.getName(), unit.getTeam().getName(), String.valueOf(unit.getAttackValue()), String.valueOf(unit.getDefenseValue()));
        }
    }

    /**
     * Helper method to print the standardized four-line unit information block.
     *
     * @param name         the name or marker of the unit
     * @param teamName     the name of the owning team
     * @param attackValue  the formatted attack value or marker
     * @param defenseValue the formatted defense value or marker
     */
    private static void printUnitInformation(String name, String teamName, String attackValue, String defenseValue) {
        System.out.printf(SELECTED_REGULAR_UNIT, name, teamName);
        System.out.printf(ATTACK_VALUE_OF_UNIT, attackValue);
        System.out.printf(DEFENSE_VALUE_OF_UNIT, defenseValue);
    }
}