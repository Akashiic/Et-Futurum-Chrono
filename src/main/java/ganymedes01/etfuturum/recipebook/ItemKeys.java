package ganymedes01.etfuturum.recipebook;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/**
 * An item and its damage in one number. The numbers of the items are the same on the server and on its clients, but not in other worlds.
 */
public final class ItemKeys {

	private ItemKeys() {
	}

	public static int get(ItemStack stack) {
		return Item.getIdFromItem(stack.getItem()) << 16 | (stack.getHasSubtypes() ? stack.getItemDamage() & 0xFFFF : 0);
	}

	public static int get(Item item, int damage) {
		return Item.getIdFromItem(item) << 16 | damage & 0xFFFF;
	}

	public static int getItemId(int key) {
		return key >>> 16;
	}

	public static Item getItem(int key) {
		return Item.getItemById(getItemId(key));
	}

	public static int getDamage(int key) {
		return key & 0xFFFF;
	}

	/**
	 * What is damaged, enchanted, named or has anything else inside of it is not spent by the recipe book.
	 */
	public static boolean canBeSpent(ItemStack stack) {
		return stack != null && stack.getItem() != null && stack.stackSize > 0 && !stack.isItemDamaged() && !stack.hasTagCompound();
	}
}
