package ganymedes01.etfuturum.api;

import ganymedes01.etfuturum.advancement.NetherAdvancement;
import net.minecraft.entity.player.EntityPlayer;

/**
 * For addons that add what an advancement of this mod is about, for example a bastion remnant.
 */
public final class AdvancementAPI {

	private AdvancementAPI() {
	}

	/**
	 * Gives an advancement of the Nether page to a player on the server. Does nothing if the player already has it or if it is turned off.
	 *
	 * @param name The name in newer versions without the page, for example {@code find_bastion}, {@code loot_bastion} or {@code distract_piglin}
	 * @return False if there is no advancement with this name
	 */
	public static boolean award(EntityPlayer player, String name) {
		NetherAdvancement advancement = NetherAdvancement.byName(name);
		if (advancement == null) {
			return false;
		}
		advancement.award(player);
		return true;
	}
}
