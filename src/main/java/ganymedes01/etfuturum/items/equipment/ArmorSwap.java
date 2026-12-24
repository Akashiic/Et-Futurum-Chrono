package ganymedes01.etfuturum.items.equipment;

import ganymedes01.etfuturum.enchantment.Curse;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public final class ArmorSwap {

	private ArmorSwap() {
	}

	/**
	 * Puts on what the player holds.
	 *
	 * @param slot 0 for boots to 3 for a helmet
	 * @return What the player holds afterwards
	 */
	public static ItemStack swap(EntityPlayer player, ItemStack held, int slot) {
		ItemStack worn = player.getCurrentArmor(slot);
		if (worn == null || held.stackSize != 1 || ItemStack.areItemStacksEqual(held, worn)) {
			return held;
		}
		if (player.capabilities.isCreativeMode) {
			//The game gives what is returned the damage of what was held
			if (worn.getItemDamage() != held.getItemDamage()) {
				return held;
			}
		} else if (Curse.isBound(worn)) {
			return held;
		}
		player.setCurrentItemOrArmor(slot + 1, held.copy());
		return worn;
	}
}
