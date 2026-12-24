package ganymedes01.etfuturum.entities.ai;

import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.util.MathHelper;

/**
 * Lets a fish turn at once, get faster little by little, and go up and down while it swims.
 */
public class FishMoveHelper extends EntityMoveHelper {

	private static final double BUOYANCY = 0.005D;
	private static final float SPEED_UP = 0.125F;
	private static final float YAW_STEP = 90;

	private final EntityLiving fish;
	private float moveSpeed;

	public FishMoveHelper(EntityLiving fish) {
		super(fish);
		this.fish = fish;
	}

	@Override
	public void onUpdateMoveHelper() {
		if (fish.isInsideOfMaterial(Material.water)) {
			fish.motionY += BUOYANCY;
		}
		if (!fish.isInWater() || fish.getNavigator().noPath()) {
			moveSpeed = 0;
			fish.setAIMoveSpeed(0);
			return;
		}
		float target = (float) (speed * fish.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue());
		moveSpeed += (target - moveSpeed) * SPEED_UP;
		fish.setAIMoveSpeed(moveSpeed);
		double x = posX - fish.posX;
		double y = posY - fish.boundingBox.minY;
		double z = posZ - fish.posZ;
		if (y != 0) {
			fish.motionY += moveSpeed * y / Math.sqrt(x * x + y * y + z * z) * 0.1D;
		}
		if (x != 0 || z != 0) {
			float yaw = (float) (Math.atan2(z, x) * 180 / Math.PI) - 90;
			fish.rotationYaw += MathHelper.clamp_float(MathHelper.wrapAngleTo180_float(yaw - fish.rotationYaw), -YAW_STEP, YAW_STEP);
			fish.renderYawOffset = fish.rotationYawHead = fish.rotationYaw;
		}
	}
}
