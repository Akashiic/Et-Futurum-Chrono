package ganymedes01.etfuturum.entities.villager.routine;

import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.entities.villager.VillagerJob;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.common.util.Constants;

import java.util.function.Predicate;

/**
 * What a villager carries: food for itself and others, and what a farmer needs.
 */
final class VillagerInventory {

	private static final int SIZE = 8;
	private static final int BONE_MEAL_META = 15;

	private final ItemStack[] slots = new ItemStack[SIZE];

	static boolean isBoneMeal(ItemStack stack) {
		return stack.getItem() == Items.dye && stack.getItemDamage() == BONE_MEAL_META;
	}

	private static boolean is(ItemStack stack, ModItems item) {
		return item.isEnabled() && stack.getItem() == item.get();
	}

	static boolean isBeetrootSeed(ItemStack stack) {
		return is(stack, ModItems.BEETROOT_SEEDS);
	}

	/**
	 * @return How much one of it counts, 0 if villagers don't eat it
	 */
	static int getFoodValue(ItemStack stack) {
		Item item = stack.getItem();
		if (item == Items.bread) {
			return 4;
		}
		return item == Items.potato || item == Items.carrot || is(stack, ModItems.BEETROOT) ? 1 : 0;
	}

	static boolean isSeed(ItemStack stack) {
		Item item = stack.getItem();
		return item == Items.wheat_seeds || item == Items.potato || item == Items.carrot || isBeetrootSeed(stack) || is(stack, ModItems.TORCHFLOWER_SEEDS) || is(stack, ModItems.PITCHER_POD);
	}

	/**
	 * @return If others give it to somebody with that job
	 */
	static boolean isRequested(ItemStack stack, VillagerJob job) {
		return job == VillagerJob.FARMER && (stack.getItem() == Items.wheat || stack.getItem() == Items.wheat_seeds || isBeetrootSeed(stack) || isBoneMeal(stack));
	}

	static boolean isWanted(ItemStack stack, VillagerJob job) {
		return stack.getItem() != null && (getFoodValue(stack) > 0 || isSeed(stack) || stack.getItem() == Items.wheat || isRequested(stack, job));
	}

	private static boolean canStack(ItemStack a, ItemStack b) {
		return a.isItemEqual(b) && ItemStack.areItemStackTagsEqual(a, b);
	}

	boolean canAdd(ItemStack stack) {
		for (ItemStack slot : slots) {
			if (slot == null || canStack(slot, stack) && slot.stackSize < slot.getMaxStackSize()) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Takes as much as there is space for off that stack.
	 */
	void add(ItemStack stack) {
		for (ItemStack slot : slots) {
			if (slot != null && canStack(slot, stack)) {
				int count = Math.min(stack.stackSize, slot.getMaxStackSize() - slot.stackSize);
				if (count > 0) {
					slot.stackSize += count;
					stack.stackSize -= count;
				}
			}
		}
		for (int i = 0; i < SIZE && stack.stackSize > 0; i++) {
			if (slots[i] == null) {
				slots[i] = stack.splitStack(Math.min(stack.stackSize, stack.getMaxStackSize()));
			}
		}
	}

	int count(Predicate<ItemStack> filter) {
		int count = 0;
		for (ItemStack slot : slots) {
			if (slot != null && filter.test(slot)) {
				count += slot.stackSize;
			}
		}
		return count;
	}

	int getFood() {
		int food = 0;
		for (ItemStack slot : slots) {
			if (slot != null) {
				food += slot.stackSize * getFoodValue(slot);
			}
		}
		return food;
	}

	/**
	 * @return One of it, or null
	 */
	ItemStack takeOne(Predicate<ItemStack> filter) {
		for (int i = 0; i < SIZE; i++) {
			if (slots[i] != null && filter.test(slots[i])) {
				return take(i, 1);
			}
		}
		return null;
	}

	void remove(Predicate<ItemStack> filter, int count) {
		for (int i = 0; i < SIZE && count > 0; i++) {
			if (slots[i] != null && filter.test(slots[i])) {
				count -= take(i, count).stackSize;
			}
		}
	}

	private ItemStack take(int slot, int count) {
		ItemStack taken = slots[slot].splitStack(Math.min(count, slots[slot].stackSize));
		if (slots[slot].stackSize <= 0) {
			slots[slot] = null;
		}
		return taken;
	}

	/**
	 * @return The part of a big stack to give away, or null
	 */
	ItemStack takeHalfStack(Predicate<ItemStack> filter) {
		for (int i = 0; i < SIZE; i++) {
			if (slots[i] != null && filter.test(slots[i])) {
				int count = slots[i].stackSize;
				if (count > slots[i].getMaxStackSize() / 2) {
					return take(i, count / 2);
				} else if (count > 24) {
					return take(i, count - 24);
				}
			}
		}
		return null;
	}

	NBTTagList writeToNBT() {
		NBTTagList list = new NBTTagList();
		for (ItemStack slot : slots) {
			if (slot != null) {
				list.appendTag(slot.writeToNBT(new NBTTagCompound()));
			}
		}
		return list;
	}

	void readFromNBT(NBTTagCompound nbt, String name) {
		NBTTagList list = nbt.getTagList(name, Constants.NBT.TAG_COMPOUND);
		for (int i = 0; i < SIZE; i++) {
			slots[i] = i < list.tagCount() ? ItemStack.loadItemStackFromNBT(list.getCompoundTagAt(i)) : null;
		}
	}
}
