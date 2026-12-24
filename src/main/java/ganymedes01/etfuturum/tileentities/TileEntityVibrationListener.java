package ganymedes01.etfuturum.tileentities;

import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationListener;
import ganymedes01.etfuturum.vibration.VibrationManager;
import ganymedes01.etfuturum.vibration.VibrationReceiver;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * A block that hears vibrations.
 */
public abstract class TileEntityVibrationListener extends TileEntity implements VibrationListener {

	private final VibrationReceiver receiver = new VibrationReceiver(this);

	/**
	 * @param source   Can be null
	 * @param distance Distance between this block and the one the vibration came from
	 */
	protected abstract void onVibrationReceived(VibrationEvent event, Entity source, float distance);

	@Override
	public double getListenerX() {
		return xCoord + 0.5D;
	}

	@Override
	public double getListenerY() {
		return yCoord + 0.5D;
	}

	@Override
	public double getListenerZ() {
		return zCoord + 0.5D;
	}

	@Override
	public void scheduleVibration(VibrationEvent event, double x, double y, double z, Entity source) {
		receiver.schedule(worldObj, event, x, y, z, source);
	}

	@Override
	public void onVibrationArrived(VibrationEvent event, int x, int y, int z, Entity source) {
		int distanceX = xCoord - x;
		int distanceY = yCoord - y;
		int distanceZ = zCoord - z;
		onVibrationReceived(event, source, MathHelper.sqrt_float(distanceX * distanceX + distanceY * distanceY + distanceZ * distanceZ));
	}

	@Override
	public void updateEntity() {
		if (!worldObj.isRemote) {
			receiver.update(worldObj);
		}
	}

	@Override
	public void validate() {
		super.validate();
		if (worldObj != null && !worldObj.isRemote) {
			VibrationManager.addListener(worldObj, this);
		}
	}

	@Override
	public void invalidate() {
		super.invalidate();
		stopListening();
	}

	@Override
	public void onChunkUnload() {
		stopListening();
	}

	private void stopListening() {
		if (worldObj != null && !worldObj.isRemote) {
			VibrationManager.removeListener(worldObj, this);
		}
	}

	@Override
	public boolean shouldRefresh(Block oldBlock, Block newBlock, int oldMeta, int newMeta, World world, int x, int y, int z) {
		return oldBlock != newBlock;
	}
}
