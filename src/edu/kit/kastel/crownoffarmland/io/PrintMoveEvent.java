package edu.kit.kastel.crownoffarmland.io;

import edu.kit.kastel.crownoffarmland.game.DuelInformation;
import edu.kit.kastel.crownoffarmland.game.MergeInformation;
import edu.kit.kastel.crownoffarmland.game.MoveInformation;
import edu.kit.kastel.crownoffarmland.model.Coordinate;
import edu.kit.kastel.crownoffarmland.units.Unit;

public class PrintMoveEvent {
    private static final String INFORMATION_WRAPPER_OPEN = "[";
    private static final String INFORMATION_WRAPPER_CLOSE = "]";
    private static final String NO_LONGER_BLOCKS_FORMAT = "%s no longer blocks.\n";
    private static final String MOVES_TO_FORMAT = "%s moves to %s.\n";
    private static final String ATTACKS_REVEALED_FORMAT = "%s (%d/%d) attacks %s (%d/%d) on %s!\n";
    private static final String ATTACKS_HIDDEN_FORMAT = "%s (%d/%d) attacks ??? on %s!\n";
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

    public static void printMoveEvent(MoveInformation information) {
        if (information.wasBlocking()) {
            System.out.printf(NO_LONGER_BLOCKS_FORMAT, information.movingUnit().getName());
        }

        if (information.duelInformation() != null) {
            printDuelSequence(information);
        } else if (information.mergeInformation() != null) {
            printMergeSequence(information.mergeInformation());
        } else {
            printMovementSequence(information);
        }
    }

    private static void printUnitAttacks(Unit attacker, Unit defender, String position, boolean revealed) {
        if (revealed) {
            System.out.printf(ATTACKS_REVEALED_FORMAT,
                    attacker.getName(), attacker.getAttackValue(), attacker.getDefenseValue(),
                    defender.getName(), defender.getAttackValue(), defender.getDefenseValue(),
                    position);
            return;
        }
        System.out.printf(ATTACKS_HIDDEN_FORMAT,
                attacker.getName(), attacker.getAttackValue(), attacker.getDefenseValue(), position);
    }
    private static void printDuelSequence(MoveInformation info) {
        DuelInformation duel = info.duelInformation();
        Unit attacker = info.movingUnit();
        Unit defender = duel.defender();
        printUnitAttacks(attacker, defender, info.targetPosition(), duel.defenderWasFlipped());

        if (duel.attackerWasFlipped()) {
            printFlip(attacker, info.startPosition());
        }
        if (duel.defenderWasFlipped()) {
            printFlip(defender, info.targetPosition());
        }

        if (duel.defenderEliminated()) {
            System.out.printf("%s was eliminated!\n", duel.defender().getName());
        }
        if (duel.attackerEliminated()) {
            System.out.printf("%s was eliminated!\n", duel.attacker().getName());
        }

        if (duel.defenderTeamDamage() > 0) {
            System.out.printf("%s takes %d damage!\n",
                    duel.defender().getTeam().getName(), duel.defenderTeamDamage());
        }
        if (duel.attackerTeamDamage() > 0) {
            System.out.printf("%s takes %d damage!\n",
                    duel.attacker().getTeam().getName(), duel.attackerTeamDamage());
        }

        checkAndPrintGameOver(duel.attacker(), duel.attackerTookDamage(), duel.defender().getTeam().getName());
        checkAndPrintGameOver(duel.attacker(), duel.defenderTookDamage(), duel.attacker().getTeam().getName());

    }

    private static void checkAndPrintGameOver(Unit unit, boolean tookDamage, String opposingTeamName) {
        if (tookDamage) {
            if (unit.getTeam().getHealthValue() <= 0) {
                System.out.printf(ZERO_LP_FORMAT, unit.getTeam().getName());
                System.out.printf(WINS_FORMAT, opposingTeamName);
            }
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

    public static void printFlip(Unit unit, String position) {
        if (unit.isUnitRevealed()) {
            System.out.printf("%s (%d/%d) was flipped on %s!\n",
                    unit.getName(), unit.getAttackValue(), unit.getDefenseValue(), position);
        }
    }
    public static void printMergeSequence(MergeInformation information) {
        String positon = Coordinate.toNotation(information.target().getRow(), information.target().getColumn());
        printUnitsJoinForces(information.initiator(), information.target(), positon);
        if (information.wasSuccessful()) {
            System.out.printf(SUCCESS_MESSAGE);
        } else {
            System.out.printf(UNION_FAILED_FORMAT, information.target());
        }
    }
    private static void printUnitsJoinForces(Unit selectedUnit, Unit targetUnit, String targetPosition) {
        System.out.printf(JOIN_FORCES_FORMAT, selectedUnit, targetUnit, targetPosition);
    }
}
