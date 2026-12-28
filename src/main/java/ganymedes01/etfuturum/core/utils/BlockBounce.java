package ganymedes01.etfuturum.core.utils;

import ganymedes01.etfuturum.blocks.BlockSlime;
import ganymedes01.etfuturum.blocks.IBouncyBlock;
import ganymedes01.etfuturum.potion.ModPotions;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;

/**
 * What blocks do to the speed of entities that land or walk on them.
 */
public final class BlockBounce {

	/** How far below the feet the block is looked for, like for step sounds */
	private static final double BLOCK_DISTANCE = 0.2D;
	private static final double AIR_DRAG = 0.98D;
	private static final double NON_LIVING_FACTOR = 0.8D;
	private static final double MAX_SPEED_TO_STICK = 0.1D;

	private BlockBounce() {
	}

	private static double getGravity(Entity entity) {
		if (!(entity instanceof EntityLivingBase living)) {
			return 0.04D;
		}
		return ModPotions.slowFalling != null && living.isPotionActive(ModPotions.slowFalling) ? 0.01D : 0.08D;
	}

	/**
	 * Has to be called while the entity still has the speed it landed with.
	 *
	 * @param movedY How far it could move before it was stopped by the ground
	 * @return Its new speed, or 0 if it doesn't bounce
	 */
	public static double getSpeedAfterLanding(Entity entity, double movedY) {
		double gravity = getGravity(entity);
		if (-entity.motionY <= gravity || entity.isSneaking()) {
			return 0;
		}
		int x = MathHelper.floor_double(entity.posX);
		int y = MathHelper.floor_double(entity.boundingBox.minY - BLOCK_DISTANCE);
		int z = MathHelper.floor_double(entity.posZ);
		if (!(entity.worldObj.getBlock(x, y, z) instanceof IBouncyBlock bouncy) || bouncy.getBounciness() <= 0) {
			return 0;
		}
		bouncy.onBounce(entity.worldObj, x, y, z, entity);
		VibrationManager.emit(VibrationEvent.BOUNCE, entity);
		//Without this it would lose or win height, because it usually doesn't hit the ground at the end of a tick
		double part = Math.max(0, Math.min(1, movedY / entity.motionY));
		double drag = 1 + part * (AIR_DRAG - 1);
		double bounciness = entity instanceof EntityLivingBase ? bouncy.getBounciness() : bouncy.getBounciness() * NON_LIVING_FACTOR;
		return (part * gravity - entity.motionY) * drag * bounciness;
	}

	/**
	 * Slows down entities that walk on slime blocks.
	 */
	public static void stepOn(Entity entity) {
		double speedY = Math.abs(entity.motionY);
		if (speedY >= MAX_SPEED_TO_STICK || entity.motionX == 0 && entity.motionZ == 0 || entity.isSneaking()) {
			return;
		}
		Block block = entity.worldObj.getBlock(MathHelper.floor_double(entity.posX), MathHelper.floor_double(entity.boundingBox.minY - BLOCK_DISTANCE), MathHelper.floor_double(entity.posZ));
		if (block instanceof BlockSlime) {
			double scale = 0.4D + speedY * 0.2D;
			entity.motionX *= scale;
			entity.motionZ *= scale;
		}
	}
}
