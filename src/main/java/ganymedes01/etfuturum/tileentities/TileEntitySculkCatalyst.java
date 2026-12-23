package ganymedes01.etfuturum.tileentities;

import ganymedes01.etfuturum.blocks.BlockSculkCatalyst;
import ganymedes01.etfuturum.blocks.sculk.SculkSpreader;
import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class TileEntitySculkCatalyst extends TileEntity {

	private final SculkSpreader spreader = new SculkSpreader();

	/**
	 * @param posX Position the mob died at, this is where the sculk starts to spread
	 */
	public void bloomWithExperience(double posX, double posY, double posZ, int experience) {
		spreader.addCharges(MathHelper.floor_double(posX), MathHelper.floor_double(posY + 0.5D), MathHelper.floor_double(posZ), experience);
		markDirty();
		Block block = getBlockType();
		if (block instanceof BlockSculkCatalyst) {
			((BlockSculkCatalyst) block).bloom(worldObj, xCoord, yCoord, zCoord);
		}
	}

	public SculkSpreader getSpreader() {
		return spreader;
	}

	@Override
	public void updateEntity() {
		if (!worldObj.isRemote && spreader.update(worldObj, xCoord, yCoord, zCoord)) {
			markDirty();
		}
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		spreader.readFromNBT(compound);
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		super.writeToNBT(compound);
		spreader.writeToNBT(compound);
	}

	@Override
	public boolean shouldRefresh(Block oldBlock, Block newBlock, int oldMeta, int newMeta, World world, int x, int y, int z) {
		return oldBlock != newBlock;
	}
}
