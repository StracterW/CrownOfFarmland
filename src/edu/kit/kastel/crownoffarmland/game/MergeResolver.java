package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidMoveException;
import edu.kit.kastel.crownoffarmland.units.RegularUnit;
import edu.kit.kastel.crownoffarmland.units.Unit;

import java.math.BigInteger;

public class MergeResolver {

    private static final String INVALID_MOVE_ON_KING_ERROR = "ERROR: Its not allowed to move too your own king.";

    public MergeInformation handleMerge(Unit actor, Unit target) {

        if (actor.getTeam().isUnitFarmerKing(actor)) {
            throw new InvalidMoveException(INVALID_MOVE_ON_KING_ERROR);
        }
        if (actor.getName().equals(target.getName())) {
            return new MergeInformation(false, actor, target, actor);
        }
        if (isSymbioseValid(actor, target)) {
            Unit unit =  fuseUnits(actor, target, actor.getAttackValue(), target.getDefenseValue());
            return new MergeInformation(true, actor, target, unit);
        }
        int combinedAttack = actor.getAttackValue() + target.getAttackValue();
        int combinedDefense = actor.getDefenseValue() + target.getDefenseValue();
        int greatestCommonDivisorAttack = getGreatestCommonDivisor(actor.getAttackValue(), target.getAttackValue());
        int greatestCommonDivisorDefense = getGreatestCommonDivisor(actor.getDefenseValue(), target.getDefenseValue());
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


    private boolean isPrimeCompatible(int value1, int value2) {
        return isPrime(value1 / 100) && isPrime(value2 / 100);
    }
    private int getGreatestCommonDivisor(int value1, int value2) {
        return BigInteger.valueOf(value1).gcd(BigInteger.valueOf(value2)).intValue();
    }
    private int getMaximumDivisor(int greatestCommonDivisorAttack, int greatestCommonDivisorDefense) {
        return Math.max(greatestCommonDivisorAttack, greatestCommonDivisorDefense);

    }
    private boolean isSymbioseValid(Unit actor, Unit target) {
        if (actor.getAttackValue() > target.getAttackValue()) {
            return (actor.getAttackValue() == target.getDefenseValue()) && (actor.getDefenseValue() == target.getAttackValue());
        }
        return false;

    }
    private boolean isPrime(int n) {
        if (n < 2) return false;
        return BigInteger.valueOf(n).isProbablePrime(10);
    }
    private Unit fuseUnits(Unit actor, Unit target, int attackValue, int defenseValue) {
        RegularUnit mergedUnit = new RegularUnit(target.getQualificator() + " " + actor.getQualificator(), target.getRole(), attackValue, defenseValue);
        mergedUnit.setTeam(actor.getTeam());
        return mergedUnit;
    }
}
