package ganymedes01.etfuturum.inventory;

import ganymedes01.etfuturum.entities.EntityAbstractNautilus;
import ganymedes01.etfuturum.inventory.slot.SlotLimited;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerNautilus extends Container {

	private static final double MAX_DISTANCE = 8;
	private static final int NAUTILUS_SLOTS = 2;

	public final EntityAbstractNautilus nautilus;

	public ContainerNautilus(InventoryPlayer playerInventory, EntityAbstractNautilus nautilus) {
		this.nautilus = nautilus;
		IInventory inventory = nautilus.getInventory();
		addSlotToContainer(new SlotLimited(inventory, EntityAbstractNautilus.SADDLE_SLOT, 8, 18, EntityAbstractNautilus::isSaddle));
		addSlotToContainer(new SlotLimited(inventory, EntityAbstractNautilus.ARMOR_SLOT, 8, 36, EntityAbstractNautilus::isArmor));
		for (int row = 0; row < 3; row++) {
			for (int column = 0; column < 9; column++) {
				addSlotToContainer(new Slot(playerInventory, column + row * 9 + 9, 8 + column * 18, 84 + row * 18));
			}
		}
		for (int column = 0; column < 9; column++) {
			addSlotToContainer(new Slot(playerInventory, column, 8 + column * 18, 142));
		}
	}

	@Override
	public boolean canInteractWith(EntityPlayer player) {
		return nautilus.isEntityAlive() && nautilus.worldObj == player.worldObj && nautilus.getDistanceToEntity(player) < MAX_DISTANCE;
	}

	@Override
	public ItemStack transferStackInSlot(EntityPlayer player, int index) {
		Slot slot = (Slot) inventorySlots.get(index);
		if (slot == null || !slot.getHasStack()) {
			return null;
		}
		ItemStack stack = slot.getStack();
		ItemStack original = stack.copy();
		if (index < NAUTILUS_SLOTS) {
			if (!mergeItemStack(stack, NAUTILUS_SLOTS, inventorySlots.size(), true)) {
				return null;
			}
		} else if (!equip(stack)) {
			return null;
		}
		if (stack.stackSize == 0) {
			slot.putStack(null);
		} else {
			slot.onSlotChanged();
		}
		return original;
	}

	/**
	 * Merging doesn't care about the limit of a slot.
	 */
	private boolean equip(ItemStack stack) {
		for (int i = 0; i < NAUTILUS_SLOTS; i++) {
			Slot slot = getSlot(i);
			if (slot.isItemValid(stack) && !slot.getHasStack()) {
				slot.putStack(stack.splitStack(1));
				return true;
			}
		}
		return false;
	}
}
