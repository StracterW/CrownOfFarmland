package edu.kit.kastel.crownoffarmland.units;

import edu.kit.kastel.crownoffarmland.game.DuelData;

public interface Duel {
    DuelData handleDuel(Unit defender);

}
