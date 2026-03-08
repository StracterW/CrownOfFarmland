package edu.kit.kastel.crownoffarmland.io;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandLineArgumentsException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Provides static methods for reading game-related data from the file system.
 * This class handles low-level I/O operations and performs basic syntax checks on the
 * file content, such as verifying character encodings and line endings.
 * * @author unvkn
 */
public final class FileReader {
    private static final String INVALID_PATH_ERROR = "ERROR: Path %s is invalid\n";

    /**
     * Reads the entire content of a file as a single string.
     * Used primarily for reading board layouts where the entire structure is expected
     * in a continuous format.
     *
     * @param argumentPath the string path to the file
     * @return the content of the file as a UTF-8 string
     * @throws InvalidCommandLineArgumentsException if the file cannot be read or found
     */
    public static String checkPathValidity(String argumentPath) throws InvalidCommandLineArgumentsException {
        try {
            String symbols = Files.readString(Path.of(argumentPath), StandardCharsets.UTF_8);
            System.out.println(symbols);
            return symbols;
        } catch (IOException e) {
            throw new InvalidCommandLineArgumentsException(INVALID_PATH_ERROR.formatted(argumentPath));
        }
    }

    /**
     * Reads all lines of a file and optionally validates the line format.
     * Used for unit definitions and deck configurations where data is organized line by line.
     *
     * @param argumentPath      the string path to the file
     * @param invalidLastSymbol a symbol that must not appear at the end of a line (e.g., a separator)
     * @return a list of strings representing the lines of the file, or null if formatting fails
     * @throws InvalidCommandLineArgumentsException if the file cannot be read or found
     */
    public static List<String> checkUnitsPathValidity(String argumentPath, String invalidLastSymbol) throws InvalidCommandLineArgumentsException {
        try {
            List<String> lines = Files.readAllLines(Path.of(argumentPath), StandardCharsets.UTF_8);
            for (String line : lines) {
                System.out.println(line);
            }
            if (invalidLastSymbol == null) {
                return lines;
            }
            return checkLineFormat(lines, invalidLastSymbol);
        } catch (IOException e) {
            throw new InvalidCommandLineArgumentsException(INVALID_PATH_ERROR.formatted(argumentPath));
        }
    }

    /**
     * Checks if the lines of a file comply with the expected formatting rules.
     * Specifically, it ensures lines are not padded with whitespace and do not
     * end with a forbidden separator symbol.
     *
     * @param lines             the list of lines to check
     * @param invalidLastSymbol the forbidden trailing character
     * @return the original list if all lines are valid, otherwise null
     */
    private static List<String> checkLineFormat(List<String> lines, String invalidLastSymbol) {
        for (String line : lines) {
            String trimmedLine = line.trim();
            if (trimmedLine.length() != line.length() || line.endsWith(invalidLastSymbol)) {
                return null;
            }
        }
        return lines;
    }
}