package ganymedes01.etfuturum.blocks.itemblocks;

import ganymedes01.etfuturum.blocks.BlockScaffolding;
import ganymedes01.etfuturum.compat.CompatBelowCore;
import ganymedes01.etfuturum.core.utils.HorizontalFacing;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * When it is used on a scaffolding it goes to the end of the tower or of the row.
 */
public class ItemBlockScaffolding extends ItemBlock {

	public ItemBlockScaffolding(Block block) {
		super(block);
	}

	@Override
	public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
		if (world.getBlock(x, y, z) != field_150939_a) {
			return super.onItemUse(stack, player, world, x, y, z, side, hitX, hitY, hitZ);
		}
		ForgeDirection direction = ForgeDirection.UP;
		if (player.isSneaking()) {
			direction = ForgeDirection.getOrientation(side);
		} else if (side == 1) {
			direction = HorizontalFacing.getDirection(HorizontalFacing.getFacingTowards(player) + 2);
		}
		for (int distance = 0; distance < BlockScaffolding.MAX_DISTANCE; ) {
			x += direction.offsetX;
			y += direction.offsetY;
			z += direction.offsetZ;
			if (y < CompatBelowCore.getMinY(world) || y >= world.getHeight()) {
				return false;
			}
			Block block = world.getBlock(x, y, z);
			if (block != field_150939_a) {
				return block.isReplaceable(world, x, y, z) && field_150939_a.canPlaceBlockAt(world, x, y, z)
						&& super.onItemUse(stack, player, world, x - direction.offsetX, y - direction.offsetY, z - direction.offsetZ, direction.ordinal(), hitX, hitY, hitZ);
			}
			if (direction.offsetY == 0) {
				distance++;
			}
		}
		return false;
	}

	@Override
	public boolean func_150936_a/*canPlaceItemBlockOnSide*/(World world, int x, int y, int z, int side, EntityPlayer player, ItemStack stack) {
		return world.getBlock(x, y, z) == field_150939_a || super.func_150936_a(world, x, y, z, side, player, stack);
	}
}
