package ganymedes01.etfuturum.client.renderer.entity.elytra;

import ganymedes01.etfuturum.elytra.IElytraPlayer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.Vec3;

/**
 * How the wings of a player open and close.
 */
public final class ElytraAnimation {

	static final float PITCH = (float) Math.PI / 12;
	static final float ROLL = (float) -Math.PI / 12;

	private static final float SPEED = 0.3F;
	/** With this many ticks the wings are where they should be. */
	private static final int MAX_TICKS = 20;

	private float pitch;
	private float yaw;
	private float roll;
	private float oldPitch;
	private float oldYaw;
	private float oldRoll;
	private int lastTick;

	/**
	 * To be called before the wings are drawn. The ticks in which they weren't seen are made up for.
	 */
	public void update(EntityLivingBase entity) {
		int ticks = entity.ticksExisted - lastTick;
		lastTick = entity.ticksExisted;
		if (ticks < 0 || ticks > MAX_TICKS) {
			ticks = MAX_TICKS;
		}
		for (int i = 0; i < ticks; i++) {
			tick(entity);
		}
	}

	private void tick(EntityLivingBase entity) {
		oldPitch = pitch;
		oldYaw = yaw;
		oldRoll = roll;
		float targetPitch = PITCH;
		float targetYaw = 0;
		float targetRoll = ROLL;
		if (entity instanceof IElytraPlayer player && player.etfu$isElytraFlying()) {
			float spread = 1;
			if (entity.motionY < 0) {
				Vec3 direction = Vec3.createVectorHelper(entity.motionX, entity.motionY, entity.motionZ).normalize();
				spread = 1 - (float) Math.pow(-direction.yCoord, 1.5D);
			}
			targetPitch = interpolate(PITCH, (float) Math.PI / 9, spread);
			targetRoll = interpolate(ROLL, (float) -Math.PI / 2, spread);
		} else if (entity.isSneaking()) {
			targetPitch = (float) Math.PI * 2 / 9;
			targetYaw = 0.08726646F;
			targetRoll = (float) -Math.PI / 4;
		}
		pitch += (targetPitch - pitch) * SPEED;
		yaw += (targetYaw - yaw) * SPEED;
		roll += (targetRoll - roll) * SPEED;
	}

	private static float interpolate(float from, float to, float part) {
		return from + (to - from) * part;
	}

	public float getPitch(float partialTicks) {
		return interpolate(oldPitch, pitch, partialTicks);
	}

	public float getYaw(float partialTicks) {
		return interpolate(oldYaw, yaw, partialTicks);
	}

	public float getRoll(float partialTicks) {
		return interpolate(oldRoll, roll, partialTicks);
	}
}
