package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.units.Unit;

/**
 * A data transfer object (record) summarizing the results of a unit's movement.
 * It contains the movement path, whether a blocking state was interrupted, and
 * detailed results from potential duels or unit merges.
 *
 * @param movingUnit       the unit that performed the movement
 * @param wasBlocking      true if the unit was blocking before this move
 * @param targetPosition   the destination coordinate as a string
 * @param startPosition    the origin coordinate as a string
 * @param duelInformation  details of combat if a duel occurred; otherwise null
 * @param mergeInformation details of a unit merge if one occurred; otherwise null
 * @author unvkn
 */
public record MoveInformation(Unit movingUnit,
                              boolean wasBlocking,
                              String targetPosition,
                              String startPosition,
                              DuelInformation duelInformation,
                              MergeInformation mergeInformation
) {
}