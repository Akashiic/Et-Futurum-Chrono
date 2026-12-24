package ganymedes01.etfuturum.api;

import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.pose.PlayerPoses;
import net.minecraft.entity.player.EntityPlayer;

/**
 * For mods that draw players on their own. It works for all players, on the client and the server. Can be used by reflection, nothing here
 * will be renamed.
 */
public final class PlayerPoseAPI {

	public static final String STANDING = "STANDING";
	public static final String CROUCHING = "CROUCHING";
	public static final String SWIMMING = "SWIMMING";
	public static final String CRAWLING = "CRAWLING";

	private PlayerPoseAPI() {
	}

	/**
	 * @return If players can swim or crawl. This is false if these functions are turned off, or left to another mod.
	 */
	public static boolean isEnabled() {
		return ConfigFunctions.enableSwimming || ConfigFunctions.enableCrawling;
	}

	/**
	 * @return One of the constants of this class
	 */
	public static String getPose(EntityPlayer player) {
		if (!ConfigFunctions.arePlayerPosesEnabled()) {
			return STANDING;
		}
		return switch (PlayerPoses.getState(player).getPose()) {
			case STANDING -> STANDING;
			case CROUCHING -> CROUCHING;
			case LYING -> PlayerPoses.isCrawling(player) ? CRAWLING : SWIMMING;
		};
	}
}
