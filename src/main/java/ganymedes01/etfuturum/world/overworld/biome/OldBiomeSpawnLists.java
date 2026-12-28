package ganymedes01.etfuturum.world.overworld.biome;

import cpw.mods.fml.common.Loader;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.configuration.configs.ConfigWorld;
import ganymedes01.etfuturum.entities.EntityArmadillo;
import ganymedes01.etfuturum.entities.EntityBogged;
import ganymedes01.etfuturum.entities.EntityCamel;
import ganymedes01.etfuturum.entities.EntityFox;
import ganymedes01.etfuturum.entities.EntityFrog;
import ganymedes01.etfuturum.entities.EntityGoat;
import ganymedes01.etfuturum.entities.EntityPanda;
import ganymedes01.etfuturum.entities.EntityParched;
import ganymedes01.etfuturum.entities.EntityParrot;
import ganymedes01.etfuturum.entities.EntityRabbit;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenBase.SpawnListEntry;

import java.util.List;

/**
 * Gives the biomes that 1.7.10 already has the mobs of 26.4.1. Most of them are added to all biomes of a type, but that leaves out the rare variants of
 * biomes, because they have no types, and the types of some biomes are too broad.
 */
public final class OldBiomeSpawnLists {

	private static final int MUTATED = 128;

	/** If the snowy mountains generate, where goats belong */
	private static boolean hasPeaks;

	private OldBiomeSpawnLists() {
	}

	/**
	 * After the mobs of this mod are registered, so that what other mods change later stays.
	 */
	public static void init() {
		if (!ConfigEntities.enableModernSpawnLists) {
			return;
		}
		hasPeaks = ConfigWorld.enableNewOverworldBiomes && Loader.isModLoaded("vitagenesis");
		BiomeGenBase[] biomes = BiomeGenBase.getBiomeGenArray();
		for (int id = 0; id < 40; id++) {
			update(biomes[id], id, false);
			update(biomes[id + MUTATED], id, true);
		}
	}

