package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.model.Coordinate;
import edu.kit.kastel.crownoffarmland.units.FarmerKing;
import edu.kit.kastel.crownoffarmland.units.Unit;

import java.util.ArrayList;
import java.util.List;

public class Team {
    private static final int MAXIMUM_UNITS_ON_FIELD = 5;
    private String name;
    private int healthValue = 8000;
    private Deck deck;
    private List<Unit> onHandCards;
    private final FarmerKing farmerKing;
    private boolean turn;
    private List<Unit> placedUnits = new ArrayList<>();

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
    public boolean hasReachedUnitLimit() {
        return placedUnits.size() == MAXIMUM_UNITS_ON_FIELD;
    }
    public String getName() {
        return name;
    }
    public boolean isDeckEmpty() {
        return deck.isStackEmpty();
    }
    public void placeUnit(Unit unit) {
        placedUnits.add(unit);
    }
    public void placeHandCard(Unit unit, Coordinate position) {
        unit.setPosition(position);
        placedUnits.add(unit);
    }
    public List<Unit> getPlacedUnits() {
        return placedUnits;
    }
    public int getHealthValue() {
        return healthValue;
    }
    public int getNumberCardsInDeck() {
        return deck.getNumberOfCards();
    }
    public int getNumberHandCards() {
        return onHandCards.size();
    }
    public int getNumberUnitsOnBoard() {
        return placedUnits.size();
    }
    public void removeUnitFromHand(Unit unitToPlaced) {
        onHandCards.remove(unitToPlaced);

    }
    public Unit getHandCardAt(int cardIndex) {
        return onHandCards.get(cardIndex);
    }

    public List<Unit> getOnHandCards() {
        return List.copyOf(onHandCards);
    }

    public Unit getFarmerKing() {
        return farmerKing;
    }
    public boolean isTurn() {
        return turn;
    }

    public void setTurn() {
        this.turn = !turn;
    }
    public void removeUnit(Unit unit) {
        placedUnits.remove(unit);
    }
    public boolean isUnitInTeam(Unit unit) {
        return placedUnits.contains(unit);
    }
    public boolean isUnitFarmerKing(Unit unit) {
        return unit == farmerKing;
    }
    public void pickCard() {
        onHandCards.add(deck.pickCard());
    }

    public void takeDamage(int damage) {
        healthValue -= damage;
    }
    public void resetUnitMovement() {
        for (Unit unit: placedUnits) {
            unit.setHasMovedThisTurn(false);
        }
    }

}
