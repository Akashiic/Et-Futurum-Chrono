package ganymedes01.etfuturum.world.nether.spawn;

import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.configuration.configs.ConfigExperiments;
import ganymedes01.etfuturum.core.utils.Logger;
import ganymedes01.etfuturum.entities.EntityHoglin;
import ganymedes01.etfuturum.entities.EntityPiglin;
import ganymedes01.etfuturum.entities.EntityStrider;
import ganymedes01.etfuturum.world.nether.biome.utils.NetherBiomeManager;
import ganymedes01.etfuturum.world.nether.dimension.DimensionProviderEFRNether;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.monster.EntityMagmaCube;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenBase.SpawnListEntry;
import net.minecraftforge.common.BiomeDictionary;

import java.util.Arrays;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * What spawns in the five biomes of the Nether, as in 26.4.1. If a mob gets another class, it has to be changed here. The list of fortresses is from
 * the generator.
 */
public final class NetherSpawnLists {

	private static final EnumCreatureType[] TYPES = {EnumCreatureType.monster, EnumCreatureType.creature};
	/** The mobs of these lists. Everything else is from other mods. */
	private static final List<Class<? extends EntityLiving>> OWN = Arrays.asList(EntityGhast.class, EntityPigZombie.class, EntityMagmaCube.class,
			EntityEnderman.class, EntitySkeleton.class, EntityHoglin.class, EntityPiglin.class, EntityStrider.class);
	/** The weights are integers, so this leaves room for the ones of other mods. Doesn't change how common the mobs are among themselves. */
	private static final int SCALE = 100;

	private static boolean mergedOtherMods;

	private NetherSpawnLists() {
	}

	/**
	 * For the init phase.
	 */
	public static void register() {
		fill();

		//The ones of other mods
		BiomeGenBase[] others = Arrays.stream(BiomeDictionary.getBiomesForType(BiomeDictionary.Type.NETHER)).filter(biome -> getBiomes().noneMatch(own -> own == biome))
				.toArray(BiomeGenBase[]::new);
		for (BiomeGenBase biome : others) {
			addStriders(biome);
			if (isOtherCrimsonForest(biome)) {
				addHoglinsAndPiglins(biome);
			}
		}
	}

	/**
	 * Hoglins need another place if there are no crimson forests, which is only known once every mod had the chance to register a generator.
	 */
	public static void loadComplete() {
		if (ConfigEntities.enableHoglins && !isGenerated()
				&& Arrays.stream(BiomeDictionary.getBiomesForType(BiomeDictionary.Type.NETHER)).noneMatch(NetherSpawnLists::isOtherCrimsonForest)) {
			set(BiomeGenBase.hell, EnumCreatureType.monster, EntityHoglin.class, ConfigEntities.hoglinWastesSpawnWeight, 1, 2);
		}
	}

	/**
	 * After all mods have changed the lists.
	 */
	public static void serverStarted() {
		if (!mergedOtherMods && isGenerated()) {
			mergedOtherMods = true;
			mergeOtherMods();
		}
		NetherSpawnCosts.INSTANCE.setMobs();
	}

	/**
	 * @return If the biomes are in the world. The generator of this mod has them as well.
	 */
	private static boolean isGenerated() {
		return DimensionProviderEFRNether.isEnabled() && (DimensionProviderEFRNether.hasGenerator() || ConfigExperiments.netherDimensionProvider);
	}

	private static Stream<BiomeGenBase> getBiomes() {
		return Stream.of(BiomeGenBase.hell, NetherBiomeManager.crimsonForest, NetherBiomeManager.warpedForest, NetherBiomeManager.soulSandValley, NetherBiomeManager.basaltDeltas)
				.filter(Objects::nonNull);
	}

	private static boolean isOtherCrimsonForest(BiomeGenBase biome) {
		return biome != NetherBiomeManager.crimsonForest && biome.biomeName != null && biome.biomeName.toLowerCase(Locale.ENGLISH).contains("crimson forest");
	}

