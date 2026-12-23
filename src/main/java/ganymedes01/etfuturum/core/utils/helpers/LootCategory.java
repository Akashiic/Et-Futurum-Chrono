package ganymedes01.etfuturum.core.utils.helpers;

import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraftforge.common.ChestGenHooks;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Loot that isn't put in a chest. The categories are the ones of {@link ChestGenHooks}, so other mods can change them.
 */
public final class LootCategory {

	private static final int MAX_STACKS = 27;

	private LootCategory() {
	}

	/**
	 * @return The items of one roll, empty if nothing is in the category
	 */
	public static List<ItemStack> roll(String category, Random random) {
		List<ItemStack> result = new ArrayList<>();
		WeightedRandomChestContent[] items = ChestGenHooks.getItems(category, random);
		if (items.length == 0) {
			return result;
		}
		InventoryBasic inventory = new InventoryBasic("", false, MAX_STACKS);
		WeightedRandomChestContent.generateChestContents(random, items, inventory, 1);
		for (int slot = 0; slot < MAX_STACKS; slot++) {
			ItemStack stack = inventory.getStackInSlot(slot);
			if (stack != null) {
				result.add(stack);
			}
		}
		return result;
	}

	/**
	 * @return As many rolls as the category has for a chest
	 */
	public static List<ItemStack> rollAll(String category, Random random) {
		List<ItemStack> result = new ArrayList<>();
		for (int i = ChestGenHooks.getCount(category, random); i > 0; i--) {
			result.addAll(roll(category, random));
		}
		return result;
	}
}