	private static void update(BiomeGenBase biome, int id, boolean mutated) {
		if (biome == null || !biome.getClass().getName().startsWith("net.minecraft.") || id == BiomeGenBase.hell.biomeID || id == BiomeGenBase.sky.biomeID) {
			return;
		}
		boolean isRiver = is(id, BiomeGenBase.river, BiomeGenBase.frozenRiver);
		boolean isOcean = is(id, BiomeGenBase.ocean, BiomeGenBase.deepOcean, BiomeGenBase.frozenOcean);
		boolean isTaiga = is(id, BiomeGenBase.taiga, BiomeGenBase.taigaHills, BiomeGenBase.coldTaiga, BiomeGenBase.coldTaigaHills, BiomeGenBase.megaTaiga, BiomeGenBase.megaTaigaHills);
		boolean isDesert = is(id, BiomeGenBase.desert, BiomeGenBase.desertHills);
		boolean isJungle = is(id, BiomeGenBase.jungle, BiomeGenBase.jungleHills);
		boolean isMesa = is(id, BiomeGenBase.mesa, BiomeGenBase.mesaPlateau, BiomeGenBase.mesaPlateau_F);

		if (hasPeaks) { //Otherwise there would be no goats
			change(biome, EnumCreatureType.creature, EntityGoat.class, 0, 1, 1);
		}
		//The only water creatures in the list, so the weight doesn't matter
		change(biome, EnumCreatureType.waterCreature, EntitySquid.class, isRiver || isOcean ? 10 : 0, 1, 4);

		int rabbits = isTaiga || mutated && id == BiomeGenBase.forest.biomeID ? 4 : isDesert ? 12 : is(id, BiomeGenBase.icePlains, BiomeGenBase.iceMountains) ? 10 : 0;
		set(biome, EnumCreatureType.creature, EntityRabbit.class, ConfigEntities.enableRabbit, rabbits, 2, 3);
		set(biome, EnumCreatureType.creature, EntityFox.class, ConfigEntities.enableFoxes, isTaiga ? 8 : 0, 2, 4);
		set(biome, EnumCreatureType.creature, EntityParrot.class, ConfigEntities.enableParrots, isJungle ? 40 : 0, 1, 2);
		set(biome, EnumCreatureType.creature, EntityPanda.class, ConfigEntities.enablePandas, isJungle ? 1 : 0, 1, 2);
		if (is(id, BiomeGenBase.savanna, BiomeGenBase.savannaPlateau)) {
			set(biome, EnumCreatureType.creature, EntityArmadillo.class, ConfigEntities.enableArmadillos, 10, 2, 3);
		} else {
			set(biome, EnumCreatureType.creature, EntityArmadillo.class, ConfigEntities.enableArmadillos, isMesa ? 6 : 0, 1, 2);
		}
		//Together with the donkeys, which MixinEntityHorse picks out of them
		if (id == BiomeGenBase.plains.biomeID) {
			change(biome, EnumCreatureType.creature, EntityHorse.class, 6, 2, 6);
		} else if (is(id, BiomeGenBase.savanna, BiomeGenBase.savannaPlateau)) {
			change(biome, EnumCreatureType.creature, EntityHorse.class, 2, 2, 6);
		}
		if (isMesa) {
			set(biome, EnumCreatureType.creature, EntitySheep.class, true, 12, 4, 4);
			set(biome, EnumCreatureType.creature, EntityPig.class, true, 10, 4, 4);
			set(biome, EnumCreatureType.creature, EntityChicken.class, true, 10, 4, 4);
			set(biome, EnumCreatureType.creature, EntityCow.class, true, 8, 4, 4);
		}

		if (id == BiomeGenBase.swampland.biomeID) {
			set(biome, EnumCreatureType.creature, EntityFrog.class, ConfigEntities.enableFrogs, 10, 2, 5);
			set(biome, EnumCreatureType.monster, EntityBogged.class, ConfigEntities.enableBogged, 30, 4, 4);
			if (ConfigEntities.enableBogged) {
				change(biome, EnumCreatureType.monster, EntitySkeleton.class, 70, 4, 4);
			}
		} else if (isDesert) {
			set(biome, EnumCreatureType.creature, EntityCamel.class, ConfigEntities.enableCamels, 1, 1, 1);
			set(biome, EnumCreatureType.monster, EntityParched.class, ConfigEntities.enableParched, 50, 4, 4);
			if (ConfigEntities.enableParched && !ConfigWorld.oldStraySpawning) {
				change(biome, EnumCreatureType.monster, EntitySkeleton.class, 50, 4, 4);
			}
		} else if (isJungle) {
			change(biome, EnumCreatureType.monster, EntityOcelot.class, 2, 1, 3);
		} else if (is(id, BiomeGenBase.megaTaiga, BiomeGenBase.megaTaigaHills) && !mutated) {
			//Those that become villagers are more common there
			change(biome, EnumCreatureType.monster, EntityZombie.class, 125, 4, 4);
		}
	}

	private static boolean is(int id, BiomeGenBase... biomes) {
		for (BiomeGenBase biome : biomes) {
			if (biome.biomeID == id) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Only if the biome has the mob, because other mods and packs can have removed it.
	 */
	private static void change(BiomeGenBase biome, EnumCreatureType type, Class<? extends EntityLiving> mob, int weight, int min, int max) {
		if (getList(biome, type).stream().anyMatch(entry -> entry.entityClass == mob)) {
			set(biome, type, mob, true, weight, min, max);
		}
	}

	private static void set(BiomeGenBase biome, EnumCreatureType type, Class<? extends EntityLiving> mob, boolean enabled, int weight, int min, int max) {
		List<SpawnListEntry> list = getList(biome, type);
		list.removeIf(entry -> entry.entityClass == mob);
		if (enabled && weight > 0) {
			list.add(new SpawnListEntry(mob, weight, min, max));
		}
	}

	@SuppressWarnings("unchecked")
	private static List<SpawnListEntry> getList(BiomeGenBase biome, EnumCreatureType type) {
		return biome.getSpawnableList(type);
	}
}
