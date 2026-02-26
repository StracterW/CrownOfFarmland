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
    private final FarmerKing farmerKing;
    private boolean turn;
    private List<Unit> units = new ArrayList<>();

    public Team(String name, Deck deck, boolean turn, FarmerKing farmerKing) {
        this.deck = deck;
        this.name = name;
        this.turn = turn;
        this.farmerKing = farmerKing;
    }

    public boolean isTurn() {
        return turn;
    }

    public void setTurn() {
        this.turn = !turn;
    }
    public void addUnitToTeam(Unit unit) {
        units.add(unit);
    }

    public boolean isUnitInTeam(Unit unit) {
        return units.contains(unit);
    }
    public boolean isUnitFarmerKing(Unit unit) {
        return unit == farmerKing;
    }

    public void addDamage(int damage) {
        healthValue -= damage;
        if (healthValue <= 0) {
            System.out.println("Tot");
        }
    }

}
