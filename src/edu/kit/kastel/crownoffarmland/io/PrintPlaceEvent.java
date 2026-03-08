package edu.kit.kastel.crownoffarmland.io;

import edu.kit.kastel.crownoffarmland.game.MergeInformation;
import edu.kit.kastel.crownoffarmland.game.PlaceInformation;

/**
 * Handles the console output for unit placement events.
 * This class interprets a {@link PlaceInformation} object to display whether
 * units were successfully placed, merged upon placement, or eliminated due
 * to reaching the team's unit limit.
 *
 * @author unvkn
 */
public class PrintPlaceEvent {
    private PlaceInformation information;

    /**
     * Constructs a new placement event printer with the specified information.
     *
     * @param information the data container holding the results of a placement action
     */
    public PrintPlaceEvent(PlaceInformation information) {
        this.information = information;
    }

    /**
     * Prints the outcome of the placement action to the standard output.
     * The output varies based on three conditions:
     * <ul>
     * <li>If the unit limit is reached, it reports placement followed by immediate elimination.</li>
     * <li>If placement triggers a unit merge, it delegates to the merge sequence printer.</li>
     * <li>Otherwise, it simply reports the successful placement of units.</li>
     * </ul>
     */
    public void printPlacedUnits() {
        if (information.hasUnitLimitReached()) {
            for (String unitName : information.placedUnitNames()) {
                System.out.printf("%s places %s on %s.\n", information.teamName(), unitName, information.position());
                System.out.printf("%s was eliminated!", unitName);
            }
        } else if (!information.mergeInformations().isEmpty()) {
            printMergedUnits();
        } else {
            for (String unitName : information.placedUnitNames()) {
                System.out.printf("%s places %s on %s.\n", information.teamName(), unitName, information.position());
            }
        }
    }

    /**
     * Prints the sequence of events when placed units merge with existing units.
     */
    private void printMergedUnits() {
        for (MergeInformation mergeInformation : information.mergeInformations()) {
            System.out.printf("%s places %s on %s.\n", information.teamName(), mergeInformation.initiator().getName(), information.position());
            PrintMoveEvent.printMergeSequence(mergeInformation);
        }
    }
}