	private static void fill() {
		BiomeGenBase biome = BiomeGenBase.hell;
		set(biome, EnumCreatureType.monster, EntityGhast.class, 50, 4, 4);
		set(biome, EnumCreatureType.monster, EntityPigZombie.class, 100, 4, 4);
		set(biome, EnumCreatureType.monster, EntityMagmaCube.class, 2, 4, 4);
		if (ConfigEntities.enableNetherEndermen) {
			set(biome, EnumCreatureType.monster, EntityEnderman.class, 1, 4, 4);
		}
		if (ConfigEntities.enablePiglins) {
			set(biome, EnumCreatureType.monster, EntityPiglin.class, ConfigEntities.piglinWastesSpawnWeight, 4, 4);
		}

		biome = NetherBiomeManager.crimsonForest;
		if (biome != null) {
			set(biome, EnumCreatureType.monster, EntityPigZombie.class, 1, 2, 4);
			addHoglinsAndPiglins(biome);
		}

		biome = NetherBiomeManager.warpedForest;
		if (biome != null) {
			set(biome, EnumCreatureType.monster, EntityEnderman.class, 1, 4, 4);
		}

		biome = NetherBiomeManager.soulSandValley;
		if (biome != null) {
			set(biome, EnumCreatureType.monster, EntitySkeleton.class, 20, 5, 5);
			set(biome, EnumCreatureType.monster, EntityGhast.class, 50, 4, 4);
			set(biome, EnumCreatureType.monster, EntityEnderman.class, 1, 4, 4);
		}

		biome = NetherBiomeManager.basaltDeltas;
		if (biome != null) {
			set(biome, EnumCreatureType.monster, EntityGhast.class, 40, 1, 1);
			set(biome, EnumCreatureType.monster, EntityMagmaCube.class, 100, 2, 5);
		}

		getBiomes().forEach(NetherSpawnLists::addStriders);
	}

	private static void addHoglinsAndPiglins(BiomeGenBase biome) {
		if (ConfigEntities.enableHoglins) {
			set(biome, EnumCreatureType.monster, EntityHoglin.class, ConfigEntities.hoglinSpawnWeight, 3, 4);
		}
		if (ConfigEntities.enablePiglins) {
			set(biome, EnumCreatureType.monster, EntityPiglin.class, ConfigEntities.piglinSpawnWeight, 3, 4);
		}
	}

	private static void addStriders(BiomeGenBase biome) {
		if (ConfigEntities.enableStriders) {
			set(biome, EnumCreatureType.creature, EntityStrider.class, ConfigEntities.striderSpawnWeight, 1, 2);
		}
	}

	/**
	 * Unlike the method of Forge, this doesn't leave the mob in the list twice.
	 */
	private static void set(BiomeGenBase biome, EnumCreatureType type, Class<? extends EntityLiving> mob, int weight, int min, int max) {
		List<SpawnListEntry> list = getList(biome, type);
		list.removeIf(entry -> entry.entityClass == mob);
		if (weight > 0) {
			list.add(new SpawnListEntry(mob, weight, min, max));
		}
	}

	@SuppressWarnings("unchecked")
	static List<SpawnListEntry> getList(BiomeGenBase biome, EnumCreatureType type) {
		return biome.getSpawnableList(type);
	}

