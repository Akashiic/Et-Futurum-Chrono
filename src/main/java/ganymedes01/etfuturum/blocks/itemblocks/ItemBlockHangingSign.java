package ganymedes01.etfuturum.blocks.itemblocks;

import ganymedes01.etfuturum.blocks.BlockHangingSign;
import ganymedes01.etfuturum.compat.CompatBelowCore;
import ganymedes01.etfuturum.tileentities.TileEntityHangingSign;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class ItemBlockHangingSign extends ItemBlock {

	public ItemBlockHangingSign(Block block) {
		super(block);
		setMaxStackSize(16);
	}

	@Override
	public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
		if (!world.getBlock(x, y, z).isReplaceable(world, x, y, z)) {
			ForgeDirection direction = ForgeDirection.getOrientation(side);
			x += direction.offsetX;
			y += direction.offsetY;
			z += direction.offsetZ;
			if (!world.getBlock(x, y, z).isReplaceable(world, x, y, z)) {
				return false;
			}
		}
		if (y < CompatBelowCore.getMinY(world) || y >= world.getHeight() || !player.canPlayerEdit(x, y, z, side, stack)) {
			return false;
		}
		BlockHangingSign block = (BlockHangingSign) field_150939_a;
		boolean placed = side == 0
				? block.placeOnCeiling(world, x, y, z, player) || block.placeOnWall(world, x, y, z, side, player)
				: block.placeOnWall(world, x, y, z, side, player) || block.placeOnCeiling(world, x, y, z, player);
		if (!placed) {
			return false;
		}
		Block.SoundType sound = block.stepSound;
		world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, sound.func_150496_b()/*getPlaceSound*/, (sound.getVolume() + 1) / 2, sound.getPitch() * 0.8F);
		stack.stackSize--;
		if (!world.isRemote && world.getTileEntity(x, y, z) instanceof TileEntityHangingSign sign) {
			VibrationManager.emit(world, VibrationEvent.BLOCK_PLACE, x + 0.5D, y + 0.5D, z + 0.5D, player, block);
			sign.startEditing(player, TileEntityHangingSign.FRONT);
		}
		return true;
	}

	@Override
	public boolean func_150936_a/*canPlaceItemBlockOnSide*/(World world, int x, int y, int z, int side, EntityPlayer player, ItemStack stack) {
		return true;
	}
}
