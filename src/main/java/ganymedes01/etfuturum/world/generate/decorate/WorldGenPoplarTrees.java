package ganymedes01.etfuturum.world.generate.decorate;

import ganymedes01.etfuturum.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSapling;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;

public class WorldGenPoplarTrees extends WorldGenAbstractTree {

	private static final int TRUNK_ABOVE_BRANCHES = 4;
	private static final float SIDE_HOLE_CHANCE = 0.15F;
	private static final int LOG_ALONG_X = 4;
	private static final int LOG_ALONG_Z = 8;

	public WorldGenPoplarTrees(boolean doNotify) {
		super(doNotify);
	}

	@Override
	public boolean generate(World world, Random rand, int x, int y, int z) {
		int trunkHeight = 7 + rand.nextInt(5);
		int foliageHeight = 5 + rand.nextInt(2);
		int foliageY = y + trunkHeight - TRUNK_ABOVE_BRANCHES;
		if (y < 1 || foliageY + foliageHeight > 256 || !hasSpace(world, x, y, z, trunkHeight)) {
			return false;
		}
		Block soil = world.getBlock(x, y - 1, z);
		if (!soil.canSustainPlant(world, x, y - 1, z, ForgeDirection.UP, (BlockSapling) ModBlocks.SAPLING.get())) {
			return false;
		}
		soil.onPlantGrow(world, x, y - 1, z, x, y, z);

		for (int i = 0; i < trunkHeight; i++) {
			placeLog(world, x, y + i, z, 0);
		}
		placeBranches(world, rand, x, foliageY - 1, z);
		placeFoliage(world, rand, x, foliageY, z, foliageHeight);
		return true;
	}

	private boolean hasSpace(World world, int x, int y, int z, int trunkHeight) {
		for (int i = 0; i <= trunkHeight + 1; i++) {
			int radius = i < 1 ? 0 : 2;
			for (int dx = -radius; dx <= radius; dx++) {
				for (int dz = -radius; dz <= radius; dz++) {
					if (!isReplaceable(world, x + dx, y + i, z + dz)) {
						return false;
					}
				}
			}
		}
		return true;
	}

	private void placeBranches(World world, Random rand, int x, int y, int z) {
		int count = 1 + rand.nextInt(4);
		int first = rand.nextInt(4);
		for (int i = 0; i < count; i++) {
			ForgeDirection direction = ForgeDirection.getOrientation(2 + (first + i) % 4);
			placeLog(world, x + direction.offsetX, y, z + direction.offsetZ, direction.offsetX != 0 ? LOG_ALONG_X : LOG_ALONG_Z);
		}
	}

	private void placeFoliage(World world, Random rand, int x, int y, int z, int height) {
		int radius = pickRadius(rand);
		int leaves = rand.nextInt(3);
		boolean flip = rand.nextBoolean();

		placeRow(world, rand, x, y + height - 1, z, radius - 2, true, flip, leaves);
		placeRow(world, rand, x, y + height - 2, z, radius - 1, true, flip, leaves);
		placeRow(world, rand, x, y + height - 3, z, radius - 1, false, flip, leaves);
		for (int row = height - 4; row >= 1; row--) {
			placeRow(world, rand, x, y + row, z, radius, false, flip, leaves);
		}
		//Branches inside the widest row, they keep the outer leaves from decaying
		for (int i = 1; i <= radius - 4; i++) {
			placeLog(world, x + i, y + height - 4, z, LOG_ALONG_X);
			placeLog(world, x - i, y + height - 4, z, LOG_ALONG_X);
			placeLog(world, x, y + height - 4, z + i, LOG_ALONG_Z);
			placeLog(world, x, y + height - 4, z - i, LOG_ALONG_Z);
		}
		placeRow(world, rand, x, y, z, radius - 1, false, flip, leaves);
		placeRow(world, rand, x, y - 1, z, 2, false, flip, leaves);
	}

	private static int pickRadius(Random rand) {
		int roll = rand.nextInt(12);
		return roll < 5 ? 4 : roll < 10 ? 5 : roll < 11 ? 6 : 7;
	}

	/**
	 * Places a layer of leaves in the shape of a diamond, with two of its opposite corners wider than the others.
	 *
	 * @param narrow if the layer is one of the two at the top, which have their edges cut
	 */
	private void placeRow(World world, Random rand, int x, int y, int z, int radius, boolean narrow, boolean flip, int leaves) {
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				if (narrow && (Math.abs(dx) == radius || Math.abs(dz) == radius)) {
					continue;
				}
				boolean wideCorner = flip ? dx * dz > 0 : dx * dz < 0;
				int reach = wideCorner ? radius + 1 : narrow ? radius - 1 : radius;
				if (rand.nextFloat() <= SIDE_HOLE_CHANCE) {
					reach--;
				}
				if (Math.abs(dx) + Math.abs(dz) <= reach && world.getBlock(x + dx, y, z + dz).canBeReplacedByLeaves(world, x + dx, y, z + dz)) {
					setBlockAndNotifyAdequately(world, x + dx, y, z + dz, ModBlocks.POPLAR_LEAVES.get(), leaves);
				}
			}
		}
	}

	private void placeLog(World world, int x, int y, int z, int axis) {
		if (isReplaceable(world, x, y, z)) {
			setBlockAndNotifyAdequately(world, x, y, z, ModBlocks.POPLAR_LOG.get(), axis);
		}
	}
}
