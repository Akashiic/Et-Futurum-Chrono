package ganymedes01.etfuturum.world.end.fight;

import ganymedes01.etfuturum.entities.EntityPlacedEndCrystal;
import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * One of the 10 obsidian pillars around the middle of the End. Where they are never changes, their sizes depend on the seed like in newer versions.
 */
public final class EndSpike {

	private static final int COUNT = 10;
	private static final double DISTANCE = 42;
	private static final int CLEARANCE = 10;
	/** Below that, what is around a pillar stays. */
	private static final int CLEAR_ABOVE = 65;
	private static final int CAGE_RADIUS = 2;
	private static final int CAGE_HEIGHT = 3;
	private static final int UPDATE_CLIENTS = 2;
	private static final int UPDATE_ALL = 3;

	private static long cachedSeed;
	private static List<EndSpike> cached;

	public final int x;
	public final int z;
	public final int radius;
	/** The one of the bedrock below the crystal. */
	public final int height;
	/** If iron bars are around the crystal. */
	public final boolean isGuarded;

	private EndSpike(int x, int z, int size) {
		this.x = x;
		this.z = z;
		radius = 2 + size / 3;
		height = 76 + size * 3;
		isGuarded = size == 1 || size == 2;
	}

	/**
	 * @return In the order in which they are built again
	 */
	public static synchronized List<EndSpike> getAll(World world) {
		long seed = new Random(world.getSeed()).nextLong() & 65535;
		if (cached == null || cachedSeed != seed) {
			List<Integer> sizes = new ArrayList<>();
			for (int i = 0; i < COUNT; i++) {
				sizes.add(i);
			}
			Collections.shuffle(sizes, new Random(seed));
			List<EndSpike> spikes = new ArrayList<>();
			for (int i = 0; i < COUNT; i++) {
				double angle = 2 * (-Math.PI + Math.PI / COUNT * i);
				spikes.add(new EndSpike(MathHelper.floor_double(DISTANCE * Math.cos(angle)), MathHelper.floor_double(DISTANCE * Math.sin(angle)), sizes.get(i)));
			}
			cached = Collections.unmodifiableList(spikes);
			cachedSeed = seed;
		}
		return cached;
	}

	/**
	 * For new terrain. It stays within the blocks around its middle.
	 */
	public void generate(World world, Random rand) {
		build(world, UPDATE_CLIENTS);
		EntityEnderCrystal crystal = new EntityEnderCrystal(world);
		crystal.setLocationAndAngles(x + 0.5D, height, z + 0.5D, rand.nextFloat() * 360, 0);
		addCrystal(world, crystal);
	}

	/**
	 * Builds it once more, with a crystal that nothing can destroy while the dragon is summoned.
	 */
	void rebuild(World world, ChunkCoordinates beamTarget) {
		for (int y = height - CLEARANCE; y <= height + CLEARANCE; y++) {
			for (int blockX = x - CLEARANCE; blockX <= x + CLEARANCE; blockX++) {
				for (int blockZ = z - CLEARANCE; blockZ <= z + CLEARANCE; blockZ++) {
					Block block = world.getBlock(blockX, y, blockZ);
					// Obsidian that would be back a moment later only costs light updates
					if (block != Blocks.air && !(block == Blocks.obsidian && isInside(blockX, y, blockZ))) {
						world.setBlockToAir(blockX, y, blockZ);
					}
				}
			}
		}
		world.newExplosion(null, x + 0.5D, height, z + 0.5D, 5, false, true);
		build(world, UPDATE_ALL);
		EntityPlacedEndCrystal crystal = new EntityPlacedEndCrystal(world);
		crystal.setLocationAndAngles(x + 0.5D, height + 1, z + 0.5D, world.rand.nextFloat() * 360, 0);
		crystal.setShowsBottom(true);
		crystal.setProtected(true);
		crystal.setBeamTarget(beamTarget);
		addCrystal(world, crystal);
	}

	private void build(World world, int flags) {
		for (int blockX = x - radius; blockX <= x + radius; blockX++) {
			for (int blockZ = z - radius; blockZ <= z + radius; blockZ++) {
				for (int y = 0; y <= height + CLEARANCE; y++) {
					if (isInside(blockX, y, blockZ)) {
						set(world, blockX, y, blockZ, Blocks.obsidian, flags);
					} else if (y > CLEAR_ABOVE) {
						set(world, blockX, y, blockZ, Blocks.air, flags);
					}
				}
			}
		}
		if (isGuarded) {
			for (int i = -CAGE_RADIUS; i <= CAGE_RADIUS; i++) {
				for (int k = -CAGE_RADIUS; k <= CAGE_RADIUS; k++) {
					for (int j = 0; j <= CAGE_HEIGHT; j++) {
						if (Math.abs(i) == CAGE_RADIUS || Math.abs(k) == CAGE_RADIUS || j == CAGE_HEIGHT) {
							set(world, x + i, height + j, z + k, Blocks.iron_bars, flags);
						}
					}
				}
			}
		}
		set(world, x, height, z, Blocks.bedrock, flags);
	}

	private void addCrystal(World world, EntityEnderCrystal crystal) {
		world.spawnEntityInWorld(crystal);
		set(world, x, height + 1, z, Blocks.fire, UPDATE_CLIENTS);
	}

	private boolean isInside(int blockX, int y, int blockZ) {
		return y < height && (blockX - x) * (blockX - x) + (blockZ - z) * (blockZ - z) <= radius * radius + 1;
	}

	private static void set(World world, int x, int y, int z, Block block, int flags) {
		if (world.getBlock(x, y, z) != block) {
			world.setBlock(x, y, z, block, 0, flags);
		}
	}

	/**
	 * @return Those above and below it as well
	 */
	@SuppressWarnings("unchecked")
	List<EntityEnderCrystal> getCrystals(World world) {
		return world.getEntitiesWithinAABB(EntityEnderCrystal.class, AxisAlignedBB.getBoundingBox(x - radius, 0, z - radius, x + radius, 256, z + radius));
	}
}
