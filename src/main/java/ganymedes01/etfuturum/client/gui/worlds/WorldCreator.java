package ganymedes01.etfuturum.client.gui.worlds;

import java.util.Map;

/**
 * The screen that creates worlds, as the screen of the game rules sees it.
 */
public interface WorldCreator {

	/**
	 * @return The value of each game rule that will not have the default one. It can be changed.
	 */
	Map<String, String> etfuturum$getGameRules();
}
