package edu.kit.kastel.crownoffarmland.game;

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
