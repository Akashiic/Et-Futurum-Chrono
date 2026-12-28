package ganymedes01.etfuturum.api;

import ganymedes01.etfuturum.core.utils.helpers.BlockPos;
import ganymedes01.etfuturum.world.overworld.biome.OverworldBiome;
import ganymedes01.etfuturum.world.overworld.biome.OverworldBiomeManager;
import ganymedes01.etfuturum.world.structure.OceanMonumentData;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * For mods that generate the terrain of the Overworld. This mod has the biomes, because clients need them too, so the other mod can be on the server
 * only. Nothing here generates them, and their decorate method does nothing. Can be used by reflection, nothing here will be renamed.
 */
public final class OverworldAPI {

	/**
	 * Goes up when something is added.
	 */
	public static final int VERSION = 3;

	/**
	 * The worlds with a generator of another mod, and if it makes the ores of vanilla too.
	 */
	private static final Map<World, Boolean> GENERATED = new WeakHashMap<>();
	/**
	 * What the generators of other mods build in their worlds instead of this one.
	 */
	private static final Map<World, Set<String>> STRUCTURES = new WeakHashMap<>();

	private OverworldAPI() {
	}

	/**
	 * Tells this mod that the ground of a world is that of 26.4.1. Then it leaves to the generator of that world what is under the ground there: the
	 * deepslate layer, tuff, geodes, dripstone, glow lichen, cave vines and fossils. In the biomes that 26.4.1 has, it also leaves the trees, flowers,
	 * bamboo, berry bushes and mud to it. Has to be called each time that the world is loaded, on the server, before its first chunk is populated.
	 *
	 * @param ores If the generator also makes the ores of vanilla. Then this mod adds no copper, no gold in badlands and no granite, diorite and
	 *             andesite there.
	 * @since 2
	 */
	public static synchronized void setGenerated(World world, boolean ores) {
		GENERATED.put(world, ores);
	}

	/**
	 * @return If {@link #setGenerated} was called for this world. Always false for the worlds of clients.
	 * @since 2
	 */
	public static synchronized boolean isGenerated(World world) {
		return GENERATED.containsKey(world);
	}

	/**
	 * @return If the generator of this world makes the ores of vanilla too
	 * @since 2
	 */
	public static synchronized boolean hasOres(World world) {
		return GENERATED.getOrDefault(world, false);
	}

	/**
	 * Tells this mod which of its structures the generator of a world builds itself, at the places of 26.4.1. This mod builds none of those there and
	 * does not locate them. Has to be called at the same time as {@link #setGenerated}.
	 *
	 * @param structures The names for the locate command: {@code shipwreck}, {@code ruined_portal} and {@code monument}. Others do nothing.
	 * @since 3
	 */
	public static synchronized void setStructures(World world, Set<String> structures) {
		STRUCTURES.put(world, new HashSet<>(structures));
	}

	/**
	 * @return If this mod must not build a structure, as the generator of this world does it or the world is one without structures. Of
	 * the worlds of clients only the second is known.
	 * @since 3
	 */
	public static synchronized boolean hasStructure(World world, String structure) {
		if (!world.getWorldInfo().isMapFeaturesEnabled()) {
			return true;
		}
		Set<String> structures = STRUCTURES.get(world);
		return structures != null && structures.contains(structure);
	}

	/**
	 * Guardians spawn in an ocean monument that another mod has built.
	 *
	 * @param chunkX The chunk that the monument belongs to, one in each square of 32 chunks
	 * @param x      The lowest corner of the building, which is 58 blocks wide and 23 high
	 * @since 3
	 */
	public static void addMonument(World world, int chunkX, int chunkZ, int x, int y, int z) {
		OceanMonumentData.get(world).add(chunkX, chunkZ, new BlockPos(x, y, z));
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
