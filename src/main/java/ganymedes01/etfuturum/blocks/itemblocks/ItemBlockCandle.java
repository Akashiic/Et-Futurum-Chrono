package ganymedes01.etfuturum.blocks.itemblocks;

import ganymedes01.etfuturum.blocks.BlockCandle;
import ganymedes01.etfuturum.blocks.BlockCandleCake;
import ganymedes01.etfuturum.client.BlockPlacementPacket;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * Can be put on a cake that is still whole.
 */
public class ItemBlockCandle extends ItemBlock {

	public ItemBlockCandle(Block block) {
		super(block);
	}

	@Override
	public boolean onItemUseFirst(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
		if (player.isSneaking() || !player.capabilities.allowEdit || world.getBlock(x, y, z) != Blocks.cake || world.getBlockMetadata(x, y, z) != 0) {
			return false;
		}
		if (world.isRemote) {
			BlockPlacementPacket.send(stack, x, y, z, side, hitX, hitY, hitZ);
			return true;
		}
		BlockCandleCake.place(world, x, y, z, ((BlockCandle) field_150939_a).getColor());
		world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":block.cake.add_candle", 1, 1);
		VibrationManager.emit(world, VibrationEvent.BLOCK_CHANGE, x + 0.5D, y + 0.5D, z + 0.5D, player, world.getBlock(x, y, z));
		if (!player.capabilities.isCreativeMode) {
			stack.stackSize--;
		}
		return true;
	}
}
