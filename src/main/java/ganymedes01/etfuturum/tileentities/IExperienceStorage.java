package ganymedes01.etfuturum.tileentities;

/**
 * Furnaces that remember the experience of everything they have cooked, no matter who takes it out.
 */
public interface IExperienceStorage {

	/**
	 * @return False if it is a furnace of another mod with rules of its own
	 */
	default boolean etfu$storesExperience() {
		return true;
	}

	/**
	 * @return What was stored, nothing is left after that
	 */
	float etfu$takeExperience();
}
