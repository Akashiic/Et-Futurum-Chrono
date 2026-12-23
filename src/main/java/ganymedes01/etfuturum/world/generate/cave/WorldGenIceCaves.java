package ganymedes01.etfuturum.world.generate.cave;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.configuration.configs.ConfigWorld;
import ganymedes01.etfuturum.world.generate.GenerationWindow;
import ganymedes01.etfuturum.world.generate.feature.WorldGenSpeleothemCluster;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;

/**
 * Packed ice with icicles at the ceiling, and crystals and brittle ice on the floor. They are only below snowy biomes.
 */
public class WorldGenIceCaves extends WorldGenCaveZones {

	private static final double STONE_MIN = 0.45D;
	private static final int CRYSTAL_TRIES = 90;
	private static final int MAX_ICICLE_LENGTH = 4;

	private final WorldGenSpeleothemCluster icicles = new WorldGenSpeleothemCluster(Blocks.packed_ice, ModBlocks.ICICLE.get()).setRadius(5, 7).setHeight(3, 5).setLayers(2, 3).setSearchRange(24).setCeilingOnly();

	public WorldGenIceCaves() {
		super(612370949L);
	}

	@Override
	public String getId() {
		return "ice_caves";
	}

	@Override
	protected int getRarity() {
		return ConfigWorld.iceCaveRarity;
	}

