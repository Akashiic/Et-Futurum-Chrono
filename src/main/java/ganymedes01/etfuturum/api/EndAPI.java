package ganymedes01.etfuturum.api;

import ganymedes01.etfuturum.world.end.biome.EndBiomeManager;
import ganymedes01.etfuturum.world.end.dimension.DimensionProviderEFREnd;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.chunk.IChunkProvider;

import java.util.function.Function;

/**
 * For mods that generate the terrain of the End. This mod has the provider of the dimension and the biomes, because clients need them too, so the
 * other mod can be on the server only. Can be used by reflection, nothing here will be renamed.
 */
public final class EndAPI {

	/**
	 * Goes up when something is added.
	 */
	public static final int VERSION = 1;

	public static final String THE_END = EndBiomeManager.THE_END;
	public static final String SMALL_END_ISLANDS = "small_end_islands";
	public static final String END_MIDLANDS = "end_midlands";
	public static final String END_HIGHLANDS = "end_highlands";
	public static final String END_BARRENS = "end_barrens";

	private EndAPI() {
	}

	/**
	 * Has to be called in the init or postInit phase, by a mod that loads after this one. Only one mod can do it.
	 *
	 * @param owner        The mod ID, for the log
	 * @param generator    Creates the generator, called once each time that the End is loaded on the server. It replaces the whole terrain and its
	 *                     decoration. The world still has the one of this mod as its generator, which passes everything on, because other mods look
	 *                     for that class. Use {@link #getGenerator} to get the one that was created.
	 * @param chunkManager Creates what decides about the biomes, called before the generator and like it only on the server. In the middle of a
	 *                     chunk it has to give the biome that newer versions give to the whole chunk, other mods find highlands that way.
	 * @return If it is used. Otherwise the reason is in the log, and the terrain stays as it was.
	 */
	public static boolean registerGenerator(String owner, Function<World, IChunkProvider> generator, Function<World, WorldChunkManager> chunkManager) {
		return DimensionProviderEFREnd.registerGenerator(owner, generator, chunkManager);
	}

	/**
	 * @return If a generator is registered. Clients of a server don't know what the server has, so ask the biome there instead.
	 */
	public static boolean hasGenerator() {
		return DimensionProviderEFREnd.hasGenerator();
	}

	/**
	 * @return If the terrain of this world comes from the registered generator. Always false for the worlds of clients.
	 */
	public static boolean isGenerated(World world) {
		return DimensionProviderEFREnd.isGenerated(world);
	}

	/**
	 * @return What the registered function created for this world, null if it has another generator
	 */
	public static IChunkProvider getGenerator(World world) {
		return DimensionProviderEFREnd.getGenerator(world);
	}

	/**
	 * Works from the init phase on. The IDs can be changed in the config, so use the biomeID of the result.
	 *
	 * @param name One of the constants of this class
	 * @return null if the biome is disabled or its ID is taken. Never null for the main island, which has the vanilla biome.
	 * @throws IllegalArgumentException if the End has no such biome
	 */
	public static BiomeGenBase getBiome(String name) {
		return EndBiomeManager.get(name);
	}
}
