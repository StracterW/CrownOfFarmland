package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.units.Unit;

public class Field {
    private  int positionX;
    private  int positionY;
    private Unit unit;

    public Field(int posX, int posY) {
        this.positionX = posX;
        this.positionY = posY;
    }
    public int getPositionX() {
        return positionX;
    }
    public int getPositionY() {
        return positionY;
    }
    public String toString() {
        return "   "; //TODO
    }
}
