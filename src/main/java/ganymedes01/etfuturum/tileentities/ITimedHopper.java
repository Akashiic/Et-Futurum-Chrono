package ganymedes01.etfuturum.tileentities;

/**
 * What hoppers know about when they work.
 */
public interface ITimedHopper {

	/**
	 * @return The time of the world when it was updated for the last time
	 */
	long etfu$getLastUpdate();

	/**
	 * @return How many ticks it still waits
	 */
	int etfu$getCooldown();
}
