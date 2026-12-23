package ganymedes01.etfuturum.world.generate.decorate;

import net.minecraft.block.Block;
import net.minecraft.block.BlockVine;
import net.minecraft.block.material.Material;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Base for trees whose leaves are scattered randomly around the ends of their branches.
 */
public abstract class WorldGenSpreadLeavesTree extends WorldGenAbstractTree {

	private static final int LEAF_RADIUS = 3;
	private static final int LEAF_HEIGHT = 2;

	private final int leafAttempts;

	protected WorldGenSpreadLeavesTree(boolean doNotify, int leafAttempts) {
		super(doNotify);
		this.leafAttempts = leafAttempts;
	}

	protected abstract Block getLeaves();

	protected abstract int getLeavesMeta(Random rand);

	protected boolean canGrowThrough(World world, int x, int y, int z) {
		if (y < 1 || y >= world.getHeight()) {
			return false;
		}
		Block block = world.getBlock(x, y, z);
		return block.isAir(world, x, y, z) || block.isLeaves(world, x, y, z)
				|| (block.isReplaceable(world, x, y, z) && block.getMaterial() != Material.lava);
	}

	/**
	 * @param narrowHeight Below this height only the trunk itself needs space
	 */
	protected boolean hasSpace(World world, int x, int y, int z, int height, int narrowHeight, int radius) {
		for (int offY = 0; offY <= height; offY++) {
			int currentRadius = offY < narrowHeight ? 0 : radius;
			for (int offX = -currentRadius; offX <= currentRadius; offX++) {
				for (int offZ = -currentRadius; offZ <= currentRadius; offZ++) {
					if (!canGrowThrough(world, x + offX, y + offY, z + offZ)) {
						return false;
					}
				}
			}
		}
		return true;
	}

	/**
	 * @return The positions of all leaves that were placed
	 */
	protected Set<ChunkCoordinates> placeLeaves(World world, Random rand, List<ChunkCoordinates> centers) {
		Set<ChunkCoordinates> leaves = new HashSet<>();
		for (ChunkCoordinates center : centers) {
			for (int i = 0; i < leafAttempts; i++) {
				int x = center.posX + rand.nextInt(LEAF_RADIUS) - rand.nextInt(LEAF_RADIUS);
				int y = center.posY + rand.nextInt(LEAF_HEIGHT) - rand.nextInt(LEAF_HEIGHT);
				int z = center.posZ + rand.nextInt(LEAF_RADIUS) - rand.nextInt(LEAF_RADIUS);
				if (canGrowThrough(world, x, y, z) && !world.getBlock(x, y, z).isLeaves(world, x, y, z) && !(world.getBlock(x, y, z) instanceof BlockVine)) {
					setBlockAndNotifyAdequately(world, x, y, z, getLeaves(), getLeavesMeta(rand));
					leaves.add(new ChunkCoordinates(x, y, z));
				}
			}
		}
		return leaves;
	}
}
