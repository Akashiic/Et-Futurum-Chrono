package ganymedes01.etfuturum.blocks;

import net.minecraft.entity.Entity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

/**
 * A block that does something when a projectile hits it.
 */
public interface IProjectileTarget {

	/**
	 * Only gets called on the server, for the projectiles in {@link ganymedes01.etfuturum.entities.ProjectileHits#isHandled}. Others only collide with the block.
	 */
	void onProjectileHit(World world, int x, int y, int z, Entity projectile, MovingObjectPosition hit);
}
