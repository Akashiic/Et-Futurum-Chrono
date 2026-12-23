package ganymedes01.etfuturum.tileentities;

import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/**
 * Base for tile entities that the client has to know the content of. It stays when only the metadata of the block changes.
 */
public abstract class TileEntitySynced extends TileEntity {

	private static final double EJECT_SPREAD = 0.0345D;

	/**
	 * Has to be called on the server after every change that is visible.
	 */
	public void markForSync() {
		markDirty();
		worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
	}

	/**
	 * Drops an item in the middle of the block.
	 */
	public void dropItem(ItemStack stack) {
		if (stack != null && !worldObj.isRemote) {
			dropItem(worldObj, xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, stack);
		}
	}

	public static void dropItem(World world, double x, double y, double z, ItemStack stack) {
		EntityItem entity = new EntityItem(world, x, y, z, stack);
		entity.delayBeforeCanPickup = 10;
		world.spawnEntityInWorld(entity);
	}

	/**
	 * Throws an item out of the top of the block.
	 */
	protected void ejectItem(ItemStack stack) {
		EntityItem entity = new EntityItem(worldObj, xCoord + 0.5D, yCoord + 1.2D, zCoord + 0.5D, stack);
		entity.motionX = worldObj.rand.nextGaussian() * EJECT_SPREAD;
		entity.motionY = 0.2D + worldObj.rand.nextGaussian() * EJECT_SPREAD;
		entity.motionZ = worldObj.rand.nextGaussian() * EJECT_SPREAD;
		worldObj.spawnEntityInWorld(entity);
	}

	@Override
	public boolean shouldRefresh(Block oldBlock, Block newBlock, int oldMeta, int newMeta, World world, int x, int y, int z) {
		return oldBlock != newBlock;
	}

	@Override
	public boolean canUpdate() {
		return false;
	}

	@Override
	public Packet getDescriptionPacket() {
		NBTTagCompound nbt = new NBTTagCompound();
		writeToNBT(nbt);
		return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, nbt);
	}

	@Override
	public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity packet) {
		readFromNBT(packet.func_148857_g());
		worldObj.markBlockRangeForRenderUpdate(xCoord, yCoord, zCoord, xCoord, yCoord, zCoord);
	}
}
