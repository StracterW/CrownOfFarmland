package edu.kit.kastel.crownoffarmland.model;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandArgumentException;
import edu.kit.kastel.crownoffarmland.exceptions.InvalidGameArgumentException;
import edu.kit.kastel.crownoffarmland.exceptions.InvalidMoveException;

/**
 * @author unvkn
 */
public class GameExecutor {

    /**
     * Executes a game action safely by catching and printing any exceptions.
     * Note the 'static' keyword so you can call it easily.
     */
    public static void saveExecute(GameAction action) {
        try {
            action.execute();
        } catch (InvalidGameArgumentException | InvalidMoveException | InvalidCommandArgumentException exception) {
            System.out.println(exception.getMessage());
        }
    }
}
