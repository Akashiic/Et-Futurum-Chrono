package ganymedes01.etfuturum.world.overworld.biome;

import com.google.common.collect.ImmutableList;

import java.util.List;

/**
 * Apart from {@link OverworldBiomeManager}, because the config is loaded before any class of Minecraft can be.
 */
public final class NewOverworldBiomes {

	/**
	 * Their order decides about the default IDs, so new ones have to be added at the end.
	 */
	public static final List<String> NAMES = ImmutableList.of("cherry_grove", "meadow", "grove", "snowy_slopes", "frozen_peaks", "jagged_peaks", "stony_peaks",
			"pale_garden", "mangrove_swamp", "bamboo_jungle", "dappled_forest", "warm_ocean", "lukewarm_ocean", "cold_ocean", "deep_lukewarm_ocean", "deep_cold_ocean",
			"deep_frozen_ocean");
	/**
	 * Netherlicious has used the ones after those of the Nether.
	 */
	public static final int FIRST_ID = 3200;
	/**
	 * Used if there is no mod that allows IDs above 255
	 */
	public static final int FIRST_SMALL_ID = 204;

	private NewOverworldBiomes() {
	}
}
