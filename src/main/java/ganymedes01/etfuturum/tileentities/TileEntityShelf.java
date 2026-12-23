package ganymedes01.etfuturum.tileentities;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public class TileEntityShelf extends TileEntityItemHolder {

	public static final int SIZE = 3;

	private boolean connectedLeft;
	private boolean connectedRight;

	public TileEntityShelf() {
		super(SIZE);
	}

	/**
	 * Puts an item into a slot without an update.
	 *
	 * @return The item that was there before
	 */
	public ItemStack swap(int slot, ItemStack stack) {
		ItemStack previous = items[slot];
		items[slot] = stack;
		return previous;
	}

	/**
	 * @return If it is in a row with the shelf to its left, for someone who looks at the front
	 */
	public boolean isConnectedLeft() {
		return connectedLeft;
	}

	public boolean isConnectedRight() {
		return connectedRight;
	}

	public void setConnected(boolean left, boolean right) {
		if (connectedLeft != left || connectedRight != right) {
			connectedLeft = left;
			connectedRight = right;
			markForSync();
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		nbt.setBoolean("connected_left", connectedLeft);
		nbt.setBoolean("connected_right", connectedRight);
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		connectedLeft = nbt.getBoolean("connected_left");
		connectedRight = nbt.getBoolean("connected_right");
	}
}
