package edu.kit.kastel.crownoffarmland.units;

import edu.kit.kastel.crownoffarmland.game.Team;
import edu.kit.kastel.crownoffarmland.model.Coordinate;

public interface BoardElement {
    String getName();
    Team getTeam();
    boolean isUnitRevealed();
    boolean isMoveDistanceValid(Coordinate position);
    boolean isPlaceDistanceValid(Coordinate position);

    void setRevealed(boolean revealed);
}
