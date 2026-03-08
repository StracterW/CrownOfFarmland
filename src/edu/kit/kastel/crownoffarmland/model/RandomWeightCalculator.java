package edu.kit.kastel.crownoffarmland.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Calculates a selection index based on the principle of weighted random choice.
 * This utility maps a list of weights into numerical intervals to allow for
 * selections where higher weights result in a higher probability of being chosen.
 * It supports both standard intervals and reversed intervals for inverse logic.
 *
 * @author unvkn
 */
public class RandomWeightCalculator {
    private List<Integer> weights;
    private List<Integer> upperBoundaryList = new ArrayList<>();
    private Random randomGenerator;

    /**
     * Constructs a new calculator and initializes the interval boundaries based on the provided weights.
     *
     * @param weights         a list of integers representing the weights of the options
     * @param randomGenerator the {@link Random} instance used for generating the selection
     * @param isReversed      if true, the logic is inverted so that smaller original weights
     *                        receive a higher probability of selection
     */
    public RandomWeightCalculator(List<Integer> weights, Random randomGenerator, boolean isReversed) {
        this.weights = weights;
        this.randomGenerator = randomGenerator;
        if (isReversed) {
            prepareReversedIntervals();
        } else {
            prepareIntervals();
        }
    }

    /**
     * Prepares the cumulative interval boundaries using an inverted logic.
     * The maximum weight found in the list is used as a baseline, and weights are
     * recalculated as the difference to this maximum.
     */
    private void prepareReversedIntervals() {
        int maximum = Integer.MIN_VALUE;
        for (int weight : weights) {
            if (weight > maximum) {
                maximum = weight;
            }
        }
        int currentUpperBound = 0;
        for (int weight : weights) {
            int reversedWeight = maximum - weight;
            currentUpperBound += reversedWeight;
            upperBoundaryList.add(currentUpperBound);
        }
    }

    /**
     * Prepares the cumulative interval boundaries based on the standard weights.
     * Non-positive weights result in an empty interval, effectively giving them
     * a selection probability of zero.
     */
    private void prepareIntervals() {
        int currentSum = 1;
        for (int weight : weights) {
            if (weight <= 0) {
                upperBoundaryList.add(currentSum - 1);
            } else {
                currentSum += weight;
                upperBoundaryList.add(currentSum);
            }
        }
    }

    /**
     * Performs a weighted random selection and returns the index of the chosen element.
     * The method picks a random number within the total range of the intervals and
     * finds the corresponding index in the boundary list.
     *
     * @return the zero-based index of the selected weight option
     */
    public int getWeightedRandomSelection() {
        // System.out.println(upperBoundaryList);
        int randomNumber = randomGenerator.nextInt(1, upperBoundaryList.getLast());
        // System.out.println("Random number: " + randomNumber);
        for (int i = 0; i < upperBoundaryList.size(); i++) {
            if (randomNumber <= upperBoundaryList.get(i)) {
                return i;
            }
        }

        return 0;
    }
}