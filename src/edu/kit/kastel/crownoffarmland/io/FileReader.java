package edu.kit.kastel.crownoffarmland.io;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandLineArgumentsException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;


public final class FileReader {
    private static final String INVALID_PATH_ERROR = "ERROR: Path %s is invalid";

    public static String checkPathValidity(String argumentPath) throws InvalidCommandLineArgumentsException {
        try {
            String symbols = Files.readString(Path.of(argumentPath), StandardCharsets.UTF_8);
            System.out.println(symbols);
            return symbols;
        } catch (IOException e) {
            throw new InvalidCommandLineArgumentsException(INVALID_PATH_ERROR.formatted(argumentPath));
        }
    }
    public static List<String> checkUnitsPathValidity(String argumentPath, String invalidLastSymbol) throws InvalidCommandLineArgumentsException {
        try {
            List<String> lines = Files.readAllLines(Path.of(argumentPath), StandardCharsets.UTF_8);
            for (String line: lines) {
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
    private static List<String> checkLineFormat(List<String> lines, String invalidLastSymbol)  {

        for (String line : lines) {
            String trimmedLine = line.trim();
            if (trimmedLine.length() != line.length() || line.endsWith(invalidLastSymbol)) {
                return null;

            }
        }

        //System.out.println(symbols);
        return lines;
    }
}
