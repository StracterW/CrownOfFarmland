package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.units.RegularUnit;
import edu.kit.kastel.crownoffarmland.units.Unit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Represents the deck of cards (units) for a team.
 * This class handles the creation of units from raw data, shuffling the deck
 * using a provided random generator, and managing the drawing of cards
 * for the starting hand and subsequent turns.
 *
 * @author unvkn
 */
public class Deck {
    private static final int DECK_SIZE = 40;
    private static final int INDEX_QUALIFIER = 0;
    private static final int INDEX_ROLE = 1;
    private static final int INDEX_ATTACK = 2;
    private static final int INDEX_DEFENSE = 3;
    private static final String SEPARATOR = ";";
    private static final int NUMBER_OF_STARTER_UNITS = 4;
    private final List<Unit> unitStack;

    /**
     * Constructs a new Deck, populates it with units based on the provided counts,
     * and shuffles the resulting stack.
     *
     * @param unitStack       a list of semicolon-separated strings containing unit attributes
     * @param deckCounts      an array indicating how many of each unit type should be created
     * @param randomGenerator the seed-based random generator for shuffling
     */
    public Deck(List<String> unitStack, int[] deckCounts, Random randomGenerator) {
        this.unitStack = createUnitsDeck(unitStack, deckCounts);
        shuffleCards(randomGenerator);
    }

    /**
     * Shuffles the unit stack using the provided random generator.
     *
     * @param randomGenerator the generator to ensure reproducible shuffles if seeded
     */
    private void shuffleCards(Random randomGenerator) {
        Collections.shuffle(unitStack, randomGenerator);
    }

    /**
     * Checks if there are no more cards left in the deck.
     *
     * @return true if the deck is empty
     */
    public boolean isStackEmpty() {
        return unitStack.isEmpty();
    }

    /**
     * Draws the top card from the deck and removes it from the stack.
     *
     * @return the removed {@link Unit}
     */
    public Unit pickCard() {
        if (!isStackEmpty()) {
            return unitStack.removeFirst();
        }
        return null;
    }

    /**
     * Draws the initial set of units for the player's starting hand.
     *
     * @return a list containing the starting units
     */
    public List<Unit> getStarterHand() {
        List<Unit> starterUnits = new ArrayList<>();
        for (int i = 0; i < NUMBER_OF_STARTER_UNITS; i++) {
            starterUnits.add(this.pickCard());
        }
        return starterUnits;
    }

    /**
     * Returns the current number of cards remaining in the deck.
     *
     * @return the deck size
     */
    public int getNumberOfCards() {
        return unitStack.size();
    }

    /**
     * Associates all units currently in the deck with a specific team.
     *
     * @param team the team to assign to the units
     */
    public void setTeam(Team team) {
        for (Unit unit : unitStack) {
            unit.setTeam(team);
        }
    }

    /**
     * Parses raw unit data and creates the specified number of unit instances.
     *
     * @param availableUnits list of unit attribute strings
     * @param unitCounts     array of quantities per unit type
     * @return a list of initialized {@link Unit} objects
     */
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