	@Override
	protected boolean canGenerateIn(BiomeGenBase biome) {
		return BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.SNOWY);
	}

	@Override
	protected boolean hasBlocks() {
		return ModBlocks.ICICLE.isEnabled();
	}

	@Override
	protected void placeStone(World world, CaveZone zone, int x, int y, int z) {
		if (zone.stoneNoise.get(x, y, z) < STONE_MIN) {
			world.setBlock(x, y, z, Blocks.packed_ice, 0, 2);
		}
	}

	@Override
	protected boolean isZoneStone(Block block) {
		return block == Blocks.packed_ice;
	}

	@Override
	protected void addFeatures(CaveZone zone, Random random) {
		for (int i = 0; i < zone.chambers.size(); i++) {
			CaveZone.Chamber chamber = zone.chambers.get(i);
			if (i == 0 || random.nextInt(3) == 0) {
				zone.addFeature(new Crevasse(random, chamber));
			}
			int large = i == 0 ? 3 : 1;
			for (int j = 0; j < large; j++) {
				zone.addFeature(new LargeIcicle(random, chamber));
			}
			int clusters = i == 0 ? 4 : 2;
			for (int j = 0; j < clusters; j++) {
				double angle = random.nextDouble() * Math.PI * 2;
				double distance = chamber.radius * random.nextDouble() * 0.7D;
				int x = chamber.x + (int) (Math.cos(angle) * distance);
				int z = chamber.z + (int) (Math.sin(angle) * distance);
				long seed = random.nextLong();
				zone.addFeature((world, clusterZone, window) -> icicles.generate(world, new Random(seed), x, chamber.y, z, window));
			}
		}
	}

	@Override
	protected void decorate(World world, CaveZone zone, GenerationWindow window, Random random) {
		for (int i = 0; i < CRYSTAL_TRIES; i++) {
			int x = window.minX + random.nextInt(16);
			int z = window.minZ + random.nextInt(16);
			int y = zone.centerY + random.nextInt(2 * CaveZone.HALF_HEIGHT) - CaveZone.HALF_HEIGHT;
			if (y < 6 || !world.isAirBlock(x, y, z)) {
				continue;
			}
			while (y > 6 && world.isAirBlock(x, y - 1, z)) {
				y--;
			}
			if (world.getBlock(x, y - 1, z) != Blocks.packed_ice) {
				continue;
			}
			if (random.nextInt(3) != 0) {
				if (ModBlocks.ICE_CRYSTAL.isEnabled()) {
					world.setBlock(x, y, z, ModBlocks.ICE_CRYSTAL.get(), ForgeDirection.UP.ordinal(), 2);
				}
			} else {
				world.setBlock(x, y, z, Blocks.snow_layer, random.nextInt(3), 2);
			}
		}
	}

	/**
	 * A cone of packed ice at the ceiling with icicles below it.
	 */
	private final class LargeIcicle implements Feature {

		private final int x;
		private final int y;
		private final int z;
		private final int radius;
		private final int length;
		private final long seed;

		private LargeIcicle(Random random, CaveZone.Chamber chamber) {
			double angle = random.nextDouble() * Math.PI * 2;
			double distance = chamber.radius * (0.3D + random.nextDouble() * 0.4D);
			this.x = chamber.x + (int) (Math.cos(angle) * distance);
			this.y = chamber.y;
			this.z = chamber.z + (int) (Math.sin(angle) * distance);
			this.radius = 2 + random.nextInt(2);
			this.length = 4 + random.nextInt(4);
			this.seed = random.nextLong();
		}

		@Override
		public void generate(World world, CaveZone zone, GenerationWindow window) {
			for (int posX = Math.max(x - radius, window.minX); posX <= Math.min(x + radius, window.maxX); posX++) {
				for (int posZ = Math.max(z - radius, window.minZ); posZ <= Math.min(z + radius, window.maxZ); posZ++) {
					double part = Math.sqrt((posX - x) * (posX - x) + (posZ - z) * (posZ - z)) / (radius + 0.5D);
					if (part <= 1 && world.isAirBlock(posX, y, posZ)) {
						Random random = new Random(seed + posX * 341873128712L + posZ * 132897987541L);
						generateColumn(world, random, posX, posZ, (int) Math.round(length * (1 - part)) + random.nextInt(2));
					}
				}
			}
		}

		private void generateColumn(World world, Random random, int posX, int posZ, int height) {
			int posY = y;
			while (world.isAirBlock(posX, posY, posZ)) {
				if (++posY > y + CaveZone.HALF_HEIGHT) {
					return;
				}
			}
			posY--;
			for (int i = 0; i < height && world.isAirBlock(posX, posY, posZ) && world.isAirBlock(posX, posY - 3, posZ); i++) {
				world.setBlock(posX, posY--, posZ, Blocks.packed_ice, 0, 2);
			}
			int icicle = random.nextInt(MAX_ICICLE_LENGTH);
			for (int i = 0; i < icicle && world.isAirBlock(posX, posY, posZ); i++) {
				world.setBlock(posX, posY--, posZ, ModBlocks.ICICLE.get(), 0, 3);
			}
		}
	}

	/**
	 * A deep crack in the floor with water, which is hidden below brittle ice.
	 */
	private final class Crevasse implements Feature {

		private static final int MAX_FLOOR_DIFFERENCE = 2;
		private static final double WALL = 1.5D;

		private final CaveZone.Chamber chamber;
		private final double directionX;
		private final double directionZ;
		private final double halfLength;
		private final double halfWidth;
		private final int depth;
		private final int waterDepth;
		private final ValueNoise bend;

		private Crevasse(Random random, CaveZone.Chamber chamber) {
			double angle = random.nextDouble() * Math.PI;
			this.chamber = chamber;
			this.directionX = Math.cos(angle);
			this.directionZ = Math.sin(angle);
			this.halfLength = Math.min(8, chamber.radius - 1);
			this.halfWidth = 1.3D + random.nextDouble() * 0.7D;
			this.depth = 6 + random.nextInt(4);
			this.waterDepth = 4 + random.nextInt(2);
			this.bend = new ValueNoise(random.nextLong(), 6);
		}

		@Override
		public void generate(World world, CaveZone zone, GenerationWindow window) {
			int reach = (int) Math.ceil(halfLength + WALL + 2);
			if (!window.intersects(chamber.x, chamber.z, reach)) {
				return;
			}
			int surface = zone.getFloor(chamber.x, chamber.y, chamber.z);
			int bottom = surface - depth;
			if (bottom < 6) {
				return;
			}
			for (int x = Math.max(chamber.x - reach, window.minX); x <= Math.min(chamber.x + reach, window.maxX); x++) {
				for (int z = Math.max(chamber.z - reach, window.minZ); z <= Math.min(chamber.z + reach, window.maxZ); z++) {
					double along = (x - chamber.x) * directionX + (z - chamber.z) * directionZ;
					double across = Math.abs((x - chamber.x) * directionZ - (z - chamber.z) * directionX + bend.get(along, 0, 0) * 1.5D);
					double width = halfWidth * Math.min(1, 1.4D * (1 - Math.abs(along) / (halfLength + 1)));
					if (width <= 0 && Math.abs(along) > halfLength + 1 + WALL) {
						continue;
					}
					int floor = zone.isHollow(x, chamber.y, z) ? zone.getFloor(x, chamber.y, z) : Integer.MAX_VALUE;
					if (across <= width && Math.abs(floor - surface) <= MAX_FLOOR_DIFFERENCE) {
						generateColumn(world, x, z, floor, bottom);
					} else if (across <= width + WALL) {
						for (int y = bottom; y <= bottom + waterDepth; y++) {
							closeHole(world, x, y, z, Blocks.packed_ice);
						}
					}
				}
			}
		}

		private void generateColumn(World world, int x, int z, int floor, int bottom) {
			closeHole(world, x, bottom, z, Blocks.packed_ice);
			for (int y = bottom + 1; y < floor; y++) {
				if (clear(world, x, y, z) && y <= bottom + waterDepth) {
					world.setBlock(x, y, z, Blocks.water, 0, 2);
				}
			}
			if (clear(world, x, floor, z)) {
				world.setBlock(x, floor, z, ModBlocks.BRITTLE_ICE.isEnabled() ? ModBlocks.BRITTLE_ICE.get() : Blocks.packed_ice, 0, 2);
			}
		}
	}
}
