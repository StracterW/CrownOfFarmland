package edu.kit.kastel.crownoffarmland.io;

import edu.kit.kastel.crownoffarmland.game.MergeInformation;
import edu.kit.kastel.crownoffarmland.game.PlaceInformation;

public class PrintPlaceEvent {
    private PlaceInformation information;

    public PrintPlaceEvent(PlaceInformation information) {
        this.information = information;
    }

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
    private void printMergedUnits() {
        for (MergeInformation mergeInformation: information.mergeInformations()) {
            System.out.printf("%s places %s on %s.\n", information.teamName(), mergeInformation.initiator().getName(), information.position());
            PrintMoveEvent.printMergeSequence(mergeInformation);
        }
    }
}
