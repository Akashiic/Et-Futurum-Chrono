package ganymedes01.etfuturum.gamerule;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.world.GameRules;
import net.minecraftforge.event.world.WorldEvent;

import java.util.HashMap;
import java.util.Map;

/**
 * Gives to a new world the game rules that the player chose while creating it. The world only exists on the thread of its server.
 */
public class NewWorldRules {

	private static volatile Map<String, String> chosen;

	/**
	 * @param rules Only the ones that are not the default. Null when no world is being created.
	 */
	public static void set(Map<String, String> rules) {
		chosen = rules == null ? null : new HashMap<>(rules);
	}

	/**
	 * After the rules of newer versions were added with their defaults.
	 */
	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onWorldLoad(WorldEvent.Load event) {
		Map<String, String> rules = chosen;
		if (rules != null && !event.world.isRemote && event.world.provider.dimensionId == 0) {
			chosen = null;
			GameRules worldRules = event.world.getGameRules();
			for (Map.Entry<String, String> rule : rules.entrySet()) {
				worldRules.setOrCreateGameRule(rule.getKey(), rule.getValue());
			}
		}
	}
}
