package edu.kit.kastel.crownoffarmland.model;

import edu.kit.kastel.crownoffarmland.units.Unit;

import java.util.List;

public record UnitMoveEvaluation(Unit unit, List<Integer> scores, int totalScore) {}
