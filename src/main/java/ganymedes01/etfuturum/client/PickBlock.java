package ganymedes01.etfuturum.client;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;

/**
 * Picking a block also finds it in the rest of the inventory, and never throws away what was in the hotbar.
 */
public final class PickBlock {

	/** Clicks that swap a slot with one of the hotbar. */
	private static final int SWAP_MODE = 2;
	/** Of the hotbar in the container of the player. */
	private static final int FIRST_SLOT = 36;

	private PickBlock() {
	}

	/**
	 * @return If the player has it. It is in the hand then.
	 */
	public static boolean pickOwn(EntityPlayer player, ItemStack picked) {
		InventoryPlayer inventory = player.inventory;
		for (int slot = 0; slot < inventory.mainInventory.length; slot++) {
			ItemStack stack = inventory.mainInventory[slot];
			if (stack == null || !stack.isItemEqual(picked) || !ItemStack.areItemStackTagsEqual(stack, picked)) {
				continue;
			}
			if (slot < InventoryPlayer.getHotbarSize()) {
				inventory.currentItem = slot;
			} else {
				inventory.currentItem = getHotbarSlot(inventory);
				Minecraft.getMinecraft().playerController.windowClick(player.inventoryContainer.windowId, slot, inventory.currentItem, SWAP_MODE, player);
			}
			return true;
		}
		return false;
	}

	/**
	 * In creative mode.
	 */
	public static void give(EntityPlayer player, ItemStack picked) {
		InventoryPlayer inventory = player.inventory;
		int slot = getHotbarSlot(inventory);
		inventory.currentItem = slot;
		int free = inventory.getFirstEmptyStack();
		if (inventory.mainInventory[slot] != null && free >= 0) {
			set(inventory, free, inventory.mainInventory[slot]);
		}
		set(inventory, slot, picked);
	}

	private static void set(InventoryPlayer inventory, int slot, ItemStack stack) {
		inventory.mainInventory[slot] = stack;
		Minecraft.getMinecraft().playerController.sendSlotPacket(stack, slot < InventoryPlayer.getHotbarSize() ? FIRST_SLOT + slot : slot);
	}

	/**
	 * An empty one, or else one without an enchanted item.
	 */
	private static int getHotbarSlot(InventoryPlayer inventory) {
		int size = InventoryPlayer.getHotbarSize();
		for (int i = 0; i < size; i++) {
			int slot = (inventory.currentItem + i) % size;
			if (inventory.mainInventory[slot] == null) {
				return slot;
			}
		}
		for (int i = 0; i < size; i++) {
			int slot = (inventory.currentItem + i) % size;
			if (!inventory.mainInventory[slot].isItemEnchanted()) {
				return slot;
			}
		}
		return inventory.currentItem;
	}
}
