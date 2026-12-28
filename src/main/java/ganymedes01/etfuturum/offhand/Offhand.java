package ganymedes01.etfuturum.offhand;

import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.configuration.configs.ConfigMechanics;
import ganymedes01.etfuturum.ducks.IOffhandInventory;
import ganymedes01.etfuturum.ducks.IOffhandUser;
import ganymedes01.etfuturum.items.ItemShield;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;

/**
 * The second hand of players. Its stack isn't in the main inventory, whose size mods rely on. To use it, the two hands are swapped for as
 * long as that takes, so the game and all items find it in a normal slot of the hotbar.
 */
public final class Offhand {

	/** In InventoryPlayer, after the armor. It isn't counted in the size of the inventory. The same number as in newer versions. */
	public static final int INVENTORY_SLOT = 40;
	/** In ContainerPlayer, after the hotbar. */
	public static final int CONTAINER_SLOT = 45;
	/** The button of a click that swaps a slot with the off hand, where those of the hotbar are 0 to 8. */
	public static final int SWAP_BUTTON = 40;
	/** In the saved inventory, -106 as a byte. */
	public static final int NBT_SLOT = 150;

	private static final Set<Class<? extends Item>> USED_FIRST = ConcurrentHashMap.newKeySet();
	private static final Set<Class<? extends Item>> USED_LAST = ConcurrentHashMap.newKeySet();
	private static final Set<Class<? extends Item>> NOT_SWORDS = ConcurrentHashMap.newKeySet();
	private static final List<Predicate<EntityPlayer>> SWAP_CONDITIONS = new CopyOnWriteArrayList<>();

	private static volatile boolean enabledOnServer;

	private Offhand() {
	}

	/**
	 * @param enabled What the server said to this client
	 */
	public static void setEnabledOnServer(boolean enabled) {
		enabledOnServer = enabled;
	}

	/**
	 * @return If this player has an off hand, which a client only knows after it has joined
	 */
	public static boolean isAvailable(EntityPlayer player) {
		return ConfigMechanics.enableOffhand && player != null && player.inventory instanceof IOffhandInventory
				&& (player.worldObj == null || !player.worldObj.isRemote || enabledOnServer);
	}

	/**
	 * @return What is in the off hand, or null
	 */
	public static ItemStack get(EntityPlayer player) {
		return ConfigMechanics.enableOffhand && player != null ? ((IOffhandInventory) player.inventory).etfuturum$getOffhandStack() : null;
	}

	public static void set(EntityPlayer player, ItemStack stack) {
		if (isAvailable(player)) {
			((IOffhandInventory) player.inventory).etfuturum$setOffhandStack(stack);
		}
	}

	/**
	 * @return What is in the hand that isn't used now. That is the main hand while an item in the off hand does something.
	 */
	public static ItemStack getOther(EntityPlayer player) {
		return ConfigMechanics.enableOffhand && player != null ? ((IOffhandInventory) player.inventory).etfuturum$getOtherStack() : null;
	}

	public static void setOther(EntityPlayer player, ItemStack stack) {
		if (isAvailable(player)) {
			((IOffhandInventory) player.inventory).etfuturum$setOtherStack(stack);
		}
	}

	/**
	 * @return If the off hand is used now, so that it is the one that EntityPlayer.getHeldItem returns
	 */
	public static boolean isSwapped(EntityPlayer player) {
		return ConfigMechanics.enableOffhand && player != null && player.inventory instanceof IOffhandInventory inventory && inventory.etfuturum$isSwapped();
	}

	public static OffhandState getState(EntityPlayer player) {
		return ((IOffhandUser) player).etfuturum$getOffhandState();
	}

	public static boolean isUsing(EntityPlayer player) {
		return ConfigMechanics.enableOffhand && player.isUsingItem() && getState(player).isUsing();
	}

	/**
	 * @return If the item is only in the off hand, or if it is that of the main hand while the off hand is used
	 */
	public static boolean isOnlyInOffhand(EntityPlayer player, Item item) {
		if (!ConfigMechanics.enableOffhand) {
			return false;
		}
		ItemStack other = getOther(player);
		ItemStack held = player.inventory.getCurrentItem();
		return other != null && other.getItem() == item && (held == null || held.getItem() != item);
	}

