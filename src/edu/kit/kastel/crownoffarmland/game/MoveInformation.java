package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.units.Unit;

public record MoveInformation (
        Unit selectedUnit,
        String targetPosition,
        DuelData duelInformation,
        MergeInformation mergeInformation
){
}
