package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.entities.ai.EndermanAnger;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

/**
 * What the tasks of endermen need, implemented by a mixin.
 */
public interface IModernEnderman {

	boolean etfuturum$isStaredAtBy(EntityPlayer player);

	boolean etfuturum$teleportRandomly();

	boolean etfuturum$teleportTo(Entity target);

	/**
	 * Lets it scream, but not too often.
	 */
	void etfuturum$onStaredAt();

	EndermanAnger etfuturum$getAnger();
}
