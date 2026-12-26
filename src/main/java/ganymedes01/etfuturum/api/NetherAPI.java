package ganymedes01.etfuturum.api;

import ganymedes01.etfuturum.entities.LavaSpawner;
import ganymedes01.etfuturum.world.nether.biome.utils.NetherBiomeManager;
import ganymedes01.etfuturum.world.nether.dimension.DimensionProviderEFRNether;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.gen.ChunkProviderHell;

import java.util.Random;
import java.util.function.Function;

/**
 * For mods that generate the terrain of the Nether. This mod has the provider of the dimension and the biomes, because clients need them too, so
 * the other mod can be on the server only. Can be used by reflection, nothing here will be renamed.
 */
public final class NetherAPI {

	/**
	 * Goes up when something is added.
	 */
	public static final int VERSION = 2;

	public static final String NETHER_WASTES = "nether_wastes";
	public static final String CRIMSON_FOREST = "crimson_forest";
	public static final String WARPED_FOREST = "warped_forest";
	public static final String SOUL_SAND_VALLEY = "soul_sand_valley";
	public static final String BASALT_DELTAS = "basalt_deltas";

	private NetherAPI() {
	}

	/**
	 * Has to be called in the init or postInit phase, by a mod that loads after this one. Only one mod can do it. While a generator is registered,
	 * this mod adds no ores to the Nether.
	 *
	 * @param owner        The mod ID, for the log
	 * @param generator    Creates the generator, called once each time that the Nether is loaded on the server. It replaces the whole terrain. Other
	 *                     mods find fortresses by the class ChunkProviderHell and its field genNetherBridge, so that has to be filled as well.
	 * @param chunkManager Creates what decides about the biomes, called before the generator and like it only on the server.
	 * @return If it is used. Otherwise the reason is in the log, and the terrain stays as it was.
	 */
	public static boolean registerGenerator(String owner, Function<World, ChunkProviderHell> generator, Function<World, WorldChunkManager> chunkManager) {
		return DimensionProviderEFRNether.registerGenerator(owner, generator, chunkManager);
	}

	/**
	 * @return If a generator is registered. Clients of a server don't know what the server has, so ask the biome there instead.
	 */
	public static boolean hasGenerator() {
		return DimensionProviderEFRNether.hasGenerator();
	}

	/**
	 * @return If the terrain of this world comes from the registered generator. Always false for the worlds of clients.
	 */
	public static boolean isGenerated(World world) {
		return DimensionProviderEFRNether.isGenerated(world);
	}

	/**
	 * Works from the init phase on. The IDs can be changed in the config, so use the biomeID of the result.
	 *
	 * @param name One of the constants of this class
	 * @return null if the biome is disabled, its blocks are, or Netherlicious is installed. Never null for the Nether wastes, which are the vanilla biome.
	 */
	public static BiomeGenBase getBiome(String name) {
		return switch (name) {
			case NETHER_WASTES -> BiomeGenBase.hell;
			case CRIMSON_FOREST -> NetherBiomeManager.crimsonForest;
			case WARPED_FOREST -> NetherBiomeManager.warpedForest;
			case SOUL_SAND_VALLEY -> NetherBiomeManager.soulSandValley;
			case BASALT_DELTAS -> NetherBiomeManager.basaltDeltas;
			default -> throw new IllegalArgumentException("Unknown Nether biome: " + name);
		};
	}

	/**
	 * Puts the striders on the lava of a new chunk. Has to be called once for each chunk, when it has all of its blocks. Loads no other chunks.
	 *
	 * @param rand The one of the chunk
	 * @return How many striders there are now, without the babies on their backs
	 * @since 2
	 */
	public static int spawnInNewChunk(WorldServer world, int chunkX, int chunkZ, Random rand) {
		return LavaSpawner.spawnInNewChunk(world, chunkX, chunkZ, rand);
	}
}
