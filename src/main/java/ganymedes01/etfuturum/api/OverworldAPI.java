package ganymedes01.etfuturum.api;

import ganymedes01.etfuturum.world.overworld.biome.OverworldBiome;
import ganymedes01.etfuturum.world.overworld.biome.OverworldBiomeManager;
import net.minecraft.world.biome.BiomeGenBase;

import java.util.List;

/**
 * For mods that generate the terrain of the Overworld. This mod has the biomes, because clients need them too, so the other mod can be on the server
 * only. Nothing here generates them, and their decorate method does nothing. Can be used by reflection, nothing here will be renamed.
 */
public final class OverworldAPI {

	/**
	 * Goes up when something is added.
	 */
	public static final int VERSION = 1;

	private OverworldAPI() {
	}

	/**
	 * Works from the init phase on, but only when all mods are loaded it is known if one of them has taken an ID. The IDs can be changed in the
	 * config, so use the biomeID of the result.
	 *
	 * @param name What the biome is called in 26.4.1, without a namespace, for example {@code cherry_grove} or {@code windswept_hills}
	 * @return The biome of vanilla if 1.7.10 already has it under another name. null if the biome is disabled, its ID is taken, or it is one of those
	 * that are only in caves, which don't exist here because a column has one biome.
	 * @throws IllegalArgumentException if the Overworld has no such biome
	 */
	public static BiomeGenBase getBiome(String name) {
		return OverworldBiomeManager.get(name);
	}

	/**
	 * @return What the biome is called in 26.4.1, or null if it is from another mod or only exists in 1.7.10
	 */
	public static String getName(BiomeGenBase biome) {
		return OverworldBiomeManager.getName(biome);
	}

	/**
	 * @return If the biome is one of those that this mod adds
	 */
	public static boolean isNew(BiomeGenBase biome) {
		return biome instanceof OverworldBiome;
	}

	/**
	 * @return The names of the new biomes that are not in the game. The reasons are in the log.
	 */
	public static List<String> getMissing() {
		return OverworldBiomeManager.getMissing();
	}
}
