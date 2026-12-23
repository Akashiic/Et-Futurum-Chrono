package ganymedes01.etfuturum.blocks.itemblocks;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

/**
 * Can be worn instead of a helmet.
 */
public class ItemBlockMobHead extends ItemBlock {

	private static final int HELMET = 0;

	public ItemBlockMobHead(Block block) {
		super(block);
	}

	@Override
	public boolean isValidArmor(ItemStack stack, int armorType, Entity entity) {
		return armorType == HELMET;
	}
}
