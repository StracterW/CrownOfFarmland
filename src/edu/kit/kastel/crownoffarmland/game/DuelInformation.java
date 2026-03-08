package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.units.Unit;

/**
 * A data transfer object (record) capturing the results of a duel.
 * It tracks the units involved, their initial visibility status, damage assigned
 * to the respective teams, and whether the units were eliminated from the board.
 *
 * @param attacker           the unit that initiated the attack
 * @param defender           the unit that was the target of the attack
 * @param attackerWasFlipped true if the attacker was revealed as a result of this duel
 * @param defenderWasFlipped true if the defender was revealed as a result of this duel
 * @param attackerTeamDamage the total damage points dealt to the attacker's team health
 * @param defenderTeamDamage the total damage points dealt to the defender's team health
 * @param attackerEliminated true if the attacker died during the duel
 * @param defenderEliminated true if the defender died during the duel
 * @author unvkn
 */
public record DuelInformation(
        Unit attacker,
        Unit defender,
        boolean attackerWasFlipped,
        boolean defenderWasFlipped,
        int attackerTeamDamage,
        int defenderTeamDamage,
        boolean attackerEliminated,
        boolean defenderEliminated
) {
    /**
     * Checks if the attacker's team suffered any health reduction.
     *
     * @return true if damage to attacker's team is greater than zero
     */
    public boolean attackerTookDamage() {
        return attackerTeamDamage > 0;
    }

    /**
     * Checks if the defender's team suffered any health reduction.
     *
     * @return true if damage to defender's team is greater than zero
     */
    public boolean defenderTookDamage() {
        return defenderTeamDamage > 0;
    }
}