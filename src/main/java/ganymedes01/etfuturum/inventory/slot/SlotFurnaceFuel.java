package ganymedes01.etfuturum.inventory.slot;

import ganymedes01.etfuturum.core.utils.FurnaceRules;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityFurnace;

/**
 * Only takes what burns, and one bucket for the water of sponges.
 */
public class SlotFurnaceFuel extends Slot {

	/** Containers ask if a stack is valid right before they ask for the limit, which doesn't know the stack */
	private boolean isForBucket;

	public SlotFurnaceFuel(IInventory inventory, int index, int x, int y) {
		super(inventory, index, x, y);
	}

	@Override
	public boolean isItemValid(ItemStack stack) {
		isForBucket = FurnaceRules.isBucket(stack);
		return isForBucket || TileEntityFurnace.isItemFuel(stack);
	}

	@Override
	public int getSlotStackLimit() {
		return isForBucket ? 1 : super.getSlotStackLimit();
	}
}
