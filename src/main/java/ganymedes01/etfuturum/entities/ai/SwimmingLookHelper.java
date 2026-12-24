package ganymedes01.etfuturum.entities.ai;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityLookHelper;
import net.minecraft.util.MathHelper;

/**
 * Lets mobs that swim with SwimmingMoveHelper keep their pitch, and turns the whole body when they look around.
 */
public class SwimmingLookHelper extends EntityLookHelper {

	private static final float YAW_OFFSET = 20;
	private static final float PITCH_OFFSET = 10;
	private static final float PITCH_STEP = 5;
	private static final float BODY_STEP = 4;
	private static final float IDLE_YAW_STEP = 10;

	private final EntityLiving mob;
	private final float maxYaw;
	private double x, y, z;
	private float yawStep, pitchStep;
	private boolean looking;

	/**
	 * @param maxYaw How far the head can turn before the body follows
	 */
	public SwimmingLookHelper(EntityLiving mob, float maxYaw) {
		super(mob);
		this.mob = mob;
		this.maxYaw = maxYaw;
	}

	@Override
	public void setLookPositionWithEntity(Entity entity, float yawStep, float pitchStep) {
		double height = entity instanceof EntityLivingBase ? entity.posY + entity.getEyeHeight() : (entity.boundingBox.minY + entity.boundingBox.maxY) / 2;
		setLookPosition(entity.posX, height, entity.posZ, yawStep, pitchStep);
	}

	@Override
	public void setLookPosition(double x, double y, double z, float yawStep, float pitchStep) {
		this.x = x;
		this.y = y;
		this.z = z;
		this.yawStep = yawStep;
		this.pitchStep = pitchStep;
		looking = true;
	}

	@Override
	public void onUpdateLook() {
		boolean moving = !mob.getNavigator().noPath();
		if (looking) {
			looking = false;
			double distanceX = x - mob.posX;
			double distanceY = y - mob.posY - mob.getEyeHeight();
			double distanceZ = z - mob.posZ;
			float yaw = (float) (Math.atan2(distanceZ, distanceX) * 180 / Math.PI) - 90;
			float pitch = (float) -(Math.atan2(distanceY, Math.sqrt(distanceX * distanceX + distanceZ * distanceZ)) * 180 / Math.PI);
			mob.rotationYawHead = rotate(mob.rotationYawHead, yaw + YAW_OFFSET, yawStep);
			mob.rotationPitch = rotate(mob.rotationPitch, pitch + PITCH_OFFSET, pitchStep);
		} else {
			if (!moving) {
				mob.rotationPitch = rotate(mob.rotationPitch, 0, PITCH_STEP);
			}
			mob.rotationYawHead = rotate(mob.rotationYawHead, mob.renderYawOffset, IDLE_YAW_STEP);
		}
		float headYaw = MathHelper.wrapAngleTo180_float(mob.rotationYawHead - mob.renderYawOffset);
		if (Math.abs(headYaw) > maxYaw) {
			mob.renderYawOffset += headYaw > 0 ? BODY_STEP : -BODY_STEP;
		}
	}

	private static float rotate(float from, float to, float step) {
		return from + MathHelper.clamp_float(MathHelper.wrapAngleTo180_float(to - from), -step, step);
	}
}
