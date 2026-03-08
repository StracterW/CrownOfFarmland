package edu.kit.kastel.crownoffarmland.io;

import edu.kit.kastel.crownoffarmland.game.DuelInformation;
import edu.kit.kastel.crownoffarmland.game.MergeInformation;
import edu.kit.kastel.crownoffarmland.game.MoveInformation;
import edu.kit.kastel.crownoffarmland.model.Coordinate;
import edu.kit.kastel.crownoffarmland.units.Unit;

/**
 * Provides static utility methods to print detailed movement and combat sequences.
 * This class processes {@link MoveInformation} to generate a step-by-step
 * narrative of a unit's action, including stance changes (blocking), movement,
 * combat duels, and merging of forces.
 *
 * @author unvkn
 */
public class PrintMoveEvent {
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

    /**
     * Prevents instantiation of this utility class.
     */
    private PrintMoveEvent() {
    }

    /**
     * Interprets movement data and prints the corresponding sequence to the console.
     * It automatically handles stance updates and branches into duel, merge,
     * or simple movement logic based on the provided information.
     *
     * @param information the movement data to be displayed
     */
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

    /**
     * Displays the combat dialogue between two units.
     *
     * @param attacker the unit initiating the attack
     * @param defender the unit being targeted
     * @param position the board coordinate where the attack occurs
     * @param revealed true if the defender's identity is known, false otherwise
     */
    private static void printUnitAttacks(Unit attacker, Unit defender, String position, boolean revealed) {
        if (!revealed) {
            System.out.printf(ATTACKS_REVEALED_FORMAT,
                    attacker.getName(), attacker.getAttackValue(), attacker.getDefenseValue(),
                    defender.getName(), defender.getAttackValue(), defender.getDefenseValue(),
                    position);
            return;
        }
        System.out.printf(ATTACKS_HIDDEN_FORMAT,
                attacker.getName(), attacker.getAttackValue(), attacker.getDefenseValue(), position);
    }

    /**
     * Processes and prints a full duel sequence, including flips, damage, and eliminations.
     * It also checks if the damage resulted in a game-over state.
     *
     * @param info the movement information containing duel details
     */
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
            System.out.printf(ELIMINATED_FORMAT, duel.defender().getName());
        }
        if (duel.attackerEliminated()) {
            System.out.printf(ELIMINATED_FORMAT, duel.attacker().getName());
        }

        if (duel.defenderTeamDamage() > 0) {
            System.out.printf(TAKES_DAMAGE_FORMAT,
                    duel.defender().getTeam().getName(), duel.defenderTeamDamage());
        }
        if (duel.attackerTeamDamage() > 0) {
            System.out.printf(TAKES_DAMAGE_FORMAT,
                    duel.attacker().getTeam().getName(), duel.attackerTeamDamage());
        }
        if (duel.defenderEliminated()) {
            System.out.printf(MOVES_TO_FORMAT, duel.attacker().getName(), info.targetPosition());
        }

        checkAndPrintGameOver(duel.attacker(), duel.attackerTookDamage(), duel.defender().getTeam().getName());
        checkAndPrintGameOver(duel.defender(), duel.defenderTookDamage(), duel.attacker().getTeam().getName());
    }

    /**
     * Checks if a team's health reached zero and prints the victory message.
     *
     * @param unit             the unit whose team might have taken fatal damage
     * @param tookDamage       flag indicating if damage was received
     * @param opposingTeamName name of the potential winner
     */
    private static void checkAndPrintGameOver(Unit unit, boolean tookDamage, String opposingTeamName) {
        if (tookDamage) {
            if (unit.getTeam().getHealthValue() <= 0) {
                System.out.printf(ZERO_LP_FORMAT, unit.getTeam().getName());
                System.out.printf(WINS_FORMAT, opposingTeamName);
            }
        }
    }

    /**
     * Prints a standard movement sequence, including optional merge notifications.
     *
     * @param info the movement information
     */
    private static void printMovementSequence(MoveInformation info) {
        System.out.printf("%s moves to %s.\n", info.movingUnit().getName(), info.targetPosition());

        if (info.mergeInformation() != null) {
            MergeInformation merge = info.mergeInformation();
            System.out.printf("%s and %s on %s join forces!\n",
                    merge.initiator().getName(), merge.target().getName(), info.targetPosition());

            if (merge.wasSuccessful()) {
                System.out.println("Success!");
            } else {
                System.out.printf(UNION_FAILED_FORMAT, merge.target().getName());
            }
        }
    }

    /**
     * Prints a notification when a unit is flipped (revealed).
     *
     * @param unit     the unit being flipped
     * @param position the notation of the field where the flip occurs
     */
    public static void printFlip(Unit unit, String position) {
        if (unit.isUnitRevealed()) {
            System.out.printf(FLIPPED_FORMAT, unit.getName(), unit.getAttackValue(), unit.getDefenseValue(), position);
        }
    }

    /**
     * Prints the sequence for two units joining forces (merging).
     *
     * @param information the merge data
     */
    public static void printMergeSequence(MergeInformation information) {
        String positon = Coordinate.toNotation(information.target().getPosition());
        printUnitsJoinForces(information.initiator(), information.target(), positon);
        if (information.wasSuccessful()) {
            System.out.printf(SUCCESS_MESSAGE);
        } else {
            System.out.printf(UNION_FAILED_FORMAT, information.target());
        }
    }

    /**
     * Prints the initial "join forces" message for a merge attempt.
     *
     * @param selectedUnit   the moving or newly placed unit
     * @param targetUnit     the unit already on the field
     * @param targetPosition the coordinate of the target field
     */
    private static void printUnitsJoinForces(Unit selectedUnit, Unit targetUnit, String targetPosition) {
        System.out.printf(JOIN_FORCES_FORMAT, selectedUnit, targetUnit, targetPosition);
    }
}