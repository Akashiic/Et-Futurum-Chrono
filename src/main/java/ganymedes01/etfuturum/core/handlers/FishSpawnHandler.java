package ganymedes01.etfuturum.core.handlers;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.entities.EntityCod;
import ganymedes01.etfuturum.entities.EntityFish;
import ganymedes01.etfuturum.entities.EntityPufferfish;
import ganymedes01.etfuturum.entities.EntitySalmon;
import ganymedes01.etfuturum.entities.EntityTropicalFish;
import ganymedes01.etfuturum.world.overworld.biome.OverworldBiome;
import ganymedes01.etfuturum.world.overworld.biome.OverworldSpawnLists;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenBase.SpawnListEntry;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.event.world.WorldEvent;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Spawns fish. Like in newer versions they have a limit of their own. There can only be about five water creatures around a player in 1.7.10, so
 * squids and fish would keep each other from spawning if they shared it. Biomes have no list for the new type, that is why it is given to the
 * spawner here.
 */
public class FishSpawnHandler {

	public static final FishSpawnHandler INSTANCE = new FishSpawnHandler();

	private static final float FROZEN = 0.15F;
	private static final float COLD = 0.4F;
	private static final float WARM = 0.8F;

	private final Map<BiomeGenBase, List<SpawnListEntry>> spawns = new IdentityHashMap<>();
	private EnumCreatureType fish;

	private FishSpawnHandler() {
	}

	public void register() {
		if (ConfigEntities.maxFish > 0) {
			fish = EnumHelper.addCreatureType("ETFUTURUM_FISH", EntityFish.class, ConfigEntities.maxFish, Material.water, true, false);
			MinecraftForge.EVENT_BUS.register(this);
		}
	}

	@SubscribeEvent
	public void onPotentialSpawns(WorldEvent.PotentialSpawns event) {
		if (event.type == fish) {
			List<SpawnListEntry> entries = getSpawns(event.world.getBiomeGenForCoords(event.x, event.z));
			if (!event.list.containsAll(entries)) {
				event.list.addAll(entries);
			}
		}
	}

	public List<SpawnListEntry> getSpawns(BiomeGenBase biome) {
		return spawns.computeIfAbsent(biome, FishSpawnHandler::createSpawns);
	}

	/**
	 * There is only one ocean that is neither frozen nor hot in 1.7.10, so it gets a mix of what the cold, the normal and the lukewarm ocean have.
	 */
	private static List<SpawnListEntry> createSpawns(BiomeGenBase biome) {
		if (biome instanceof OverworldBiome own) {
			return OverworldSpawnLists.getFish(own);
		}
		List<SpawnListEntry> entries = new ArrayList<>();
		if (BiomeDictionary.isBiomeOfType(biome, Type.OCEAN)) {
			if (biome.getEnableSnow() || biome.temperature < FROZEN || BiomeDictionary.isBiomeOfType(biome, Type.SNOWY)) {
				entries.add(new SpawnListEntry(EntitySalmon.class, 15, 1, 5));
			} else if (biome.temperature < COLD || BiomeDictionary.isBiomeOfType(biome, Type.COLD)) {
				entries.add(new SpawnListEntry(EntityCod.class, 15, 3, 6));
				entries.add(new SpawnListEntry(EntitySalmon.class, 15, 1, 5));
			} else if (biome.temperature >= WARM || BiomeDictionary.isBiomeOfType(biome, Type.HOT)) {
				entries.add(new SpawnListEntry(EntityTropicalFish.class, 25, 8, 8));
				entries.add(new SpawnListEntry(EntityPufferfish.class, 15, 1, 3));
			} else {
				entries.add(new SpawnListEntry(EntityCod.class, 13, 3, 6));
				entries.add(new SpawnListEntry(EntitySalmon.class, 5, 1, 5));
				entries.add(new SpawnListEntry(EntityTropicalFish.class, 8, 8, 8));
				entries.add(new SpawnListEntry(EntityPufferfish.class, 2, 1, 3));
			}
		} else if (BiomeDictionary.isBiomeOfType(biome, Type.RIVER)) {
			entries.add(new SpawnListEntry(EntitySalmon.class, 5, 1, 5));
		} else if (BiomeDictionary.isBiomeOfType(biome, Type.SWAMP) && BiomeDictionary.isBiomeOfType(biome, Type.HOT)) {
			entries.add(new SpawnListEntry(EntityTropicalFish.class, 25, 8, 8));
		}
		return entries;
	}
}
