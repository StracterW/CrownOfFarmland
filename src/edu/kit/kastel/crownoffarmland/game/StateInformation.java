package edu.kit.kastel.crownoffarmland.game;

/**
 * A data transfer object (record) providing a snapshot of the current game state.
 * It contains essential metrics for both teams, including names, health points,
 * deck counts, and the number of units currently active on the board.
 *
 * @param team1Name         the name of the first team
 * @param team2Name         the name of the second team
 * @param team1HealthValue  the current health points of team 1
 * @param team2HealthValue  the current health points of team 2
 * @param team1CardsInDeck  the number of cards remaining in team 1's deck
 * @param team2CardsInDeck  the number of cards remaining in team 2's deck
 * @param team1CardsOnBoard the number of units team 1 has on the field
 * @param team2CardsOnBoard the number of units team 2 has on the field
 * @author unvkn
 */
public record StateInformation(
        String team1Name,
        String team2Name,
        int team1HealthValue,
        int team2HealthValue,
        int team1CardsInDeck,
        int team2CardsInDeck,
        int team1CardsOnBoard,
        int team2CardsOnBoard) {
}