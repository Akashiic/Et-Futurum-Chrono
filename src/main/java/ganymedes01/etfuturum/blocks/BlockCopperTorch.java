package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.client.particle.CustomParticles;
import net.minecraft.world.World;

public class BlockCopperTorch extends BlockSoulTorch {

	public BlockCopperTorch() {
		super("copper_torch", 0.9375F);
	}

	@Override
	protected void spawnFlame(World world, double x, double y, double z) {
		CustomParticles.spawnCopperFlame(world, x, y, z);
	}
}
