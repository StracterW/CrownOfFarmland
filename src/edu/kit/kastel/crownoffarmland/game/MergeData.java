package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.units.Unit;

public record MergeData (Unit mergedUnit, Team team, Unit[] mergedUnits) {
}
