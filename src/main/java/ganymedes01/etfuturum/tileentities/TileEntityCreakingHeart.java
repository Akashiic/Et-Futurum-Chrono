package ganymedes01.etfuturum.tileentities;

import ganymedes01.etfuturum.blocks.BlockCreakingHeart;
import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/**
 * Checks if the heart has to wake up or go to sleep, and knows if it was generated with a tree.
 */
public class TileEntityCreakingHeart extends TileEntity {

	private static final int UPDATE_INTERVAL = 20;

	private boolean natural;

	public boolean isNatural() {
		return natural;
	}

	/**
	 * @param natural If breaking it gives experience, for generated ones
	 */
	public void setNatural(boolean natural) {
		this.natural = natural;
		markDirty();
	}

	@Override
	public void updateEntity() {
		if (!worldObj.isRemote && (worldObj.getTotalWorldTime() + xCoord + zCoord) % UPDATE_INTERVAL == 0 && getBlockType() instanceof BlockCreakingHeart heart) {
			heart.updateState(worldObj, xCoord, yCoord, zCoord);
		}
	}

	@Override
	public boolean shouldRefresh(Block oldBlock, Block newBlock, int oldMeta, int newMeta, World world, int x, int y, int z) {
		return oldBlock != newBlock;
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		natural = nbt.getBoolean("natural");
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		nbt.setBoolean("natural", natural);
	}
}
