package ganymedes01.etfuturum.ducks;

import net.minecraft.entity.Entity;

/**
 * All living entities, with the knockback of newer versions.
 */
public interface IKnockbackTarget {

	/**
	 * @param power 0.4 for a normal hit
	 */
	void etfuturum$knockBack(Entity attacker, float power, double x, double z);
}
