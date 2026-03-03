package edu.kit.kastel.crownoffarmland.io;

import edu.kit.kastel.crownoffarmland.game.DuelData;
import edu.kit.kastel.crownoffarmland.game.MergeInformation;
import edu.kit.kastel.crownoffarmland.game.MoveInformation;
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

    private PrintMoveEvent() {
    }

    public static void printMoveEvent(MoveInformation info) {
        if (info.wasBlocking()) {
            System.out.printf(NO_LONGER_BLOCKS_FORMAT, info.movingUnit().getName());
        }

        if (info.duelInformation() != null) {
            printDuelSequence(info);
        } else {
            printMovementSequence(info);
        }
    }

    private static void printDuelSequence(MoveInformation info) {
        DuelData duel = info.duelInformation();
        Unit attacker = info.movingUnit();
        Unit defender = duel.defenderUnit();

        printFlip(attacker, info.startPosition());
        printFlip(defender, info.targetPosition());

        System.out.printf("%s (%d/%d) attacks %s (%d/%d) on %s!\n",
                attacker.getName(), attacker.getAttackValue(), attacker.getDefenseValue(),
                defender.getName(), defender.getAttackValue(), defender.getDefenseValue(),
                info.targetPosition());

        printEliminations(duel);

        if (duel.damage() > 0) {
            System.out.printf("%s takes %d damage!\n", duel.defeatedUnit().getTeam().getName(), duel.damage());
        }
    }

    private static void printMovementSequence(MoveInformation info) {
        System.out.printf("%s moves to %s.\n", info.movingUnit().getName(), info.targetPosition());

        if (info.mergeInformation() != null) {
            MergeInformation merge = info.mergeInformation();
            System.out.printf("%s and %s on %s join forces!\n",
                    merge.initiator().getName(), merge.target().getName(), info.targetPosition());

            if (merge.wasSuccessful()) {
                System.out.println("Success!");
            } else {
                System.out.printf("Union failed. %s was eliminated.\n", merge.target().getName());
            }
        }
    }

    private static void printFlip(Unit unit, String pos) {
        if (!unit.isUnitRevealed()) {
            System.out.printf("%s (%d/%d) was flipped on %s!\n",
                    unit.getName(), unit.getAttackValue(), unit.getDefenseValue(), pos);
        }
    }

    private static void printEliminations(DuelData duel) {
        if (duel.destroyedUnits() != null) {
            for (Unit unit : duel.destroyedUnits()) {
                if (unit != null) {
                    System.out.printf("%s was eliminated!\n", unit.getName());
                }
            }
        }
    }

//    public static void printMoveEvent(MoveInformation information) {
//        Unit selectedUnit = information.selectedUnit();
//
//        printBlockade(selectedUnit);
//        if (information.duelInformation() != null) {
//            printAttack(information, selectedUnit);
//        } else if (information.mergeInformation() != null) {
//            printMoveTo(information.selectedUnit(), information.targetPosition());
//            printMergeEvent(information.mergeInformation());
//        } else {
//            printMoveTo(selectedUnit, information.targetPosition());
//        }
//    }
//    public static void printMergeEvent(MergeInformation information) {
//        String positon = Coordinate.toNotation(information.target().getRow(), information.target().getColumn());
//        printUnitsJoinForces(information.initiator(), information.target(), positon);
//        if (information.wasSuccessful()) {
//            System.out.printf(SUCCESS_MESSAGE);
//        } else {
//            System.out.printf(UNION_FAILED_FORMAT, information.target());
//        }
//    }
//    private static void printUnitsJoinForces(Unit selectedUnit, Unit targetUnit, String targetPosition) {
//        System.out.printf(JOIN_FORCES_FORMAT, selectedUnit, targetUnit, targetPosition);
//    }
//    private static void printAttack(MoveInformation information, Unit selectedUnit) {
//        //maybe check hidden or not for different output
//        Unit defender = information.duelInformation().defenderUnit();
//        String startPosition = Coordinate.toNotation(selectedUnit.getRow(), selectedUnit.getColumn());
//
//        printRevealed(information, selectedUnit, defender);
//        printFlip(selectedUnit, startPosition);
//        printFlip(defender, information.targetPosition());
//        printDestroyedUnits(information.duelInformation().destroyedUnits());
//        if (information.duelInformation().defeatedUnit() != null) {
//            printDamage(information);
//            if (information.duelInformation().defeatedUnit() == defender) {
//                printMoveTo(selectedUnit, information.targetPosition());
//            }
//        }
//
//    }
//    private static void printRevealed(MoveInformation information, Unit selectedUnit, Unit defender) {
//        System.out.printf(ATTACKS_REVEALED_FORMAT, selectedUnit.getName(), selectedUnit.getAttackValue(), selectedUnit.getDefenseValue(),
//                defender.getName(), defender.getAttackValue(), defender.getDefenseValue(), information.targetPosition());
//    }
//    private static void printMoveTo(Unit unit, String targetPosition) {
//        System.out.printf(MOVES_TO_FORMAT, unit.getName(), targetPosition);
//    }
//    private static void printDamage(MoveInformation information) {
//        System.out.printf(TAKES_DAMAGE_FORMAT, information.duelInformation().defeatedUnit().getTeam().getName(), information.duelInformation().damage());
//    }
//    private static void printFlip(Unit unit, String position) {
//        if (!unit.isUnitRevealed()) {
//            System.out.printf(FLIPPED_FORMAT, unit.getName(), unit.getAttackValue(), unit.getDefenseValue(), position);
//        }
//    }
//    private static void printDestroyedUnits(Unit[] destroyedUnits) {
//        for (Unit unit: destroyedUnits) {
//            System.out.printf(ELIMINATED_FORMAT, unit);
//        }
//    }
//    private static void printBlockade(Unit selectedUnit) {
//        if (selectedUnit.isBlocking()) {
//            System.out.printf(NO_LONGER_BLOCKS_FORMAT, selectedUnit);
//        }
//    }


}
