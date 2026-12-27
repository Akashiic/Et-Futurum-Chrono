package ganymedes01.etfuturum.world;

import cpw.mods.fml.common.IWorldGenerator;
import cpw.mods.fml.common.registry.GameRegistry;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.entities.EntityPanda;
import ganymedes01.etfuturum.entities.EntityPolarBear;
import ganymedes01.etfuturum.world.overworld.biome.OverworldBiome;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;

import java.util.Random;
import java.util.function.Function;

/**
 * Puts animals into new chunks where the game can't do it by itself, because their place depends on more than the biome or is not solid enough for
 * it. It does not change any blocks.
 */
public class GroupSpawner implements IWorldGenerator {

	private static final int MAX_GROUP_SIZE = 2;
	private static final int TRIES = 8;
	private static final int SPREAD = 5;
	private static final float POLAR_BEAR_CHANCE = 0.1F;
	private static final float PANDA_CHANCE = 0.05F;
	private static final int BAMBOO_SAMPLES = 16;

	private GroupSpawner() {
	}

	public static void register() {
		if (ConfigEntities.enablePolarBears || ConfigEntities.enablePandas) {
			GameRegistry.registerWorldGenerator(new GroupSpawner(), Integer.MAX_VALUE);
		}
	}

	@Override
	public void generate(Random random, int chunkX, int chunkZ, World world, IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
		int x = (chunkX << 4) + 8;
		int z = (chunkZ << 4) + 8;
		BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
		if (ConfigEntities.enablePolarBears && BiomeDictionary.isBiomeOfType(biome, Type.OCEAN) && BiomeDictionary.isBiomeOfType(biome, Type.SNOWY)) {
			if (random.nextFloat() < POLAR_BEAR_CHANCE) {
				int bearX = x + random.nextInt(16);
				int bearZ = z + random.nextInt(16);
				if (world.getBlock(bearX, world.getTopSolidOrLiquidBlock(bearX, bearZ) - 1, bearZ) == Blocks.ice) {
					spawnGroup(world, random, x, z, bearX, bearZ, EntityPolarBear::new);
				}
			}
		} else if (ConfigEntities.enablePandas && ModBlocks.BAMBOO.isEnabled() && !(biome instanceof OverworldBiome) && BiomeDictionary.isBiomeOfType(biome, Type.JUNGLE) && random.nextFloat() < PANDA_CHANCE) {
			//The more bamboo there is, the more likely one of these positions has some
			for (int i = 0; i < BAMBOO_SAMPLES; i++) {
				int bambooX = x + random.nextInt(16);
				int bambooZ = z + random.nextInt(16);
				if (world.getBlock(bambooX, world.getTopSolidOrLiquidBlock(bambooX, bambooZ) - 1, bambooZ) == ModBlocks.BAMBOO.get()) {
					spawnGroup(world, random, x, z, bambooX, bambooZ, EntityPanda::new);
					break;
				}
			}
		}
	}

	/**
	 * Spawns one or two animals around a position, without leaving the area of 16x16 blocks at areaX and areaZ, whose chunks are loaded.
	 */
	private static void spawnGroup(World world, Random random, int areaX, int areaZ, int x, int z, Function<World, EntityLiving> mob) {
		int count = 1 + random.nextInt(MAX_GROUP_SIZE);
		IEntityLivingData group = null;
		for (int i = 0; i < TRIES && count > 0; i++) {
			int mobX = Math.min(Math.max(x + random.nextInt(SPREAD) - random.nextInt(SPREAD), areaX), areaX + 15);
			int mobZ = Math.min(Math.max(z + random.nextInt(SPREAD) - random.nextInt(SPREAD), areaZ), areaZ + 15);
			EntityLiving entity = mob.apply(world);
			entity.setLocationAndAngles(mobX + 0.5D, world.getTopSolidOrLiquidBlock(mobX, mobZ), mobZ + 0.5D, random.nextFloat() * 360, 0);
			if (entity.getCanSpawnHere() && world.spawnEntityInWorld(entity)) {
				group = entity.onSpawnWithEgg(group);
				count--;
			}
		}
	}
}
