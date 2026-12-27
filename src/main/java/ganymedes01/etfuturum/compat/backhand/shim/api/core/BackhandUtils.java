package ganymedes01.etfuturum.compat.backhand.shim.api.core;

import ganymedes01.etfuturum.offhand.Offhand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraftforge.common.util.FakePlayer;

import java.util.function.BooleanSupplier;

/**
 * The methods that other mods call, with the off hand of this mod behind them.
 */
public final class BackhandUtils {

	private BackhandUtils() {
	}

	public static void setPlayerOffhandItem(EntityPlayer player, ItemStack stack) {
		Offhand.set(player, stack);
	}

	public static ItemStack getOffhandItem(EntityPlayer player) {
		return Offhand.get(player);
	}

	public static void useOffhandItem(EntityPlayer player, Runnable action) {
		Offhand.run(player, action);
	}

	public static void useOffhandItem(EntityPlayer player, boolean syncSlot, Runnable action) {
		Offhand.run(player, action);
	}

	public static boolean useOffhandItem(EntityPlayer player, BooleanSupplier action) {
		return Offhand.test(player, action);
	}

	public static boolean useOffhandItem(EntityPlayer player, boolean syncSlot, BooleanSupplier action) {
		return Offhand.test(player, action);
	}

	public static boolean isUsingOffhand(EntityPlayer player) {
		return Offhand.isSwapped(player) || Offhand.isUsing(player);
	}

	/**
	 * @return The slot that has the stack of the off hand now, which is the selected one while it is used
	 */
	public static int getOffhandSlot(EntityPlayer player) {
		return Offhand.isSwapped(player) ? player.inventory.currentItem : Offhand.INVENTORY_SLOT;
	}

	@SafeVarargs
	public static void addOffhandPriorityItem(Class<? extends Item>... itemClasses) {
		for (Class<? extends Item> itemClass : itemClasses) {
			Offhand.addItemUsedFirst(itemClass);
		}
	}

	@SafeVarargs
	public static void addDeprioritizedMainhandItem(Class<? extends Item>... itemClasses) {
		for (Class<? extends Item> itemClass : itemClasses) {
			Offhand.addItemUsedLast(itemClass);
		}
	}

	public static boolean isValidPlayer(Entity entity) {
		return entity instanceof EntityPlayerMP player && !(entity instanceof FakePlayer) && player.playerNetServerHandler != null;
	}

	public static boolean isItemTool(Item item) {
		return item instanceof ItemTool || item instanceof ItemSword || item instanceof ItemHoe;
	}

	/**
	 * @return To be given to swapBack
	 */
	public static int swapToOffhand(EntityPlayer player) {
		int slot = player.inventory.currentItem;
		Offhand.begin(player);
		return slot;
	}

	public static void swapBack(EntityPlayer player, int slot) {
		if (Offhand.isSwapped(player)) {
			Offhand.end(player);
		}
		player.inventory.currentItem = slot;
	}
}
