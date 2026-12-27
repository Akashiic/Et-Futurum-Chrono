package ganymedes01.etfuturum.recipebook;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/**
 * Moves the ingredients of a recipe from the inventory to the slots where it is made. Only on the server.
 */
final class RecipePlacer {

	private final EntityPlayerMP player;
	private final InventoryPlayer inventory;
	private final RecipeGrid grid;

	private RecipePlacer(EntityPlayerMP player, RecipeGrid grid) {
		this.player = player;
		this.inventory = player.inventory;
		this.grid = grid;
	}

	/**
	 * @param all Puts as many ingredients as possible instead of only one more.
	 * @return false if the player does not have what the recipe needs
	 */
	static boolean place(EntityPlayerMP player, RecipeGrid grid, BookRecipe recipe, boolean all) {
		RecipePlacer placer = new RecipePlacer(player, grid);
		if (!player.capabilities.isCreativeMode && !placer.canClear()) {
			return true;
		}
		AvailableItems available = grid.getAvailableItems(player);
		int max = available.getMaxAmount(recipe);
		if (max == 0) {
			placer.clear();
			return false;
		}
		placer.place(recipe, available, max, all);
		return true;
	}

	private void place(BookRecipe recipe, AvailableItems available, int max, boolean all) {
		int amount = 1;
		if (all) {
			amount = max;
		} else if (grid.hasRecipe(recipe, player.worldObj)) {
			int smallest = Integer.MAX_VALUE;
			for (Slot slot : grid.slots) {
				if (slot.getHasStack()) {
					smallest = Math.min(smallest, slot.getStack().stackSize);
				}
			}
			amount = smallest + 1;
			if (amount > max) {
				return;
			}
		}
		int[] items = available.choose(recipe, amount);
		int limit = amount;
		for (int i = 0; i < items.length; i++) {
			if (recipe.ingredients.get(i) != null) {
				limit = Math.min(limit, new ItemStack(ItemKeys.getItem(items[i]), 1, ItemKeys.getDamage(items[i])).getMaxStackSize());
			}
		}
		if (limit < amount) {
			items = available.choose(recipe, limit);
		}
		clear();
		int[] slots = recipe.getGridSlots(grid.width, grid.height);
		for (int i = 0; i < items.length; i++) {
			if (recipe.ingredients.get(i) != null) {
				ItemStack stack = take(items[i], limit);
				if (stack == null) {
					return;
				}
				grid.slots[slots[i]].putStack(stack);
			}
		}
	}

	private ItemStack take(int key, int amount) {
		ItemStack taken = null;
		for (int i = 0; i < inventory.mainInventory.length && amount > 0; i++) {
			ItemStack stack = inventory.mainInventory[i];
			if (ItemKeys.canBeSpent(stack) && ItemKeys.get(stack) == key) {
				ItemStack part = inventory.decrStackSize(i, Math.min(amount, stack.stackSize));
				amount -= part.stackSize;
				if (taken == null) {
					taken = part;
				} else {
					taken.stackSize += part.stackSize;
				}
			}
		}
		return taken;
	}

	private void clear() {
		for (Slot slot : grid.slots) {
			ItemStack stack = slot.getStack();
			if (stack != null) {
				slot.putStack(null);
				if (!inventory.addItemStackToInventory(stack) && stack.stackSize > 0) {
					player.dropPlayerItemWithRandomChoice(stack, false);
				}
			}
		}
	}

	/**
	 * Whether what is in the slots now fits in the inventory.
	 */
	private boolean canClear() {
		ItemStack[] stacks = new ItemStack[inventory.mainInventory.length];
		for (int i = 0; i < stacks.length; i++) {
			stacks[i] = ItemStack.copyItemStack(inventory.mainInventory[i]);
		}
		for (Slot slot : grid.slots) {
			ItemStack stack = ItemStack.copyItemStack(slot.getStack());
			if (stack != null && !insert(stacks, stack)) {
				return false;
			}
		}
		return true;
	}

	private static boolean insert(ItemStack[] stacks, ItemStack stack) {
		for (ItemStack other : stacks) {
			if (other != null && other.isStackable() && other.isItemEqual(stack) && ItemStack.areItemStackTagsEqual(other, stack)) {
				int moved = Math.min(stack.stackSize, other.getMaxStackSize() - other.stackSize);
				if (moved > 0) {
					other.stackSize += moved;
					stack.stackSize -= moved;
				}
			}
		}
		for (int i = 0; i < stacks.length && stack.stackSize > 0; i++) {
			if (stacks[i] == null) {
				stacks[i] = stack.copy();
				stack.stackSize = 0;
			}
		}
		return stack.stackSize == 0;
	}
}
