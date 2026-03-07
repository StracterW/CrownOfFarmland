package edu.kit.kastel.crownoffarmland.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class RandomWeightCalculator {
    private final List<Integer> randomWeights;
    private final List<Integer> upperBoundaryList = new ArrayList<>();
    private final Random randomGenerator;

    public RandomWeightCalculator(List<Integer> randomWeights, Random randomGenerator) {
        this.randomWeights = randomWeights;
        this.randomGenerator = randomGenerator;
        prepareIntervals();
    }
    private void prepareIntervals() {
        int currentSum = 1;
        for (int weight: randomWeights) {
            if (weight <= 0) {
                upperBoundaryList.add(currentSum);
            } else {
                currentSum += weight;
                upperBoundaryList.add(currentSum);
            }
        }
    }
    public int getWeightedRandomSelection() {
        System.out.println(upperBoundaryList);
        int randomNumber = randomGenerator.nextInt(1, upperBoundaryList.getLast());
        System.out.println("Random number: " + randomNumber);
        for (int i = 0; i < upperBoundaryList.size(); i++) {
            if (randomNumber <= upperBoundaryList.get(i)) {
                return i;
            }
        }

        return 0;
    }
}
