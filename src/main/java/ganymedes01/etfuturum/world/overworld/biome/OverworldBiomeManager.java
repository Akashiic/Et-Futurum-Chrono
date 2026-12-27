package ganymedes01.etfuturum.world.overworld.biome;

import com.google.common.collect.ImmutableList;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.configuration.configs.ConfigWorld;
import ganymedes01.etfuturum.core.utils.Logger;
import ganymedes01.etfuturum.world.overworld.biome.OverworldBiome.Climate;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The biomes that cover the surface in 26.4.1. Those that 1.7.10 doesn't have are registered here, but nothing in this mod generates them.
 */
public final class OverworldBiomeManager {

	private static final int MUTATED = 128;
	/**
	 * They are under others, and a column of 1.7.10 only has one biome.
	 */
	private static final List<String> CAVE_BIOMES = ImmutableList.of("deep_dark", "dripstone_caves", "lush_caves", "ice_caves", "sulfur_caves");
	private static final Map<String, Integer> OLD_IDS = new HashMap<>();

	private static final Map<String, OverworldBiome> BIOMES = new LinkedHashMap<>();
	private static volatile Map<BiomeGenBase, String> names;

	static {
		OLD_IDS.put("ocean", BiomeGenBase.ocean.biomeID);
		OLD_IDS.put("deep_ocean", BiomeGenBase.deepOcean.biomeID);
		OLD_IDS.put("frozen_ocean", BiomeGenBase.frozenOcean.biomeID);
		OLD_IDS.put("river", BiomeGenBase.river.biomeID);
		OLD_IDS.put("frozen_river", BiomeGenBase.frozenRiver.biomeID);
		OLD_IDS.put("beach", BiomeGenBase.beach.biomeID);
		OLD_IDS.put("snowy_beach", BiomeGenBase.coldBeach.biomeID);
		OLD_IDS.put("stony_shore", BiomeGenBase.stoneBeach.biomeID);
		OLD_IDS.put("mushroom_fields", BiomeGenBase.mushroomIsland.biomeID);
		OLD_IDS.put("plains", BiomeGenBase.plains.biomeID);
		OLD_IDS.put("sunflower_plains", BiomeGenBase.plains.biomeID + MUTATED);
		OLD_IDS.put("snowy_plains", BiomeGenBase.icePlains.biomeID);
		OLD_IDS.put("ice_spikes", BiomeGenBase.icePlains.biomeID + MUTATED);
		OLD_IDS.put("desert", BiomeGenBase.desert.biomeID);
		OLD_IDS.put("swamp", BiomeGenBase.swampland.biomeID);
		OLD_IDS.put("forest", BiomeGenBase.forest.biomeID);
		OLD_IDS.put("flower_forest", BiomeGenBase.forest.biomeID + MUTATED);
		OLD_IDS.put("birch_forest", BiomeGenBase.birchForest.biomeID);
		OLD_IDS.put("old_growth_birch_forest", BiomeGenBase.birchForest.biomeID + MUTATED);
		OLD_IDS.put("dark_forest", BiomeGenBase.roofedForest.biomeID);
		OLD_IDS.put("taiga", BiomeGenBase.taiga.biomeID);
		OLD_IDS.put("snowy_taiga", BiomeGenBase.coldTaiga.biomeID);
		OLD_IDS.put("old_growth_pine_taiga", BiomeGenBase.megaTaiga.biomeID);
		OLD_IDS.put("old_growth_spruce_taiga", BiomeGenBase.megaTaiga.biomeID + MUTATED);
		OLD_IDS.put("jungle", BiomeGenBase.jungle.biomeID);
		OLD_IDS.put("sparse_jungle", BiomeGenBase.jungleEdge.biomeID);
		OLD_IDS.put("savanna", BiomeGenBase.savanna.biomeID);
		OLD_IDS.put("savanna_plateau", BiomeGenBase.savannaPlateau.biomeID);
		OLD_IDS.put("windswept_savanna", BiomeGenBase.savanna.biomeID + MUTATED);
		OLD_IDS.put("windswept_hills", BiomeGenBase.extremeHills.biomeID);
		OLD_IDS.put("windswept_gravelly_hills", BiomeGenBase.extremeHills.biomeID + MUTATED);
		OLD_IDS.put("windswept_forest", BiomeGenBase.extremeHillsPlus.biomeID);
		OLD_IDS.put("badlands", BiomeGenBase.mesa.biomeID);
		OLD_IDS.put("eroded_badlands", BiomeGenBase.mesa.biomeID + MUTATED);
		OLD_IDS.put("wooded_badlands", BiomeGenBase.mesaPlateau_F.biomeID);
	}

