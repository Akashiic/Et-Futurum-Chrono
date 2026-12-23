package ganymedes01.etfuturum.blocks.itemblocks;

import ganymedes01.etfuturum.core.utils.helpers.OperatorBlocks;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * Can only be placed by operators in creative mode.
 */
public class ItemBlockOperator extends ItemBlock {

	public ItemBlockOperator(Block block) {
		super(block);
	}

	@Override
	public boolean placeBlockAt(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int metadata) {
		if (world.isRemote ? !player.capabilities.isCreativeMode : !OperatorBlocks.checkCanUse(player)) {
			return false;
		}
		return super.placeBlockAt(stack, player, world, x, y, z, side, hitX, hitY, hitZ, metadata);
	}

	@Override
	public EnumRarity getRarity(ItemStack stack) {
		return EnumRarity.epic;
	}
}