	/**
	 * A click uses these items before the main hand if they are in the off hand.
	 */
	public static void addItemUsedFirst(Class<? extends Item> itemClass) {
		USED_FIRST.add(itemClass);
	}

	/**
	 * A click uses the off hand first while one of these items is in the main hand.
	 */
	public static void addItemUsedLast(Class<? extends Item> itemClass) {
		USED_LAST.add(itemClass);
	}

	/**
	 * These are held up like a sword or a shield, but aren't swords.
	 */
	public static void addItemNotSword(Class<? extends Item> itemClass) {
		NOT_SWORDS.add(itemClass);
	}

	/**
	 * @return If using it would never let the other hand do anything, while swords do nothing at all in newer versions
	 */
	public static boolean isSword(ItemStack stack) {
		return stack != null && stack.getItemUseAction() == EnumAction.block && !ItemShield.isShield(stack) && !isOneOf(stack, NOT_SWORDS);
	}

	/**
	 * The key that swaps the hands only does it if all of these are true.
	 */
	public static void addSwapCondition(Predicate<EntityPlayer> condition) {
		SWAP_CONDITIONS.add(condition);
	}

	private static boolean canSwapHands(EntityPlayer player) {
		for (Predicate<EntityPlayer> condition : SWAP_CONDITIONS) {
			if (!condition.test(player)) {
				return false;
			}
		}
		return true;
	}

	/**
	 * The hand that is used now has done something for sure.
	 */
	public static void markActed(EntityPlayer player) {
		if (player.worldObj.isRemote) {
			EtFuturum.proxy.markHandActed(player);
		} else {
			OffhandServer.onHandActed(player);
		}
	}

	/**
	 * @return If a mod wants the off hand to be used before the main hand
	 */
	public static boolean isUsedFirst(ItemStack main, ItemStack offhand) {
		return isOneOf(offhand, USED_FIRST) || isOneOf(main, USED_LAST);
	}

	private static boolean isOneOf(ItemStack stack, Set<Class<? extends Item>> itemClasses) {
		if (stack != null) {
			for (Class<? extends Item> itemClass : itemClasses) {
				if (itemClass.isInstance(stack.getItem())) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * Does something with the off hand as if it was the main one.
	 */
	public static void run(EntityPlayer player, Runnable action) {
		if (begin(player)) {
			try {
				action.run();
			} finally {
				end(player);
			}
		} else {
			action.run();
		}
	}

	public static boolean test(EntityPlayer player, BooleanSupplier action) {
		if (!begin(player)) {
			return action.getAsBoolean();
		}
		try {
			return action.getAsBoolean();
		} finally {
			end(player);
		}
	}

	/**
	 * @return If the hands have been swapped, then end has to be called
	 */
	public static boolean begin(EntityPlayer player) {
		return isAvailable(player) && ((IOffhandInventory) player.inventory).etfuturum$beginSwap();
	}

	public static void end(EntityPlayer player) {
		((IOffhandInventory) player.inventory).etfuturum$endSwap();
		if (player instanceof EntityPlayerMP playerMP) {
			OffhandServer.sendPendingSlots(playerMP);
		}
	}

	/**
	 * Swaps what is in the hands for good, as the key does.
	 */
	static void swapHands(EntityPlayer player) {
		InventoryPlayer inventory = player.inventory;
		if (!isAvailable(player) || isSwapped(player) || inventory.currentItem < 0 || inventory.currentItem >= InventoryPlayer.getHotbarSize()
				|| !canSwapHands(player)) {
			return;
		}
		ItemStack held = inventory.getCurrentItem();
		inventory.setInventorySlotContents(inventory.currentItem, get(player));
		set(player, held);
		player.clearItemInUse();
	}

	/**
	 * @return If it is meant for the off hand, so that a shift click puts it there
	 */
	static boolean prefersOffhand(ItemStack stack) {
		return ItemShield.isShield(stack);
	}
}
