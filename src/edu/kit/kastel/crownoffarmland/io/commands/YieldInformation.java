package edu.kit.kastel.crownoffarmland.io.commands;

import edu.kit.kastel.crownoffarmland.units.Unit;

public record YieldInformation(
        Unit discardedUnit,
        String activeTeamName,
        String nextTeamName,
        boolean nextTeamDeckEmpty,
        String winnerName
) {
}
