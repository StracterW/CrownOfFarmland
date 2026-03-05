package edu.kit.kastel.crownoffarmland.io;

import edu.kit.kastel.crownoffarmland.units.Unit;

public class ShowUnit {
    private static final String EMPTY_FIELD = "<no unit>\n";
    private static final String SELECTED_REGULAR_UNIT = "%s (Team %s)\n";
    private static final String SELECTED_FARMER_KING = "%s's Farmer King\n";
    private static final String ATTACK_VALUE_OF_UNIT = "ATK: %s\n";
    private static final String DEFENSE_VALUE_OF_UNIT = "DEF: %s\n";
    public static final String OBSCURED_UNIT_MARKER = "???";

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

    private static void printUnitInformation(String name, String teamName, String attackValue, String defenseValue) {
        System.out.printf(SELECTED_REGULAR_UNIT, name, teamName);
        System.out.printf(ATTACK_VALUE_OF_UNIT, attackValue);
        System.out.printf(DEFENSE_VALUE_OF_UNIT, defenseValue);
    }
}
