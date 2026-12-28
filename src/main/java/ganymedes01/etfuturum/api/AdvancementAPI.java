package ganymedes01.etfuturum.api;

import ganymedes01.etfuturum.advancement.EndAdvancement;
import ganymedes01.etfuturum.advancement.NetherAdvancement;
import ganymedes01.etfuturum.advancement.OverworldAdvancement;
import net.minecraft.entity.player.EntityPlayer;

/**
 * For addons that add what an advancement of this mod is about, for example a bastion remnant or an End city.
 */
public final class AdvancementAPI {

	private AdvancementAPI() {
	}

	/**
	 * Gives an advancement of newer versions to a player on the server. Does nothing if the player already has it or if it is turned off.
	 *
	 * @param name The name in newer versions without the page, for example {@code find_bastion}, {@code loot_bastion} or {@code find_end_city},
	 *             {@code follow_ender_eye} or {@code minecraft_trials_edition}.
	 *             {@code root} is that of the Nether, the others come by themselves.
	 * @return False if there is no advancement with this name
	 */
	public static boolean award(EntityPlayer player, String name) {
		NetherAdvancement advancement = NetherAdvancement.byName(name);
		if (advancement != null) {
			advancement.award(player);
			return true;
		}
		EndAdvancement endAdvancement = EndAdvancement.byName(name);
		if (endAdvancement != null) {
			endAdvancement.award(player);
			return true;
		}
		OverworldAdvancement overworldAdvancement = OverworldAdvancement.byName(name);
		if (overworldAdvancement != null) {
			overworldAdvancement.award(player);
			return true;
		}
		return false;
	}
}
