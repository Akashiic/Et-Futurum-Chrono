package ganymedes01.etfuturum.blocks;

import net.minecraft.world.IBlockAccess;

public class BlockTwistingVines extends BaseNetherVines {

	public BlockTwistingVines() {
		super("twisting_vines", 1);
	}

	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
		setBlockBounds(0.25F, 0, 0.25F, 0.75F, isTip(world, x, y, z) ? 0.9375F : 1, 0.75F);
	}
}
