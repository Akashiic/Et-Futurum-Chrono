package ganymedes01.etfuturum.blocks.itemblocks;

import ganymedes01.etfuturum.blocks.BlockStrawBed;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.configuration.configs.ConfigSounds;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Direction;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class ItemBlockDyedBed extends ItemBlock {

	/** Added to the metadata of the half with the pillow */
	private static final int HEAD = 8;
	private static final double HEIGHT = 0.5625D;

	public ItemBlockDyedBed(Block p_i45328_1_) {
		super(p_i45328_1_);
		setMaxStackSize(p_i45328_1_ instanceof BlockStrawBed ? 16 : 1);
	}

	@Override
	public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
		return placeBed(field_150939_a/*blockInstance*/, stack, player, world, x, y, z, side);
	}

	public static boolean placeBed(Block bed, ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side) {
		if (world.isRemote) {
			return true;
		}
		if (side != 1 && !ConfigFunctions.enableModernBlockPlacement) {
			return false;
		}
		if (!ConfigFunctions.enableModernBlockPlacement || !world.getBlock(x, y, z).isReplaceable(world, x, y, z)) {
			ForgeDirection direction = ForgeDirection.getOrientation(side);
			x += direction.offsetX;
			y += direction.offsetY;
			z += direction.offsetZ;
		}
		int facing = MathHelper.floor_double(player.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
		int headX = x + Direction.offsetX[facing];
		int headZ = z + Direction.offsetZ[facing];
		if (!player.canPlayerEdit(x, y, z, side, stack) || !player.canPlayerEdit(headX, y, headZ, side, stack) || !canPlaceAt(world, x, y, z) || !canPlaceAt(world, headX, y, headZ)
				|| ConfigFunctions.enableModernBlockPlacement && !world.checkNoEntityCollision(AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + HEIGHT, z + 1))) {
			return false;
		}
		world.setBlock(x, y, z, bed, facing, 3);
		if (world.getBlock(x, y, z) == bed) {
			world.setBlock(headX, y, headZ, bed, facing + HEAD, 3);
		}
		//Disable the sound for continuity, so it doesn't play when the event-based player would not
		if (bed != Blocks.bed && ConfigSounds.fixSilentPlacing) {
			world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, bed.stepSound.func_150496_b()/*getPlaceSound*/, (bed.stepSound.getVolume() + 1.0F) / 2.0F, bed.stepSound.getPitch() * 0.8F);
		}
		stack.stackSize--;
		return true;
	}

	private static boolean canPlaceAt(World world, int x, int y, int z) {
		return world.getBlock(x, y, z).isReplaceable(world, x, y, z) && (ConfigFunctions.enableModernBlockPlacement || World.doesBlockHaveSolidTopSurface(world, x, y - 1, z));
	}
}
