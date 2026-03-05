package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.units.Unit;

public record PlacementStep(
        Unit unitFromHand,
        boolean wasMerge,
        MergeInformation mergeInfo // null, wenn es ein simpler Place war
) { }