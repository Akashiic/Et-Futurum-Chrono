package ganymedes01.etfuturum.blocks;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;

/**
 * Throws everything that falls on it back into the air, unless it sneaks.
 */
public interface IBouncyBlock {

	/**
	 * @return How much of the speed is left after the bounce, from 0 to 1
	 */
	double getBounciness();

	default void onBounce(World world, int x, int y, int z, Entity entity) {
	}
}
