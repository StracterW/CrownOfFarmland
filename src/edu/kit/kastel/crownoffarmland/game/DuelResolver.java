package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.units.Unit;

/**
 * Resolves the outcome of combat (duels) between two units.
 * This class calculates damage taken by each team and the survival status of the units
 * involved based on their attack/defense values and whether the defender is in a
 * blocking state.
 *
 * @author unvkn
 */
public class DuelResolver {

    /**
     * Handles a duel between an attacking unit and a defending unit.
     * The logic accounts for special cases like the Farmer King, blocking states,
     * and reveals units if they were previously hidden.
     *
     * @param attacker the unit initiating the combat
     * @param defender the unit being attacked
     * @return a DuelInformation object containing the calculated outcome of the combat
     */
    public DuelInformation handleDuel(Unit attacker, Unit defender) {
        boolean attackerFlipped = !attacker.isUnitRevealed();
        boolean defenderFlipped = !defender.isUnitRevealed();

        int attackerDamage = 0;
        int defenderDamage = 0;
        boolean attackerDead = false;
        boolean defenderDead = false;

        // Special case: Attacking the Farmer King
        if (defender.getTeam().isUnitFarmerKing(defender)) {
            return new DuelInformation(
                    attacker, defender, attackerFlipped, defenderFlipped,
                    attacker.getAttackValue(), 0, false, false
            );
        }

        if (defender.isBlocking()) {
            if (attacker.getAttackValue() > defender.getDefenseValue()) {
                defenderDead = true;
                defenderDamage = attacker.getAttackValue() - defender.getAttackValue();
            } else if (attacker.getAttackValue() < defender.getDefenseValue()) {
                attackerDamage = defender.getDefenseValue() - attacker.getAttackValue();
            }
        } else {
            int diff = attacker.getAttackValue() - defender.getAttackValue();
            if (diff > 0) {
                defenderDead = true;
                defenderDamage = diff;
            } else if (diff < 0) {
                attackerDead = true;
                attackerDamage = Math.abs(diff);
            } else {
                defenderDead = true;
                attackerDead = true;
            }
        }

        return new DuelInformation(
                attacker, defender, attackerFlipped, defenderFlipped,
                attackerDamage, defenderDamage, attackerDead, defenderDead
        );
    }
}