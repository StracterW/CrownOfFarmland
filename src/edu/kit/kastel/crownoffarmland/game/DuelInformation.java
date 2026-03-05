package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.units.Unit;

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
    public boolean attackerTookDamage() {
        return attackerTeamDamage > 0;
    }
    public boolean defenderTookDamage() {
        return defenderTeamDamage > 0;
    }
}
