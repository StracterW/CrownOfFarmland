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
    private final List<Unit> units;
    private final Random randomGenerator;
    private Team team;

    public Deck(List<String> units, int[] deckCounts, Random randomGenerator) {
        this.randomGenerator = randomGenerator;
        this.units = createUnitsDeck(units, deckCounts);
        shuffleCards(this.units, randomGenerator);
    }
    private void shuffleCards(List<Unit> deck, Random randomGenerator) {
        Collections.shuffle(deck, randomGenerator);
    }
    private void pickCard() {

    }

    public void setTeam(Team team) {
        this.team = team;
        // Wichtig: Jetzt kannst du alle Units im Deck auf dieses Team setzen
        for (Unit unit : units) {
            unit.setTeam(team);
        }
    }

    private List<Unit> createUnitsDeck(List<String> availableUnits, int[] unitCounts) {
        List<Unit> unitsStack = new ArrayList<>();

        for (int typeIndex = 0; typeIndex < availableUnits.size(); typeIndex++) {
            int amountOfThisUnit = unitCounts[typeIndex];

            for (int i = 0; i < amountOfThisUnit; i++) {
                String[] attributes = availableUnits.get(typeIndex).split(SEPARATOR);

                String qualifier = attributes[INDEX_QUALIFIER];
                String role = attributes[INDEX_ROLE];
                int attack = Integer.parseInt(attributes[INDEX_ATTACK]);
                int defense = Integer.parseInt(attributes[INDEX_DEFENSE]);

                unitsStack.add(new RegularUnit(qualifier, role, attack, defense));
            }
        }
        return unitsStack;
    }
}
