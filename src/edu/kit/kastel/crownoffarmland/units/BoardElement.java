package edu.kit.kastel.crownoffarmland.units;

import edu.kit.kastel.crownoffarmland.game.Team;

public interface BoardElement {
    String getName();
    Team getTeam();
    boolean isUnitRevealed();
    boolean isMoveDistanceValid(int selectedRow, int selectedColumn);

    void setRevealed(boolean revealed);
}
