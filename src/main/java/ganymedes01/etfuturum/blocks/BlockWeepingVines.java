package ganymedes01.etfuturum.blocks;

import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockWeepingVines extends BaseNetherVines {

	public BlockWeepingVines() {
		super("weeping_vines", -1);
	}

	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
		if (isTip(world, x, y, z)) {
			setBlockBounds(0.25F, 0.6F, 0.25F, 0.75F, 1F, 0.75F);
		} else {
			setBlockBounds(0.1F, 0.0F, 0.1F, 0.9F, 1F, 0.9F);
		}
	}

	@Override
	public AxisAlignedBB getSelectedBoundingBoxFromPool(World world, int x, int y, int z) {
		setBlockBoundsBasedOnState(world, x, y, z);
		return super.getSelectedBoundingBoxFromPool(world, x, y, z);
	}
}
