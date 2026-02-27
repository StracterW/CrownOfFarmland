package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.units.Unit;

public record DuelData(
        boolean successfulMatch,
        int damage,
        Unit[] destroyedUnits,
        Unit defenderUnit,
        Unit defeatedUnit
){
}
