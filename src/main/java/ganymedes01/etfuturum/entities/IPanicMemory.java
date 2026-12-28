package ganymedes01.etfuturum.entities;

/**
 * All creatures, if they have the behavior of newer versions. They remember when something hurt them that they run from.
 */
public interface IPanicMemory {

	/**
	 * @param isEnvironment If even mobs that defend themselves run from it, such as fire
	 */
	void etfuturum$rememberDanger(boolean isEnvironment);

	/**
	 * @param ticks           How long it remembers it
	 * @param onlyEnvironment If other mobs and magic don't matter
	 */
	boolean etfuturum$remembersDanger(int ticks, boolean onlyEnvironment);
}
