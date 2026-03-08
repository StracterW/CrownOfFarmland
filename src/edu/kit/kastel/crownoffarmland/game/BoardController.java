package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.model.Coordinate;
import edu.kit.kastel.crownoffarmland.units.Unit;

/**
 * The BoardController is responsible for updating the physical state of the game board
 * and the associated teams after game events such as movement, duels, or merges.
 * It acts as a bridge between the game logic and the board data structure.
 */
public class BoardController {
    private Board board;

    /**
     * Constructs a new BoardController with a reference to the game board.
     * * @param board the game board to be managed by this controller
     */
    public BoardController(Board board) {
        this.board = board;
    }

    /**
     * Updates the board and team states based on the results of a merge attempt.
     * If successful, the involved units are removed and the fused unit is placed.
     * * @param data the information containing the result and units involved in the merge
     */
    public void updateGameAfterMerge(MergeInformation data) {
        if (data.wasSuccessful()) {
            removeUnitFromGame(data.initiator());
            removeUnitFromGame(data.target());
            placeUnitOnBoard(data.fusedUnit(), data.initiator().getPosition());
        } else {
            removeUnitFromGame(data.target());
        }
    }

    /**
     * Places a unit on a specific board coordinate and ensures it is registered
     * within its respective team.
     * * @param unit the unit to be placed
     * @param position the coordinate where the unit should be located
     */
    private void placeUnitOnBoard(Unit unit, Coordinate position) {
        board.setUnitAt(unit, position);
        unit.setPosition(position);

        if (!unit.getTeam().isUnitInTeam(unit)) {
            unit.getTeam().placeUnit(unit);
        }
    }

    /**
     * Updates the game state after a duel, handling health reduction for teams
     * and removing eliminated units from the board. If the attacker wins and
     * survives, it moves to the defender's previous position.
     * * @param information details about damage, elimination, and combatants
     * @param targetPosition the coordinate of the defender
     * @param selectedPosition the starting coordinate of the attacker
     */
    public void updateGameAfterDuel(DuelInformation information, Coordinate targetPosition, Coordinate selectedPosition) {
        if (information.defenderTookDamage())
            information.defender().getTeam().takeDamage(information.defenderTeamDamage());
        if (information.attackerTookDamage())
            information.attacker().getTeam().takeDamage(information.attackerTeamDamage());

        if (information.defenderEliminated()) {
            removeUnitFromGame(information.defender());
        }
        if (information.attackerEliminated()) {
            removeUnitFromGame(information.attacker());
        }

        if (!information.attackerEliminated() && information.defenderEliminated()
                && information.attacker().getAttackValue() > information.defender().getAttackValue()) {
            updateGameAfterMove(information.attacker(), targetPosition, selectedPosition);
        }
    }

    /**
     * Removes a unit from both the board and its team list.
     * * @param unit the unit to be removed from the game
     */
    private void removeUnitFromGame(Unit unit) {
        if (unit == null) {
            return;
        }
        board.clearField(unit.getPosition());
        unit.getTeam().removeUnit(unit);
    }

    /**
     * Executes a simple movement by clearing the unit's old position
     * and placing it on the target coordinate.
     * * @param selectedUnit the unit that is moving
     * @param targetPosition the destination coordinate
     * @param position the current (old) coordinate of the unit
     */
    public void updateGameAfterMove(Unit selectedUnit, Coordinate targetPosition, Coordinate position) {
        selectedUnit.setPosition(targetPosition);
        board.clearField(position);
        board.setUnitAt(selectedUnit, targetPosition);
    }
}