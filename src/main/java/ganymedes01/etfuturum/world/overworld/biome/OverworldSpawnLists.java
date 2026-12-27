package ganymedes01.etfuturum.world.overworld.biome;

import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.entities.EntityBogged;
import ganymedes01.etfuturum.entities.EntityCod;
import ganymedes01.etfuturum.entities.EntityFox;
import ganymedes01.etfuturum.entities.EntityFrog;
import ganymedes01.etfuturum.entities.EntityFrostbite;
import ganymedes01.etfuturum.entities.EntityGoat;
import ganymedes01.etfuturum.entities.EntityPanda;
import ganymedes01.etfuturum.entities.EntityParrot;
import ganymedes01.etfuturum.entities.EntityPolarBear;
import ganymedes01.etfuturum.entities.EntityPufferfish;
import ganymedes01.etfuturum.entities.EntityRabbit;
import ganymedes01.etfuturum.entities.EntitySalmon;
import ganymedes01.etfuturum.entities.EntityStray;
import ganymedes01.etfuturum.entities.EntityTropicalFish;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityBat;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenBase.SpawnListEntry;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What spawns in the new biomes of the Overworld, as in 26.4.1. What has a spawner of its own, like glow squids, dolphins and drowned, goes by the
 * types of the biomes instead.
 */
public final class OverworldSpawnLists {

	private static final EnumCreatureType[] TYPES = {EnumCreatureType.monster, EnumCreatureType.creature, EnumCreatureType.waterCreature, EnumCreatureType.ambient};
	/**
	 * The weights are integers, so this leaves room for the ones of other mods.
	 */
	private static final int SCALE = 100;
	private static final int SKELETON_WEIGHT = 100;
	/**
	 * All water creatures of vanilla have it in 1.7.10. Newer versions have lower ones in some oceans, but squids are alone in the list here.
	 */
	private static final int SQUID_WEIGHT = 10;

	private static boolean done;

	private OverworldSpawnLists() {
	}

	/**
	 * After all mods have changed the lists, and before the first world creates chunks. Until then the biomes have the default list of vanilla, because
	 * some mods look there for the mobs that theirs go together with.
	 */
	public static void serverAboutToStart() {
		if (done) {
			return;
		}
		done = true;
		for (OverworldBiome biome : OverworldBiomeManager.getNewBiomes()) {
			for (EnumCreatureType type : TYPES) {
				Map<Class<?>, SpawnListEntry> others = new LinkedHashMap<>();
				addOthers(others, getList(biome, type));
				addOthers(others, getList(biome.getRelative(), type));
				getList(biome, type).clear();
				if (type == EnumCreatureType.monster) {
					addMonsters(biome);
				} else if (type == EnumCreatureType.creature) {
					addCreatures(biome);
				} else if (type == EnumCreatureType.waterCreature) {
					addWaterCreatures(biome);
				} else {
					add(biome, type, EntityBat.class, 10, 8, 8);
				}
				merge(getList(biome, type), others.values(), getOwnWeight(getList(biome.getRelative(), type)));
			}
		}
	}

	private static void addMonsters(OverworldBiome biome) {
		int skeletons = SKELETON_WEIGHT;
		switch (biome.name) {
			case "snowy_slopes", "jagged_peaks" -> addFrozenMonsters(biome, 10);
			case "frozen_peaks", "deep_frozen_ocean" -> addFrozenMonsters(biome, 25);
			case "bamboo_jungle" -> add(biome, EnumCreatureType.monster, EntityOcelot.class, 2, 1, 1);
			case "mangrove_swamp" -> {
				add(biome, EnumCreatureType.monster, EntitySlime.class, 1, 1, 1);
				if (ConfigEntities.enableBogged) {
					add(biome, EnumCreatureType.monster, EntityBogged.class, 30, 4, 4);
					skeletons = 70;
				}
			}
		}
		add(biome, EnumCreatureType.monster, EntitySpider.class, 100, 4, 4);
		//One of 20 is a villager, which zombies decide by themselves
		add(biome, EnumCreatureType.monster, EntityZombie.class, 100, 4, 4);
		add(biome, EnumCreatureType.monster, EntitySkeleton.class, skeletons, 4, 4);
		add(biome, EnumCreatureType.monster, EntityCreeper.class, 100, 4, 4);
		add(biome, EnumCreatureType.monster, EntitySlime.class, 100, 4, 4);
		add(biome, EnumCreatureType.monster, EntityEnderman.class, 10, 1, 4);
		add(biome, EnumCreatureType.monster, EntityWitch.class, 5, 1, 1);
	}

