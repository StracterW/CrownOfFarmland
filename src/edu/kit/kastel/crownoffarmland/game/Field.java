package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.units.Unit;

public class Field {
    private static int POS_X;
    private static int POS_Y;
    private Unit unit;

    public Field(int posX, int posY) {
        this.POS_X = posX;
        this.POS_Y = posY;
    }
    public String toString() {
        return "   "; //TODO
    }
}
