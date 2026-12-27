package ganymedes01.etfuturum.world.end.biome;

import ganymedes01.etfuturum.configuration.configs.ConfigExperiments;
import ganymedes01.etfuturum.configuration.configs.ConfigWorld;
import ganymedes01.etfuturum.core.utils.Logger;
import net.minecraft.world.biome.BiomeGenBase;
import org.apache.commons.lang3.text.WordUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The biomes of the End in 26.4.1. Those that 1.7.10 doesn't have are registered here, but nothing in this mod generates them.
 */
public final class EndBiomeManager {

	public static final String THE_END = "the_end";

	private static final Map<String, EndBiome> BIOMES = new LinkedHashMap<>();

	private EndBiomeManager() {
	}

	/**
	 * They are registered even if nothing generates them, because the generator can be from another mod that is only on the server.
	 */
	public static void init() {
		if (!ConfigExperiments.endDimensionProvider) {
			return;
		}
		for (String name : NewEndBiomes.NAMES) {
			EndBiome biome = register(name);
			if (biome != null) {
				BIOMES.put(name, biome);
			}
		}
	}

	/**
	 * @return null if it is disabled or can't have the ID
	 */
	private static EndBiome register(String name) {
		int id = ConfigWorld.newEndBiomeIDs.get(name);
		if (id == -1) {
			return null;
		}
		String displayName = WordUtils.capitalize(name.replace('_', ' '));
		BiomeGenBase[] biomes = BiomeGenBase.getBiomeGenArray();
		if (id >= biomes.length) {
			int smallID = NewEndBiomes.FIRST_SMALL_ID + NewEndBiomes.NAMES.indexOf(name);
			Logger.info("The ID " + id + " of the biome " + displayName + " is too high without EndlessIDs, using " + smallID);
			id = smallID;
		}
		if (biomes[id] != null) {
			logTaken(displayName, id, biomes[id]);
			return null;
		}
		EndBiome biome = new EndBiome(id, name);
		biome.setBiomeName(displayName);
		return biome;
	}

	private static void logTaken(String displayName, int id, BiomeGenBase owner) {
		Logger.error("The biome " + displayName + " is disabled, because its ID " + id + " belongs to " + (owner == null ? "nothing" : owner.biomeName)
				+ ". Change it in world.cfg, for all players and the server.");
	}

	/**
	 * Vanilla lets later biomes take the ID of earlier ones without a word.
	 */
	public static void checkIDs() {
		BiomeGenBase[] biomes = BiomeGenBase.getBiomeGenArray();
		BIOMES.values().removeIf(biome -> {
			if (biomes[biome.biomeID] == biome) {
				return false;
			}
			logTaken(biome.biomeName, biome.biomeID, biomes[biome.biomeID]);
			return true;
		});
	}

	/**
	 * By then all mods have added their mobs.
	 */
	public static void serverAboutToStart() {
		BIOMES.values().forEach(biome -> biome.copySpawns(BiomeGenBase.sky));
	}

	/**
	 * @return null if it is not registered
	 */
	public static BiomeGenBase get(String name) {
		if (THE_END.equals(name)) {
			return BiomeGenBase.sky;
		}
		if (!NewEndBiomes.NAMES.contains(name)) {
			throw new IllegalArgumentException("Unknown biome of the End: " + name);
		}
		return BIOMES.get(name);
	}

	public static List<String> getMissing() {
		List<String> missing = new ArrayList<>(NewEndBiomes.NAMES);
		missing.removeAll(BIOMES.keySet());
		return missing;
	}
}
