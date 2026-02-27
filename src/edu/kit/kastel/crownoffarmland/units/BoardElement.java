package edu.kit.kastel.crownoffarmland.units;

import edu.kit.kastel.crownoffarmland.game.Team;

public interface BoardElement {
    String getName();
    Team getTeam();
    boolean isRevealed();
    boolean isMoveDistanceValid(Unit selectedUnit, int row, int column);

    void onReveal();
}
