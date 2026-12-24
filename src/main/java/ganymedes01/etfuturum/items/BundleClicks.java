package ganymedes01.etfuturum.items;

import ganymedes01.etfuturum.network.BundleSelectHandler;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/**
 * Clicks with and on bundles in inventories. The client and the server do the same.
 */
public final class BundleClicks {

	public static final int LEFT = 0;
	public static final int RIGHT = 1;
	private static final int CLICK_MODE = 0;

	private BundleClicks() {
	}

	/**
	 * @return If nothing else should happen
	 */
	public static boolean onClick(Slot slot, int button, int mode, EntityPlayer player) {
		if (!player.worldObj.isRemote) {
			BundleSelectHandler.applyPending();
		}
		ItemStack cursor = player.inventory.getItemStack();
		ItemStack inSlot = slot.getStack();
		boolean click = mode == CLICK_MODE && (button == LEFT || button == RIGHT);
		if (click && ItemBundle.isBundle(cursor)) {
			if (button == LEFT && inSlot != null) {
				takeFromSlot(new BundleContents(cursor), slot, player);
				return true;
			}
			if (button == RIGHT && inSlot == null) {
				putInSlot(new BundleContents(cursor), slot, player);
				return true;
			}
		}
		if (!ItemBundle.isBundle(inSlot)) {
			return false;
		}
		BundleContents contents = new BundleContents(inSlot);
		if (click && button == LEFT && cursor != null) {
			int inserted = canChange(slot, player) ? contents.insert(cursor) : 0;
			if (inserted > 0) {
				contents.save();
				slot.onSlotChanged();
				if (cursor.stackSize <= 0) {
					player.inventory.setItemStack(null);
				}
			}
			ItemBundle.playSound(player, inserted > 0 ? "insert" : "insert_fail");
			return true;
		}
		if (click && button == RIGHT && cursor == null) {
			ItemStack removed = canChange(slot, player) ? contents.removeOne() : null;
			if (removed != null) {
				contents.save();
				slot.onSlotChanged();
				player.inventory.setItemStack(removed);
				ItemBundle.playSound(player, "remove_one");
			}
			return true;
		}
		if (BundleContents.hasSelection(inSlot)) {
			contents.select(BundleContents.NONE_SELECTED);
			contents.save();
		}
		return false;
	}

	private static boolean canChange(Slot slot, EntityPlayer player) {
		return slot.canTakeStack(player) && slot.isItemValid(slot.getStack());
	}

	private static void takeFromSlot(BundleContents contents, Slot slot, EntityPlayer player) {
		ItemStack stack = slot.getStack();
		int amount = contents.getRoomFor(stack);
		//The result of a recipe can only be taken as a whole
		if (amount > 0 && slot.canTakeStack(player) && (amount == stack.stackSize || slot.isItemValid(stack))) {
			ItemStack taken = slot.decrStackSize(amount);
			if (taken != null) {
				slot.onPickupFromSlot(player, taken);
				contents.insert(taken);
				contents.save();
				ItemBundle.playSound(player, "insert");
				return;
			}
		}
		ItemBundle.playSound(player, "insert_fail");
	}

	private static void putInSlot(BundleContents contents, Slot slot, EntityPlayer player) {
		ItemStack stack = contents.isEmpty() ? null : contents.getItems().get(Math.max(contents.getSelected(), 0));
		if (stack == null || !slot.isItemValid(stack)) {
			return;
		}
		contents.removeOne();
		ItemStack placed = stack.splitStack(Math.min(stack.stackSize, Math.min(slot.getSlotStackLimit(), stack.getMaxStackSize())));
		slot.putStack(placed);
		if (stack.stackSize > 0) {
			contents.insert(stack);
		} else {
			ItemBundle.playSound(player, "remove_one");
		}
		contents.save();
	}
}
