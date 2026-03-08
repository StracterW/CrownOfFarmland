package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.units.Unit;

/**
 * A data transfer object (record) that encapsulates the result of a yield action.
 * It contains details about the discarded unit, team transitions, the status of
 * the next player's deck, and the game's winner if a victory condition was met.
 * * @param discardedUnit the unit that was removed from the hand or field
 *
 * @param activeTeamName    the name of the team that just performed the yield
 * @param nextTeamName      the name of the team whose turn is next
 * @param nextTeamDeckEmpty indicates if the next player's deck is out of cards
 * @param winnerName        the name of the winner, or null if the game continues
 * @author unvkn
 */
public record YieldInformation(
        Unit discardedUnit,
        String activeTeamName,
        String nextTeamName,
        boolean nextTeamDeckEmpty,
        String winnerName
) {
}