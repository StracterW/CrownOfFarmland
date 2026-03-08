package edu.kit.kastel.crownoffarmland.model;

/**
 * Enumerates the valid player commands available within the game's interaction loop.
 * Each constant represents a specific action a player can perform, ranging from
 * tactical maneuvers like moving or placing units to meta-commands like
 * checking the game state or quitting.
 * * @author unvkn
 */
public enum CommandArguments {
    /**
     * Sets a unit into a blocking stance to enhance defense.
     */
    BLOCK,

    /**
     * Displays the current units available in the player's hand.
     */
    HAND,

    /**
     * Selects a specific field or unit on the board for subsequent actions.
     */
    SELECT,

    /**
     * Prints the current state of the game board.
     */
    BOARD,

    /**
     * Moves a previously selected unit to a new coordinate.
     */
    MOVE,

    /**
     * Flips a unit to reveal its identity or stats.
     */
    FLIP,

    /**
     * Places a new unit from the hand onto the board.
     */
    PLACE,

    /**
     * Shows detailed information about a specific unit.
     */
    SHOW,

    /**
     * Ends the current turn and yields control to the opponent.
     */
    YIELD,

    /**
     * Displays general information about the current game state.
     */
    STATE,

    /**
     * Terminates the game and exits the application.
     */
    QUIT
}