	private OverworldBiomeManager() {
	}

	/**
	 * They are registered even if nothing generates them, because the generator can be from another mod that is only on the server.
	 */
	public static void init() {
		if (!ConfigWorld.enableNewOverworldBiomes) {
			return;
		}
		OverworldBiome biome = register("cherry_grove", "Cherry Grove", 0xFF91C8, Type.MOUNTAIN, Type.LUSH);
		if (biome != null) {
			biome.setClimate(0.5F, 0.8F).setLand(1, 0.2F).setSkyColor(0x7BA4FF).setPlantColors(0xB6DB61, 0xB6DB61);
			if (ModBlocks.PINK_PETALS.isEnabled()) {
				biome.setFlowers();
				for (int meta = 0; meta < 16; meta++) {
					biome.addFlower(ModBlocks.PINK_PETALS.get(), meta, 1);
				}
			}
		}

		biome = register("meadow", "Meadow", 0x60A445, Type.PLAINS, Type.MOUNTAIN, Type.LUSH);
		if (biome != null) {
			biome.setClimate(0.5F, 0.8F).setLand(1, 0.2F).setSkyColor(0x7BA4FF).setFlowers(Blocks.yellow_flower, Blocks.red_flower);
			biome.addFlower(Blocks.red_flower, 2, 1); //Allium
			biome.addFlower(Blocks.red_flower, 3, 1); //Azure bluet
			biome.addFlower(Blocks.red_flower, 8, 1); //Oxeye daisy
			if (ModBlocks.CORNFLOWER.isEnabled()) {
				biome.addFlower(ModBlocks.CORNFLOWER.get(), 0, 1);
			}
		}

		biome = register("grove", "Grove", 0x47726C, Type.COLD, Type.CONIFEROUS, Type.FOREST, Type.SNOWY);
		if (biome != null) {
			biome.setClimate(-0.2F, 0.8F).setSnowy().setLand(1, 0.5F).setGround(Blocks.snow, Blocks.dirt).setSkyColor(0x81A0FF).setRelative(BiomeGenBase.coldTaiga)
					.setAnimals(Climate.COLD, Climate.COLD);
		}

		biome = register("snowy_slopes", "Snowy Slopes", 0xC4C4C4, Type.COLD, Type.MOUNTAIN, Type.SNOWY);
		if (biome != null) {
			biome.setClimate(-0.3F, 0.9F).setSnowy().setLand(1.5F, 0.5F).setGround(Blocks.snow, Blocks.snow).setSkyColor(0x829FFF).setRelative(BiomeGenBase.iceMountains)
					.setAnimals(Climate.COLD, Climate.COLD);
		}

		biome = register("frozen_peaks", "Frozen Peaks", 0xB0B3CE, Type.COLD, Type.MOUNTAIN, Type.SNOWY);
		if (biome != null) {
			biome.setClimate(-0.7F, 0.9F).setSnowy().setLand(2, 0.5F).setGround(Blocks.snow, Blocks.packed_ice).setSkyColor(0x859DFF).setRelative(BiomeGenBase.iceMountains)
					.setAnimals(Climate.COLD, Climate.COLD);
		}

		biome = register("jagged_peaks", "Jagged Peaks", 0xDCDCC8, Type.COLD, Type.MOUNTAIN, Type.SNOWY);
		if (biome != null) {
			biome.setClimate(-0.7F, 0.9F).setSnowy().setLand(2, 1).setGround(Blocks.snow, Blocks.stone).setSkyColor(0x859DFF).setRelative(BiomeGenBase.iceMountains)
					.setAnimals(Climate.COLD, Climate.COLD);
		}

		biome = register("stony_peaks", "Stony Peaks", 0x7B8F74, Type.HOT, Type.MOUNTAIN);
		if (biome != null) {
			biome.setClimate(1, 0.3F).setLand(2, 0.5F).setGround(Blocks.stone, Blocks.stone).setSkyColor(0x76A8FF).setRelative(BiomeGenBase.extremeHills)
					.setAnimals(Climate.COLD, Climate.TEMPERATE);
		}

		biome = register("pale_garden", "Pale Garden", 0x696D95, Type.DENSE, Type.FOREST, Type.SPOOKY);
		if (biome != null) {
			biome.setClimate(0.7F, 0.8F).setSkyColor(0xB9B9B9).setFogColor(0x817770).setPlantColors(0x778272, 0x878D76).setDryFoliageColor(0xA0A69C)
					.setRelative(BiomeGenBase.roofedForest);
			if (ModBlocks.CLOSED_EYEBLOSSOM.isEnabled()) {
				biome.setFlowers(ModBlocks.CLOSED_EYEBLOSSOM.get());
			}
		}

		biome = register("mangrove_swamp", "Mangrove Swamp", 0x2CCC8E, Type.DENSE, Type.HOT, Type.SWAMP, Type.WET);
		if (biome != null) {
			biome.setClimate(0.8F, 0.9F).setLand(-0.2F, 0.1F).setSkyColor(0x78A7FF).setSwampGrass(0x8DB127).setDryFoliageColor(0x7B5334).setRelative(BiomeGenBase.swampland)
					.setAnimals(Climate.WARM, Climate.WARM);
			if (ModBlocks.MUD.isEnabled()) {
				biome.setGround(ModBlocks.MUD.get(), ModBlocks.MUD.get());
			}
		}

		biome = register("bamboo_jungle", "Bamboo Jungle", 0x849500, Type.DENSE, Type.HOT, Type.JUNGLE, Type.WET);
		if (biome != null) {
			biome.setClimate(0.95F, 0.9F).setSkyColor(0x77A8FF).setRelative(BiomeGenBase.jungle).setAnimals(Climate.WARM, Climate.WARM);
		}

		biome = register("dappled_forest", "Dappled Forest", 0xDF6827, Type.FOREST);
		if (biome != null) {
			biome.setClimate(0.6F, 0.6F).setSkyColor(0x7CA3FF).setFogColor(0xCCD8E2).setPlantColors(0xDF6827, 0xE68E30).setDryFoliageColor(0x8C3A04)
					.setRelative(BiomeGenBase.forest).setAnimals(Climate.COLD, Climate.TEMPERATE);
		}

		registerOcean("warm_ocean", "Warm Ocean", 0x0000AC, false, Blocks.sand, Climate.WARM, Climate.WARM, Type.OCEAN, Type.HOT);
		registerOcean("lukewarm_ocean", "Lukewarm Ocean", 0x000090, false, Blocks.sand, Climate.WARM, Climate.TEMPERATE, Type.OCEAN);
		registerOcean("cold_ocean", "Cold Ocean", 0x202070, false, Blocks.gravel, Climate.COLD, Climate.TEMPERATE, Type.OCEAN, Type.COLD);
		registerOcean("deep_lukewarm_ocean", "Deep Lukewarm Ocean", 0x000040, true, Blocks.sand, Climate.WARM, Climate.TEMPERATE, Type.OCEAN);
		registerOcean("deep_cold_ocean", "Deep Cold Ocean", 0x202038, true, Blocks.gravel, Climate.COLD, Climate.TEMPERATE, Type.OCEAN, Type.COLD);
		biome = registerOcean("deep_frozen_ocean", "Deep Frozen Ocean", 0x404090, true, Blocks.gravel, Climate.COLD, Climate.COLD, Type.OCEAN, Type.COLD, Type.SNOWY);
		if (biome != null) {
			//It rains there, only the ice of other biomes and icebergs are cold enough to stay
			biome.setIcePatches().setRelative(BiomeGenBase.frozenOcean);
		}
	}

