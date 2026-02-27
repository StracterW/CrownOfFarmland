package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.model.Coordinate;
import edu.kit.kastel.crownoffarmland.units.Unit;

public record MoveInformation (
        Unit selectedUnit,
        DuelData duelInformation,
        MergeInformation mergeInformation
){
}