	private static void addFrozenMonsters(OverworldBiome biome, int frostbites) {
		if (ConfigEntities.enableStray) {
			add(biome, EnumCreatureType.monster, EntityStray.class, 95, 4, 4);
		}
		if (ConfigEntities.enableFrostbites) {
			add(biome, EnumCreatureType.monster, EntityFrostbite.class, frostbites, 4, 4);
		}
	}

	private static void addCreatures(OverworldBiome biome) {
		switch (biome.name) {
			case "cherry_grove" -> {
				add(biome, EnumCreatureType.creature, EntityPig.class, 1, 1, 2);
				addRabbits(biome, 2, 2, 6);
				add(biome, EnumCreatureType.creature, EntitySheep.class, 2, 2, 4);
			}
			case "meadow" -> {
				add(biome, EnumCreatureType.creature, EntityHorse.class, 1, 1, 2); //Only donkeys
				addRabbits(biome, 2, 2, 6);
				add(biome, EnumCreatureType.creature, EntitySheep.class, 2, 2, 4);
			}
			case "grove" -> {
				add(biome, EnumCreatureType.creature, EntityWolf.class, 1, 1, 1);
				addRabbits(biome, 8, 2, 3);
				addFoxes(biome);
			}
			case "snowy_slopes" -> {
				addRabbits(biome, 4, 2, 3);
				addGoats(biome);
			}
			case "frozen_peaks", "jagged_peaks" -> addGoats(biome);
			case "mangrove_swamp" -> {
				if (ConfigEntities.enableFrogs) {
					add(biome, EnumCreatureType.creature, EntityFrog.class, 10, 2, 5);
				}
			}
			case "bamboo_jungle" -> {
				addFarmAnimals(biome, 20);
				if (ConfigEntities.enableParrots) {
					add(biome, EnumCreatureType.creature, EntityParrot.class, 40, 1, 2);
				}
				if (ConfigEntities.enablePandas) {
					add(biome, EnumCreatureType.creature, EntityPanda.class, 80, 1, 2);
				}
			}
			case "dappled_forest" -> {
				addFarmAnimals(biome, 10);
				addRabbits(biome, 4, 2, 4);
				addFoxes(biome);
			}
			case "deep_frozen_ocean" -> {
				if (ConfigEntities.enablePolarBears) {
					add(biome, EnumCreatureType.creature, EntityPolarBear.class, 1, 1, 2);
				}
			}
		}
	}

	private static void addFarmAnimals(OverworldBiome biome, int chickens) {
		add(biome, EnumCreatureType.creature, EntitySheep.class, 12, 4, 4);
		add(biome, EnumCreatureType.creature, EntityPig.class, 10, 4, 4);
		add(biome, EnumCreatureType.creature, EntityChicken.class, chickens, 4, 4);
		add(biome, EnumCreatureType.creature, EntityCow.class, 8, 4, 4);
	}

	private static void addRabbits(OverworldBiome biome, int weight, int min, int max) {
		if (ConfigEntities.enableRabbit) {
			add(biome, EnumCreatureType.creature, EntityRabbit.class, weight, min, max);
		}
	}

	private static void addFoxes(OverworldBiome biome) {
		if (ConfigEntities.enableFoxes) {
			add(biome, EnumCreatureType.creature, EntityFox.class, 4, 2, 4);
		}
	}

	private static void addGoats(OverworldBiome biome) {
		if (ConfigEntities.enableGoats) {
			add(biome, EnumCreatureType.creature, EntityGoat.class, 5, 1, 3);
		}
	}

