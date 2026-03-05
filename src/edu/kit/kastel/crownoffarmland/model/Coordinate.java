package edu.kit.kastel.crownoffarmland.model;

public record Coordinate(int row, int column) {

    private static final int UNICODE_ALPHABET_SHIFT = 'a';
    private static final int UNICODE_NUMBER_ARRAY_SHIFT = '7';

    public static Coordinate parse(String coordinate) {
        int column = coordinate.charAt(0) - UNICODE_ALPHABET_SHIFT;
        int row = UNICODE_NUMBER_ARRAY_SHIFT - coordinate.charAt(1);
        return new Coordinate(row, column);
    }

    public static String toNotation(int row, int column) {
        char columnChar = (char) (UNICODE_ALPHABET_SHIFT + column);
        char rowChar = (char) (UNICODE_NUMBER_ARRAY_SHIFT - row);
        return ("" + columnChar + rowChar).toUpperCase();
    }
    @Override
    public String toString() {
        return toNotation(row(), column());
    }
}
