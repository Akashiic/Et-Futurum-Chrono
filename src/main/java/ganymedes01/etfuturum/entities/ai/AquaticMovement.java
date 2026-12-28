package ganymedes01.etfuturum.entities.ai;

import ganymedes01.etfuturum.compat.CompatBelowCore;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.Random;
import java.util.function.Predicate;

/**
 * Movement shared by the mobs that swim like they do in newer versions, without sinking.
 */
public final class AquaticMovement {

	private static final float QUIET_SPLASH = 0.25F;

	private static final double WATER_DRAG = 0.9D;
	private static final double CLIMB_OUT_SPEED = 0.3D;
	private static final int TARGET_TRIES = 10;

	private AquaticMovement() {
	}

	/**
	 * The vanilla check leaves out the upper and lower 0.4 blocks of an entity, so flat mobs would often not be in the water. The mobs that use
	 * this can't be pushed by water.
	 */
	public static boolean isTouchingWater(Entity entity) {
		return entity.worldObj.isAABBInMaterial(entity.boundingBox.contract(0.001D, 0.001D, 0.001D), Material.water);
	}

	/**
	 * Does what {@link Entity#handleWaterMovement} does, but without being pushed by the water.
	 *
	 * @return If it is in water
	 */
	public static boolean touchWater(EntityLivingBase entity, boolean wasInWater, String splashSound) {
		if (!isTouchingWater(entity)) {
			return false;
		}
		if (!wasInWater && entity.ticksExisted > 1) {
			splash(entity, splashSound);
		}
		entity.fallDistance = 0;
		entity.extinguish();
		return true;
	}

	private static void splash(EntityLivingBase entity, String sound) {
		Random random = entity.getRNG();
		double speed = Math.sqrt((entity.motionX * entity.motionX + entity.motionZ * entity.motionZ) * 0.2D + entity.motionY * entity.motionY);
		float volume = (float) Math.min(speed * 0.2D, 1);
		VibrationManager.emit(VibrationEvent.SPLASH, entity);
		entity.playSound(volume < QUIET_SPLASH ? sound : "game.neutral.swim.splash", volume, 1 + (random.nextFloat() - random.nextFloat()) * 0.4F);
		if (!entity.worldObj.isRemote) {
			return;
		}
		double surface = MathHelper.floor_double(entity.boundingBox.minY) + 1;
		for (int i = 0; i < 1 + entity.width * 20; i++) {
			entity.worldObj.spawnParticle("bubble", entity.posX + (random.nextDouble() * 2 - 1) * entity.width, surface, entity.posZ + (random.nextDouble() * 2 - 1) * entity.width,
					entity.motionX, entity.motionY - random.nextFloat() * 0.2F, entity.motionZ);
			entity.worldObj.spawnParticle("splash", entity.posX + (random.nextDouble() * 2 - 1) * entity.width, surface, entity.posZ + (random.nextDouble() * 2 - 1) * entity.width,
					entity.motionX, entity.motionY, entity.motionZ);
		}
	}

	/**
	 * Moves a mob that is in water, call it instead of moveEntityWithHeading.
	 */
	public static void swim(EntityLivingBase entity, float strafe, float vertical, float forward, float acceleration) {
		entity.moveFlying(strafe, forward, acceleration);
		entity.motionY += vertical * acceleration;
		entity.moveEntity(entity.motionX, entity.motionY, entity.motionZ);
		entity.motionX *= WATER_DRAG;
		entity.motionY *= WATER_DRAG;
		entity.motionZ *= WATER_DRAG;
		if (entity.isCollidedHorizontally && forward != 0 && entity.isOffsetPositionInLiquid(entity.motionX, entity.motionY + 0.6D, entity.motionZ)) {
			entity.motionY = CLIMB_OUT_SPEED;
		}
		updateLimbs(entity, 4);
	}

