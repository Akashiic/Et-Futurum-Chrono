package ganymedes01.etfuturum.items;

import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;

/**
 * Only differs by the color of its name.
 */
public class ItemUncommon extends BaseItem {

	public ItemUncommon(String name) {
		super(name);
	}

	@Override
	public EnumRarity getRarity(ItemStack stack) {
		return EnumRarity.uncommon;
	}
}