	private static OverworldBiome registerOcean(String name, String displayName, int color, boolean deep, Block ground, Climate animals, Climate frogs, Type... types) {
		OverworldBiome biome = register(name, displayName, color, types);
		if (biome != null) {
			biome.setClimate(0.5F, 0.5F).setOcean(deep).setGround(ground, ground).setSkyColor(0x7BA4FF).setAnimals(animals, frogs)
					.setRelative(deep ? BiomeGenBase.deepOcean : BiomeGenBase.ocean);
		}
		return biome;
	}

	/**
	 * @return null if it is disabled or can't have the ID
	 */
	private static OverworldBiome register(String name, String displayName, int color, Type... types) {
		int id = ConfigWorld.newOverworldBiomeIDs.get(name);
		if (id == -1) {
			return null;
		}
		BiomeGenBase[] biomes = BiomeGenBase.getBiomeGenArray();
		if (id >= biomes.length) {
			int smallID = NewOverworldBiomes.FIRST_SMALL_ID + NewOverworldBiomes.NAMES.indexOf(name);
			Logger.info("The ID " + id + " of the biome " + displayName + " is too high without EndlessIDs, using " + smallID);
			id = smallID;
		}
		if (biomes[id] != null) {
			logTaken(displayName, id, biomes[id]);
			return null;
		}
		OverworldBiome biome = new OverworldBiome(id, name);
		biome.setBiomeName(displayName).setColor(color);
		BiomeDictionary.registerBiomeType(biome, types);
		BIOMES.put(name, biome);
		return biome;
	}

