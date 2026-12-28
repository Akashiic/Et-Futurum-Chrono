package ganymedes01.etfuturum.ducks;

/**
 * An entity that some blocks slow down.
 */
public interface IStuckEntity {

	/**
	 * Makes the next movement slower and takes away the speed after it.
	 */
	void etfuturum$slowDown(double horizontal, double vertical);
}
