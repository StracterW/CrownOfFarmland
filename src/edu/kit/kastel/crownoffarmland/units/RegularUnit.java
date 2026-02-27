package edu.kit.kastel.crownoffarmland.units;

import edu.kit.kastel.crownoffarmland.game.DuelData;

import java.math.BigInteger;

public class RegularUnit extends Unit {

    private boolean hidden = false;

    public RegularUnit(String qualificator, String role, int attackValue, int defenseValue) {
        super(qualificator, role, attackValue, defenseValue, false);
    }
    @Override
    public Unit handleMerge(Unit target) {
        if (this.getTeam().isUnitFarmerKing(target)) {
            return null;
        }
        if (this.getName().equals(target.getName())) {
            return this;
        }
        if (isSymbioseValid(target)) {
            return fuseUnits(target, this.getAttackValue(), target.getDefenseValue());
        }
        int combinedAttack = this.getAttackValue()+ target.getAttackValue();
        int combinedDefense = this.getDefenseValue()+ target.getDefenseValue();
        int greatestCommonDivisorAttack = getGreatestCommonDivisor(this.getAttackValue(), target.getAttackValue());
        int greatestCommonDivisorDefense = getGreatestCommonDivisor(this.getDefenseValue(), target.getDefenseValue());
        int maximumCommonDivisor = getMaximumDivisor(greatestCommonDivisorAttack, greatestCommonDivisorDefense);
        if (maximumCommonDivisor > 100) {
            return fuseUnits(target, combinedAttack - greatestCommonDivisorAttack, combinedDefense - greatestCommonDivisorDefense);
        } else if (maximumCommonDivisor == 100) {
            if (isPrimeCompatible(this.getAttackValue(), target.getAttackValue()) || isPrimeCompatible(this.getDefenseValue(), target.getDefenseValue())) {
                return fuseUnits(target, combinedAttack, combinedDefense);
            }
        }
        return this;
    }
    public DuelData handleDuel(Unit defender) {
        if (defender.getTeam().isUnitFarmerKing(defender)) {
            return new DuelData(true, this.getAttackValue(), null, this.getTeam(), defender.getTeam());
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
            return new DuelData(true, attackDifference, unitToRemove, this.getTeam(), defender.getTeam());

        } else if (attackDifference < 0) {
            Unit[] unitToRemove = {this};
            return new DuelData(true, Math.abs(attackDifference), unitToRemove, defender.getTeam(), this.getTeam());


        } else {
            Unit[] unitToRemove = {this, defender};
            return new DuelData(true, 0, unitToRemove, defender.getTeam(), this.getTeam());

        }
    }
    private DuelData activeBlockDuel(Unit defender) {
        int attackDefenseDifference = this.getAttackValue() - defender.getDefenseValue();
        if (attackDefenseDifference > 0) {
            Unit[] unitToRemove = {defender};
            return new DuelData(true, 0, unitToRemove,this.getTeam(), defender.getTeam());
        } else if (attackDefenseDifference < 0) {
            return new DuelData(true, attackDefenseDifference, null, defender.getTeam(), this.getTeam());
        }
        return new DuelData(true, 0, null, defender.getTeam(),this.getTeam());
    }
    public boolean isMoveDistanceValid(Unit selectedUnit, int row, int column) {
        int selectedRow = selectedUnit.getRowPosition();
        int selectedColumn = selectedUnit.getColumnPosition();
        return ((Math.abs(selectedRow - row) == 1 && selectedColumn == column) || (selectedRow == row && selectedColumn == column)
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
        return new RegularUnit(target.getQualificator() + this.getQualificator(), target.getRole(), attackValue, defenseValue);
    }
    @Override
    public void onReveal() {

    }
    @Override
    public boolean isRevealed() {
        return hidden;
    }
}
