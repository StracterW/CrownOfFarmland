package edu.kit.kastel.crownoffarmland.units;

import edu.kit.kastel.crownoffarmland.game.Team;
import edu.kit.kastel.crownoffarmland.model.Coordinate;

/**
 * Represents the core abstraction for all units in the game.
 * This class defines the fundamental state of a unit, including its combat statistics,
 * its current position on the board, and its status effects like blocking or movement exhaustion.
 * Subclasses implement specific unit types that inherit these properties.
 *
 * @author unvkn
 */
public abstract class Unit implements BoardElement {
    private static final String FULL_NAME_FORMATTED = "%s %s";
    private Coordinate position;
    private boolean isBlocking = false;
    private boolean inUpperCase = false;
    private Team team;
    private UnitInformation information;
    private boolean hasMovedThisTurn = false;

    /**
     * Constructs a new unit with a complete set of combat and identity attributes.
     * Initializes the unit's statistics and creates an immutable information record
     * for external data access.
     *
     * @param qualificator the descriptive prefix of the unit
     * @param role         the functional role or species of the unit
     * @param attackValue  the offensive power used during combat encounters
     * @param defenseValue the defensive capacity used to mitigate incoming damage
     * @param inUpperCase  determines if the unit's string representation uses capital letters
     */
    public Unit(String qualificator, String role, int attackValue, int defenseValue, boolean inUpperCase) {
        this.inUpperCase = inUpperCase;
        information = new UnitInformation(qualificator, role, attackValue, defenseValue);
    }

    /**
     * Provides a safe copy of the unit's statistics and identification.
     * The returned {@link UnitInformation} record is a snapshot, ensuring that
     * the internal state of this unit cannot be modified through the returned object.
     *
     * @return a defensive copy of the unit's information record
     */
    public UnitInformation getInformation() {
        return UnitInformation.copyOf(information);
    }

    /**
     * Associates this unit with a specific team.
     * This linkage is used to distinguish between friendly and hostile units
     * during movement and combat logic.
     *
     * @param team the team that shall gain control over this unit
     */
    public void setTeam(Team team) {
        this.team = team;
    }

    /**
     * Updates the movement status of the unit for the current game turn.
     * should be set to true after any valid move action and reset to
     * false at the start of a new turn.
     *
     * @param hasMoved true if the unit has completed its action, false if it is ready to move
     */
    public void setHasMovedThisTurn(boolean hasMoved) {
        hasMovedThisTurn = hasMoved;
    }


    /**
     * Indicates whether the unit has already performed its move action in this turn.
     * This is primarily used by the game logic to prevent a single unit from
     * acting multiple times per round.
     *
     * @return true if the unit's movement is exhausted, false otherwise
     */
    public boolean getHasMovedThisTurn() {
        return hasMovedThisTurn;
    }

    /**
     * Returns the team currently owning this unit.
     *
     * @return the {@link Team} object representing the owner
     */
    public Team getTeam() {
        return team;
    }

    /**
     * Checks if the unit's symbol or name should be displayed in uppercase.
     * This usually signifies a visual distinction on the board, often related to team ownership.
     *
     * @return true if uppercase rendering is enabled, false for lowercase
     */
    public boolean isInUpperCase() {
        return inUpperCase;
    }

    /**
     * Retrieves the current spatial location of the unit on the game board.
     *
     * @return the {@link Coordinate} representing the unit's current field
     */
    public Coordinate getPosition() {
        return position;
    }

    /**
     * Moves the unit to a new spatial location on the board.
     * This method only updates the internal state; actual board occupancy logic
     * is handled by the board manager.
     *
     * @param position the new {@link Coordinate} to be assigned to the unit
     */
    public void setPosition(Coordinate position) {
        this.position = position;
    }

    /**
     * Checks if the unit is currently in a defensive blocking stance.
     * A blocking unit typically has different interaction rules during combat
     * compared to a non-blocking unit.
     *
     * @return true if the unit is in blocking mode, false otherwise
     */
    public boolean isBlocking() {
        return isBlocking;
    }

    /**
     * Toggles the blocking state of the unit.
     * Entering a blocking state usually ends the unit's turn or modifies its
     * defense calculation until the next turn.
     *
     * @param blocking the new state to be applied
     */
    public void setBlocking(boolean blocking) {
        isBlocking = blocking;
    }

    /**
     * Returns the qualificator part of the unit's name.
     *
     * @return the string qualificator
     */
    public String getQualificator() {
        return information.qualificator();
    }

    /**
     * Returns the role part of the unit's name.
     *
     * @return the string role
     */
    public String getRole() {
        return information.role();
    }

    /**
     * Returns the base attack value of the unit.
     *
     * @return the integer attack strength
     */
    public int getAttackValue() {
        return information.attackValue();
    }

    /**
     * Returns the base defense value of the unit.
     *
     * @return the integer defense strength
     */
    public int getDefenseValue() {
        return information.defenseValue();
    }

    /**
     * Returns the full name of the unit.
     * Combines qualificator and role into a single formatted string.
     *
     * @return the complete name (e.g., "Farmer King")
     */
    public String getName() {
        return FULL_NAME_FORMATTED.formatted(information.qualificator(), information.role());
    }
}
