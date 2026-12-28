package ganymedes01.etfuturum.ducks;

/**
 * Knows where a player on the server was before its client sent the last movement.
 */
public interface IMovingPlayer {

	void etfuturum$rememberPosition();

	double etfuturum$getMovementX();

	double etfuturum$getMovementY();

	double etfuturum$getMovementZ();
}
