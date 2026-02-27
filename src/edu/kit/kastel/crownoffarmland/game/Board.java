package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.io.BoardRenderer;
import edu.kit.kastel.crownoffarmland.model.VerbosityConfiguration;
import edu.kit.kastel.crownoffarmland.units.Unit;

public class Board {
    private final BoardRenderer RENDERER;

    public Board(String symbolSet, VerbosityConfiguration verbosity) {
        RENDERER = new BoardRenderer(symbolSet.toCharArray(), verbosity);
    }
    public void drawBoard(Unit[][] unitBoard, int selectedRow, int selectedColumn, Team hasTurn) {
        RENDERER.printBoard(unitBoard, selectedRow, selectedColumn, hasTurn);
    }

}
