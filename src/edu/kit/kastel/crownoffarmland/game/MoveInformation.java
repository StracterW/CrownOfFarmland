package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.units.Unit;

public record MoveInformation(Unit movingUnit,
        boolean wasBlocking,
        String targetPosition,
        String startPosition,
        DuelInformation duelInformation,
        MergeInformation mergeInformation
){
}
