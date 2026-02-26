package edu.kit.kastel.crownoffarmland.units;

import edu.kit.kastel.crownoffarmland.game.Team;

public abstract class Unit {
    private static final String UNIT_DETAILS_FORMATTED = "%s %s (%d/%d)";
    private static final String FULL_NAME_FORMATTED = "%s %s";
    private int rowPosition;
    private int columnPosition;
    private final String qualificator;
    private final String role;
    private final int attackValue;
    private final int defenseValue;
    private Team team;
    public Unit(String qualificator, String role, int attackValue, int defenseValue) {
        this.qualificator = qualificator;
        this.role = role;
        this.attackValue = attackValue;
        this.defenseValue = defenseValue;
    }
    public void setTeam(Team team) {
        this.team = team;
    }
    public Team getTeam() {
        return team;
    }

    public abstract boolean isMoveDistanceValid(Unit unit, int rowPosition, int columnPosition);
    public abstract void unitInteraction(Unit target);
    public int getRowPosition() {
        return rowPosition;
    }

    public void setRowPosition(int rowPosition) {
        this.rowPosition = rowPosition;
    }

    public int getColumnPosition() {
        return columnPosition;
    }

    public void setColumnPosition(int columnPosition) {
        this.columnPosition = columnPosition;
    }

    public String getQualificator() {
        return qualificator;
    }

    public String getRole() {
        return role;
    }

    public int getAttackValue() {
        return attackValue;
    }

    public int getDefenseValue() {
        return defenseValue;
    }

    public String getName() {
        return FULL_NAME_FORMATTED.formatted(qualificator, role);
    }
    public String toString() {
        return UNIT_DETAILS_FORMATTED.formatted(qualificator, role, attackValue, defenseValue);
    }
}
