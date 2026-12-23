package ganymedes01.etfuturum.world.generate.feature;

import ganymedes01.etfuturum.world.generate.GenerationWindow;
import ganymedes01.etfuturum.world.generate.NaturalBlocks;
import net.minecraft.block.Block;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

import java.util.Random;

/**
 * Covers the floor and the ceiling of a cave with stalactites and stalagmites, which are longest in the center, and with the block they grow on.
 */
public class WorldGenSpeleothemCluster extends WorldGenerator {

	private static final int EDGE_DISTANCE = 3;
	private static final float EDGE_CHANCE = 0.1F;
	private static final int FIRST_STALAGMITE_META = 5;

	private final Block base;
	private final Block pointed;
	private int minRadius = 2;
	private int maxRadius = 7;
	private int minHeight = 3;
	private int maxHeight = 6;
	private int minLayers = 2;
	private int maxLayers = 4;
	private int searchRange = 12;
	private boolean ceilingOnly;

	/**
	 * @param pointed Has to be a {@link ganymedes01.etfuturum.blocks.BaseSpeleothem}
	 */
	public WorldGenSpeleothemCluster(Block base, Block pointed) {
		this.base = base;
		this.pointed = pointed;
	}

	public WorldGenSpeleothemCluster setRadius(int min, int max) {
		minRadius = min;
		maxRadius = max;
		return this;
	}

	public WorldGenSpeleothemCluster setHeight(int min, int max) {
		minHeight = min;
		maxHeight = max;
		return this;
	}

	/**
	 * @param min The thickness of the layer of base blocks
	 */
	public WorldGenSpeleothemCluster setLayers(int min, int max) {
		minLayers = min;
		maxLayers = max;
		return this;
	}

	public WorldGenSpeleothemCluster setSearchRange(int range) {
		searchRange = range;
		return this;
	}

	public WorldGenSpeleothemCluster setCeilingOnly() {
		ceilingOnly = true;
		return this;
	}

	@Override
	public boolean generate(World world, Random rand, int x, int y, int z) {
		return world.isAirBlock(x, y, z) && generate(world, rand, x, y, z, null);
	}

	/**
	 * @param window If it is not null then only the columns inside it are changed. The result for a random with the same seed fits to the one in other windows.
	 */
	public boolean generate(World world, Random rand, int x, int y, int z, GenerationWindow window) {
		int height = MathHelper.getRandomIntegerInRange(rand, minHeight, maxHeight);
		int radiusX = MathHelper.getRandomIntegerInRange(rand, minRadius, maxRadius);
		int radiusZ = MathHelper.getRandomIntegerInRange(rand, minRadius, maxRadius);
		float density = MathHelper.randomFloatClamp(rand, 0.3F, 0.7F);
		int layers = MathHelper.getRandomIntegerInRange(rand, minLayers, maxLayers);
		long seed = rand.nextLong();

		boolean generated = false;
		for (int offX = -radiusX; offX <= radiusX; offX++) {
			for (int offZ = -radiusZ; offZ <= radiusZ; offZ++) {
				if (window != null && !window.contains(x + offX, z + offZ)) {
					continue;
				}
				float normX = offX / (radiusX + 0.5F);
				float normZ = offZ / (radiusZ + 0.5F);
				if (normX * normX + normZ * normZ <= 1) {
					int distanceFromEdge = Math.min(radiusX - Math.abs(offX), radiusZ - Math.abs(offZ));
					float chance = MathHelper.clamp_float(EDGE_CHANCE + (1.0F - EDGE_CHANCE) * distanceFromEdge / EDGE_DISTANCE, EDGE_CHANCE, 1.0F);
					Random columnRand = new Random(seed + offX * 341873128712L + offZ * 132897987541L);
					generated |= generateColumn(world, columnRand, x + offX, y, z + offZ, height, density, chance, layers, Math.max(Math.abs(offX), Math.abs(offZ)));
				}
			}
		}
		return generated;
	}

	private boolean generateColumn(World world, Random rand, int x, int y, int z, int maxHeight, float density, float chance, int layers, int distanceFromCenter) {
		if (!world.isAirBlock(x, y, z)) {
			return false;
		}
		int ceiling = findSurface(world, x, y, z, 1);
		int floor = findSurface(world, x, y, z, -1);
		if (ceiling == -1 && floor == -1) {
			return false;
		}

		boolean speleothem = rand.nextFloat() < chance;
		boolean generated = false;
		int stalactite = 0;
		if (ceiling != -1) {
			boolean covered = placeBase(world, x, ceiling, z, 1, layers);
			generated = covered;
			if (covered && speleothem && rand.nextFloat() < density) {
				stalactite = getHeight(rand, distanceFromCenter, maxHeight);
			}
		}
		int stalagmite = 0;
		if (floor != -1 && !ceilingOnly) {
			boolean covered = placeBase(world, x, floor, z, -1, layers);
			generated |= covered;
			if (covered && speleothem && rand.nextFloat() < density) {
				//Usually about the same length as the stalactite above it
				stalagmite = ceiling == -1 ? getHeight(rand, distanceFromCenter, maxHeight) : Math.max(0, stalactite + MathHelper.getRandomIntegerInRange(rand, -1, 1));
			}
		}

		if (ceiling != -1 && floor != -1) {
			int space = ceiling - floor - 1;
			while (stalactite + stalagmite > space) {
				if (stalactite > stalagmite) {
					stalactite--;
				} else {
					stalagmite--;
				}
			}
		}
		//Placed from the base to the tip so every block is supported
		for (int i = 1; i <= stalactite && world.isAirBlock(x, ceiling - i, z); i++) {
			world.setBlock(x, ceiling - i, z, pointed, 0, 3);
		}
		for (int i = 1; i <= stalagmite && world.isAirBlock(x, floor + i, z); i++) {
			world.setBlock(x, floor + i, z, pointed, FIRST_STALAGMITE_META, 3);
		}
		return generated;
	}

	private static int getHeight(Random rand, int distanceFromCenter, int maxHeight) {
		float bias = MathHelper.clamp_float(1.0F - distanceFromCenter / 8.0F, 0.0F, 1.0F);
		int height = Math.round(maxHeight * bias / 2.0F + (float) rand.nextGaussian() * 1.5F);
		return MathHelper.clamp_int(height, 1, maxHeight);
	}

	private int findSurface(World world, int x, int y, int z, int direction) {
		for (int i = 1; i <= searchRange; i++) {
			int surface = y + i * direction;
			if (surface < 1 || surface >= world.getHeight()) {
				return -1;
			}
			if (!world.isAirBlock(x, surface, z)) {
				return surface;
			}
		}
		return -1;
	}

	/**
	 * @return true if the visible block is the base block
	 */
	private boolean placeBase(World world, int x, int y, int z, int direction, int layers) {
		for (int i = 0; i < layers; i++) {
			Block block = world.getBlock(x, y + i * direction, z);
			if (block != base) {
				if (!NaturalBlocks.isStone(world, x, y + i * direction, z)) {
					return i > 0;
				}
				world.setBlock(x, y + i * direction, z, base, 0, 2);
			}
		}
		return true;
	}
}
