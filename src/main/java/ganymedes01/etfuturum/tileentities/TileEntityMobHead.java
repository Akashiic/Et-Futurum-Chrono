package ganymedes01.etfuturum.tileentities;

import net.minecraft.nbt.NBTTagCompound;

/**
 * A dragon or piglin head. It moves as long as it has a redstone signal.
 */
public class TileEntityMobHead extends TileEntitySynced {

	private byte rotation;
	private boolean powered;
	private int animationTicks;

	/**
	 * @return The rotation on the ground, in 16 steps
	 */
	public int getRotation() {
		return rotation;
	}

	public void setRotation(int rotation) {
		this.rotation = (byte) rotation;
	}

	public void setPowered(boolean powered) {
		if (this.powered != powered) {
			this.powered = powered;
			markForSync();
		}
	}

	public float getAnimation(float partialTicks) {
		return powered ? animationTicks + partialTicks : animationTicks;
	}

	@Override
	public boolean canUpdate() {
		return true;
	}

	@Override
	public void updateEntity() {
		if (worldObj.isRemote && powered) {
			animationTicks++;
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		nbt.setByte("rotation", rotation);
		nbt.setBoolean("powered", powered);
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		rotation = nbt.getByte("rotation");
		powered = nbt.getBoolean("powered");
	}
}
