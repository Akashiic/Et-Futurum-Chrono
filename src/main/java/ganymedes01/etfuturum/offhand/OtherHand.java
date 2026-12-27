package ganymedes01.etfuturum.offhand;

import ganymedes01.etfuturum.compat.CompatBackhand;
import ganymedes01.etfuturum.compat.ModsList;
import ganymedes01.etfuturum.configuration.configs.ConfigMechanics;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

/**
 * For items that look at the hand they are not in, which can also be the one that the Backhand mod adds.
 */
public final class OtherHand {

	private OtherHand() {
	}

	/**
	 * @return If players have a second hand
	 */
	public static boolean exists() {
		return ConfigMechanics.enableOffhand || ModsList.BACKHAND.isLoaded();
	}

	/**
	 * @return What is in the hand that isn't used now, or null
	 */
	public static ItemStack get(EntityPlayer player) {
		if (ConfigMechanics.enableOffhand) {
			return Offhand.getOther(player);
		}
		return ModsList.BACKHAND.isLoaded() ? CompatBackhand.getOffhandItem(player) : null;
	}

	public static void set(EntityPlayer player, ItemStack stack) {
		if (ConfigMechanics.enableOffhand) {
			Offhand.setOther(player, stack);
		} else if (ModsList.BACKHAND.isLoaded()) {
			CompatBackhand.setOffhandItem(player, stack);
		}
	}
}
