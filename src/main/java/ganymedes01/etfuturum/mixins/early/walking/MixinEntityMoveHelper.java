package ganymedes01.etfuturum.mixins.early.walking;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import ganymedes01.etfuturum.entities.ai.walking.WalkingPathFinder;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockFence;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.util.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(EntityMoveHelper.class)
public abstract class MixinEntityMoveHelper {

	@Unique
	private static final float ETFU$MAX_TURN = 90;

	@Shadow
	private EntityLiving entity;
	@Shadow
	private double posX;
	@Shadow
	private double posY;
	@Shadow
	private double posZ;
	@Shadow
	private double speed;
	@Shadow
	private boolean update;

	@Unique
	private boolean etfu$isJumping;

	@Shadow
	private float limitAngle(float current, float wanted, float limit) {
		throw new AssertionError();
	}

	/**
	 * They turn faster, only jump if they can't step up, and don't turn in the air while they jump.
	 */
	@WrapMethod(method = "onUpdateMoveHelper")
	private void moveLikeInNewerVersions(Operation<Void> original) {
		if (!WalkingPathFinder.isUsedBy(entity)) {
			original.call();
			return;
		}
		entity.setMoveForward(0);
		if (etfu$isJumping) {
			update = false;
			entity.setAIMoveSpeed(etfu$getSpeed());
			etfu$isJumping = !entity.onGround && !entity.isInWater() && !entity.handleLavaMovement();
		} else if (update) {
			update = false;
			double x = posX - entity.posX;
			double y = posY - entity.boundingBox.minY;
			double z = posZ - entity.posZ;
			if (x * x + y * y + z * z < 2.500000277905201E-7D) {
				return;
			}
			float yaw = (float) (Math.atan2(z, x) * 180 / Math.PI) - 90;
			entity.rotationYaw = limitAngle(entity.rotationYaw, yaw, ETFU$MAX_TURN);
			entity.setAIMoveSpeed(etfu$getSpeed());
			if (y > entity.stepHeight && x * x + z * z < Math.max(1, entity.width) || etfu$isInBlock()) {
				entity.getJumpHelper().setJumping();
				etfu$isJumping = true;
			}
		}
	}

	@Unique
	private float etfu$getSpeed() {
		return (float) (speed * entity.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue());
	}

	@Unique
	private boolean etfu$isInBlock() {
		int x = MathHelper.floor_double(entity.posX);
		int y = MathHelper.floor_double(entity.boundingBox.minY);
		int z = MathHelper.floor_double(entity.posZ);
		Block block = entity.worldObj.getBlock(x, y, z);
		double top = WalkingPathFinder.getTop(entity.worldObj, block, x, y, z);
		return top > 0 && entity.boundingBox.minY < y + top && !(block instanceof BlockDoor) && !(block instanceof BlockFence);
	}
}