	private static void logTaken(String displayName, int id, BiomeGenBase owner) {
		Logger.error("The biome " + displayName + " is disabled, because its ID " + id + " belongs to " + (owner == null ? "nothing" : owner.biomeName)
				+ ". Change it in world.cfg, for all players and the server.");
	}

	/**
	 * Vanilla lets later biomes take the ID of earlier ones without a word.
	 */
	public static void loadComplete() {
		BiomeGenBase[] biomes = BiomeGenBase.getBiomeGenArray();
		BIOMES.values().removeIf(biome -> {
			if (biomes[biome.biomeID] == biome) {
				return false;
			}
			logTaken(biome.biomeName, biome.biomeID, biomes[biome.biomeID]);
			return true;
		});
		names = createNames();
	}

	/**
	 * @return The new ones that are registered
	 */
	public static Collection<OverworldBiome> getNewBiomes() {
		return Collections.unmodifiableCollection(BIOMES.values());
	}

	/**
	 * @return null if it is not registered
	 */
	public static OverworldBiome getNew(String name) {
		return BIOMES.get(name);
	}

	/**
	 * @return null if there is no such biome in the game
	 */
	public static BiomeGenBase get(String name) {
		Integer oldID = OLD_IDS.get(name);
		if (oldID != null) {
			return BiomeGenBase.getBiomeGenArray()[oldID]; //Other mods may have replaced it
		}
		if (!NewOverworldBiomes.NAMES.contains(name) && !CAVE_BIOMES.contains(name)) {
			throw new IllegalArgumentException("Unknown biome of the Overworld: " + name);
		}
		return BIOMES.get(name);
	}

	/**
	 * @return null if newer versions don't have it
	 */
	public static String getName(BiomeGenBase biome) {
		if (biome instanceof OverworldBiome own) {
			return own.name;
		}
		Map<BiomeGenBase, String> currentNames = names;
		return (currentNames == null ? createNames() : currentNames).get(biome);
	}

	private static Map<BiomeGenBase, String> createNames() {
		Map<BiomeGenBase, String> created = new IdentityHashMap<>();
		OLD_IDS.keySet().forEach(name -> created.put(get(name), name));
		created.remove(null);
		return created;
	}

	public static List<String> getMissing() {
		List<String> missing = new ArrayList<>(NewOverworldBiomes.NAMES);
		missing.removeAll(BIOMES.keySet());
		return missing;
	}
}
