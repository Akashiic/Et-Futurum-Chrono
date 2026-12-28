package ganymedes01.etfuturum.client;

import ganymedes01.etfuturum.compat.ModsList;
import net.minecraft.world.World;
import net.minecraft.world.WorldProviderEnd;

/**
 * What the End looks like. All of its biomes have the same colors in 26.4.1, and biomes of other mods get them as well.
 */
public final class EndAmbience {

	static final int FOG_COLOR = 0x181318;

	private EndAmbience() {
	}

	/**
	 * Hardcore Ender Expansion has its own End.
	 */
	public static boolean isEnd(World world) {
		return world != null && world.provider.dimensionId == 1 && world.provider instanceof WorldProviderEnd && !ModsList.HARDCORE_ENDER_EXPANSION.isLoaded();
	}
}
