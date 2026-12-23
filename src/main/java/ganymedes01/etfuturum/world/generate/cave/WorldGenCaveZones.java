package ganymedes01.etfuturum.world.generate.cave;

import ganymedes01.etfuturum.command.LocateTarget;
import ganymedes01.etfuturum.world.generate.GenerationWindow;
import ganymedes01.etfuturum.world.generate.NaturalBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import java.util.Random;

/**
 * Newer versions have biomes below the ground, which are not possible here. These are areas with a limited size instead.
 * The world is split into squares, and there can be one area of each kind in each of them.
 */
public abstract class WorldGenCaveZones implements LocateTarget {

	private static final int CELL_CHUNKS = 10;
	private static final int CELL_SIZE = CELL_CHUNKS * 16;
	private static final int CELL_MARGIN = CaveZone.RADIUS + 2;
	private static final int MIN_Y = 6;

	private final long salt;

	protected WorldGenCaveZones(long salt) {
		this.salt = salt;
	}

	/**
	 * @return The average number of squares for one area, or 0 if there should be none
	 */
	protected abstract int getRarity();

	protected abstract boolean canGenerateIn(BiomeGenBase biome);

	/**
	 * @return true if the blocks are enabled
	 */
	protected abstract boolean hasBlocks();

	protected abstract void addFeatures(CaveZone zone, Random random);

	/**
	 * Replaces a stone block.
	 */
	protected abstract void placeStone(World world, CaveZone zone, int x, int y, int z);

	/**
	 * @return true if it is one of the blocks from {@link #placeStone}
	 */
	protected abstract boolean isZoneStone(Block block);

	/**
	 * Called after everything else, for things that do not reach into other chunks.
	 */
	protected void decorate(World world, CaveZone zone, GenerationWindow window, Random random) {
	}

	@Override
	public final boolean isEnabled() {
		return getRarity() > 0 && hasBlocks();
	}

	@Override
	public final boolean isValidWorld(World world) {
		return world.provider.dimensionId == 0;
	}

	@Override
	public final int[] findInChunk(World world, int chunkX, int chunkZ) {
		CaveZone zone = getZone(world, MathHelper.floor_double(chunkX / (double) CELL_CHUNKS), MathHelper.floor_double(chunkZ / (double) CELL_CHUNKS));
		return zone != null && zone.centerX >> 4 == chunkX && zone.centerZ >> 4 == chunkZ ? new int[] {zone.centerX, zone.centerZ} : null;
	}

	private CaveZone getZone(World world, int cellX, int cellZ) {
		Random random = new Random(world.getSeed() + cellX * 341873128712L + cellZ * 132897987541L + salt);
		if (random.nextInt(getRarity()) != 0) {
			return null;
		}
		int x = cellX * CELL_SIZE + CELL_MARGIN + random.nextInt(CELL_SIZE - 2 * CELL_MARGIN);
		int z = cellZ * CELL_SIZE + CELL_MARGIN + random.nextInt(CELL_SIZE - 2 * CELL_MARGIN);
		if (!canGenerateIn(world.getWorldChunkManager().getBiomeGenAt(x, z))) {
			return null;
		}
		CaveZone zone = new CaveZone(random, x, z);
		addFeatures(zone, random);
		return zone;
	}

	public final void generate(World world, Random random, int chunkX, int chunkZ) {
		if (!isEnabled() || !isValidWorld(world)) {
			return;
		}
		GenerationWindow window = new GenerationWindow(chunkX, chunkZ);
		int minCellX = MathHelper.floor_double(window.minX / (double) CELL_SIZE);
		int maxCellX = MathHelper.floor_double(window.maxX / (double) CELL_SIZE);
		int minCellZ = MathHelper.floor_double(window.minZ / (double) CELL_SIZE);
		int maxCellZ = MathHelper.floor_double(window.maxZ / (double) CELL_SIZE);
		for (int cellX = minCellX; cellX <= maxCellX; cellX++) {
			for (int cellZ = minCellZ; cellZ <= maxCellZ; cellZ++) {
				CaveZone zone = getZone(world, cellX, cellZ);
				if (zone != null && window.intersects(zone.centerX, zone.centerZ, CaveZone.RADIUS)) {
					generateZone(world, zone, window, random);
				}
			}
		}
	}

	private void generateZone(World world, CaveZone zone, GenerationWindow window, Random random) {
		int minY = Math.max(MIN_Y, zone.centerY - CaveZone.HALF_HEIGHT);
		int maxY = zone.centerY + CaveZone.HALF_HEIGHT;
		for (int x = window.minX; x <= window.maxX; x++) {
			for (int z = window.minZ; z <= window.maxZ; z++) {
				for (int y = minY; y <= maxY; y++) {
					if (zone.contains(x, y, z) && NaturalBlocks.isStoneOrDirt(world, x, y, z)) {
						placeStone(world, zone, x, y, z);
					}
				}
			}
		}
		for (int x = window.minX; x <= window.maxX; x++) {
			for (int z = window.minZ; z <= window.maxZ; z++) {
				for (int y = minY; y <= maxY; y++) {
					if (zone.isHollow(x, y, z) && canCarve(world, x, y, z) && !isNextToLiquid(world, x, y, z)) {
						world.setBlock(x, y, z, Blocks.air, 0, 2);
					}
				}
			}
		}
		for (Feature feature : zone.getFeatures()) {
			feature.generate(world, zone, window);
		}
		decorate(world, zone, window, random);
	}

	/**
	 * @return true if the block is a natural part of the ground
	 */
	protected final boolean canCarve(World world, int x, int y, int z) {
		return y >= MIN_Y && (isZoneStone(world.getBlock(x, y, z)) || NaturalBlocks.isStoneOrDirt(world, x, y, z) || NaturalBlocks.isOre(world, x, y, z));
	}

	private static boolean isNextToLiquid(World world, int x, int y, int z) {
		return isLiquid(world, x, y + 1, z) || isLiquid(world, x, y - 1, z) || isLiquid(world, x - 1, y, z) || isLiquid(world, x + 1, y, z) || isLiquid(world, x, y, z - 1) || isLiquid(world, x, y, z + 1);
	}

	private static boolean isLiquid(World world, int x, int y, int z) {
		Material material = world.getBlock(x, y, z).getMaterial();
		return material.isLiquid();
	}

	/**
	 * Fills a hole in the ground, so liquids next to it can not flow away.
	 */
	protected final void closeHole(World world, int x, int y, int z, Block block) {
		if (y > 0 && world.getBlock(x, y, z).isReplaceable(world, x, y, z)) {
			world.setBlock(x, y, z, block, 0, 2);
		}
	}

	/**
	 * Removes the block if it is a natural one.
	 *
	 * @return true if there is nothing at the position now
	 */
	protected final boolean clear(World world, int x, int y, int z) {
		if (canCarve(world, x, y, z)) {
			world.setBlock(x, y, z, Blocks.air, 0, 2);
		}
		return world.isAirBlock(x, y, z);
	}
}
