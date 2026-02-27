package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.units.RegularUnit;
import edu.kit.kastel.crownoffarmland.units.Unit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Deck {
    private static final int DECK_SIZE = 40;
    private static final int INDEX_QUALIFIER = 0;
    private static final int INDEX_ROLE = 1;
    private static final int INDEX_ATTACK = 2;
    private static final int INDEX_DEFENSE = 3;
    private static final String SEPARATOR = ";";
    private static final int NUMBER_OF_STARTER_UNITS = 4;
    private final List<Unit> unitStack;
    private final Random randomGenerator;
    private Team team;

    public Deck(List<String> unitStack, int[] deckCounts, Random randomGenerator) {
        this.randomGenerator = randomGenerator;
        this.unitStack = createUnitsDeck(unitStack, deckCounts);
        shuffleCards(randomGenerator);
    }
    private void shuffleCards(Random randomGenerator) {
        Collections.shuffle(unitStack, randomGenerator);
    }
    public boolean isStackEmpty() {
        return unitStack.isEmpty();
    }
    public Unit pickCard() {
        int randomIndex = randomGenerator.nextInt(0, unitStack.size());
        return unitStack.remove(randomIndex);
    }
    public List<Unit> getStarterUnits() {
        List<Unit> starterUnits = new ArrayList<>();
        for (int i = 0; i < NUMBER_OF_STARTER_UNITS; i++) {
            starterUnits.add(this.pickCard());
        }
        return starterUnits;
    }

    public void setTeam(Team team) {
        this.team = team;
        for (Unit unit : unitStack) {
            unit.setTeam(team);
        }
    }

    private List<Unit> createUnitsDeck(List<String> availableUnits, int[] unitCounts) {
        List<Unit> unitStack = new ArrayList<>();

        for (int typeIndex = 0; typeIndex < availableUnits.size(); typeIndex++) {
            int amountOfThisUnit = unitCounts[typeIndex];

            for (int i = 0; i < amountOfThisUnit; i++) {
                String[] attributes = availableUnits.get(typeIndex).split(SEPARATOR);

                String qualifier = attributes[INDEX_QUALIFIER];
                String role = attributes[INDEX_ROLE];
                int attack = Integer.parseInt(attributes[INDEX_ATTACK]);
                int defense = Integer.parseInt(attributes[INDEX_DEFENSE]);

                unitStack.add(new RegularUnit(qualifier, role, attack, defense));
            }
        }
        return unitStack;
    }
}
