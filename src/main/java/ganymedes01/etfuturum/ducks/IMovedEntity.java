package ganymedes01.etfuturum.ducks;

public interface IMovedEntity {

	/**
	 * @return How far the last move that has ended went, along the axis where it went further of the two horizontal ones
	 */
	double etfuturum$getLastMovement();
}
