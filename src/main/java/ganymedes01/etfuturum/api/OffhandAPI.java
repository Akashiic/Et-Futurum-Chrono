package ganymedes01.etfuturum.api;

import ganymedes01.etfuturum.offhand.Offhand;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.function.Predicate;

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

	/**
	 * With a sword in the main hand a right click uses the off hand first, because blocking would never let it do anything. Every item with
	 * EnumAction.block is taken for a sword, except for shields and these, which are used from the main hand first.
	 */
	public static void addItemNotSword(Class<? extends Item> itemClass) {
		Offhand.addItemNotSword(itemClass);
	}

	/**
	 * A right click uses the second hand only if the first one has done nothing, which is told by the item stack, a new entity and so on. An
	 * item that does something else calls this, on the side or sides where it does.
	 */
	public static void markHandActed(EntityPlayer player) {
		Offhand.markActed(player);
	}

	/**
	 * The key that swaps the hands does nothing if the condition is false for the player. It is tested on the server.
	 */
	public static void addSwapCondition(Predicate<EntityPlayer> condition) {
		Offhand.addSwapCondition(condition);
	}
}
