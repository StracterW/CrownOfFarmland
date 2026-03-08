package edu.kit.kastel.crownoffarmland.utilitys;

/**
 * Provides utility methods for mathematical operations.
 *
 * @author unvkn
 */
public class MathUtil {

    /**
     * Checks if a given integer is a prime number.
     *
     * @param number the integer to be checked
     * @return true if the specified number is prime, false otherwise
     */
    public static boolean isPrime(int number) {
        if (number <= 1) return false;
        if (number <= 3) return true;
        if (number % 2 == 0 || number % 3 == 0) return false;

        for (int i = 5; i * i <= number; i += 6) {
            if (number % i == 0 || number % (i + 2) == 0) {
                return false;
            }
        }
        return true;
    }

    /**
     * Calculates the greatest common divisor of two integers.
     *
     * @param value1 the first integer
     * @param value2 the second integer
     * @return the greatest common divisor of the two integers
     */
    public static int getGreatestCommonDivisor(int value1, int value2) {
        value1 = Math.abs(value1);
        value2 = Math.abs(value2);

        while (value2 != 0) {
            int temp = value2;
            value2 = value1 % value2;
            value1 = temp;
        }
        return value1;
    }
}