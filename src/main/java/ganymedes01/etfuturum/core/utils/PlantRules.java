package ganymedes01.etfuturum.core.utils;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.blocks.BlockNylium;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.shapes.BlockSupport;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;

/**
 * Where plants stay and how they spread in the newest version.
 */
public final class PlantRules {

	private static final int MIN_LIGHT_TO_GROW = 9;
	private static final int MIN_LIGHT_TO_STAY = 8;
	private static final int MIN_LIGHT_TO_SPREAD = 9;
	private static final int FULL_OPACITY = 15;
	private static final int PODZOL = 2;

	private static final int JUNGLE = 3;
	private static final int LEAVES_RADIUS = 6;
	private static final int MAX_TREE_HEIGHT = 34;
	private static final int MAX_VINE_LENGTH = 4;
	private static final float VINE_CHANCE = 0.25F;
	/** For vines at the north, south, west and east of what they hang on */
	private static final int[] VINE_METADATA = {1, 4, 8, 2};

	private PlantRules() {
	}

	/**
	 * @return The light that crops grow with. In the newest version the night does not make the light of the sky weaker for them.
	 */
	public static int getLightForCrops(World world, int x, int y, int z) {
		return ConfigFunctions.enableModernPlants ? world.getFullBlockLightValue(x, y, z) : world.getBlockLightValue(x, y, z);
	}

	public static boolean hasLightToGrow(World world, int x, int y, int z) {
		return getLightForCrops(world, x, y, z) >= MIN_LIGHT_TO_GROW;
	}

	/**
	 * The sky is asked too because the light may not be there yet while the world is generated.
	 */
	public static boolean hasLightToStay(World world, int x, int y, int z) {
		return !ConfigFunctions.enableModernPlants || world.getFullBlockLightValue(x, y, z) >= MIN_LIGHT_TO_STAY || world.canBlockSeeTheSky(x, y, z);
	}

	/**
	 * @return If mushrooms can be put there and stay. The light only matters for spreading.
	 */
	public static boolean canMushroomStay(World world, int x, int y, int z) {
		return y > 0 && y < world.getHeight() && (isMushroomGround(world, x, y - 1, z) || BlockSupport.canHoldOnTop(world, x, y - 1, z));
	}

	private static boolean isMushroomGround(World world, int x, int y, int z) {
		Block ground = world.getBlock(x, y, z);
		return ground == Blocks.mycelium || ground == Blocks.dirt && world.getBlockMetadata(x, y, z) == PODZOL || ground instanceof BlockNylium;
	}

	/**
	 * @param y The height of the grass or mycelium
	 * @return If the block above lets it live: water and blocks that close the whole top do not
	 */
	private static boolean canStayAlive(World world, int x, int y, int z) {
		Block above = world.getBlock(x, y + 1, z);
		int meta = world.getBlockMetadata(x, y + 1, z);
		if (above == Blocks.snow_layer) {
			return (meta & 7) == 0;
		} else if (above.getMaterial().isLiquid()) {
			return meta != 0 && meta < 8;
		} else if (above.isOpaqueCube() && above.getMaterial() != Material.leaves) { //Leaves say so on servers, where the graphics are not fancy
			return false;
		}
		return above.getLightOpacity(world, x, y + 1, z) < FULL_OPACITY || !above.isSideSolid(world, x, y + 1, z, ForgeDirection.DOWN);
	}

	/**
	 * A random tick of grass or mycelium.
	 */
	public static void tickGrass(World world, int x, int y, int z, Random random, Block block) {
		if (!canStayAlive(world, x, y, z)) {
			world.setBlock(x, y, z, Blocks.dirt);
		} else if (world.getBlockLightValue(x, y + 1, z) >= MIN_LIGHT_TO_SPREAD) {
			for (int i = 0; i < 4; i++) {
				int spreadX = x + random.nextInt(3) - 1;
				int spreadY = y + random.nextInt(5) - 3;
				int spreadZ = z + random.nextInt(3) - 1;
				if (world.blockExists(spreadX, spreadY, spreadZ) && world.getBlock(spreadX, spreadY, spreadZ) == Blocks.dirt && world.getBlockMetadata(spreadX, spreadY, spreadZ) == 0
						&& world.getBlock(spreadX, spreadY + 1, spreadZ).getMaterial() != Material.water && canStayAlive(world, spreadX, spreadY, spreadZ)) {
					world.setBlock(spreadX, spreadY, spreadZ, block);
				}
			}
		}
	}

	/**
	 * @return If huge mushrooms grow on it
	 */
	public static boolean canGrowHugeMushroom(Block ground) {
		return ground == Blocks.dirt || ground == Blocks.grass || ground == Blocks.mycelium || ground instanceof BlockNylium || ModBlocks.MOSS_BLOCK.get() == ground || ModBlocks.PALE_MOSS_BLOCK.get() == ground
				|| ModBlocks.MUD.get() == ground || ModBlocks.MUDDY_MANGROVE_ROOTS.get() == ground || ModBlocks.ROOTED_DIRT.get() == ground || ModBlocks.COARSE_DIRT.get() == ground;
	}

	/**
	 * Hangs vines on the leaves of a giant jungle tree that grew from saplings.
	 */
	public static void addVinesToLeaves(World world, Random random, int x, int y, int z) {
		for (int leavesX = x - LEAVES_RADIUS; leavesX <= x + 1 + LEAVES_RADIUS; leavesX++) {
			for (int leavesZ = z - LEAVES_RADIUS; leavesZ <= z + 1 + LEAVES_RADIUS; leavesZ++) {
				for (int leavesY = y; leavesY <= y + MAX_TREE_HEIGHT && leavesY < world.getHeight(); leavesY++) {
					if (world.getBlock(leavesX, leavesY, leavesZ) != Blocks.leaves || (world.getBlockMetadata(leavesX, leavesY, leavesZ) & 3) != JUNGLE) {
						continue;
					}
					for (int side = 2; side < 6; side++) {
						if (random.nextFloat() < VINE_CHANCE) {
							ForgeDirection direction = ForgeDirection.getOrientation(side);
							hangVine(world, leavesX + direction.offsetX, leavesY, leavesZ + direction.offsetZ, VINE_METADATA[side - 2]);
						}
					}
				}
			}
		}
	}

	private static void hangVine(World world, int x, int y, int z, int meta) {
		for (int i = 0; i <= MAX_VINE_LENGTH && world.isAirBlock(x, y - i, z); i++) {
			world.setBlock(x, y - i, z, Blocks.vine, meta, 2);
		}
	}

	/**
	 * @return The block that grows on the stem
	 */
	public static Block getFruit(Block fruit) {
		return fruit == Blocks.pumpkin && ConfigFunctions.stemsGrowUncarvedPumpkins && ModBlocks.PUMPKIN.isEnabled() ? ModBlocks.PUMPKIN.get() : fruit;
	}

	/**
	 * @return The carved pumpkin instead of the one without a face, so that stems know both
	 */
	public static Block getFruitForStem(Block block) {
		return block == ModBlocks.PUMPKIN.get() && ModBlocks.PUMPKIN.isEnabled() ? Blocks.pumpkin : block;
	}
}
