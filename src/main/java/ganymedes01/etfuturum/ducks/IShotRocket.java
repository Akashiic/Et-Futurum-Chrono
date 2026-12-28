package ganymedes01.etfuturum.ducks;

import net.minecraft.entity.EntityLivingBase;

public interface IShotRocket {

	/**
	 * Only firework rockets that somebody used do damage. Mods also spawn some to celebrate something.
	 */
	void etfuturum$setShooter(EntityLivingBase shooter);
}
