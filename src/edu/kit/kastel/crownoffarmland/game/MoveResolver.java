package edu.kit.kastel.crownoffarmland.game;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidGameArgumentException;
import edu.kit.kastel.crownoffarmland.exceptions.InvalidMoveException;
import edu.kit.kastel.crownoffarmland.model.Coordinate;
import edu.kit.kastel.crownoffarmland.units.Unit;

public class MoveResolver {
    private static final String MOVE_NOT_ALLOWED_ERROR = "ERROR: the move is not allowed";
    private static final String UNIT_NOT_IN_TEAM_ERROR = "ERROR: The unit %s is not in your team";
    private static final String UNIT_ALREADY_MOVED_ERROR = "ERROR: The unit %s already moved this turn";
    public MoveResolver() {

    }
    public boolean checkLegalMove(Unit actor, Unit target, Coordinate targetPosition, Team activeTeam) throws InvalidGameArgumentException, InvalidMoveException {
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

        if (!actor.isMoveDistanceValid(targetPosition.row(), targetPosition.column())) {
            throw new InvalidMoveException(MOVE_NOT_ALLOWED_ERROR);
        }

        return true;
    }


    public MoveInformation resolveMove(Unit actor, Unit target, Coordinate targetPosition, boolean wasBlocking, Coordinate startPosition) {
        if (target == null) {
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

    private MoveInformation resolveSimpleMove(Unit actor, Coordinate targetPosition, Coordinate startPosition, boolean wasBlocking) {
        return new MoveInformation(actor, wasBlocking, targetPosition.toString(), startPosition.toString(), null, null);
    }


}
