package ganymedes01.etfuturum.items;

import net.minecraft.item.ItemStack;

/**
 * Is eaten twice as fast as other food.
 */
public class ItemDriedKelp extends BaseFood {

	public ItemDriedKelp() {
		super(1, 0.3F, false);
		setNames("dried_kelp");
	}

	@Override
	public int getMaxItemUseDuration(ItemStack stack) {
		return super.getMaxItemUseDuration(stack) / 2;
	}
}
