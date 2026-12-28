package ganymedes01.etfuturum.entities.ai;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;

/**
 * How mobs that can also walk move through the air.
 */
public final class AirMovement {

	private static final float ACCELERATION = 0.02F;
	private static final double DRAG = 0.91D;

	private AirMovement() {
	}

	/**
	 * Without gravity, and faster while it touches the ground.
	 */
	public static void fly(EntityLivingBase entity, float strafe, float vertical, float forward) {
		double drag = DRAG;
		float acceleration = ACCELERATION;
		if (entity.onGround) {
			drag *= entity.worldObj.getBlock(MathHelper.floor_double(entity.posX), MathHelper.floor_double(entity.boundingBox.minY) - 1, MathHelper.floor_double(entity.posZ)).slipperiness;
			acceleration = entity.getAIMoveSpeed() * (float) (0.16277136D / (drag * drag * drag));
		}
		entity.moveFlying(strafe, forward, acceleration);
		entity.motionY += vertical * acceleration;
		entity.moveEntity(entity.motionX, entity.motionY, entity.motionZ);
		entity.motionX *= drag;
		entity.motionY *= DRAG;
		entity.motionZ *= drag;
	}
}
