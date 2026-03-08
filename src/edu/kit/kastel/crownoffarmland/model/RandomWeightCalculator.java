package edu.kit.kastel.crownoffarmland.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class RandomWeightCalculator {
    private List<Integer> weights;
    private List<Integer> upperBoundaryList = new ArrayList<>();
    private Random randomGenerator;

    public RandomWeightCalculator(List<Integer> weights, Random randomGenerator, boolean isReversed) {
        this.weights = weights;
        this.randomGenerator = randomGenerator;
        if(isReversed) {
            prepareReversedIntervals();
        } else {
            prepareIntervals();
        }
    }
    private void prepareReversedIntervals() {
        int maximum = Integer.MIN_VALUE;
        for (int weight: weights) {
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
    private void prepareIntervals() {
        int currentSum = 1;
        for (int weight: weights) {
            if (weight <= 0) {
                upperBoundaryList.add(currentSum - 1);
            } else {
                currentSum += weight;
                upperBoundaryList.add(currentSum);
            }
        }
    }
    public int getWeightedRandomSelection() {
        //System.out.println(upperBoundaryList);
        int randomNumber = randomGenerator.nextInt(1, upperBoundaryList.getLast());
        //System.out.println("Random number: " + randomNumber);
        for (int i = 0; i < upperBoundaryList.size(); i++) {
            if (randomNumber <= upperBoundaryList.get(i)) {
                return i;
            }
        }

        return 0;
    }
}
