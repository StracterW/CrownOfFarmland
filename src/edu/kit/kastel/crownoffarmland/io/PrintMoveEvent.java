package edu.kit.kastel.crownoffarmland.io;

import edu.kit.kastel.crownoffarmland.game.MoveInformation;
import edu.kit.kastel.crownoffarmland.model.Coordinate;
import edu.kit.kastel.crownoffarmland.units.Unit;

public class PrintMoveEvent {
    private static final String INFORMATION_WRAPPER_OPEN = "[";
    private static final String INFORMATION_WRAPPER_CLOSE = "]";
    private static final String NO_LONGER_BLOCKS_FORMAT = "%s no longer blocks.\n";
    private static final String MOVES_TO_FORMAT = "%s moves to %s.\n";
    private static final String ATTACKS_REVEALED_FORMAT = "%s (%d/%d) attacks %s (%d/%d) on %s!\n";
    private static final String ATTACKS_HIDDEN_FORMAT = "%s (%d/%d) attacks %s on %s!\n";
    private static final String FLIPPED_FORMAT = "%s (%d/%d) was flipped on %s!\n";
    private static final String ELIMINATED_FORMAT = "%s was eliminated!\n";
    private static final String TAKES_DAMAGE_FORMAT = "%s takes %d damage!\n";
    private static final String ZERO_LP_FORMAT = "%s's life points dropped to 0!\n";
    private static final String WINS_FORMAT = "%s wins!\n";
    private static final String JOIN_FORCES_FORMAT = "%s and %s on %s join forces!\n";
    private static final String SUCCESS_MESSAGE = "Success!\n";
    private static final String UNION_FAILED_FORMAT = "Union failed. %s was eliminated.\n";
    private MoveInformation information;

    public PrintMoveEvent(MoveInformation information) {
        this.information = information;
    }

    public void printMoveEvent() {
        Unit selectedUnit = information.selectedUnit();

        printBlockade(selectedUnit);
        if (information.duelInformation() != null) {
            printAttack(selectedUnit);
        } else if (information.mergeInformation() != null) {
            printMoveTo(selectedUnit, information.targetPosition());
            printUnitsJoinForces(selectedUnit, information.mergeInformation().target(), information.targetPosition());
            if (information.mergeInformation().wasSuccessful()) {
                System.out.println(SUCCESS_MESSAGE);
            } else {
                System.out.printf(UNION_FAILED_FORMAT, information.mergeInformation().target());
            }
        } else {
            printMoveTo(selectedUnit, information.targetPosition());
        }
    }
    private void printUnitsJoinForces(Unit selectedUnit, Unit targetUnit, String targetPosition) {
        System.out.printf(JOIN_FORCES_FORMAT, selectedUnit, targetUnit, targetPosition);
    }
    private void printAttack(Unit selectedUnit) {
        //maybe check hidden or not for different output
        Unit defender = information.duelInformation().defenderUnit();
        String startPosition = Coordinate.toNotation(selectedUnit.getRow(), selectedUnit.getColumn());

        printRevealed(selectedUnit, defender);
        printFlip(selectedUnit, startPosition);
        printFlip(defender, information.targetPosition());
        printDestroyedUnits();
        if (information.duelInformation().defeatedUnit() != null) {
            printDamage();
            if (information.duelInformation().defeatedUnit() == defender) {
                printMoveTo(selectedUnit, information.targetPosition());
            }
        }

    }
    private void printRevealed(Unit selectedUnit, Unit defender) {
        System.out.printf(ATTACKS_REVEALED_FORMAT, selectedUnit.getName(), selectedUnit.getAttackValue(), selectedUnit.getDefenseValue(),
                defender.getName(), defender.getAttackValue(), defender.getDefenseValue(), information.targetPosition());
    }
    private void printMoveTo(Unit unit, String targetPosition) {
        System.out.printf(MOVES_TO_FORMAT, unit.getName(), targetPosition);
    }
    private void printDamage() {
        System.out.printf(TAKES_DAMAGE_FORMAT, information.duelInformation().defeatedUnit().getTeam().getName(), information.duelInformation().damage());
    }
    private void printFlip(Unit unit, String position) {
        if (!unit.isUnitRevealed()) {
            System.out.printf(FLIPPED_FORMAT, unit.getName(), unit.getAttackValue(), unit.getDefenseValue(), position);
        }
    }
    private void printDestroyedUnits() {
        Unit[] destroyedUnits = information.duelInformation().destroyedUnits();
        for (Unit unit: destroyedUnits) {
            System.out.printf(ELIMINATED_FORMAT, unit);
        }
    }
    private void printBlockade(Unit selectedUnit) {
        if (selectedUnit.isBlocking()) {
            System.out.printf(NO_LONGER_BLOCKS_FORMAT, selectedUnit);
        }
    }


}
