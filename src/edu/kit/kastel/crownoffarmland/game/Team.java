package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.model.Coordinate;
import edu.kit.kastel.crownoffarmland.units.FarmerKing;
import edu.kit.kastel.crownoffarmland.units.Unit;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a player team in the game.
 * This class manages the team's health, its deck of cards, hand cards,
 * and the units currently active on the game board. It tracks whether
 * it is currently the team's turn and maintains the status of its unique FarmerKing.
 * * @author unvkn
 */
public class Team {
    private static final int MAXIMUM_UNITS_ON_FIELD = 5;
    private String name;
    private int healthValue = 8000;
    private Deck deck;
    private List<Unit> onHandCards;
    private final FarmerKing farmerKing;
    private boolean turn;
    private List<Unit> placedUnits = new ArrayList<>();

    /**
     * Constructs a new Team and initializes its starting state.
     * Automatically assigns the team to its deck and FarmerKing,
     * draws the starting hand, and places the FarmerKing on the board.
     * * @param name the team name
     *
     * @param deck       the team's card deck
     * @param turn       true if it is currently this team's turn
     * @param farmerKing the team's primary leader unit
     */
    public Team(String name, Deck deck, boolean turn, FarmerKing farmerKing) {
        this.name = name;
        this.turn = turn;
        this.farmerKing = farmerKing;
        this.deck = deck;
        this.deck.setTeam(this);
        this.farmerKing.setTeam(this);
        onHandCards = deck.getStarterHand();
        placeUnit(farmerKing);
    }

    /**
     * Checks if the team has reached the maximum number of units allowed on the field.
     * * @return true if the field is full for this team
     */
    public boolean hasReachedUnitLimit() {
        return placedUnits.size() == MAXIMUM_UNITS_ON_FIELD;
    }

    /**
     * Advances the game to the next turn by toggling the active player.
     * If the new turn belongs to this team, it triggers card drawing,
     * resets movement flags for all units on the board, and ensures
     * that recently placed units are eligible to move.
     */
    public void nextTurn() {
        turn = !turn;
        if (turn) {
            pickCard();
            resetUnitMovement();
            for (Unit unit: placedUnits) {
                unit.setHasMovedThisTurn(false);
            }
        }
    }

    /**
     * @return the name of the team
     */
    public String getName() {
        return name;
    }

    /**
     * @return true if the deck stack is empty
     */
    public boolean isDeckEmpty() {
        return deck.isStackEmpty();
    }

    /**
     * @param unit the unit to be added to the field
     */
    public void placeUnit(Unit unit) {
        placedUnits.add(unit);
    }

    /**
     * Adds a card from the hand to the field at a specific coordinate.
     * * @param unit the unit to place
     *
     * @param position the board coordinate for the unit
     */
    public void placeHandCard(Unit unit, Coordinate position) {
        unit.setPosition(position);
        placedUnits.add(unit);
    }

    /**
     * @return a list of units currently on the board
     */
    public List<Unit> getPlacedUnits() {
        return placedUnits;
    }

    /**
     * @return current health points of the team
     */
    public int getHealthValue() {
        return healthValue;
    }

    /**
     * @return count of remaining cards in the deck
     */
    public int getNumberCardsInDeck() {
        return deck.getNumberOfCards();
    }

    /**
     * @return count of cards currently in hand
     */
    public int getNumberHandCards() {
        return onHandCards.size();
    }

    /**
     * @return count of units currently on the board
     */
    public int getNumberUnitsOnBoard() {
        return placedUnits.size();
    }

    /**
     * @param unitToPlaced the unit to remove from the hand
     */
    public void removeUnitFromHand(Unit unitToPlaced) {
        onHandCards.remove(unitToPlaced);
    }

    /**
     * @param cardIndex the index in the hand list
     * @return the unit at that index
     */
    public Unit getHandCardAt(int cardIndex) {
        return onHandCards.get(cardIndex);
    }

    /**
     * @return an immutable copy of the hand cards
     */
    public List<Unit> getOnHandCards() {
        return List.copyOf(onHandCards);
    }

    /**
     * @return the team's FarmerKing
     */
    public Unit getFarmerKing() {
        return farmerKing;
    }

    /**
     * @return true if it is this team's turn
     */
    public boolean isTurn() {
        return turn;
    }

    /**
     * @param unit the unit to remove from the board
     */
    public void removeUnit(Unit unit) {
        placedUnits.remove(unit);
    }

    /**
     * Checks if a specific unit belongs to this team.
     *
     * @param unit the unit to check
     * @return true if the unit is in the team's placed units list
     */
    public boolean isUnitInTeam(Unit unit) {
        return placedUnits.contains(unit);
    }

    /**
     * Checks if the given unit is the team's FarmerKing.
     *
     * @param unit the unit to check
     * @return true if it is the king
     */
    public boolean isUnitFarmerKing(Unit unit) {
        return unit == farmerKing;
    }

    /**
     * Draws a card from the deck and adds it to the hand.
     */
    public void pickCard() {
        onHandCards.add(deck.pickCard());
    }

    /**
     * Reduces the team's health value.
     *
     * @param damage the amount of damage to subtract
     */
    public void takeDamage(int damage) {
        healthValue -= damage;
    }

    /**
     * Resets the movement status of all units on the board for a new turn.
     */
    public void resetUnitMovement() {
        for (Unit unit : placedUnits) {
            unit.setHasMovedThisTurn(false);
        }
    }
}