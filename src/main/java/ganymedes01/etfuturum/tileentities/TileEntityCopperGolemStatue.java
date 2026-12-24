package ganymedes01.etfuturum.tileentities;

import ganymedes01.etfuturum.blocks.BlockCopperGolemStatue;
import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/**
 * Remembers the name of the golem.
 */
public class TileEntityCopperGolemStatue extends TileEntity {

	private static final String NAME_TAG = "CustomName";

	private String name = "";

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
		markDirty();
	}

	@Override
	public boolean canUpdate() {
		return false;
	}

	@Override
	public boolean shouldRefresh(Block oldBlock, Block newBlock, int oldMeta, int newMeta, World world, int x, int y, int z) {
		return !(newBlock instanceof BlockCopperGolemStatue);
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		name = nbt.getString(NAME_TAG);
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		if (!name.isEmpty()) {
			nbt.setString(NAME_TAG, name);
		}
	}
}
