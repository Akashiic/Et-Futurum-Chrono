package ganymedes01.etfuturum.client.particle;

import net.minecraft.block.Block;
import net.minecraft.client.particle.EntityDiggingFX;
import net.minecraft.world.World;

/**
 * Dust of a block that is thrown straight up.
 */
public class DustPillarFX extends EntityDiggingFX {

	public DustPillarFX(World world, double x, double y, double z, double speed, Block block, int meta) {
		super(world, x, y, z, 0, 0, 0, block, meta);
		motionX = rand.nextGaussian() / 30;
		motionY = speed + rand.nextGaussian() / 2;
		motionZ = rand.nextGaussian() / 30;
		particleMaxAge = 20 + rand.nextInt(20);
	}
}
