package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.units.Unit;

/**
 * Represents a single atomic step during a placement action.
 * This record tracks whether a specific unit taken from the hand resulted in
 * a simple placement or a unit merge.
 *
 * @param unitFromHand the unit that was selected from the player's hand
 * @param wasMerge     true if this step resulted in a merge with an existing unit
 * @param mergeInfo    details about the merge; null if the action was a simple placement
 * @author unvkn
 */
public record PlacementStep(
        Unit unitFromHand,
        boolean wasMerge,
        MergeInformation mergeInfo
) {
}