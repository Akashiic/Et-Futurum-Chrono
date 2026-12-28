package ganymedes01.etfuturum.blocks.itemblocks;

import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.configuration.configs.ConfigSounds;
import ganymedes01.etfuturum.shapes.BlockSupport;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemDoor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class ItemBlockNewDoor extends ItemBlock {

	private static final int OPEN = 4;
	private static final int UPPER_HALF = 8;
	/** In the metadata of the upper half */
	private static final int HINGE_RIGHT = 1;

	public ItemBlockNewDoor(Block block) {
		super(block);
	}

	@Override
	public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
		Block door = field_150939_a; // blockInstance
		if (ConfigFunctions.enableModernBlockPlacement) {
			return placeDoor(door, stack, player, world, x, y, z, side, hitX, hitZ);
		}
		if (side != 1) {
			return false;
		}
		y++;
		if (!player.canPlayerEdit(x, y, z, side, stack) || !player.canPlayerEdit(x, y + 1, z, side, stack) || !door.canPlaceBlockAt(world, x, y, z)) {
			return false;
		}
		ItemDoor.placeDoorBlock(world, x, y, z, getDirection(player), door);
		playPlaceSound(door, world, x, y, z);
		stack.stackSize--;
		return true;
	}

	private static int getDirection(EntityPlayer player) {
		return MathHelper.floor_double((player.rotationYaw + 180.0F) * 4.0F / 360.0F - 0.5D) & 3;
	}

	/**
	 * Doors can be placed by clicking on the side of a block or on a plant, the half of the block that was clicked decides where the hinge is, and they are
	 * open if they have power.
	 */
	public static boolean placeDoor(Block door, ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitZ) {
		if (!world.getBlock(x, y, z).isReplaceable(world, x, y, z)) {
			ForgeDirection direction = ForgeDirection.getOrientation(side);
			x += direction.offsetX;
			y += direction.offsetY;
			z += direction.offsetZ;
			hitX -= direction.offsetX;
			hitZ -= direction.offsetZ;
		}
		if (!player.canPlayerEdit(x, y, z, side, stack) || !player.canPlayerEdit(x, y + 1, z, side, stack) || !door.canPlaceBlockAt(world, x, y, z)
				|| !world.getBlock(x, y + 1, z).isReplaceable(world, x, y + 1, z)) {
			return false;
		}
		int direction = getDirection(player);
		int meta = direction;
		if (world.isBlockIndirectlyGettingPowered(x, y, z) || world.isBlockIndirectlyGettingPowered(x, y + 1, z)) {
			meta |= OPEN;
		}
		boolean right = isHingeRight(door, world, x, y, z, direction, hitX, hitZ);
		world.setBlock(x, y, z, door, meta, 2);
		world.setBlock(x, y + 1, z, door, UPPER_HALF | (right ? HINGE_RIGHT : 0), 2);
		world.notifyBlocksOfNeighborChange(x, y, z, door);
		world.notifyBlocksOfNeighborChange(x, y + 1, z, door);
		if (door != Blocks.wooden_door && door != Blocks.iron_door) {
			playPlaceSound(door, world, x, y, z);
		}
		stack.stackSize--;
		return true;
	}

	private static boolean isHingeRight(Block door, World world, int x, int y, int z, int direction, float hitX, float hitZ) {
		//The direction to the right of the player
		int rightX = direction == 1 ? -1 : direction == 3 ? 1 : 0;
		int rightZ = direction == 0 ? 1 : direction == 2 ? -1 : 0;
		int balance = 0;
		for (int half = 0; half < 2; half++) {
			balance -= isFullBlock(world, x - rightX, y + half, z - rightZ) ? 1 : 0;
			balance += isFullBlock(world, x + rightX, y + half, z + rightZ) ? 1 : 0;
		}
		boolean doorLeft = isLowerHalf(world, x - rightX, y, z - rightZ);
		boolean doorRight = isLowerHalf(world, x + rightX, y, z + rightZ);
		if (doorLeft && !doorRight || balance > 0) {
			return true;
		}
		if (doorRight && !doorLeft || balance < 0) {
			return false;
		}
		return rightX > 0 && hitX > 0.5F || rightX < 0 && hitX < 0.5F || rightZ > 0 && hitZ > 0.5F || rightZ < 0 && hitZ < 0.5F;
	}

	private static boolean isLowerHalf(World world, int x, int y, int z) {
		return world.getBlock(x, y, z) instanceof BlockDoor && (world.getBlockMetadata(x, y, z) & UPPER_HALF) == 0;
	}

	private static boolean isFullBlock(World world, int x, int y, int z) {
		return BlockSupport.canHoldVines(world, x, y, z, ForgeDirection.UP) && BlockSupport.canHoldVines(world, x, y, z, ForgeDirection.DOWN);
	}

	private static void playPlaceSound(Block door, World world, int x, int y, int z) {
		//Disable the sound for continuity, so it doesn't play when the event-based player would not
		if (ConfigSounds.fixSilentPlacing) {
			world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, door.stepSound.func_150496_b()/*getPlaceSound*/, (door.stepSound.getVolume() + 1.0F) / 2.0F, door.stepSound.getPitch() * 0.8F);
		}
	}
}
