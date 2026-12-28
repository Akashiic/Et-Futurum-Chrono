package ganymedes01.etfuturum.blocks.itemblocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.items.ItemPotterySherd;
import ganymedes01.etfuturum.tileentities.TileEntityDecoratedPot;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

import java.util.List;

public class ItemBlockDecoratedPot extends ItemBlock {

	/** The front is the most interesting one. */
	private static final int[] TOOLTIP_ORDER = {3, 1, 2, 0};

	public ItemBlockDecoratedPot(Block block) {
		super(block);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void addInformation(ItemStack stack, EntityPlayer player, List<String> tooltip, boolean advanced) {
		if (stack.hasTagCompound() || ConfigFunctions.enableModernTooltips) {
			String[] sherds = TileEntityDecoratedPot.readSherds(stack.getTagCompound());
			if (ConfigFunctions.enableModernTooltips) {
				tooltip.add("");
			}
			for (int side : TOOLTIP_ORDER) {
				tooltip.add(ItemPotterySherd.getItem(sherds[side]).getDisplayName());
			}
		}
	}
}
