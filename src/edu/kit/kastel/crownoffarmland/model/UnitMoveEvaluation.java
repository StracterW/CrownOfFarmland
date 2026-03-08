package edu.kit.kastel.crownoffarmland.model;

import edu.kit.kastel.crownoffarmland.units.Unit;

import java.util.List;

/**
 * Represents the evaluation results for a unit's potential moves during an AI turn.
 * This record bundles a specific game unit with its individual movement scores and
 * the resulting total score to facilitate efficient decision-making and sorting.
 *
 * @param unit       the {@link Unit} being evaluated
 * @param scores     a list of individual scores for different move options (e.g., directions, blocking)
 * @param totalScore the pre-calculated sum of all individual scores used for unit selection
 * @author unvkn
 */
public record UnitMoveEvaluation(Unit unit, List<Integer> scores, int totalScore) {
}