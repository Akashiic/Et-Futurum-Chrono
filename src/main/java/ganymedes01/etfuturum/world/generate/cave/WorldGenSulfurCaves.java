package ganymedes01.etfuturum.world.generate.cave;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.blocks.BlockPotentSulfur;
import ganymedes01.etfuturum.configuration.configs.ConfigWorld;
import ganymedes01.etfuturum.world.generate.GenerationWindow;
import ganymedes01.etfuturum.world.generate.feature.WorldGenSpeleothemCluster;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;

import java.util.Random;

/**
 * Bands of sulfur and cinnabar with spikes, and pools with potent sulfur. Some of the pools are geysers.
 */
public class WorldGenSulfurCaves extends WorldGenCaveZones {

	private static final int BAND_FLATNESS = 2;
	private static final double CINNABAR_MIN = -0.3D;
	private static final double CINNABAR_MAX = -0.05D;
	private static final double SULFUR_MAX = 0.4D;

	private final WorldGenSpeleothemCluster spikes = new WorldGenSpeleothemCluster(ModBlocks.SULFUR.get(), ModBlocks.SULFUR_SPIKE.get()).setRadius(3, 7).setHeight(1, 4).setLayers(1, 3);

	public WorldGenSulfurCaves() {
		super(904011478L);
	}

	@Override
	public String getId() {
		return "sulfur_caves";
	}

	@Override
	protected int getRarity() {
		return ConfigWorld.sulfurCaveRarity;
	}

	@Override
	protected boolean canGenerateIn(BiomeGenBase biome) {
		return !BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.SNOWY);
	}

	@Override
	protected boolean hasBlocks() {
		return ModBlocks.SULFUR.isEnabled();
	}

	@Override
	protected void placeStone(World world, CaveZone zone, int x, int y, int z) {
		double noise = zone.stoneNoise.get(x, y * BAND_FLATNESS, z);
		if (noise > SULFUR_MAX || noise > CINNABAR_MIN && noise < CINNABAR_MAX) {
			if (ModBlocks.CINNABAR.isEnabled()) {
				world.setBlock(x, y, z, ModBlocks.CINNABAR.get(), 0, 2);
			}
		} else if (noise >= CINNABAR_MAX) {
			world.setBlock(x, y, z, ModBlocks.SULFUR.get(), 0, 2);
		}
	}

	@Override
	protected boolean isZoneStone(Block block) {
		return block == ModBlocks.SULFUR.get() || block == ModBlocks.CINNABAR.get();
	}

	@Override
	protected void addFeatures(CaveZone zone, Random random) {
		int lastGeyser = 1 + random.nextInt(2);
		for (int i = 0; i < zone.chambers.size(); i++) {
			CaveZone.Chamber chamber = zone.chambers.get(i);
			if (i <= lastGeyser || random.nextInt(3) != 0) {
				Block heat = null;
				if (i <= lastGeyser) {
					heat = random.nextInt(4) == 0 ? Blocks.lava : ModBlocks.MAGMA.isEnabled() ? ModBlocks.MAGMA.get() : null;
				}
				zone.addFeature(new Pool(random, chamber, i == 0 ? 5 : 3.5D, heat));
			}
			int clusters = i == 0 ? 5 : 3;
			for (int j = 0; j < clusters; j++) {
				double angle = random.nextDouble() * Math.PI * 2;
				double distance = chamber.radius * (0.4D + random.nextDouble() * 0.4D);
				int x = chamber.x + (int) (Math.cos(angle) * distance);
				int z = chamber.z + (int) (Math.sin(angle) * distance);
				long seed = random.nextLong();
				zone.addFeature((world, clusterZone, window) -> spikes.generate(world, new Random(seed), x, chamber.y, z, window));
			}
		}
	}

	/**
	 * Water in the floor with potent sulfur below it.
	 */
	private final class Pool implements Feature {

		private static final int MAX_DEPTH = 3;
		private static final double RIM = 1.8D;
		private static final int SPACE_ABOVE = 3;

		private final CaveZone.Chamber chamber;
		private final int x;
		private final int z;
		private final double radius;
		private final Block heat;
		private final ValueNoise shape;

		/**
		 * @param heat The block below the potent sulfur in the center, or null for a pool that does not erupt
		 */
		private Pool(Random random, CaveZone.Chamber chamber, double radius, Block heat) {
			this.chamber = chamber;
			this.x = chamber.x + random.nextInt(5) - 2;
			this.z = chamber.z + random.nextInt(5) - 2;
			this.radius = radius + random.nextDouble();
			this.heat = heat;
			this.shape = new ValueNoise(random.nextLong(), 3);
		}

		@Override
		public void generate(World world, CaveZone zone, GenerationWindow window) {
			int reach = (int) Math.ceil(radius + RIM + 1);
			if (!window.intersects(x, z, reach)) {
				return;
			}
			int surface = zone.getFloor(x, chamber.y, z);
			if (surface < MAX_DEPTH + 6) {
				return;
			}
			for (int posX = Math.max(x - reach, window.minX); posX <= Math.min(x + reach, window.maxX); posX++) {
				for (int posZ = Math.max(z - reach, window.minZ); posZ <= Math.min(z + reach, window.maxZ); posZ++) {
					double distance = Math.sqrt((posX - x) * (posX - x) + (posZ - z) * (posZ - z));
					distance = distance == 0 ? 0 : distance + shape.get(posX, 0, posZ);
					if (distance <= radius) {
						generateWater(world, posX, surface, posZ, distance);
					} else if (distance <= radius + RIM) {
						for (int depth = 0; depth <= MAX_DEPTH + 2; depth++) {
							closeHole(world, posX, surface - depth, posZ, ModBlocks.SULFUR.get());
						}
					}
				}
			}
		}

		private void generateWater(World world, int posX, int surface, int posZ, double distance) {
			for (int height = SPACE_ABOVE; height > 0; height--) {
				clear(world, posX, surface + height, posZ);
			}
			boolean center = posX == x && posZ == z;
			int depth = center ? MAX_DEPTH : Math.max(1, (int) Math.round(MAX_DEPTH * (1 - distance * distance / (radius * radius))));
			int bottom = surface - depth;
			for (int i = MAX_DEPTH - depth + 2; i >= 1; i--) {
				closeHole(world, posX, bottom - i, posZ, ModBlocks.SULFUR.get());
			}
			for (int posY = bottom + 1; posY <= surface; posY++) {
				if (clear(world, posX, posY, posZ)) {
					world.setBlock(posX, posY, posZ, Blocks.water, 0, 2);
				}
			}
			//It can also be next to the center, there it makes the gas reach further
			boolean potent = center || shape.get(posX * 7, 9, posZ * 7) > 0.45D;
			if (potent && ModBlocks.POTENT_SULFUR.isEnabled() && BlockPotentSulfur.isWaterSource(world, posX, bottom + 1, posZ)) {
				int state = BlockPotentSulfur.WET;
				if (center && heat != null) {
					world.setBlock(posX, bottom - 1, posZ, heat, 0, 2);
					state = heat == Blocks.lava ? BlockPotentSulfur.CONTINUOUS : BlockPotentSulfur.DORMANT;
				}
				world.setBlock(posX, bottom, posZ, ModBlocks.POTENT_SULFUR.get(), state, 2);
			} else if (canCarve(world, posX, bottom, posZ) || world.isAirBlock(posX, bottom, posZ)) {
				world.setBlock(posX, bottom, posZ, ModBlocks.SULFUR.get(), 0, 2);
			}
		}
	}
}
