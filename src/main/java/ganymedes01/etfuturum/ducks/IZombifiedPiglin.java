package ganymedes01.etfuturum.ducks;

import ganymedes01.etfuturum.entities.ZombifiedPiglinMind;

/**
 * Zombie pigmen that behave like the zombified piglins of newer versions.
 */
public interface IZombifiedPiglin {

	/**
	 * @return Null if it is a mob of another mod that extends them, those keep their own behavior
	 */
	ZombifiedPiglinMind etfuturum$getMind();

	/**
	 * @return If it raises its arms to attack. Clients know it too.
	 */
	boolean etfuturum$isAggressive();

	void etfuturum$setAggressive(boolean aggressive);

	void etfuturum$playAngrySound();
}
