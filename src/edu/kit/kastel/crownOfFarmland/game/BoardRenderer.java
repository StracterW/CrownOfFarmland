package edu.kit.kastel.crownOfFarmland.game;

import edu.kit.kastel.crownOfFarmland.units.Unit;

import java.util.Map;

public class BoardRenderer {
    private static final int NUMBER_CONNECTION_FIELD = 3;
    private static String[] symbolSet;
    private static final int NUMBER_FIELDS = 7;
    private static final int UPPER_EDGE_LEFT = 0;
    private static final int UPPER_MIDDLE = 4;
    private static final int MIDDLE_PARTS = 8;
    private static final int LOWER_MIDDLE = 6;
    private static final int MIDDLE_LEFT = 7;
    private static final int MIDDLE_PART = 7;
    private static final int MIDDLE_RIGHT = 5;
    private static final int UPPER_EDGE_RIGHT = 1;
    private static final int LOW_EDGE_LEFT = 2;
    private static final int LOW_EDGE_RIGHT = 3;
    private static final int VERTICAL_SEPARATOR = 9;
    private static final String FREE_FIELD = " ";
    private static final String OFFSET = "  ";
    private static final Map<Integer, String> FIELD_ROW = Map.of(
            1, "A",
            2, "B",
            3, "C",
            4, "D",
            5, "E",
            6, "F",
            7, "G");



    public BoardRenderer(String symbolSet) {
        this.symbolSet = symbolSet.split("");
    }

    public static void  boardToString(Unit[][] unitBoard, int[] selectedField) {
        System.out.println(verticalLine(symbolSet[UPPER_EDGE_LEFT], symbolSet[MIDDLE_PARTS],symbolSet[UPPER_MIDDLE], symbolSet[UPPER_EDGE_RIGHT]));

        for (int i = 1; i < 14; i++) {
            boolean lineIsSelected = false;
            if (selectedField[0] == i-1 || selectedField[0] == i) {
                lineIsSelected = true;
            }
            if (i % 2 == 0) {
                System.out.println(verticalLine(symbolSet[MIDDLE_LEFT], symbolSet[MIDDLE_PARTS],symbolSet[MIDDLE_PART], symbolSet[MIDDLE_RIGHT]));

            } else {
                System.out.println(verticalFieldSeparator(unitBoard,(i+1) / 2));
            }
        }
        System.out.println(verticalLine(symbolSet[LOW_EDGE_LEFT], symbolSet[MIDDLE_PARTS],symbolSet[LOWER_MIDDLE], symbolSet[LOW_EDGE_RIGHT]));
        System.out.println(lastRowNumbers());
    }

    public static String verticalFieldSeparator(Unit[][] unitBoard, int row) {
        String[] line = new String[30];
        line[0] = FIELD_ROW.get(row) + OFFSET;
        for (int i = 1; i< 30; i++) {
            if (i % 4 == 0) {
                line[i] = symbolSet[VERTICAL_SEPARATOR];
            } else {
                line[i] = FREE_FIELD;
            }
        }
        return String.join("", line);
    }

    public static String verticalLine(String leftEdge, String middleConnection, String fieldConnection, String rightEdge) {
        String[] line = new String[29];
        line[0] = OFFSET + leftEdge;
        line[28] = rightEdge;
        for (int i = 0; i < 27; i++) {
            if (i % 4 == 3) {
                line[i + 1] = fieldConnection;
            } else {
                line[i + 1] = middleConnection;
            }
        }

        return String.join("", line);
    }
    private static String lastRowNumbers() {
        String[] line = new String[30];
        line[0] = OFFSET;
        for (int i = 1; i < 30; i++) {
            if (i % 4 == 3){
                int number = i/3;
                line[i] = String.valueOf(number);
            } else {
                line[i] = FREE_FIELD;
            }
        }
        return String.join("", line);
    }


}
