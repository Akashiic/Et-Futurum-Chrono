package ganymedes01.etfuturum.blocks.itemblocks;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

/**
 * Can only be placed on the surface of water, like lily pads.
 */
public class ItemBlockFrogspawn extends ItemBlock {

	private static final int TOP = 1;

	public ItemBlockFrogspawn(Block block) {
		super(block);
	}

	@Override
	public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
		return false; //The block that was clicked can be below the water
	}

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		MovingObjectPosition target = getMovingObjectPositionFromPlayer(world, player, true);
		if (target == null || target.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) {
			return stack;
		}
		int x = target.blockX;
		int y = target.blockY + 1;
		int z = target.blockZ;
		if (world.canMineBlock(player, x, y, z) && player.canPlayerEdit(x, y, z, target.sideHit, stack) && field_150939_a/*blockInstance*/.canPlaceBlockAt(world, x, y, z)
				&& placeBlockAt(stack, player, world, x, y, z, TOP, 0.5F, 0, 0.5F, 0)) {
			Block.SoundType sound = field_150939_a/*blockInstance*/.stepSound;
			world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, sound.func_150496_b()/*getPlaceSound*/, (sound.getVolume() + 1) / 2, sound.getPitch() * 0.8F);
			if (!player.capabilities.isCreativeMode) {
				stack.stackSize--;
			}
			player.swingItem();
		}
		return stack;
	}
}
