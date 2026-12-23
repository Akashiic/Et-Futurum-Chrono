package ganymedes01.etfuturum.tileentities;

import ganymedes01.etfuturum.blocks.BlockCalibratedSculkSensor;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import net.minecraft.entity.Entity;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityCalibratedSculkSensor extends TileEntitySculkSensor {

	@Override
	public int getListenerRadius() {
		return 16;
	}

	/**
	 * Only the frequency that is equal to the redstone signal at the input side is heard, or all of them if there is no signal.
	 */
	@Override
	public boolean canReceiveVibration(VibrationEvent event, int x, int y, int z, Entity source) {
		if (!super.canReceiveVibration(event, x, y, z, source)) {
			return false;
		}
		ForgeDirection input = BlockCalibratedSculkSensor.getFacing(getBlockMetadata()).getOpposite();
		int inputX = xCoord + input.offsetX;
		int inputZ = zCoord + input.offsetZ;
		int filter = worldObj.blockExists(inputX, yCoord, inputZ) ? worldObj.getIndirectPowerLevelTo(inputX, yCoord, inputZ, input.ordinal()) : 0;
		return filter == 0 || filter == event.getFrequency();
	}
}
