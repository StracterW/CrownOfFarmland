package edu.kit.kastel.crownoffarmland.game;

import java.util.List;

public record PlaceInformation (
        String teamName,
        String position,
        List<String> placedUnitNames,
        List<MergeInformation> mergeInformations,
        boolean hasUnitLimitReached
){
}
