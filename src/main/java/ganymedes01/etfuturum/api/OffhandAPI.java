package ganymedes01.etfuturum.api;

import ganymedes01.etfuturum.offhand.Offhand;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/**
 * The off hand that this mod gives to players. While an item in it is used, it is swapped with the main hand, so
 * EntityPlayer.getHeldItem returns that item and most items work without knowing about it.
 */
public final class OffhandAPI {

	private OffhandAPI() {
	}

	/**
	 * @return False if it is turned off, or if this is a client and the server has none
	 */
	public static boolean hasOffhand(EntityPlayer player) {
		return Offhand.isAvailable(player);
	}

	/**
	 * @return What is in the off hand, or null
	 */
	public static ItemStack getOffhandItem(EntityPlayer player) {
		return Offhand.get(player);
	}

	/**
	 * To be called on the server, clients are told about it.
	 */
	public static void setOffhandItem(EntityPlayer player, ItemStack stack) {
		Offhand.set(player, stack);
	}

	/**
	 * @return If the player holds the item in the off hand up or eats it for example
	 */
	public static boolean isUsingOffhand(EntityPlayer player) {
		return Offhand.isUsing(player);
	}

	/**
	 * @return If the off hand does something right now, so that EntityPlayer.getHeldItem returns what is in it
	 */
	public static boolean isOffhandActing(EntityPlayer player) {
		return Offhand.isSwapped(player);
	}

	/**
	 * Runs something as if the player held what is in the off hand.
	 */
	public static void runWithOffhand(EntityPlayer player, Runnable action) {
		Offhand.run(player, action);
	}

	/**
	 * A right click uses these items before the main hand if they are in the off hand. Usually it is the other way around.
	 */
	public static void addItemUsedFirst(Class<? extends Item> itemClass) {
		Offhand.addItemUsedFirst(itemClass);
	}
}
