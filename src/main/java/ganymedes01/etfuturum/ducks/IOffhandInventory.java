package ganymedes01.etfuturum.ducks;

import net.minecraft.item.ItemStack;

/**
 * An InventoryPlayer with a stack for the off hand. While the off hand is used, its stack is in the selected slot, and that of the main hand
 * where the off hand has its own.
 */
public interface IOffhandInventory {

	/**
	 * @return What belongs to the off hand, wherever it is now
	 */
	ItemStack etfuturum$getOffhandStack();

	void etfuturum$setOffhandStack(ItemStack stack);

	/**
	 * @return What is in the hand that isn't used now, usually the off hand
	 */
	ItemStack etfuturum$getOtherStack();

	void etfuturum$setOtherStack(ItemStack stack);

	/**
	 * @return If the stack of the off hand is in the selected slot
	 */
	boolean etfuturum$isSwapped();

	/**
	 * @return If the hands have been swapped, false if they already were
	 */
	boolean etfuturum$beginSwap();

	void etfuturum$endSwap();
}
