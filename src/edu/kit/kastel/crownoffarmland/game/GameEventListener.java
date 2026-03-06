package edu.kit.kastel.crownoffarmland.game;

import java.util.ArrayList;
import java.util.List;

public class GameEventListener {
    private final List<String> logEntries = new ArrayList<>();
    private final List<String> entries = new ArrayList<>();

    public void addEntry(String entry) {
        logEntries.add(entry);
    }
    public void log(String message) {
        entries.add(message);
    }
}
