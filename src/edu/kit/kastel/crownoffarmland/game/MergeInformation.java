package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.units.Unit;

public record MergeInformation(
        boolean wasSuccessful,
        Unit initiator,
        Unit target,
        Unit fusedUnit
) {
}
