package edu.kit.kastel.crownOfFarmland.model;

public class CrownOfFarm {
    private Unit[][] unitBoard = new Unit[7][7];
    private int[] selectedField = new int[2];


    public int[] getSelectedField() {
        return selectedField.clone();
    }
}
