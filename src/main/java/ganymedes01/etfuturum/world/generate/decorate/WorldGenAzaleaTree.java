package ganymedes01.etfuturum.world.generate.decorate;

import ganymedes01.etfuturum.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Oak trunk that bends to one side at the top, with azalea leaves of which about a quarter are flowering.
 */
public class WorldGenAzaleaTree extends WorldGenSpreadLeavesTree {

	private static final int MIN_HEIGHT = 4;
	private static final int MIN_HEIGHT_FOR_LEAVES = 3;

	public WorldGenAzaleaTree(boolean doNotify) {
		super(doNotify, 50);
	}

	@Override
	protected Block getLeaves() {
		return ModBlocks.AZALEA_LEAVES.get();
	}

	@Override
	protected int getLeavesMeta(Random rand) {
		return rand.nextInt(4) == 0 ? 1 : 0;
	}

	@Override
	public boolean generate(World world, Random rand, int x, int y, int z) {
		int height = MIN_HEIGHT + rand.nextInt(3);
		if (!hasSpace(world, x, y, z, height + 1, 1, 1)) {
			return false;
		}

		setBlockAndNotifyAdequately(world, x, y - 1, z, ModBlocks.ROOTED_DIRT.isEnabled() ? ModBlocks.ROOTED_DIRT.get() : Blocks.dirt, 0);

		ForgeDirection direction = ForgeDirection.VALID_DIRECTIONS[2 + rand.nextInt(4)];
		List<ChunkCoordinates> leafCenters = new ArrayList<>();
		int logX = x;
		int logY = y;
		int logZ = z;
		for (int i = 0; i < height; i++) {
			if (i + 1 >= height - 1 + rand.nextInt(2)) {
				logX += direction.offsetX;
				logZ += direction.offsetZ;
			}
			placeLog(world, logX, logY, logZ);
			if (i >= MIN_HEIGHT_FOR_LEAVES) {
				leafCenters.add(new ChunkCoordinates(logX, logY, logZ));
			}
			logY++;
		}

		int bendLength = MathHelper.getRandomIntegerInRange(rand, 1, 2);
		for (int i = 0; i <= bendLength; i++) {
			placeLog(world, logX, logY, logZ);
			leafCenters.add(new ChunkCoordinates(logX, logY, logZ));
			logX += direction.offsetX;
			logZ += direction.offsetZ;
		}

		placeLeaves(world, rand, leafCenters);
		return true;
	}

	private void placeLog(World world, int x, int y, int z) {
		if (canGrowThrough(world, x, y, z)) {
			setBlockAndNotifyAdequately(world, x, y, z, Blocks.log, 0);
		}
	}
}
