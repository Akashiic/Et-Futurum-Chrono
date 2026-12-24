package ganymedes01.etfuturum.inventory;

import ganymedes01.etfuturum.entities.EntityLlama;
import ganymedes01.etfuturum.inventory.slot.SlotLimited;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerLlama extends Container {

	private static final double MAX_DISTANCE = 8;

	public final EntityLlama llama;
	public final int columns;
	private final int llamaSlots;

	/**
	 * @param columns Of the chest, as the server knows them
	 */
	public ContainerLlama(InventoryPlayer playerInventory, EntityLlama llama, int columns) {
		this.llama = llama;
		this.columns = columns;
		llamaSlots = EntityLlama.FIRST_CHEST_SLOT + columns * EntityLlama.CHEST_ROWS;
		IInventory inventory = llama.getInventory();
		addSlotToContainer(new SlotLimited(inventory, EntityLlama.CARPET_SLOT, 8, 36, EntityLlama::isCarpet) {
			@Override
			public int getSlotStackLimit() {
				return 1;
			}
		});
		for (int row = 0; row < EntityLlama.CHEST_ROWS; row++) {
			for (int column = 0; column < columns; column++) {
				addSlotToContainer(new Slot(inventory, EntityLlama.FIRST_CHEST_SLOT + column + row * columns, 80 + column * 18, 18 + row * 18));
			}
		}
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
		return llama.isEntityAlive() && llama.worldObj == player.worldObj && llama.getInventoryColumns() == columns && llama.getDistanceToEntity(player) < MAX_DISTANCE;
	}

	@Override
	public ItemStack transferStackInSlot(EntityPlayer player, int index) {
		Slot slot = (Slot) inventorySlots.get(index);
		if (slot == null || !slot.getHasStack()) {
			return null;
		}
		ItemStack stack = slot.getStack();
		ItemStack original = stack.copy();
		if (index < llamaSlots) {
			if (!mergeItemStack(stack, llamaSlots, inventorySlots.size(), true)) {
				return null;
			}
		} else {
			Slot carpet = getSlot(EntityLlama.CARPET_SLOT);
			if (carpet.isItemValid(stack) && !carpet.getHasStack()) {
				//Merging doesn't care about the limit of a slot
				carpet.putStack(stack.splitStack(1));
			} else if (columns == 0 || !mergeItemStack(stack, EntityLlama.FIRST_CHEST_SLOT, llamaSlots, false)) {
				return null;
			}
		}
		if (stack.stackSize == 0) {
			slot.putStack(null);
		} else {
			slot.onSlotChanged();
		}
		return original;
	}
}
