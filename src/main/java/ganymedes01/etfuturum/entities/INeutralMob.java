package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.entities.ai.NeutralAnger;

/**
 * Mobs of this version that stay angry for a while.
 */
public interface INeutralMob {

	/**
	 * @return Null for mobs of other mods
	 */
	NeutralAnger etfuturum$getAnger();
}
