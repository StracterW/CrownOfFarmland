package edu.kit.kastel.crownoffarmland.units;

import edu.kit.kastel.crownoffarmland.game.Team;


public abstract class Unit implements BoardElement{
    private static final String UNIT_DETAILS_FORMATTED = "%s %s (%d/%d)";
    private static final String FULL_NAME_FORMATTED = "%s %s";
    private int rowPosition;
    private int columnPosition;
    private final String qualificator;
    private final String role;
    private final int attackValue;
    private final int defenseValue;
    private boolean isBlocking = false;
    private boolean inUpperCase = false;
    private Team team;
    private UnitInformation information;
    private boolean hasMovedThisTurn = false;

    public Unit(String qualificator, String role, int attackValue, int defenseValue, boolean inUpperCase) {
        this.qualificator = qualificator;
        this.role = role;
        this.attackValue = attackValue;
        this.defenseValue = defenseValue;
        this.inUpperCase = inUpperCase;
        information = new UnitInformation(qualificator, role, attackValue, defenseValue);
    }
    public UnitInformation getInformation() {
        return UnitInformation.copyOf(information);
    }
    public void setTeam(Team team) {
        this.team = team;
    }
    public void setHasMovedThisTurn(boolean hasMoved) {
        hasMovedThisTurn = hasMoved;
    }
    public boolean getHasMovedThisTurn() {
        return hasMovedThisTurn;
    }
    public Team getTeam() {
        return team;
    }
    public boolean isInUpperCase() {
        return inUpperCase;
    }
    public int getRow() {
        return rowPosition;
    }


    public void setRowPosition(int rowPosition) {
        this.rowPosition = rowPosition;
    }

    public int getColumn() {
        return columnPosition;
    }

    public void setColumnPosition(int columnPosition) {
        this.columnPosition = columnPosition;
    }
    public boolean isBlocking() {
        return isBlocking;
    }

    public void setBlocking(boolean blocking) {
        isBlocking = blocking;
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
