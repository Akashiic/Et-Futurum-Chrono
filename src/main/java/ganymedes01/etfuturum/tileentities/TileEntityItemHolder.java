package ganymedes01.etfuturum.tileentities;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.common.util.Constants;

/**
 * Base for tile entities that hold items the client can see. Hoppers can use them.
 */
public abstract class TileEntityItemHolder extends TileEntitySynced implements IInventory {

	protected final ItemStack[] items;

	protected TileEntityItemHolder(int size) {
		items = new ItemStack[size];
	}

	/**
	 * Called on both sides when the item in a slot has changed.
	 */
	protected void onSlotChanged(int slot) {
	}

	@Override
	public void markDirty() {
		super.markDirty();
		if (worldObj != null && !worldObj.isRemote) {
			worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
		}
	}

	@Override
	public void markForSync() {
		markDirty();
	}

	/**
	 * Drops everything, for when the block is broken.
	 */
	public void dropItems() {
		for (int i = 0; i < items.length; i++) {
			dropItem(items[i]);
			items[i] = null;
		}
	}

	@Override
	public int getSizeInventory() {
		return items.length;
	}

	@Override
	public ItemStack getStackInSlot(int slot) {
		return items[slot];
	}

	@Override
	public ItemStack decrStackSize(int slot, int count) {
		ItemStack stack = items[slot];
		if (stack == null) {
			return null;
		}
		if (stack.stackSize > count) {
			stack = stack.splitStack(count);
		} else {
			items[slot] = null;
		}
		onSlotChanged(slot);
		markDirty();
		return stack;
	}

	@Override
	public ItemStack getStackInSlotOnClosing(int slot) {
		return null;
	}

	@Override
	public void setInventorySlotContents(int slot, ItemStack stack) {
		items[slot] = stack;
		if (stack != null && stack.stackSize > getInventoryStackLimit()) {
			stack.stackSize = getInventoryStackLimit();
		}
		onSlotChanged(slot);
		markDirty();
	}

	@Override
	public String getInventoryName() {
		return getBlockType().getUnlocalizedName() + ".name";
	}

	@Override
	public boolean hasCustomInventoryName() {
		return false;
	}

	@Override
	public int getInventoryStackLimit() {
		return 64;
	}

	@Override
	public boolean isUseableByPlayer(EntityPlayer player) {
		return worldObj.getTileEntity(xCoord, yCoord, zCoord) == this && player.getDistanceSq(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D) <= 64;
	}

	@Override
	public void openInventory() {
	}

	@Override
	public void closeInventory() {
	}

	@Override
	public boolean isItemValidForSlot(int slot, ItemStack stack) {
		return true;
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		NBTTagList list = new NBTTagList();
		for (int i = 0; i < items.length; i++) {
			if (items[i] != null) {
				NBTTagCompound tag = new NBTTagCompound();
				tag.setByte("Slot", (byte) i);
				items[i].writeToNBT(tag);
				list.appendTag(tag);
			}
		}
		nbt.setTag("Items", list);
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		for (int i = 0; i < items.length; i++) {
			items[i] = null;
		}
		NBTTagList list = nbt.getTagList("Items", Constants.NBT.TAG_COMPOUND);
		for (int i = 0; i < list.tagCount(); i++) {
			NBTTagCompound tag = list.getCompoundTagAt(i);
			int slot = tag.getByte("Slot");
			if (slot >= 0 && slot < items.length) {
				items[slot] = ItemStack.loadItemStackFromNBT(tag);
			}
		}
	}
}
