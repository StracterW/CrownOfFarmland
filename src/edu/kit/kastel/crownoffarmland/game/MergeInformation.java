package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.units.Unit;

/**
 * A data transfer object (record) detailing the outcome of a merge attempt between two units.
 *
 * @param wasSuccessful indicates if the fusion criteria were met and a new unit was created
 * @param initiator     the unit that moved onto the target to start the merge
 * @param target        the unit that was already on the field
 * @param fusedUnit     the resulting unit if successful; may be null or the original unit if fusion failed or was identical
 * @author unvkn
 */
public record MergeInformation(
        boolean wasSuccessful,
        Unit initiator,
        Unit target,
        Unit fusedUnit
) {
}