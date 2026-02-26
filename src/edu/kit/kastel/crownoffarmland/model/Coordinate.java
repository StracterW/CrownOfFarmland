package edu.kit.kastel.crownoffarmland.model;

public record Coordinate(int row, int column) {

    private static final int UNICODE_ALPHABET_SHIFT = 'a' - 1;
    private static final int UNICODE_NUMBER_SHIFT = '0';

    public static Coordinate parse(String[] coordinate) {
        int column = coordinate[0].charAt(0) - UNICODE_ALPHABET_SHIFT;
        int row = coordinate[0].charAt(1) - UNICODE_NUMBER_SHIFT;
        return new Coordinate(row, column);
    }

    public static String toNotation(int row, int column) {
        char rowChar = (char) (UNICODE_ALPHABET_SHIFT + row);
        char columnChar = (char) (UNICODE_NUMBER_SHIFT + column);
        return "" + rowChar + columnChar;
    }
}
