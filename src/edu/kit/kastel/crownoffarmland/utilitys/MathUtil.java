package edu.kit.kastel.crownoffarmland.utilitys;

import java.math.BigInteger;

public class MathUtil {

    public static boolean isPrime(int n) {
        if (n < 2) return false;
        return BigInteger.valueOf(n).isProbablePrime(10);
    }

    public static int getGreatestCommonDivisor(int value1, int value2) {
        return BigInteger.valueOf(value1).gcd(BigInteger.valueOf(value2)).intValue();
    }
}