	/**
	 * Mods that know nothing of the new biomes only add their mobs to the vanilla one, or to all of them with the same weights, which are far too high
	 * for the short lists of the forests. So the mobs of the vanilla biome go everywhere, and are as common in each biome as they are in that one.
	 */
	private static void mergeOtherMods() {
		Map<String, Integer> weights = getConfigWeights();
		Map<EnumCreatureType, Map<BiomeGenBase, Map<Class<?>, SpawnListEntry>>> others = new EnumMap<>(EnumCreatureType.class);
		for (EnumCreatureType type : TYPES) {
			Map<Class<?>, SpawnListEntry> everywhere = getOtherMods(BiomeGenBase.hell, type, weights);
			Map<BiomeGenBase, Map<Class<?>, SpawnListEntry>> othersOfType = new LinkedHashMap<>();
			getBiomes().forEach(biome -> {
				Map<Class<?>, SpawnListEntry> mobs = getOtherMods(biome, type, weights);
				mobs.putAll(everywhere);
				othersOfType.put(biome, mobs);
			});
			others.put(type, othersOfType);
			getBiomes().forEach(biome -> getList(biome, type).clear());
		}

		fill();
		others.forEach((type, othersOfType) -> {
			int reference = getWeight(getList(BiomeGenBase.hell, type));
			othersOfType.forEach((biome, mobs) -> {
				addOtherMods(getList(biome, type), mobs.values(), reference);
				Logger.info("Spawns of " + type + " in " + biome.biomeName + ": " + describe(getList(biome, type)));
			});
		});
	}

	/**
	 * @param reference The weight of the own mobs of the vanilla biome, for which the other mods have chosen their weights
	 */
	private static void addOtherMods(List<SpawnListEntry> list, Collection<SpawnListEntry> mobs, int reference) {
		int own = getWeight(list);
		int other = getWeight(mobs);
		list.forEach(entry -> entry.itemWeight *= SCALE);
		double share = Math.min(ConfigEntities.maxModdedNetherSpawns / 100D, (double) other / Math.max(1, other + reference));
		if (share <= 0) {
			return;
		}
		//So that they have this share of the whole list. If there is nothing else in it, or no limit, only their own weights matter.
		double factor = own == 0 ? SCALE : share / (1 - share) * own * SCALE / other;
		mobs.forEach(entry -> list.add(new SpawnListEntry(entry.entityClass, Math.max(1, (int) Math.round(entry.itemWeight * factor)), entry.minGroupCount, entry.maxGroupCount)));
	}

	/**
	 * @return The mobs that are not from this mod or from vanilla, each once
	 */
	private static Map<Class<?>, SpawnListEntry> getOtherMods(BiomeGenBase biome, EnumCreatureType type, Map<String, Integer> weights) {
		Map<Class<?>, SpawnListEntry> mobs = new LinkedHashMap<>();
		for (SpawnListEntry entry : getList(biome, type)) {
			if (OWN.contains(entry.entityClass)) {
				continue;
			}
			String name = (String) EntityList.classToStringMapping.get(entry.entityClass);
			int weight = weights.getOrDefault(name, weights.getOrDefault(entry.entityClass.getName(), entry.itemWeight));
			SpawnListEntry previous = mobs.get(entry.entityClass);
			if (weight > 0 && (previous == null || previous.itemWeight < weight)) {
				mobs.put(entry.entityClass, new SpawnListEntry(entry.entityClass, weight, entry.minGroupCount, entry.maxGroupCount));
			}
		}
		return mobs;
	}

	private static Map<String, Integer> getConfigWeights() {
		Map<String, Integer> weights = new HashMap<>();
		for (String line : ConfigEntities.moddedNetherSpawnWeights) {
			int separator = line.lastIndexOf('=');
			try {
				weights.put(line.substring(0, separator).trim(), Integer.parseInt(line.substring(separator + 1).trim()));
			} catch (IndexOutOfBoundsException | NumberFormatException e) {
				Logger.error("Invalid entry in moddedNetherSpawnWeights: " + line);
			}
		}
		return weights;
	}

	private static int getWeight(Collection<SpawnListEntry> list) {
		return list.stream().mapToInt(entry -> entry.itemWeight).sum();
	}

	private static String describe(List<SpawnListEntry> list) {
		StringBuilder text = new StringBuilder();
		double sum = getWeight(list);
		for (SpawnListEntry entry : list) {
			text.append(text.length() == 0 ? "" : ", ").append(entry.entityClass.getSimpleName()).append(String.format(Locale.ENGLISH, " %.1f%%", entry.itemWeight / sum * 100));
		}
		return text.toString();
	}
}
