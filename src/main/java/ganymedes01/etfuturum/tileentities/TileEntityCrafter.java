package ganymedes01.etfuturum.tileentities;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.nbt.NBTTagCompound;

public class TileEntityCrafter extends TileEntityItemHolder {

	public static final int SLOTS = 9;
	private static final int WIDTH = 3;
	private static final int CRAFTING_DURATION = 6;
	private static final int STATE_NORMAL = 0;
	private static final int STATE_TRIGGERED = 1;
	private static final int STATE_CRAFTING = 2;
	private static final Container NO_CONTAINER = new Container() {
		@Override
		public boolean canInteractWith(EntityPlayer player) {
			return false;
		}
	};

	private final boolean[] disabledSlots = new boolean[SLOTS];
	private boolean triggered;
	private int craftingTicks;
	private int changes;

	public TileEntityCrafter() {
		super(SLOTS);
	}

	public boolean isSlotDisabled(int slot) {
		return disabledSlots[slot];
	}

	/**
	 * Slots with items in them can't be disabled.
	 */
	public void setSlotDisabled(int slot, boolean disabled) {
		if (disabledSlots[slot] != disabled && !(disabled && items[slot] != null)) {
			disabledSlots[slot] = disabled;
			markDirty();
		}
	}

	public boolean isTriggered() {
		return triggered;
	}

	public void setTriggered(boolean triggered) {
		this.triggered = triggered;
		if (!triggered) {
			craftingTicks = 0;
		}
		markForSync();
	}

	public void startCrafting() {
		craftingTicks = CRAFTING_DURATION;
		markForSync();
	}

	/**
	 * @return The first index in {@link ganymedes01.etfuturum.client.model.quad.FurnitureModels#CRAFTER}
	 */
	public int getState() {
		return craftingTicks > 0 ? STATE_CRAFTING : triggered ? STATE_TRIGGERED : STATE_NORMAL;
	}

	/**
	 * @return A number that is different after every change of the content or the slots
	 */
	public int getChanges() {
		return changes;
	}

	/**
	 * @return A copy of the content that can be used for recipes
	 */
	public InventoryCrafting getGrid() {
		InventoryCrafting grid = new InventoryCrafting(NO_CONTAINER, WIDTH, WIDTH);
		for (int slot = 0; slot < SLOTS; slot++) {
			grid.setInventorySlotContents(slot, ItemStack.copyItemStack(items[slot]));
		}
		return grid;
	}

	/**
	 * @return What would be crafted, or null
	 */
	public ItemStack getResult() {
		return ItemStack.copyItemStack(CraftingManager.getInstance().findMatchingRecipe(getGrid(), worldObj));
	}

	/**
	 * Removes one item from each slot.
	 */
	public void consumeIngredients() {
		for (int slot = 0; slot < SLOTS; slot++) {
			if (items[slot] != null && --items[slot].stackSize <= 0) {
				items[slot] = null;
			}
		}
		markDirty();
	}

	public int getRedstoneSignal() {
		int signal = 0;
		for (int slot = 0; slot < SLOTS; slot++) {
			if (items[slot] != null || disabledSlots[slot]) {
				signal++;
			}
		}
		return signal;
	}

	/**
	 * Hoppers fill the slots evenly.
	 */
	@Override
	public boolean isItemValidForSlot(int slot, ItemStack stack) {
		if (disabledSlots[slot]) {
			return false;
		}
		ItemStack current = items[slot];
		if (current == null) {
			return true;
		}
		if (current.stackSize >= current.getMaxStackSize()) {
			return false;
		}
		for (int i = slot + 1; i < SLOTS; i++) {
			ItemStack other = items[i];
			if (!disabledSlots[i] && (other == null || other.stackSize < current.stackSize && other.isItemEqual(current) && ItemStack.areItemStackTagsEqual(other, current))) {
				return false;
			}
		}
		return true;
	}

	@Override
	public void markDirty() {
		changes++;
		super.markDirty();
	}

	@Override
	public boolean canUpdate() {
		return true;
	}

	@Override
	public void updateEntity() {
		if (!worldObj.isRemote && craftingTicks > 0 && --craftingTicks == 0) {
			markForSync();
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		int disabled = 0;
		for (int slot = 0; slot < SLOTS; slot++) {
			if (disabledSlots[slot]) {
				disabled |= 1 << slot;
			}
		}
		nbt.setShort("disabled_slots", (short) disabled);
		nbt.setBoolean("triggered", triggered);
		nbt.setByte("crafting_ticks_remaining", (byte) craftingTicks);
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		int disabled = nbt.getShort("disabled_slots");
		for (int slot = 0; slot < SLOTS; slot++) {
			disabledSlots[slot] = (disabled & 1 << slot) != 0;
		}
		triggered = nbt.getBoolean("triggered");
		craftingTicks = nbt.getByte("crafting_ticks_remaining");
	}
}
