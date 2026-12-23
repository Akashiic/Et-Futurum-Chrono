package ganymedes01.etfuturum.inventory;

import ganymedes01.etfuturum.tileentities.TileEntityCrafter;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryCraftResult;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerCrafter extends Container {

	private static final int INVENTORY_START = TileEntityCrafter.SLOTS;
	private static final int INVENTORY_END = INVENTORY_START + 36;
	private static final int TRIGGERED_DATA = TileEntityCrafter.SLOTS;
	private static final int DATA_COUNT = TRIGGERED_DATA + 1;

	private final TileEntityCrafter crafter;
	private final IInventory result = new InventoryCraftResult();
	private final int[] sentData = new int[DATA_COUNT];
	private final boolean[] disabledSlots = new boolean[TileEntityCrafter.SLOTS];
	private boolean triggered;
	private int lastChanges = -1;

	public ContainerCrafter(InventoryPlayer inventory, TileEntityCrafter crafter) {
		this.crafter = crafter;
		for (int row = 0; row < 3; row++) {
			for (int column = 0; column < 3; column++) {
				addSlotToContainer(new CrafterSlot(crafter, column + row * 3, 26 + column * 18, 17 + row * 18));
			}
		}
		for (int row = 0; row < 3; row++) {
			for (int column = 0; column < 9; column++) {
				addSlotToContainer(new Slot(inventory, column + row * 9 + 9, 8 + column * 18, 84 + row * 18));
			}
		}
		for (int column = 0; column < 9; column++) {
			addSlotToContainer(new Slot(inventory, column, 8 + column * 18, 142));
		}
		addSlotToContainer(new ResultSlot(result, 0, 134, 35));
		readSlots();
	}

	private void readSlots() {
		for (int slot = 0; slot < disabledSlots.length; slot++) {
			disabledSlots[slot] = crafter.isSlotDisabled(slot);
		}
		triggered = crafter.isTriggered();
	}

	public boolean isSlotDisabled(int slot) {
		return disabledSlots[slot];
	}

	public boolean isTriggered() {
		return triggered;
	}

	/**
	 * Changes it only for the player that sees this, the server is told with {@link #getButton(int, boolean)}.
	 */
	public void setSlotDisabled(int slot, boolean disabled) {
		disabledSlots[slot] = disabled;
	}

	/**
	 * @return The number that has to be sent to the server to change a slot
	 */
	public static int getButton(int slot, boolean disabled) {
		return slot + (disabled ? TileEntityCrafter.SLOTS : 0);
	}

	@Override
	public boolean enchantItem(EntityPlayer player, int button) {
		if (button < 0 || button >= TileEntityCrafter.SLOTS * 2) {
			return false;
		}
		int slot = button % TileEntityCrafter.SLOTS;
		crafter.setSlotDisabled(slot, button >= TileEntityCrafter.SLOTS);
		disabledSlots[slot] = crafter.isSlotDisabled(slot);
		return true;
	}

	private int getData(int id) {
		return (id == TRIGGERED_DATA ? triggered : disabledSlots[id]) ? 1 : 0;
	}

	@Override
	public void addCraftingToCrafters(ICrafting player) {
		super.addCraftingToCrafters(player);
		for (int id = 0; id < DATA_COUNT; id++) {
			player.sendProgressBarUpdate(this, id, getData(id));
		}
	}

	@Override
	public void detectAndSendChanges() {
		if (!crafter.getWorldObj().isRemote && lastChanges != crafter.getChanges()) {
			lastChanges = crafter.getChanges();
			result.setInventorySlotContents(0, crafter.getResult());
			readSlots();
		}
		super.detectAndSendChanges();
		for (int id = 0; id < DATA_COUNT; id++) {
			int data = getData(id);
			if (sentData[id] != data) {
				sentData[id] = data;
				for (ICrafting player : crafters) {
					player.sendProgressBarUpdate(this, id, data);
				}
			}
		}
	}

	@Override
	public void updateProgressBar(int id, int value) {
		if (id == TRIGGERED_DATA) {
			triggered = value == 1;
		} else if (id >= 0 && id < disabledSlots.length) {
			disabledSlots[id] = value == 1;
		}
	}

	@Override
	public ItemStack transferStackInSlot(EntityPlayer player, int index) {
		Slot slot = inventorySlots.get(index);
		if (slot == null || !slot.getHasStack() || index >= INVENTORY_END) {
			return null;
		}
		ItemStack stack = slot.getStack();
		ItemStack original = stack.copy();
		if (index < INVENTORY_START) {
			if (!mergeItemStack(stack, INVENTORY_START, INVENTORY_END, true)) {
				return null;
			}
		} else if (!mergeIntoCrafter(stack)) {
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
	 * Stacks with the same item are filled first, and disabled slots are left out.
	 */
	private boolean mergeIntoCrafter(ItemStack stack) {
		boolean merged = false;
		for (int pass = 0; pass < 2; pass++) {
			for (int slot = 0; slot < TileEntityCrafter.SLOTS && stack.stackSize > 0; slot++) {
				if (!disabledSlots[slot] && inventorySlots.get(slot).getHasStack() == (pass == 0)) {
					merged |= mergeItemStack(stack, slot, slot + 1, false);
				}
			}
		}
		return merged;
	}

	@Override
	public boolean func_94530_a/*canMergeSlot*/(ItemStack stack, Slot slot) {
		return slot.inventory != result;
	}

	@Override
	public boolean canInteractWith(EntityPlayer player) {
		return crafter.isUseableByPlayer(player);
	}

	private class CrafterSlot extends Slot {

		private CrafterSlot(IInventory inventory, int slot, int x, int y) {
			super(inventory, slot, x, y);
		}

		@Override
		public boolean isItemValid(ItemStack stack) {
			return !disabledSlots[getSlotIndex()];
		}
	}

	/**
	 * Only shows what would be crafted.
	 */
	private static class ResultSlot extends Slot {

		private ResultSlot(IInventory inventory, int slot, int x, int y) {
			super(inventory, slot, x, y);
		}

		@Override
		public boolean isItemValid(ItemStack stack) {
			return false;
		}

		@Override
		public boolean canTakeStack(EntityPlayer player) {
			return false;
		}
	}
}
