package edu.kit.kastel.crownoffarmland.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class RandomWeightCalculator {
    private List<Integer> randomWeights;
    private List<Integer> upperBoundaryList = new ArrayList<>();
    private Random randomGenerator;
    private int sumOfWeights;

    public RandomWeightCalculator(List<Integer> randomWeights, Random randomGenerator) {
        this.randomWeights = randomWeights;
        this.randomGenerator = randomGenerator;
        prepareIntervals();
    }
    private void prepareIntervals() {
        int currentSum = 1;
        for (int weight: randomWeights) {
            sumOfWeights += weight;
            if (weight < 0) {
                upperBoundaryList.add(currentSum - 1);
            } else {
                currentSum += weight + 1;
                upperBoundaryList.add(currentSum);
            }
        }
    }
    public int getWeightedRandomSelection() {
        int randomNumber = randomGenerator.nextInt(1, sumOfWeights + 1);
        for (int i = 0; i < upperBoundaryList.size(); i++) {
            if (randomNumber >= upperBoundaryList.get(i)) {
                return i;
            }
        }
        return 0;
    }
}
