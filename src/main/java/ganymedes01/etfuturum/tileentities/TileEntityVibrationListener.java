package ganymedes01.etfuturum.tileentities;

import cpw.mods.fml.common.network.NetworkRegistry;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.network.VibrationParticleMessage;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * A block that hears vibrations. They take one tick per block to arrive and nothing else is heard in the meantime.
 * A vibration that is still on its way is not saved. That is at most 16 ticks and its source could not be found again anyway.
 */
public abstract class TileEntityVibrationListener extends TileEntity {

	private static final double PARTICLE_RANGE = 32;

	/**
	 * The best vibration of {@link #candidateTime}. It is only used in the next tick to be able to compare all vibrations of one tick.
	 */
	private Vibration candidate;
	private long candidateTime;

	private Vibration vibration;
	private int travelTime;

	public abstract int getListenerRadius();

	/**
	 * @param x      Position of the block the vibration comes from
	 * @param source Can be null
	 */
	public abstract boolean canReceiveVibration(VibrationEvent event, int x, int y, int z, Entity source);

	/**
	 * @param source   Can be null
	 * @param distance Distance between this block and the one the vibration came from
	 */
	protected abstract void onVibrationReceived(VibrationEvent event, Entity source, float distance);

	/**
	 * Lets this block hear a vibration without checking if it is able to.
	 */
	public void scheduleVibration(VibrationEvent event, double x, double y, double z, Entity source) {
		if (vibration != null) {
			return;
		}
		double distanceX = xCoord + 0.5D - x;
		double distanceY = yCoord + 0.5D - y;
		double distanceZ = zCoord + 0.5D - z;
		Vibration newCandidate = new Vibration(event, x, y, z, MathHelper.sqrt_double(distanceX * distanceX + distanceY * distanceY + distanceZ * distanceZ), source);
		long time = worldObj.getTotalWorldTime();
		if (candidate == null || (time == candidateTime && newCandidate.isBetterThan(candidate))) {
			candidate = newCandidate;
			candidateTime = time;
		}
	}

	@Override
	public void updateEntity() {
		if (worldObj.isRemote) {
			return;
		}
		if (vibration == null && candidate != null && candidateTime != worldObj.getTotalWorldTime()) {
			vibration = candidate;
			candidate = null;
			travelTime = MathHelper.floor_float(vibration.distance);
			EtFuturum.networkWrapper.sendToAllAround(new VibrationParticleMessage(vibration.x, vibration.y, vibration.z, xCoord, yCoord, zCoord, travelTime),
					new NetworkRegistry.TargetPoint(worldObj.provider.dimensionId, vibration.x, vibration.y, vibration.z, PARTICLE_RANGE));
		}
		if (vibration == null) {
			return;
		}
		if (travelTime > 0) {
			travelTime--;
		}
		//Redstone that is powered at the border of the loaded chunks would get stuck
		if (travelTime == 0 && worldObj.checkChunksExist(xCoord - 16, yCoord, zCoord - 16, xCoord + 16, yCoord, zCoord + 16)) {
			Vibration received = vibration;
			vibration = null;
			int distanceX = xCoord - MathHelper.floor_double(received.x);
			int distanceY = yCoord - MathHelper.floor_double(received.y);
			int distanceZ = zCoord - MathHelper.floor_double(received.z);
			onVibrationReceived(received.event, received.source, MathHelper.sqrt_float(distanceX * distanceX + distanceY * distanceY + distanceZ * distanceZ));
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

	private static class Vibration {
		private final VibrationEvent event;
		private final double x;
		private final double y;
		private final double z;
		private final float distance;
		private final Entity source;

		private Vibration(VibrationEvent event, double x, double y, double z, float distance, Entity source) {
			this.event = event;
			this.x = x;
			this.y = y;
			this.z = z;
			this.distance = distance;
			this.source = source;
		}

		private boolean isBetterThan(Vibration other) {
			return distance == other.distance ? event.getFrequency() > other.event.getFrequency() : distance < other.distance;
		}
	}
}
