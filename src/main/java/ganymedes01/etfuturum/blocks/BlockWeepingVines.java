package ganymedes01.etfuturum.blocks;

import net.minecraft.world.IBlockAccess;

public class BlockWeepingVines extends BaseNetherVines {

	public BlockWeepingVines() {
		super("weeping_vines", -1);
	}

	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
		if (isTip(world, x, y, z)) {
			setBlockBounds(0.25F, 0.5625F, 0.25F, 0.75F, 1, 0.75F);
		} else {
			setBlockBounds(0.0625F, 0, 0.0625F, 0.9375F, 1, 0.9375F);
		}
	}
}
