package ganymedes01.etfuturum.tileentities;

import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public class TileEntityChiseledBookshelf extends TileEntityItemHolder {

	private static final int SIZE = 6;

	private int lastSlot = -1;

	public TileEntityChiseledBookshelf() {
		super(SIZE);
	}

	/**
	 * @return A bit for each slot that has a book
	 */
	public int getBooks() {
		int books = 0;
		for (int i = 0; i < SIZE; i++) {
			if (items[i] != null) {
				books |= 1 << i;
			}
		}
		return books;
	}

	/**
	 * @return The slot that was changed the last time, or -1
	 */
	public int getLastSlot() {
		return lastSlot;
	}

	@Override
	protected void onSlotChanged(int slot) {
		lastSlot = slot;
	}

	@Override
	public int getInventoryStackLimit() {
		return 1;
	}

	@Override
	public boolean isItemValidForSlot(int slot, ItemStack stack) {
		Item item = stack.getItem();
		return items[slot] == null && (item == Items.book || item == Items.writable_book || item == Items.written_book || item == Items.enchanted_book);
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		nbt.setInteger("last_interacted_slot", lastSlot);
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		lastSlot = nbt.hasKey("last_interacted_slot") ? nbt.getInteger("last_interacted_slot") : -1;
	}
}
