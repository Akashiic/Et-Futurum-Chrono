package ganymedes01.etfuturum.entities;

import net.minecraft.entity.player.EntityPlayer;

/**
 * A mob for which it matters that a shield stopped its attack.
 */
public interface IBlockedByShield {

	void onBlocked(EntityPlayer player);
}
