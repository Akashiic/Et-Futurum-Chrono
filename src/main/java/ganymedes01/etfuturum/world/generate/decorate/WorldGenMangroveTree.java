package ganymedes01.etfuturum.world.generate.decorate;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.blocks.BlockHangingPropagule;
import ganymedes01.etfuturum.core.utils.Utils;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * The trunk starts above the ground and stands on roots, its branches grow up and outwards.
 */
public class WorldGenMangroveTree extends WorldGenSpreadLeavesTree {

	private static final float TALL_CHANCE = 0.85F;

	private static final int MAX_ROOT_WIDTH = 8;
	private static final int MAX_ROOT_LENGTH = 15;
	private static final float ROOT_SKEW_CHANCE = 0.2F;
	private static final float ROOT_CARPET_CHANCE = 0.5F;

	private static final float BRANCH_CHANCE = 0.5F;
	private static final float VINE_CHANCE = 0.125F;
	private static final float PROPAGULE_CHANCE = 0.14F;

	public WorldGenMangroveTree(boolean doNotify) {
		super(doNotify, 70);
	}

	@Override
	protected Block getLeaves() {
		return ModBlocks.LEAVES.get();
	}

	@Override
	protected int getLeavesMeta(Random rand) {
		return 0;
	}

	@Override
	public boolean generate(World world, Random rand, int x, int y, int z) {
		boolean tall = rand.nextFloat() < TALL_CHANCE;
		int height = tall ? 4 + rand.nextInt(2) + rand.nextInt(10) : 2 + rand.nextInt(2) + rand.nextInt(5);
		int trunkY = y + (tall ? MathHelper.getRandomIntegerInRange(rand, 3, 7) : MathHelper.getRandomIntegerInRange(rand, 1, 3));

		if (!hasSpace(world, x, trunkY, z, height + 1, tall ? 3 : 2, 2)) {
			return false;
		}
		List<ChunkCoordinates> roots = findRoots(world, rand, x, y, z, trunkY);
		if (roots == null) {
			return false;
		}

		for (ChunkCoordinates root : roots) {
			placeRoot(world, rand, root.posX, root.posY, root.posZ);
		}
		Set<ChunkCoordinates> leaves = placeLeaves(world, rand, placeTrunk(world, rand, x, trunkY, z, height));
		for (ChunkCoordinates leaf : leaves) {
			placeVines(world, rand, leaf);
		}
		for (ChunkCoordinates leaf : leaves) {
			placePropagule(world, rand, leaf);
		}
		return true;
	}

	/**
	 * @return The positions of all roots, or null if they can't reach the ground
	 */
	private List<ChunkCoordinates> findRoots(World world, Random rand, int x, int y, int z, int trunkY) {
		for (int rootY = y; rootY < trunkY; rootY++) {
			if (!canPlaceRoot(world, x, rootY, z)) {
				return null;
			}
		}
		List<ChunkCoordinates> roots = new ArrayList<>();
		roots.add(new ChunkCoordinates(x, trunkY - 1, z));
		for (ForgeDirection direction : Utils.HORIZONTAL_FORGE_DIRECTIONS) {
			ChunkCoordinates start = new ChunkCoordinates(x + direction.offsetX, trunkY, z + direction.offsetZ);
			List<ChunkCoordinates> directionRoots = new ArrayList<>();
			if (!growRoot(world, rand, start, direction, x, trunkY, z, directionRoots, 0)) {
				return null;
			}
			roots.addAll(directionRoots);
			roots.add(start);
		}
		return roots;
	}

	private boolean growRoot(World world, Random rand, ChunkCoordinates pos, ForgeDirection direction, int trunkX, int trunkY, int trunkZ, List<ChunkCoordinates> roots, int length) {
		if (length == MAX_ROOT_LENGTH || roots.size() > MAX_ROOT_LENGTH) {
			return false;
		}
		ChunkCoordinates below = new ChunkCoordinates(pos.posX, pos.posY - 1, pos.posZ);
		ChunkCoordinates nextTo = new ChunkCoordinates(pos.posX + direction.offsetX, pos.posY, pos.posZ + direction.offsetZ);
		int width = Utils.distManhattan(pos.posX, pos.posY, pos.posZ, trunkX, trunkY, trunkZ);
		boolean skew = rand.nextFloat() < ROOT_SKEW_CHANCE;

		List<ChunkCoordinates> next = new ArrayList<>(2);
		if (width > MAX_ROOT_WIDTH - 3) {
			next.add(below);
			if (skew && width <= MAX_ROOT_WIDTH) {
				next.add(new ChunkCoordinates(nextTo.posX, nextTo.posY - 1, nextTo.posZ));
			}
		} else {
			next.add(skew || rand.nextBoolean() ? below : nextTo);
		}

		for (ChunkCoordinates root : next) {
			if (canPlaceRoot(world, root.posX, root.posY, root.posZ)) {
				roots.add(root);
				if (!growRoot(world, rand, root, direction, trunkX, trunkY, trunkZ, roots, length + 1)) {
					return false;
				}
			}
		}
		return true;
	}

