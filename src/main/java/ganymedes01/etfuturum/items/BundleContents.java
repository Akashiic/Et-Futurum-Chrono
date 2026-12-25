package ganymedes01.etfuturum.items;

import ganymedes01.etfuturum.blocks.itemblocks.ItemBlockShulkerBox;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.common.util.Constants;

import java.util.ArrayList;
import java.util.List;

/**
 * What is in a bundle, the last stack that was put in comes first. Changes are only kept after a call to save.
 */
public final class BundleContents {

	private static final String ITEMS = "Items";
	private static final String SELECTED = "SelectedItem";
	public static final int NONE_SELECTED = -1;

	private static final int MAX_SHOWN = 12;
	private static final int SHOWN_PER_ROW = 4;
	private static final double NESTED_BUNDLE_WEIGHT = 1 / 16D;
	/** For sums of fractions. */
	private static final double ROUNDING = 1.0E-6D;

	private final ItemStack bundle;
	private final List<ItemStack> items = new ArrayList<>();
	private int selected = NONE_SELECTED;

	public BundleContents(ItemStack bundle) {
		this.bundle = bundle;
		NBTTagCompound nbt = bundle.getTagCompound();
		if (nbt == null) {
			return;
		}
		NBTTagList list = nbt.getTagList(ITEMS, Constants.NBT.TAG_COMPOUND);
		for (int i = 0; i < list.tagCount(); i++) {
			ItemStack stack = ItemStack.loadItemStackFromNBT(list.getCompoundTagAt(i));
			if (stack != null && stack.stackSize > 0) {
				items.add(stack);
			}
		}
		if (nbt.hasKey(SELECTED)) {
			select(nbt.getInteger(SELECTED));
		}
	}

	public void save() {
		NBTTagCompound nbt = bundle.hasTagCompound() ? bundle.getTagCompound() : new NBTTagCompound();
		if (items.isEmpty()) {
			nbt.removeTag(ITEMS);
		} else {
			NBTTagList list = new NBTTagList();
			for (ItemStack stack : items) {
				list.appendTag(stack.writeToNBT(new NBTTagCompound()));
			}
			nbt.setTag(ITEMS, list);
		}
		if (selected == NONE_SELECTED) {
			nbt.removeTag(SELECTED);
		} else {
			nbt.setInteger(SELECTED, selected);
		}
		bundle.setTagCompound(nbt.hasNoTags() ? null : nbt);
	}

	public static boolean hasSelection(ItemStack bundle) {
		return bundle.hasTagCompound() && bundle.getTagCompound().hasKey(SELECTED);
	}

	public List<ItemStack> getItems() {
		return items;
	}

	public boolean isEmpty() {
		return items.isEmpty();
	}

	public int getSelected() {
		return selected;
	}

	/**
	 * @return Null if nothing is selected
	 */
	public ItemStack getSelectedItem() {
		return selected == NONE_SELECTED ? null : items.get(selected);
	}

	public void select(int index) {
		selected = index >= 0 && index < getShownCount() ? index : NONE_SELECTED;
	}

	/**
	 * The tooltip only has room for some of them, and its last row is always full if there are more.
	 */
	public int getShownCount() {
		int room = items.size() > MAX_SHOWN ? MAX_SHOWN - 1 : MAX_SHOWN;
		int lastRow = items.size() % SHOWN_PER_ROW;
		return Math.min(items.size(), lastRow == 0 ? room : room - (SHOWN_PER_ROW - lastRow));
	}

	/**
	 * @return 1 if it is full
	 */
	public double getWeight() {
		double weight = 0;
		for (ItemStack stack : items) {
			weight += getWeight(stack) * stack.stackSize;
		}
		return weight;
	}

	public boolean isFull() {
		return getWeight() >= 1 - ROUNDING;
	}

	private static double getWeight(ItemStack stack) {
		if (stack.getItem() instanceof ItemBundle) {
			return NESTED_BUNDLE_WEIGHT + new BundleContents(stack).getWeight();
		}
		return 1D / Math.max(1, Math.min(stack.getMaxStackSize(), 64));
	}

	/**
	 * @return How many of these fit
	 */
	public int getRoomFor(ItemStack stack) {
		if (stack.getItem() instanceof ItemBlockShulkerBox) {
			return 0;
		}
		return Math.min(stack.stackSize, Math.max((int) ((1 - getWeight()) / getWeight(stack) + ROUNDING), 0));
	}

	/**
	 * Takes as many as possible from the stack.
	 *
	 * @return How many were put in
	 */
	public int insert(ItemStack stack) {
		int amount = getRoomFor(stack);
		if (amount <= 0) {
			return 0;
		}
		selected = NONE_SELECTED;
		ItemStack added = stack.splitStack(amount);
		if (added.isStackable()) {
			for (int i = 0; i < items.size(); i++) {
				ItemStack other = items.get(i);
				if (other.isItemEqual(added) && ItemStack.areItemStackTagsEqual(other, added)) {
					added.stackSize += other.stackSize;
					items.remove(i);
					break;
				}
			}
		}
		items.add(0, added);
		return amount;
	}

	/**
	 * @return The selected stack or else the first one, or null
	 */
	public ItemStack removeOne() {
		if (items.isEmpty()) {
			return null;
		}
		ItemStack stack = items.remove(Math.max(selected, 0));
		selected = NONE_SELECTED;
		return stack;
	}
}
