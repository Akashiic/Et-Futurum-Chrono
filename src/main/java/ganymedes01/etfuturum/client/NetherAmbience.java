package ganymedes01.etfuturum.client;

import ganymedes01.etfuturum.compat.ModsList;
import ganymedes01.etfuturum.world.nether.biome.NetherBiomeBase;
import ganymedes01.etfuturum.world.nether.biome.utils.NetherBiomeManager;
import net.minecraft.world.World;
import net.minecraft.world.WorldProviderHell;
import net.minecraft.world.biome.BiomeGenBase;

/**
 * What each biome of the Nether looks and sounds like. Biomes of other mods are like nether wastes.
 */
public enum NetherAmbience {
	NETHER_WASTES("nether_wastes", 0),
	CRIMSON_FOREST("crimson_forest", 0.025F),
	WARPED_FOREST("warped_forest", 0.01428F),
	SOUL_SAND_VALLEY("soul_sand_valley", 0.00625F),
	BASALT_DELTAS("basalt_deltas", 0.118093334F);

	private static final int NETHER_WASTES_FOG = 0x330808;

	/**
	 * How the biome is called in the names of its sounds.
	 */
	public final String name;
	/**
	 * How likely each random tick of a block on the client is to spawn the particle of the biome.
	 */
	public final float particleChance;

	NetherAmbience(String name, float particleChance) {
		this.name = name;
		this.particleChance = particleChance;
	}

	public static NetherAmbience of(BiomeGenBase biome) {
		if (biome == null || biome == BiomeGenBase.hell) {
			return NETHER_WASTES;
		}
		if (biome == NetherBiomeManager.crimsonForest) {
			return CRIMSON_FOREST;
		}
		if (biome == NetherBiomeManager.warpedForest) {
			return WARPED_FOREST;
		}
		if (biome == NetherBiomeManager.soulSandValley) {
			return SOUL_SAND_VALLEY;
		}
		return biome == NetherBiomeManager.basaltDeltas ? BASALT_DELTAS : NETHER_WASTES;
	}

	public static int getFogColor(BiomeGenBase biome) {
		return biome instanceof NetherBiomeBase netherBiome ? netherBiome.fogSkyColor : NETHER_WASTES_FOG;
	}

	/**
	 * Netherlicious has its own fog, sounds and particles.
	 */
	public static boolean isNether(World world) {
		return world != null && world.provider.dimensionId == -1 && world.provider instanceof WorldProviderHell && !ModsList.NETHERLICIOUS.isLoaded();
	}
}
