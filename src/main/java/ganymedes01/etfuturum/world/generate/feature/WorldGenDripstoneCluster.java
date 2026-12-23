package ganymedes01.etfuturum.world.generate.feature;

import ganymedes01.etfuturum.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

import java.util.Random;

/**
 * Covers the floor and the ceiling of a cave with dripstone. The stalactites and stalagmites are longest in the center.
 */
public class WorldGenDripstoneCluster extends WorldGenerator {

	private static final int SEARCH_RANGE = 12;
	private static final int EDGE_DISTANCE = 3;
	private static final float EDGE_CHANCE = 0.1F;

	private final int minRadius;
	private final int maxRadius;

	public WorldGenDripstoneCluster(int minRadius, int maxRadius) {
		this.minRadius = minRadius;
		this.maxRadius = maxRadius;
	}

	@Override
	public boolean generate(World world, Random rand, int x, int y, int z) {
		if (!world.isAirBlock(x, y, z)) {
			return false;
		}
		int height = MathHelper.getRandomIntegerInRange(rand, 3, 6);
		int radiusX = MathHelper.getRandomIntegerInRange(rand, minRadius, maxRadius);
		int radiusZ = MathHelper.getRandomIntegerInRange(rand, minRadius, maxRadius);
		float density = MathHelper.randomFloatClamp(rand, 0.3F, 0.7F);
		int layers = MathHelper.getRandomIntegerInRange(rand, 2, 4);

		boolean generated = false;
		for (int offX = -radiusX; offX <= radiusX; offX++) {
			for (int offZ = -radiusZ; offZ <= radiusZ; offZ++) {
				float normX = offX / (radiusX + 0.5F);
				float normZ = offZ / (radiusZ + 0.5F);
				if (normX * normX + normZ * normZ <= 1) {
					int distanceFromEdge = Math.min(radiusX - Math.abs(offX), radiusZ - Math.abs(offZ));
					float chance = MathHelper.clamp_float(EDGE_CHANCE + (1.0F - EDGE_CHANCE) * distanceFromEdge / EDGE_DISTANCE, EDGE_CHANCE, 1.0F);
					generated |= generateColumn(world, rand, x + offX, y, z + offZ, height, density, chance, layers, Math.max(Math.abs(offX), Math.abs(offZ)));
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
		if (floor != -1) {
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
		Block block = ModBlocks.POINTED_DRIPSTONE.get();
		for (int i = 1; i <= stalactite && world.isAirBlock(x, ceiling - i, z); i++) {
			world.setBlock(x, ceiling - i, z, block, 0, 3);
		}
		for (int i = 1; i <= stalagmite && world.isAirBlock(x, floor + i, z); i++) {
			world.setBlock(x, floor + i, z, block, 5, 3);
		}
		return generated;
	}

	private static int getHeight(Random rand, int distanceFromCenter, int maxHeight) {
		float bias = MathHelper.clamp_float(1.0F - distanceFromCenter / 8.0F, 0.0F, 1.0F);
		int height = Math.round(maxHeight * bias / 2.0F + (float) rand.nextGaussian() * 1.5F);
		return MathHelper.clamp_int(height, 1, maxHeight);
	}

	private static int findSurface(World world, int x, int y, int z, int direction) {
		for (int i = 1; i <= SEARCH_RANGE; i++) {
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
	 * @return true if the visible block is dripstone
	 */
	private static boolean placeBase(World world, int x, int y, int z, int direction, int layers) {
		Block dripstone = ModBlocks.DRIPSTONE_BLOCK.get();
		for (int i = 0; i < layers; i++) {
			Block block = world.getBlock(x, y + i * direction, z);
			if (block != dripstone) {
				if (!block.isReplaceableOreGen(world, x, y + i * direction, z, Blocks.stone) && block != ModBlocks.DEEPSLATE.get() && block != ModBlocks.TUFF.get() && block != ModBlocks.STONE.get()) {
					return i > 0;
				}
				world.setBlock(x, y + i * direction, z, dripstone, 0, 2);
			}
		}
		return true;
	}
}