	private boolean canPlaceRoot(World world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		return canGrowThrough(world, x, y, z) || isMud(block) || block == ModBlocks.MANGROVE_ROOTS.get() || block == ModBlocks.MOSS_CARPET.get()
				|| block == ModBlocks.SAPLING.get() || block == ModBlocks.HANGING_PROPAGULE.get();
	}

	private static boolean isMud(Block block) {
		return block == ModBlocks.MUD.get() || block == ModBlocks.MUDDY_MANGROVE_ROOTS.get();
	}

	private void placeRoot(World world, Random rand, int x, int y, int z) {
		if (isMud(world.getBlock(x, y, z))) {
			setBlockAndNotifyAdequately(world, x, y, z, ModBlocks.MUDDY_MANGROVE_ROOTS.get(), 0);
		} else if (canPlaceRoot(world, x, y, z)) {
			setBlockAndNotifyAdequately(world, x, y, z, ModBlocks.MANGROVE_ROOTS.get(), 0);
		} else {
			return;
		}
		if (ModBlocks.MOSS_CARPET.isEnabled() && world.isAirBlock(x, y + 1, z) && rand.nextFloat() < ROOT_CARPET_CHANCE) {
			setBlockAndNotifyAdequately(world, x, y + 1, z, ModBlocks.MOSS_CARPET.get(), 0);
		}
	}

	/**
	 * @return The positions leaves should grow around
	 */
	private List<ChunkCoordinates> placeTrunk(World world, Random rand, int x, int y, int z, int height) {
		List<ChunkCoordinates> leafCenters = new ArrayList<>();
		int maxBranchSteps = height > 7 ? 6 : 4;
		for (int i = 0; i < height; i++) {
			placeLog(world, x, y + i, z);
			if (i < height - 1 && rand.nextFloat() < BRANCH_CHANCE) {
				placeBranch(world, rand, x, y + i, z, height, 1 + rand.nextInt(maxBranchSteps), leafCenters);
			}
		}
		leafCenters.add(new ChunkCoordinates(x, y + height, z));
		return leafCenters;
	}

	private void placeBranch(World world, Random rand, int x, int y, int z, int height, int steps, List<ChunkCoordinates> leafCenters) {
		ForgeDirection direction = Utils.getRandom(Utils.HORIZONTAL_FORGE_DIRECTIONS, rand);
		int top = y;
		for (int i = 0; i < height && i < steps; i++) {
			if (i >= 1) {
				x += direction.offsetX;
				z += direction.offsetZ;
				top = y + i;
				if (placeLog(world, x, top, z)) {
					top++;
				}
				leafCenters.add(new ChunkCoordinates(x, y + i, z));
			}
		}
		if (top - y > 1) {
			leafCenters.add(new ChunkCoordinates(x, top, z));
			leafCenters.add(new ChunkCoordinates(x, top - 2, z));
		}
	}

	private boolean placeLog(World world, int x, int y, int z) {
		if (canGrowThrough(world, x, y, z) || world.getBlock(x, y, z) == ModBlocks.MANGROVE_ROOTS.get() || world.getBlock(x, y, z) == ModBlocks.MOSS_CARPET.get()) {
			setBlockAndNotifyAdequately(world, x, y, z, ModBlocks.MANGROVE_LOG.get(), 0);
			return true;
		}
		return false;
	}

	private void placeVines(World world, Random rand, ChunkCoordinates leaf) {
		placeVine(world, rand, leaf.posX - 1, leaf.posY, leaf.posZ, 8);
		placeVine(world, rand, leaf.posX + 1, leaf.posY, leaf.posZ, 2);
		placeVine(world, rand, leaf.posX, leaf.posY, leaf.posZ - 1, 1);
		placeVine(world, rand, leaf.posX, leaf.posY, leaf.posZ + 1, 4);
	}

	private void placeVine(World world, Random rand, int x, int y, int z, int meta) {
		if (rand.nextFloat() < VINE_CHANCE) {
			for (int i = 0; i <= 4 && world.isAirBlock(x, y - i, z); i++) {
				setBlockAndNotifyAdequately(world, x, y - i, z, Blocks.vine, meta);
			}
		}
	}

	private void placePropagule(World world, Random rand, ChunkCoordinates leaf) {
		int x = leaf.posX;
		int y = leaf.posY - 1;
		int z = leaf.posZ;
		if (rand.nextFloat() >= PROPAGULE_CHANCE || !world.isAirBlock(x, y, z) || !world.isAirBlock(x, y - 1, z)) {
			return;
		}
		Block propagule = ModBlocks.HANGING_PROPAGULE.get();
		for (int offX = -1; offX <= 1; offX++) {
			for (int offZ = -1; offZ <= 1; offZ++) {
				if (world.getBlock(x + offX, y, z + offZ) == propagule) {
					return;
				}
			}
		}
		setBlockAndNotifyAdequately(world, x, y, z, propagule, rand.nextInt(BlockHangingPropagule.MAX_AGE + 1));
	}
}
