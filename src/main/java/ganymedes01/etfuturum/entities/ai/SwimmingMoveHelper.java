package ganymedes01.etfuturum.entities.ai;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.util.MathHelper;

/**
 * Turns slowly while swimming and moves where the mob looks, up and down as well. The mob has to use {@link #getVertical()} to move.
 */
public class SwimmingMoveHelper extends EntityMoveHelper {

	private static final float RADIANS = (float) Math.PI / 180F;
	private static final double BUOYANCY = 0.005D;
	private static final float PITCH_STEP = 5;
	private static final float FULL_SPEED_ANGLE = 10;
	private static final float STOP_ANGLE = 60;

	private final EntityLiving mob;
	private final float maxPitch;
	private final float yawStep;
	private final float waterSpeed;
	private final float landSpeed;
	private float vertical;

	public SwimmingMoveHelper(EntityLiving mob, float maxPitch, float yawStep, float waterSpeed, float landSpeed) {
		super(mob);
		this.mob = mob;
		this.maxPitch = maxPitch;
		this.yawStep = yawStep;
		this.waterSpeed = waterSpeed;
		this.landSpeed = landSpeed;
	}

	public float getVertical() {
		return vertical;
	}

	@Override
	public void onUpdateMoveHelper() {
		vertical = 0;
		if (mob.isInWater()) {
			mob.motionY += BUOYANCY;
		}
		double x = posX - mob.posX;
		double y = posY - mob.boundingBox.minY;
		double z = posZ - mob.posZ;
		if (mob.getNavigator().noPath() || x * x + y * y + z * z < 2.5E-7D) {
			mob.setAIMoveSpeed(0);
			return;
		}
		float yaw = (float) (Math.atan2(z, x) * 180 / Math.PI) - 90;
		mob.rotationYaw = MathHelper.wrapAngleTo180_float(rotate(mob.rotationYaw, yaw, yawStep));
		mob.renderYawOffset = mob.rotationYawHead = mob.rotationYaw;
		float moveSpeed = (float) (speed * mob.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue());
		if (mob.isInWater()) {
			mob.setAIMoveSpeed(moveSpeed * waterSpeed);
			float pitch = (float) -(Math.atan2(y, Math.sqrt(x * x + z * z)) * 180 / Math.PI);
			mob.rotationPitch = rotate(mob.rotationPitch, MathHelper.clamp_float(pitch, -maxPitch, maxPitch), PITCH_STEP);
			mob.moveForward = MathHelper.cos(mob.rotationPitch * RADIANS) * moveSpeed;
			vertical = -MathHelper.sin(mob.rotationPitch * RADIANS) * moveSpeed;
		} else {
			float leftToTurn = Math.abs(MathHelper.wrapAngleTo180_float(mob.rotationYaw - yaw));
			float slowdown = MathHelper.clamp_float((leftToTurn - FULL_SPEED_ANGLE) / (STOP_ANGLE - FULL_SPEED_ANGLE), 0, 1);
			mob.setAIMoveSpeed(moveSpeed * landSpeed * (1 - slowdown));
		}
	}

	private static float rotate(float from, float to, float step) {
		return from + MathHelper.clamp_float(MathHelper.wrapAngleTo180_float(to - from), -step, step);
	}
}
