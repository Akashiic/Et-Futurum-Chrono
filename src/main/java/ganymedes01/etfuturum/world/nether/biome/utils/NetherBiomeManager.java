package ganymedes01.etfuturum.world.nether.biome.utils;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.compat.ModsList;
import ganymedes01.etfuturum.configuration.configs.ConfigExperiments;
import ganymedes01.etfuturum.configuration.configs.ConfigWorld;
import ganymedes01.etfuturum.core.utils.Logger;
import ganymedes01.etfuturum.world.nether.biome.BiomeBasaltDeltas;
import ganymedes01.etfuturum.world.nether.biome.BiomeCrimsonForest;
import ganymedes01.etfuturum.world.nether.biome.BiomeSoulSandValley;
import ganymedes01.etfuturum.world.nether.biome.BiomeWarpedForest;
import net.minecraft.init.Blocks;
import net.minecraft.world.biome.BiomeGenBase;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

public class NetherBiomeManager {

	public static boolean netherliciousCompat;

	public static BiomeGenBase crimsonForest;
	public static BiomeGenBase warpedForest;
	public static BiomeGenBase soulSandValley;
	public static BiomeGenBase basaltDeltas;

	/**
	 * The biomes are registered even if nothing generates them, because the generator can be from another mod that is only on the server.
	 */
	public static void init() {
		if (!ConfigWorld.enableNewNether || (ModsList.NETHERLICIOUS.isLoaded() && !ConfigExperiments.netherDimensionProvider)) {
			return; //Netherlicious has these biomes too, with the same IDs
		}
		if (ConfigExperiments.enableCrimsonBlocks) {
			crimsonForest = register("Crimson Forest", ConfigWorld.crimsonForestID, 200, BiomeCrimsonForest::new);
		}
		if (ConfigExperiments.enableWarpedBlocks) {
			warpedForest = register("Warped Forest", ConfigWorld.warpedForestID, 201, BiomeWarpedForest::new);
		}
		soulSandValley = register("Soul Sand Valley", ConfigWorld.soulSandValleyID, 202, BiomeSoulSandValley::new);
		if (ModBlocks.BASALT.isEnabled() && ModBlocks.BLACKSTONE.isEnabled()) {
			basaltDeltas = register("Basalt Deltas", ConfigWorld.basaltDeltasID, 203, BiomeBasaltDeltas::new);
		}

		BiomeGenBase.hell.topBlock = Blocks.netherrack;
		BiomeGenBase.hell.fillerBlock = Blocks.netherrack;
//		BiomeGenBase.hell.biomeName = "Nether Wastes"; //Breaks some mods that stupidly check for the biome name "hell" instead of the fucking ID or tags...
		BiomeGenBase.hell.field_76754_C = 0; // fillerBlockMetadata
		//Sets filler block meta to 0. Vanilla sets it to a ridiculous value for some reason.
		//This value seems to be unused in vanilla as well.
	}

	/**
	 * @param smallID Used if there is no mod that allows IDs above 255
	 */
	private static BiomeGenBase register(String name, int id, int smallID, IntFunction<BiomeGenBase> constructor) {
		if (id == -1) {
			return null;
		}
		BiomeGenBase[] biomes = BiomeGenBase.getBiomeGenArray();
		if (id >= biomes.length) {
			Logger.info("The ID " + id + " of the biome " + name + " is too high without EndlessIDs, using " + smallID);
			id = smallID;
		}
		if (biomes[id] != null) {
			Logger.error("The biome " + name + " is disabled, because its ID " + id + " belongs to " + biomes[id].biomeName + ". Change it in world.cfg, for all players and the server.");
			return null;
		}
		return constructor.apply(id).setBiomeName(name);
	}

	/**
	 * Vanilla lets later biomes take the ID of earlier ones without a word.
	 */
	public static void checkIDs() {
		crimsonForest = check(crimsonForest);
		warpedForest = check(warpedForest);
		soulSandValley = check(soulSandValley);
		basaltDeltas = check(basaltDeltas);
	}

	private static BiomeGenBase check(BiomeGenBase biome) {
		if (biome == null) {
			return null;
		}
		BiomeGenBase current = BiomeGenBase.getBiomeGenArray()[biome.biomeID];
		if (current == biome) {
			return biome;
		}
		Logger.error("The biome " + biome.biomeName + " is disabled, because its ID " + biome.biomeID + " was taken by " + (current == null ? "nothing" : current.biomeName)
				+ ". Change it in world.cfg, for all players and the server.");
		return null;
	}

	/**
	 * @return The names of the biomes that could not be registered
	 */
	public static List<String> getMissing() {
		List<String> missing = new ArrayList<>();
		if (crimsonForest == null) missing.add("Crimson Forest");
		if (warpedForest == null) missing.add("Warped Forest");
		if (soulSandValley == null) missing.add("Soul Sand Valley");
		if (basaltDeltas == null) missing.add("Basalt Deltas");
		return missing;
	}

	public static int provideCrimsonForestID() {
		return crimsonForest != null ? crimsonForest.biomeID : -1;
	}

	public static int provideWarpedForestID() {
		return warpedForest != null ? warpedForest.biomeID : -1;
	}

	public static int provideSoulSandValleyID() {
		return soulSandValley != null ? soulSandValley.biomeID : -1;
	}

	public static int provideBasaltDeltasID() {
		return basaltDeltas != null ? basaltDeltas.biomeID : -1;
	}

	public static int provideCrimsonForestWeight() {
		return crimsonForest != null ? ConfigWorld.crimsonForestWeight : -1;
	}

	public static int provideWarpedForestWeight() {
		return warpedForest != null ? ConfigWorld.warpedForestWeight : -1;
	}

	public static int provideSoulSandValleyWeight() {
		return soulSandValley != null ? ConfigWorld.soulSandValleyWeight : -1;
	}

	public static int provideBasaltDeltasWeight() {
		return basaltDeltas != null ? ConfigWorld.basaltDeltasWeight : -1;
	}
}