	private static void addWaterCreatures(OverworldBiome biome) {
		switch (biome.name) {
			case "warm_ocean" -> add(biome, EnumCreatureType.waterCreature, EntitySquid.class, SQUID_WEIGHT, 4, 4);
			case "lukewarm_ocean" -> add(biome, EnumCreatureType.waterCreature, EntitySquid.class, SQUID_WEIGHT, 1, 2);
			case "cold_ocean", "deep_lukewarm_ocean", "deep_cold_ocean", "deep_frozen_ocean" ->
					add(biome, EnumCreatureType.waterCreature, EntitySquid.class, SQUID_WEIGHT, 1, 4);
		}
	}

	/**
	 * @return The fish of the biome, which have a list of their own
	 */
	public static List<SpawnListEntry> getFish(OverworldBiome biome) {
		List<SpawnListEntry> fish = new ArrayList<>();
		switch (biome.name) {
			case "warm_ocean" -> {
				fish.add(new SpawnListEntry(EntityPufferfish.class, 15, 1, 3));
				fish.add(new SpawnListEntry(EntityTropicalFish.class, 25, 8, 8));
			}
			case "lukewarm_ocean", "deep_lukewarm_ocean" -> {
				fish.add(new SpawnListEntry(EntityCod.class, biome.name.equals("lukewarm_ocean") ? 15 : 8, 3, 6));
				fish.add(new SpawnListEntry(EntityPufferfish.class, 5, 1, 3));
				fish.add(new SpawnListEntry(EntityTropicalFish.class, 25, 8, 8));
			}
			case "cold_ocean", "deep_cold_ocean" -> {
				fish.add(new SpawnListEntry(EntityCod.class, 15, 3, 6));
				fish.add(new SpawnListEntry(EntitySalmon.class, 15, 1, 5));
			}
			case "deep_frozen_ocean" -> fish.add(new SpawnListEntry(EntitySalmon.class, 15, 1, 5));
			case "mangrove_swamp" -> fish.add(new SpawnListEntry(EntityTropicalFish.class, 25, 8, 8));
		}
		return fish;
	}

	private static void add(OverworldBiome biome, EnumCreatureType type, Class<? extends EntityLiving> mob, int weight, int min, int max) {
		getList(biome, type).add(new SpawnListEntry(mob, weight, min, max));
	}

	@SuppressWarnings("unchecked")
	private static List<SpawnListEntry> getList(BiomeGenBase biome, EnumCreatureType type) {
		return biome.getSpawnableList(type);
	}

	/**
	 * @return If the mob is from vanilla or this mod
	 */
	private static boolean isOwn(SpawnListEntry entry) {
		String name = entry.entityClass.getName();
		return name.startsWith("net.minecraft.") || name.startsWith("ganymedes01.etfuturum.");
	}

	private static int getOwnWeight(List<SpawnListEntry> list) {
		return list.stream().filter(OverworldSpawnLists::isOwn).mapToInt(entry -> entry.itemWeight).sum();
	}

	private static void addOthers(Map<Class<?>, SpawnListEntry> others, List<SpawnListEntry> list) {
		for (SpawnListEntry entry : list) {
			SpawnListEntry previous = others.get(entry.entityClass);
			if (!isOwn(entry) && entry.itemWeight > 0 && (previous == null || previous.itemWeight < entry.itemWeight)) {
				others.put(entry.entityClass, entry);
			}
		}
	}

	/**
	 * The mobs of other mods are as common among the own ones as they are in the old biome. The new lists often have low weights, so with the same ones
	 * there would be almost nothing else. If there should be no mobs of this type, there are none of other mods either.
	 *
	 * @param reference The weight of the own mobs in the old biome
	 */
	private static void merge(List<SpawnListEntry> list, Collection<SpawnListEntry> others, int reference) {
		int own = getOwnWeight(list);
		if (own == 0 || others.isEmpty()) {
			return;
		}
		double factor = reference == 0 ? SCALE : (double) own * SCALE / reference;
		list.forEach(entry -> entry.itemWeight *= SCALE);
		for (SpawnListEntry entry : others) {
			list.add(new SpawnListEntry(entry.entityClass, Math.max(1, (int) Math.round(entry.itemWeight * factor)), entry.minGroupCount, entry.maxGroupCount));
		}
	}
}
