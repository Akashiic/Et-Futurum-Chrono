package ganymedes01.etfuturum.world.end.biome;

import com.google.common.collect.ImmutableList;

import java.util.List;

/**
 * Apart from {@link EndBiomeManager}, because the config is loaded before any class of Minecraft can be.
 */
public final class NewEndBiomes {

	/**
	 * Their order decides about the default IDs, so new ones have to be added at the end.
	 */
	public static final List<String> NAMES = ImmutableList.of("small_end_islands", "end_midlands", "end_highlands", "end_barrens");
	/**
	 * Leaves some after those of the Overworld.
	 */
	public static final int FIRST_ID = 3240;
	/**
	 * Used if there is no mod that allows IDs above 255
	 */
	public static final int FIRST_SMALL_ID = 228;

	private NewEndBiomes() {
	}
}
