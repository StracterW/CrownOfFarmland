package edu.kit.kastel.crownoffarmland.model;

public record Coordinate(int row, int column) {

    private static final int UNICODE_ALPHABET_SHIFT = 'a';
    private static final int UNICODE_NUMBER_ARRAY_SHIFT = '7';

    public static Coordinate parse(String coordinate) {
        int column = coordinate.charAt(0) - UNICODE_ALPHABET_SHIFT;
        int row = UNICODE_NUMBER_ARRAY_SHIFT - coordinate.charAt(1);
        return new Coordinate(row, column);
    }

    public static String toNotation(Coordinate position) {
        char columnChar = (char) (UNICODE_ALPHABET_SHIFT + position.column());
        char rowChar = (char) (UNICODE_NUMBER_ARRAY_SHIFT - position.row());
        return ("" + columnChar + rowChar).toUpperCase();
    }
    public boolean isOnBoard() {
        return row >= 0 && row < 7 && column >= 0 && column < 7;
    }
    public boolean isCrossNeighbor(Coordinate targetPosition) {
        int targetRow = targetPosition.row();
        int targetColumn = targetPosition.column();
       return ((Math.abs(targetRow - row) == 1 && targetColumn == column)
                || (targetRow == row && targetColumn == column)
                || (targetRow == row && Math.abs(targetColumn - column) == 1));
    }
    @Override
    public String toString() {
        return toNotation(this);
    }
}
