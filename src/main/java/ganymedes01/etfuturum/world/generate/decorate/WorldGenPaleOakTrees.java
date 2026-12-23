package ganymedes01.etfuturum.world.generate.decorate;

import ganymedes01.etfuturum.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenCanopyTree;

/**
 * Pale oaks have the same shape as the dark oaks, only the blocks change.
 */
public class WorldGenPaleOakTrees extends WorldGenCanopyTree {

	public WorldGenPaleOakTrees(boolean doNotify) {
		super(doNotify);
	}

	@Override
	protected void setBlockAndNotifyAdequately(World world, int x, int y, int z, Block block, int meta) {
		if (block == Blocks.log2) {
			super.setBlockAndNotifyAdequately(world, x, y, z, ModBlocks.PALE_OAK_LOG.get(), 0);
		} else if (block == Blocks.leaves2) {
			super.setBlockAndNotifyAdequately(world, x, y, z, ModBlocks.LEAVES.get(), 2);
		} else {
			super.setBlockAndNotifyAdequately(world, x, y, z, block, meta);
		}
	}
}
