package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityFireworkRocket;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;

import java.util.List;
import java.util.function.Predicate;

/**
 * What firework rockets hit and hurt.
 */
public final class FireworkRockets {

	private static final double RANGE = 5;
	private static final float MAX_HIT_MARGIN = 0.3F;
	private static final byte EXPLODE_STATUS = 17;

	private FireworkRockets() {
	}

	/**
	 * @return The first entity in its way in this tick, or null
	 */
	public static Entity findEntity(EntityFireworkRocket rocket, Predicate<Entity> canHit) {
		List<Entity> targets = Utils.getEntitiesInPath(rocket, ProjectileMotion.getMargin(rocket, MAX_HIT_MARGIN), true, canHit);
		return targets.isEmpty() ? null : targets.get(0);
	}

	public static MovingObjectPosition findBlock(EntityFireworkRocket rocket) {
		Vec3 start = Vec3.createVectorHelper(rocket.posX, rocket.posY, rocket.posZ);
		return ProjectileHits.findBlock(rocket, rocket.worldObj, start, start.addVector(rocket.motionX, rocket.motionY, rocket.motionZ));
	}

	/**
	 * It explodes at everything alive, but only at blocks if it has a firework star.
	 *
	 * @param entity What {@link #findEntity} has found
	 * @param block  What {@link #findBlock} has found
	 */
	public static void hit(EntityFireworkRocket rocket, EntityLivingBase shooter, Entity entity, MovingObjectPosition block) {
		if (entity != null) {
			explode(rocket, shooter);
		} else if (block != null) {
			ProjectileHits.hitBlock(rocket, block);
			if (getExplosions(rocket) > 0) {
				explode(rocket, shooter);
			}
		}
	}

	private static void explode(EntityFireworkRocket rocket, EntityLivingBase shooter) {
		rocket.worldObj.setEntityState(rocket, EXPLODE_STATUS);
		VibrationManager.emit(rocket.worldObj, VibrationEvent.EXPLODE, rocket.posX, rocket.posY, rocket.posZ, shooter, null);
		rocket.setDead();
		dealDamage(rocket, shooter);
	}

	private static int getExplosions(EntityFireworkRocket rocket) {
		ItemStack stack = rocket.getDataWatcher().getWatchableObjectItemStack(8);
		if (stack == null || !stack.hasTagCompound()) {
			return 0;
		}
		return stack.getTagCompound().getCompoundTag("Fireworks").getTagList("Explosions", 10).tagCount();
	}

	@SuppressWarnings("unchecked")
	public static void dealDamage(EntityFireworkRocket rocket, EntityLivingBase shooter) {
		int explosions = getExplosions(rocket);
		if (explosions == 0) {
			return;
		}
		float damage = 5 + explosions * 2;
		DamageSource source = new EntityDamageSourceIndirect("fireworks", rocket, shooter).setExplosion();
		EntityLivingBase boosted = rocket instanceof EntityBoostingFireworkRocket boosting ? boosting.getBoostedEntity() : null;
		if (boosted != null) {
			boosted.attackEntityFrom(source, damage);
		}
		for (Entity target : (List<EntityLivingBase>) rocket.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, rocket.boundingBox.expand(RANGE, RANGE, RANGE))) {
			double distance = rocket.getDistanceToEntity(target);
			if (target != boosted && distance <= RANGE && canReach(rocket, target)) {
				target.attackEntityFrom(source, damage * (float) Math.sqrt((RANGE - distance) / RANGE));
			}
		}
	}

	private static boolean canReach(Entity rocket, Entity target) {
		for (int i = 0; i < 2; i++) {
			Vec3 end = Vec3.createVectorHelper(target.posX, target.boundingBox.minY + target.height * 0.5D * i, target.posZ);
			if (rocket.worldObj.func_147447_a/*rayTraceBlocks*/(Vec3.createVectorHelper(rocket.posX, rocket.posY, rocket.posZ), end, false, true, false) == null) {
				return true;
			}
		}
		return false;
	}
}
