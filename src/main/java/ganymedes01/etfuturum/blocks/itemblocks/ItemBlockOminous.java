package ganymedes01.etfuturum.blocks.itemblocks;

import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

/**
 * For blocks with an ominous variant, which has the damage 1.
 */
public class ItemBlockOminous extends ItemBlock {

	public ItemBlockOminous(Block block) {
		super(block);
		setHasSubtypes(true);
		setMaxDamage(0);
	}

	@Override
	public String getUnlocalizedName(ItemStack stack) {
		return stack.getItemDamage() == 1 ? super.getUnlocalizedName(stack) + "_ominous" : super.getUnlocalizedName(stack);
	}
}
