package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidMoveException;
import edu.kit.kastel.crownoffarmland.units.RegularUnit;
import edu.kit.kastel.crownoffarmland.units.Unit;
import edu.kit.kastel.crownoffarmland.utilitys.MathUtil;

/**
 * Handles the logic for merging two units from the same team.
 * This class determines if two units are compatible for fusion based on specific
 * mathematical conditions (Symbiosis, GCD thresholds, or Prime compatibility)
 * and creates the resulting merged unit.
 *
 * @author unvkn
 */
public class MergeResolver {

    private static final String INVALID_MOVE_ON_KING_ERROR = "ERROR: Its not allowed to move too your own king.";

    /**
     * Attempts to merge the initiator unit into the target unit.
     * Checks for various fusion conditions: identical unit types, symbiosis,
     * and mathematical property matches between attack and defense values.
     *
     * @param actor  the unit initiating the merge
     * @param target the unit being merged into
     * @return a MergeInformation object containing the result of the fusion attempt
     * @throws InvalidMoveException if the initiator is a Farmer King
     */
    public MergeInformation handleMerge(Unit actor, Unit target) {
        if (actor.getTeam().isUnitFarmerKing(actor)) {
            throw new InvalidMoveException(INVALID_MOVE_ON_KING_ERROR);
        }
        if (actor.getName().equals(target.getName())) {
            return new MergeInformation(false, actor, target, actor);
        }
        if (isSymbioseValid(actor, target)) {
            Unit unit = fuseUnits(actor, target, actor.getAttackValue(), target.getDefenseValue());
            return new MergeInformation(true, actor, target, unit);
        }

        int combinedAttack = actor.getAttackValue() + target.getAttackValue();
        int combinedDefense = actor.getDefenseValue() + target.getDefenseValue();
        int greatestCommonDivisorAttack = MathUtil.getGreatestCommonDivisor(actor.getAttackValue(), target.getAttackValue());
        int greatestCommonDivisorDefense = MathUtil.getGreatestCommonDivisor(actor.getDefenseValue(), target.getDefenseValue());
        int maximumCommonDivisor = getMaximumDivisor(greatestCommonDivisorAttack, greatestCommonDivisorDefense);

        if (maximumCommonDivisor > 100) {
            Unit unit = fuseUnits(actor, target, combinedAttack - greatestCommonDivisorAttack, combinedDefense - greatestCommonDivisorDefense);
            return new MergeInformation(true, actor, target, unit);
        } else if (maximumCommonDivisor == 100) {
            if (isPrimeCompatible(actor.getAttackValue(), target.getAttackValue()) || isPrimeCompatible(actor.getDefenseValue(), target.getDefenseValue())) {
                Unit unit = fuseUnits(actor, target, combinedAttack, combinedDefense);
                return new MergeInformation(true, actor, target, unit);
            }
        }
        return new MergeInformation(false, actor, target, null);
    }

    /**
     * Checks if the divided values (by 100) of two attributes are both prime numbers.
     *
     * @param value1 first attribute value
     * @param value2 second attribute value
     * @return true if both divided values are prime
     */
    private boolean isPrimeCompatible(int value1, int value2) {
        return MathUtil.isPrime(value1 / 100) && MathUtil.isPrime(value2 / 100);
    }

    /**
     * Returns the larger of the two provided greatest common divisors.
     *
     * @param greatestCommonDivisorAttack  GCD of attack values
     * @param greatestCommonDivisorDefense GCD of defense values
     * @return the maximum value between the two divisors
     */
    private int getMaximumDivisor(int greatestCommonDivisorAttack, int greatestCommonDivisorDefense) {
        return Math.max(greatestCommonDivisorAttack, greatestCommonDivisorDefense);
    }

    /**
     * Validates if the units meet the Symbiosis condition where attack and
     * defense values are cross-mirrored.
     *
     * @param actor  the initiating unit
     * @param target the target unit
     * @return true if symbiosis requirements are met
     */
    private boolean isSymbioseValid(Unit actor, Unit target) {
        if (actor.getAttackValue() > target.getAttackValue()) {
            return (actor.getAttackValue() == target.getDefenseValue()) && (actor.getDefenseValue() == target.getAttackValue());
        }
        return false;
    }

    /**
     * Creates a new RegularUnit by combining properties of the actor and target.
     *
     * @param actor        the initiating unit
     * @param target       the target unit
     * @param attackValue  the attack value for the new unit
     * @param defenseValue the defense value for the new unit
     * @return a new unit representing the fusion result
     */
    private Unit fuseUnits(Unit actor, Unit target, int attackValue, int defenseValue) {
        RegularUnit mergedUnit = new RegularUnit(target.getQualificator() + " " + actor.getQualificator(), target.getRole(), attackValue, defenseValue);
        mergedUnit.setTeam(actor.getTeam());
        return mergedUnit;
    }
}