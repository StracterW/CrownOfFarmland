package edu.kit.kastel.crownoffarmland.model;

/**
 * Represents a specific location on the 7x7 game board using row and column indices.
 * This record provides utility methods to convert between internal array-based
 * indices and the human-readable chess-like notation (e.g., "A7", "D4").
 * It also includes geometric helper methods for board boundary checks and
 * adjacency validation.
 *
 * @param row    the vertical index of the coordinate (internal 0-6 representation)
 * @param column the horizontal index of the coordinate (internal 0-6 representation)
 * @author unvkn
 */
public record Coordinate(int row, int column) {

    private static final int UNICODE_ALPHABET_SHIFT = 'a';
    private static final int UNICODE_NUMBER_ARRAY_SHIFT = '7';

    /**
     * Parses a coordinate string in notation format into a Coordinate object.
     * The notation consists of a column letter (a-g) and a row number (1-7).
     *
     * @param coordinate the string notation to be parsed (e.g., "a7")
     * @return a new {@code Coordinate} instance corresponding to the notation
     */
    public static Coordinate parse(String coordinate) {
        int column = coordinate.charAt(0) - UNICODE_ALPHABET_SHIFT;
        int row = UNICODE_NUMBER_ARRAY_SHIFT - coordinate.charAt(1);
        return new Coordinate(row, column);
    }

    /**
     * Converts a Coordinate object into its string notation equivalent.
     * The result is returned in uppercase letters (e.g., "A7").
     *
     * @param position the {@code Coordinate} to be converted
     * @return the formatted notation string
     */
    public static String toNotation(Coordinate position) {
        char columnChar = (char) (UNICODE_ALPHABET_SHIFT + position.column());
        char rowChar = (char) (UNICODE_NUMBER_ARRAY_SHIFT - position.row());
        return ("" + columnChar + rowChar).toUpperCase();
    }

    /**
     * Checks whether the coordinate resides within the valid 7x7 board boundaries.
     *
     * @return true if both row and column are between 0 and 6, false otherwise
     */
    public boolean isOutOfBounds() {
        return (row > 7 || row < 0 || column > 7 || column < 0);
    }

    /**
     * Determines if a target coordinate is a direct cross-neighbor of this coordinate.
     * A cross-neighbor is defined as a coordinate that is exactly one step away
     * horizontally or vertically, or is the same as this coordinate.
     *
     * @param targetPosition the coordinate to be compared
     * @return true if the target is adjacent (up, down, left, right) or identical, false otherwise
     */
    public boolean isCrossNeighbor(Coordinate targetPosition) {
        int targetRow = targetPosition.row();
        int targetColumn = targetPosition.column();
        return ((Math.abs(targetRow - row) == 1 && targetColumn == column)
                || (targetRow == row && targetColumn == column)
                || (targetRow == row && Math.abs(targetColumn - column) == 1));
    }

    /**
     * Returns a string representation of the coordinate in board notation.
     * This method delegates to {@link #toNotation(Coordinate)}.
     *
     * @return the notation string (e.g., "B2")
     */
    @Override
    public String toString() {
        return toNotation(this);
    }
}