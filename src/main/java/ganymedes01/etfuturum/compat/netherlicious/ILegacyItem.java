package ganymedes01.etfuturum.compat.netherlicious;

import net.minecraft.item.ItemStack;

/**
 * An item that takes the ID of one of Netherlicious until its stacks are converted.
 */
public interface ILegacyItem {

	/**
	 * Turns a stack of this item into the new item. The amount and the NBT stay the same.
	 * Stacks of items that have no replacement are left without an item, which Minecraft reads as an empty slot.
	 */
	void convert(ItemStack stack);
}
