package edu.kit.kastel.crownoffarmland.units;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidMoveException;
import edu.kit.kastel.crownoffarmland.game.DuelData;
import edu.kit.kastel.crownoffarmland.game.MergeInformation;

import java.math.BigInteger;

public class RegularUnit extends Unit {

    private boolean isRevealed = false;
    private static final String INVALID_MOVE_ON_KING_ERROR = "ERROR: Its not allowed to move too your own king.";

    public RegularUnit(String qualificator, String role, int attackValue, int defenseValue) {
        super(qualificator, role, attackValue, defenseValue, false);
    }
    @Override
    public MergeInformation handleMerge(Unit mergeUnit) {
        if (this.getTeam().isUnitFarmerKing(mergeUnit)) {
            throw new InvalidMoveException(INVALID_MOVE_ON_KING_ERROR);
        }
        if (this.getName().equals(mergeUnit.getName())) {
            return new MergeInformation(false, this, mergeUnit, null);
        }
        if (isSymbioseValid(mergeUnit)) {
            Unit unit =  fuseUnits(mergeUnit, this.getAttackValue(), mergeUnit.getDefenseValue());
            return new MergeInformation(true, this, mergeUnit, unit);
        }
        int combinedAttack = this.getAttackValue() + mergeUnit.getAttackValue();
        int combinedDefense = this.getDefenseValue() + mergeUnit.getDefenseValue();
        int greatestCommonDivisorAttack = getGreatestCommonDivisor(this.getAttackValue(), mergeUnit.getAttackValue());
        int greatestCommonDivisorDefense = getGreatestCommonDivisor(this.getDefenseValue(), mergeUnit.getDefenseValue());
        int maximumCommonDivisor = getMaximumDivisor(greatestCommonDivisorAttack, greatestCommonDivisorDefense);
        if (maximumCommonDivisor > 100) {
            Unit unit = fuseUnits(mergeUnit, combinedAttack - greatestCommonDivisorAttack, combinedDefense - greatestCommonDivisorDefense);
            return new MergeInformation(true, this, mergeUnit, unit);
        } else if (maximumCommonDivisor == 100) {
            if (isPrimeCompatible(this.getAttackValue(), mergeUnit.getAttackValue()) || isPrimeCompatible(this.getDefenseValue(), mergeUnit.getDefenseValue())) {
                Unit unit = fuseUnits(mergeUnit, combinedAttack, combinedDefense);
                return new MergeInformation(true, this, mergeUnit, unit);
            }
        }
        return new MergeInformation(false, this, mergeUnit, null);
    }
    public DuelData handleDuel(Unit defender) {
        if (defender.getTeam().isUnitFarmerKing(defender)) {
            return new DuelData(true, this.getAttackValue(), null, defender, defender);
        } else {
            if (defender.isBlocking()) {
                return activeBlockDuel(defender);
            } else {
                return attackDuel(defender);
            }
        }
    }
    private DuelData attackDuel(Unit defender) {
        int attackDifference = this.getAttackValue() - defender.getAttackValue();
        if (attackDifference > 0) {
            Unit[] unitToRemove = {defender};
            return new DuelData(true, attackDifference, unitToRemove, defender, defender);

        } else if (attackDifference < 0) {
            Unit[] unitToRemove = {this};
            return new DuelData(true, Math.abs(attackDifference), unitToRemove, defender, this);


        } else {
            Unit[] unitToRemove = {defender, this};
            return new DuelData(true, 0, unitToRemove, defender,null);

        }
    }
    private DuelData activeBlockDuel(Unit defender) {
        int attackDefenseDifference = this.getAttackValue() - defender.getDefenseValue();
        if (attackDefenseDifference > 0) {
            Unit[] unitToRemove = {defender};
            return new DuelData(true, 0, unitToRemove,this, defender);
        } else if (attackDefenseDifference < 0) {
            return new DuelData(true, attackDefenseDifference, null, defender, this);
        }
        return new DuelData(true, 0, null, null, null);
    }
    public boolean isMoveDistanceValid(int selectedRow, int selectedColumn) {
        int row = this.getRow();
        int column = this.getColumn();
        return ((Math.abs(selectedRow - row) == 1 && selectedColumn == column)
                || (selectedRow == row && selectedColumn == column)
                || (selectedRow == row && Math.abs(selectedColumn - column) == 1));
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
    private boolean isSymbioseValid(Unit target) {
        if (this.getAttackValue() > target.getAttackValue()) {
            return (this.getAttackValue() == target.getDefenseValue()) && (this.getDefenseValue() == target.getAttackValue());
        }
        return false;

    }
    private boolean isPrime(int n) {
        if (n < 2) return false;
        return BigInteger.valueOf(n).isProbablePrime(10);
    }
    private Unit fuseUnits(Unit target, int attackValue, int defenseValue) {
        RegularUnit mergedUnit = new RegularUnit(target.getQualificator() + " " + this.getQualificator(), target.getRole(), attackValue, defenseValue);
        mergedUnit.setTeam(target.getTeam());
        return mergedUnit;
    }
    @Override
    public boolean isUnitRevealed() {
        return isRevealed;
    }
    @Override
    public void reveal() {
        isRevealed = false;
    }
}
