package ganymedes01.etfuturum.core.utils.helpers;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/**
 * Items can have a tag with data for the tile entity of the block, like in newer versions. Only operators can place them with it.
 */
public final class BlockEntityData {

	public static final String TAG = "BlockEntityTag";
	private static final int PERMISSION_LEVEL = 2;

	private BlockEntityData() {
	}

	/**
	 * Has to be called on the server.
	 *
	 * @return If the player can use blocks that are only for operators
	 */
	public static boolean isOperator(EntityPlayer player) {
		return player.canCommandSenderUseCommand(PERMISSION_LEVEL, "");
	}

	/**
	 * Has to be called after the block was placed.
	 */
	public static void apply(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		if (world.isRemote || !stack.hasTagCompound() || !stack.getTagCompound().hasKey(TAG) || !(placer instanceof EntityPlayer player) || !isOperator(player)) {
			return;
		}
		TileEntity tile = world.getTileEntity(x, y, z);
		if (tile == null) {
			return;
		}
		NBTTagCompound data = new NBTTagCompound();
		tile.writeToNBT(data);
		NBTTagCompound added = stack.getTagCompound().getCompoundTag(TAG);
		for (Object key : added.func_150296_c()/*getKeySet*/) {
			data.setTag((String) key, added.getTag((String) key).copy());
		}
		data.setInteger("x", x);
		data.setInteger("y", y);
		data.setInteger("z", z);
		tile.readFromNBT(data);
		tile.markDirty();
		world.markBlockForUpdate(x, y, z);
	}
}
