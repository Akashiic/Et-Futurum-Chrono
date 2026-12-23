package ganymedes01.etfuturum.tileentities;

import ganymedes01.etfuturum.blocks.BlockSculkSensor;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;

public class TileEntitySculkSensor extends TileEntityVibrationListener {

	private int power;
	private int lastFrequency;

	/**
	 * @return The strength of the redstone signal
	 */
	public int getPower() {
		return power;
	}

	public void setPower(int power) {
		this.power = power;
		markDirty();
	}

	/**
	 * @return The frequency of the last vibration that activated this sensor
	 */
	public int getLastFrequency() {
		return lastFrequency;
	}

	@Override
	public int getListenerRadius() {
		return 8;
	}

	@Override
	public boolean canReceiveVibration(VibrationEvent event, int x, int y, int z, Entity source) {
		if (event.getFrequency() == 0 || !BlockSculkSensor.canActivate(getBlockMetadata())) {
			return false;
		}
		boolean isOwnBlock = x == xCoord && y == yCoord && z == zCoord;
		return !isOwnBlock || (event != VibrationEvent.BLOCK_PLACE && event != VibrationEvent.BLOCK_DESTROY);
	}

	@Override
	protected void onVibrationReceived(VibrationEvent event, Entity source, float distance) {
		Block block = getBlockType();
		if (block instanceof BlockSculkSensor && BlockSculkSensor.canActivate(getBlockMetadata())) {
			lastFrequency = event.getFrequency();
			setPower(Math.max(1, 15 - MathHelper.floor_double(15.0D / getListenerRadius() * distance)));
			((BlockSculkSensor) block).activate(worldObj, xCoord, yCoord, zCoord, source, lastFrequency);
		}
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		power = compound.getByte("Power");
		lastFrequency = compound.getByte("LastFrequency");
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		super.writeToNBT(compound);
		compound.setByte("Power", (byte) power);
		compound.setByte("LastFrequency", (byte) lastFrequency);
	}
}
