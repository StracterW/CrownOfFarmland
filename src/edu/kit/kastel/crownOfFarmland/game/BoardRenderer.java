package edu.kit.kastel.crownOfFarmland.game;

import edu.kit.kastel.crownOfFarmland.units.Unit;

public class BoardRenderer {
    private static final int NUMBER_CONNECTION_FIELD = 3;
    private static String[] symbolSet;
    private static final int NUMBER_FIELDS = 7;
    private static final int UPPER_EDGE_LEFT = 0;
    private static final int UPPER_MIDDLE = 4;
    private static final int MIDDLE_PARTS = 8;
    private static final int LOWER_MIDDLE = 6;
    private static final int MIDDLE_LEFT = 7;
    private static final int MIDDLE_RIGHT = 5;
    private static final int UPPER_EDGE_RIGHT = 1;
    private static final int LOW_EDGE_LEFT = 2;
    private static final int LOW_EDGE_RIGHT = 3;


    public BoardRenderer(String symbolSet) {
        this.symbolSet = symbolSet.split("");
    }

    public static void  boardToString(Unit[][] unitBoard) {
        System.out.println(verticalLine(unitBoard, 0));
    }

    public static String verticalLine(Unit[][] unitBoard, int verticalField) {
        String[] line = new String[29];
        line[0] = symbolSet[UPPER_EDGE_LEFT];
        line[28] = symbolSet[UPPER_EDGE_RIGHT];
        for (int i = 0; i < 27; i++) {
            if (i % 4 == 3) {
                line[i + 1] = symbolSet[UPPER_MIDDLE];
            } else {
                line[i + 1] = symbolSet[MIDDLE_PARTS];
            }
        }

        return String.join("", line);
    }
    public static String verticalFieldLine(String cornerLeft, String connection, String cornerRight) {
        return cornerLeft + connection.repeat(3) + cornerRight;
    }


}
