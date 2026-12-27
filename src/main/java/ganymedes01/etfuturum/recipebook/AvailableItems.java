package ganymedes01.etfuturum.recipebook;

import net.minecraft.item.ItemStack;

import java.util.Arrays;

/**
 * What a player has for recipes, in the inventory and in the slots of the grid.
 */
public final class AvailableItems {

	private static final int MAX_AMOUNT = 64;

	private int[] keys = new int[48];
	private int[] counts = new int[48];
	private int size;

	public void add(ItemStack stack) {
		if (!ItemKeys.canBeSpent(stack)) {
			return;
		}
		int key = ItemKeys.get(stack);
		for (int i = 0; i < size; i++) {
			if (keys[i] == key) {
				counts[i] += stack.stackSize;
				return;
			}
		}
		if (size == keys.length) {
			keys = Arrays.copyOf(keys, size * 2);
			counts = Arrays.copyOf(counts, size * 2);
		}
		keys[size] = key;
		counts[size++] = stack.stackSize;
	}

	public int size() {
		return size;
	}

	public int getKey(int index) {
		return keys[index];
	}

	/**
	 * @return The item to use for each ingredient, 0 where there is none, or null if there are not enough items to do the recipe that many times.
	 */
	public int[] choose(BookRecipe recipe, int amount) {
		int ingredients = recipe.ingredients.size();
		int[] left = new int[size];
		for (int i = 0; i < size; i++) {
			left[i] = counts[i] / amount;
		}
		int[] chosen = new int[ingredients];
		Arrays.fill(chosen, -1);
		for (int i = 0; i < ingredients; i++) {
			if (recipe.ingredients.get(i) != null && !choose(recipe, i, chosen, left, new boolean[size])) {
				return null;
			}
		}
		for (int i = 0; i < ingredients; i++) {
			chosen[i] = chosen[i] < 0 ? 0 : keys[chosen[i]];
		}
		return chosen;
	}

	/**
	 * When what an ingredient needs is all taken, the others that took it look for something else.
	 */
	private boolean choose(BookRecipe recipe, int ingredient, int[] chosen, int[] left, boolean[] tried) {
		for (int i = 0; i < size; i++) {
			if (tried[i] || !recipe.accepts(ingredient, keys[i])) {
				continue;
			}
			tried[i] = true;
			if (left[i] > 0) {
				left[i]--;
				chosen[ingredient] = i;
				return true;
			}
			for (int other = 0; other < chosen.length; other++) {
				if (chosen[other] == i && choose(recipe, other, chosen, left, tried)) {
					chosen[ingredient] = i;
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * @return How many times the recipe can be done, up to one stack.
	 */
	public int getMaxAmount(BookRecipe recipe) {
		int min = 0;
		int max = MAX_AMOUNT;
		while (min < max) {
			int middle = (min + max + 1) / 2;
			if (choose(recipe, middle) != null) {
				min = middle;
			} else {
				max = middle - 1;
			}
		}
		return min;
	}
}
