package edu.kit.kastel.crownoffarmland.game;

import java.util.List;

/**
 * Encapsulates the complete result of a "place" command.
 * This record summarizes the changes made to the board, including which units
 * were placed, any merges that occurred, and whether the team has reached
 * its unit deployment limit.
 *
 * @param teamName            the name of the team performing the placement
 * @param position            the board notation of the target field
 * @param placedUnitNames     a list of names of the units involved in the placement
 * @param mergeInformations   a list of details for any merges that occurred during this action
 * @param hasUnitLimitReached true if the team can no longer place units on the board
 * @author unvkn
 */
public record PlaceInformation(
        String teamName,
        String position,
        List<String> placedUnitNames,
        List<MergeInformation> mergeInformations,
        boolean hasUnitLimitReached
) {
}