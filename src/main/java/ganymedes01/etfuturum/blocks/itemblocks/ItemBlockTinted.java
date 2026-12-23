package ganymedes01.etfuturum.blocks.itemblocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

/**
 * Tints the flat icon of the item with the color of the block, which {@link ItemBlock} only does for icons that are cubes.
 */
public class ItemBlockTinted extends ItemBlock {

	public ItemBlockTinted(Block block) {
		super(block);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public int getColorFromItemStack(ItemStack stack, int pass) {
		return field_150939_a.getRenderColor(stack.getItemDamage());
	}
}
