package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidGameArgumentException;
import edu.kit.kastel.crownoffarmland.exceptions.InvalidMoveException;
import edu.kit.kastel.crownoffarmland.model.Coordinate;
import edu.kit.kastel.crownoffarmland.units.Unit;

/**
 * Validates and resolves unit movement on the board.
 * This class checks if a move is legal according to game rules—such as unit ownership,
 * movement distance, and special restrictions for the Farmer King—and determines
 * the outcome of the move, whether it results in a simple displacement, a duel, or a merge.
 *
 * @author unvkn
 */
public class MoveResolver {
    private Coordinate targetPosition;
    private Unit actor;
    private Unit target;
    private Team activeTeam;
    private static final String MOVE_NOT_ALLOWED_ERROR = "ERROR: the move is not allowed";
    private static final String UNIT_NOT_IN_TEAM_ERROR = "ERROR: The unit %s is not in your team";
    private static final String UNIT_ALREADY_MOVED_ERROR = "ERROR: The unit %s already moved this turn";

    /**
     * Constructs a MoveResolver for a specific movement attempt.
     *
     * @param targetPosition the destination coordinate
     * @param actor          the unit attempting to move
     * @param target         the unit currently at the target position (null if empty)
     * @param activeTeam     the team whose turn it currently is
     */
    public MoveResolver(Coordinate targetPosition, Unit actor, Unit target, Team activeTeam) {
        this.targetPosition = targetPosition;
        this.actor = actor;
        this.target = target;
        this.activeTeam = activeTeam;
    }

    /**
     * Validates if the movement complies with the game rules.
     *
     * @return true if the move is legal
     * @throws InvalidGameArgumentException if the unit does not belong to the active team
     * @throws InvalidMoveException         if the unit already moved, the distance is invalid,
     *                                      or a King restriction is violated
     */
    public boolean checkLegalMove() throws InvalidGameArgumentException, InvalidMoveException {
        if (actor.getHasMovedThisTurn()) {
            throw new InvalidMoveException(UNIT_ALREADY_MOVED_ERROR.formatted(actor.getName()));
        }
        if (activeTeam != actor.getTeam()) {
            throw new InvalidGameArgumentException(UNIT_NOT_IN_TEAM_ERROR.formatted(actor.getName()));
        }
        if (actor.getTeam().isUnitFarmerKing(actor) && target != null && target.getTeam() != actor.getTeam()) {
            throw new InvalidMoveException("ERROR: Farmer King cannot initiate a duel.");
        }
        if (target != null && target.getTeam().isUnitFarmerKing(target) && target.getTeam() == actor.getTeam() && target != actor) {
            throw new InvalidMoveException("ERROR: Cannot move onto own Farmer King.");
        }

        if (!actor.isMoveDistanceValid(targetPosition)) {
            throw new InvalidMoveException(MOVE_NOT_ALLOWED_ERROR);
        }

        return true;
    }

    /**
     * Resolves the outcome of the move after it has been deemed legal.
     * Dispatches the logic to {@link DuelResolver} for combat or {@link MergeResolver}
     * for unit combination.
     *
     * @param wasBlocking   indicates if the unit was in a blocking state before the move
     * @param startPosition the coordinate the unit is moving from
     * @return a MoveInformation object detailing the result of the move
     */
    public MoveInformation resolveMove(boolean wasBlocking, Coordinate startPosition) {
        if (target == null || target == actor) {
            return resolveSimpleMove(actor, targetPosition, startPosition, wasBlocking);
        } else if (actor.getTeam() != target.getTeam()) {
            DuelResolver handler = new DuelResolver();
            DuelInformation duelInformation = handler.handleDuel(actor, target);
            return new MoveInformation(actor, wasBlocking, targetPosition.toString(), startPosition.toString(), duelInformation, null);
        } else {
            MergeResolver handler = new MergeResolver();
            MergeInformation mergeInformation = handler.handleMerge(actor, target);
            return new MoveInformation(actor, wasBlocking, targetPosition.toString(), startPosition.toString(), null, mergeInformation);
        }
    }

    /**
     * Handles a movement to an empty field.
     *
     * @param actor            the moving unit
     * @param targetCoordinate the destination
     * @param startPosition    the origin
     * @param wasBlocking      previous blocking status
     * @return move details without duel or merge info
     */
    private MoveInformation resolveSimpleMove(Unit actor, Coordinate targetCoordinate, Coordinate startPosition, boolean wasBlocking) {
        return new MoveInformation(actor, wasBlocking, targetCoordinate.toString(), startPosition.toString(), null, null);
    }
}