	/**
	 * Lets a mob that lies on land jump around. Call it on the server before the mob moves.
	 *
	 * @return If it has jumped
	 */
	public static boolean flop(EntityLivingBase entity) {
		if (entity.isInWater() || !entity.onGround || !entity.isCollidedVertically) {
			return false;
		}
		Random random = entity.getRNG();
		entity.motionX += (random.nextFloat() * 2 - 1) * 0.05F;
		entity.motionY += 0.4D;
		entity.motionZ += (random.nextFloat() * 2 - 1) * 0.05F;
		entity.onGround = false;
		entity.isAirBorne = true;
		return true;
	}

	/**
	 * Lets a mob that breathes water lose its air on land. Call it after onEntityUpdate, which fills it up again.
	 *
	 * @param air    How much air it had before
	 * @param isWet  If the mob gets its air back
	 * @param damage What hurts the mob once it has no air left
	 */
	public static void updateAir(EntityLivingBase entity, int air, int fullAir, boolean isWet, DamageSource damage) {
		if (!entity.isEntityAlive() || isWet) {
			entity.setAir(fullAir);
			return;
		}
		entity.setAir(--air);
		if (air <= -20) {
			entity.setAir(0);
			entity.attackEntityFrom(damage, 2);
		}
	}

	/**
	 * @param strength How much the limbs swing for the distance the mob moves
	 */
	public static void updateLimbs(EntityLivingBase entity, float strength) {
		double x = entity.posX - entity.prevPosX;
		double z = entity.posZ - entity.prevPosZ;
		entity.prevLimbSwingAmount = entity.limbSwingAmount;
		float amount = Math.min(MathHelper.sqrt_double(x * x + z * z) * strength, 1);
		entity.limbSwingAmount += (amount - entity.limbSwingAmount) * 0.4F;
		entity.limbSwing += entity.limbSwingAmount;
	}

	/**
	 * Finds the best of a few random positions around the mob.
	 *
	 * @param towards  Where the position should be nearer to, or null for any direction
	 * @param maxAngle How far the direction can be from that, in radians
	 */
	public static Vec3 findTarget(EntityCreature entity, int range, int height, Vec3 towards, double maxAngle, Predicate<Vec3> condition) {
		Random random = entity.getRNG();
		int minY = CompatBelowCore.getMinY(entity.worldObj);
		Vec3 best = null;
		float bestWeight = Float.NEGATIVE_INFINITY;
		for (int i = 0; i < TARGET_TRIES; i++) {
			double angle = towards == null ? random.nextDouble() * Math.PI * 2
					: Math.atan2(towards.zCoord - entity.posZ, towards.xCoord - entity.posX) + (random.nextDouble() * 2 - 1) * maxAngle;
			double distance = Math.sqrt(random.nextDouble()) * range;
			int x = MathHelper.floor_double(entity.posX + Math.cos(angle) * distance);
			int y = MathHelper.floor_double(entity.boundingBox.minY) + random.nextInt(2 * height + 1) - height;
			int z = MathHelper.floor_double(entity.posZ + Math.sin(angle) * distance);
			if (y <= minY || !entity.worldObj.blockExists(x, y, z)) {
				continue;
			}
			Vec3 target = Vec3.createVectorHelper(x + 0.5D, y, z + 0.5D);
			float weight = entity.getBlockPathWeight(x, y, z);
			if (weight > bestWeight && condition.test(target)) {
				best = target;
				bestWeight = weight;
			}
		}
		return best;
	}

	/**
	 * @return If a mob could be there, on the ground or in water
	 */
	public static boolean isReachable(World world, Vec3 target) {
		int x = MathHelper.floor_double(target.xCoord);
		int y = MathHelper.floor_double(target.yCoord);
		int z = MathHelper.floor_double(target.zCoord);
		if (isWater(world, target)) {
			return true;
		}
		return world.getBlock(x, y, z).getBlocksMovement(world, x, y, z) && !world.getBlock(x, y, z).getMaterial().isLiquid()
				&& world.getBlock(x, y - 1, z).getMaterial().isSolid();
	}

	public static boolean isWater(World world, Vec3 target) {
		return world.getBlock(MathHelper.floor_double(target.xCoord), MathHelper.floor_double(target.yCoord), MathHelper.floor_double(target.zCoord)).getMaterial() == Material.water;
	}
}
