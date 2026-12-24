package ganymedes01.etfuturum.vibration;

import cpw.mods.fml.common.network.NetworkRegistry;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.network.VibrationParticleMessage;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * Holds the vibration that is on its way to a listener. They take one tick per block to arrive and nothing else is heard in the meantime.
 * A vibration that is still on its way is not saved. That is at most 16 ticks and its source could not be found again anyway.
 */
public class VibrationReceiver {

	private static final double PARTICLE_RANGE = 32;

	private final VibrationListener listener;

	/**
	 * The best vibration of {@link #candidateTime}. It is only used in the next tick to be able to compare all vibrations of one tick.
	 */
	private Vibration candidate;
	private long candidateTime;

	private Vibration vibration;
	private int travelTime;

	public VibrationReceiver(VibrationListener listener) {
		this.listener = listener;
	}

	public void schedule(World world, VibrationEvent event, double x, double y, double z, Entity source) {
		if (vibration != null) {
			return;
		}
		double distanceX = listener.getListenerX() - x;
		double distanceY = listener.getListenerY() - y;
		double distanceZ = listener.getListenerZ() - z;
		Vibration newCandidate = new Vibration(event, x, y, z, MathHelper.sqrt_double(distanceX * distanceX + distanceY * distanceY + distanceZ * distanceZ), source);
		long time = world.getTotalWorldTime();
		if (candidate == null || (time == candidateTime && newCandidate.isBetterThan(candidate))) {
			candidate = newCandidate;
			candidateTime = time;
		}
	}

	/**
	 * Has to be called every tick on the server.
	 */
	public void update(World world) {
		if (vibration == null && candidate != null && candidateTime != world.getTotalWorldTime()) {
			vibration = candidate;
			candidate = null;
			travelTime = MathHelper.floor_float(vibration.distance);
			EtFuturum.networkWrapper.sendToAllAround(new VibrationParticleMessage(vibration.x, vibration.y, vibration.z, MathHelper.floor_double(listener.getListenerX()),
					MathHelper.floor_double(listener.getListenerY()), MathHelper.floor_double(listener.getListenerZ()), travelTime),
					new NetworkRegistry.TargetPoint(world.provider.dimensionId, vibration.x, vibration.y, vibration.z, PARTICLE_RANGE));
		}
		if (vibration == null) {
			return;
		}
		if (travelTime > 0) {
			travelTime--;
		}
		//Redstone that is powered at the border of the loaded chunks would get stuck
		int x = MathHelper.floor_double(listener.getListenerX());
		int z = MathHelper.floor_double(listener.getListenerZ());
		if (travelTime == 0 && world.checkChunksExist(x - 16, 0, z - 16, x + 16, 255, z + 16)) {
			Vibration received = vibration;
			vibration = null;
			listener.onVibrationArrived(received.event, MathHelper.floor_double(received.x), MathHelper.floor_double(received.y), MathHelper.floor_double(received.z), received.source);
		}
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
