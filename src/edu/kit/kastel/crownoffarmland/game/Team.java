package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.units.FarmerKing;
import edu.kit.kastel.crownoffarmland.units.Unit;

import java.util.ArrayList;
import java.util.List;

public class Team {
    private String name;
    private int healthValue = 8000;
    private int boardCount = 0;
    private int index0;
    private Deck deck;
    private List<Unit> onHand;
    private final FarmerKing farmerKing;
    private boolean turn;
    private List<Unit> placedUnits = new ArrayList<>();

    public Team(String name, Deck deck, boolean turn, FarmerKing farmerKing) {
        this.deck = deck;
        this.name = name;
        this.turn = turn;
        this.farmerKing = farmerKing;
        onHand = deck.getStarterUnits();
        placeUnit(farmerKing);

    }
    public String getName() {
        return name;
    }

    public void placeUnit(Unit unit) {
        placedUnits.add(unit);
    }

    public List<Unit> getOnHand() {
        return List.copyOf(onHand);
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
    public void makeTurn() {
        onHand.add(deck.pickCard());
    }
    public void addUnitToTeam(Unit unit) {
        placedUnits.add(unit);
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
        onHand.add(deck.pickCard());
    }

    public void takeDamage(int damage) {
        healthValue -= damage;
        if (healthValue <= 0) {
            System.out.println("Tot");
        }
    }

}
