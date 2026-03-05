package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.units.Unit;

public class DuelResolver {

    public DuelInformation handleDuel(Unit attacker, Unit defender) {
        boolean attackerFlipped = !attacker.isUnitRevealed();
        boolean defenderFlipped = !defender.isUnitRevealed();

        attacker.setRevealed(true);
        defender.setRevealed(true);

        int attackerDamage = 0;
        int defenderDamage = 0;
        boolean attackerDead = false;
        boolean defenderDead = false;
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
