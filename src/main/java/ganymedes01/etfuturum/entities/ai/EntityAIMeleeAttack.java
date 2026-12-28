package ganymedes01.etfuturum.entities.ai;

import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

/**
 * Follows the target and hits it once per second if nothing else is given, with the reach of newer versions.
 */
public class EntityAIMeleeAttack extends EntityAIBase {

	private static final int ATTACK_INTERVAL = 20;
	private static final int PATH_INTERVAL = 4;
	/** How long it waits before it looks again if it can attack, also after it has stopped */
	public static final int CHECK_INTERVAL = 20;
	private static final double REACH = 0.83D;
	private static final float REPATH_CHANCE = 0.05F;

	protected final EntityCreature mob;
	private final double speed;
	private final boolean persistent;
	private final int attackInterval;
	private final Vec3 pathedTarget = Vec3.createVectorHelper(0, 0, 0);
	private int nextCheck;
	private PathEntity path;
	private int pathDelay;
	private int attackDelay;

	public EntityAIMeleeAttack(EntityCreature mob, double speed) {
		this(mob, speed, true);
	}

	public EntityAIMeleeAttack(EntityCreature mob, double speed, boolean persistent) {
		this(mob, speed, persistent, ATTACK_INTERVAL);
	}

	/**
	 * @param persistent If it goes on next to the target. Or else it stops where its path ends, and starts again with its next check.
	 */
	public EntityAIMeleeAttack(EntityCreature mob, double speed, boolean persistent, int attackInterval) {
		this.mob = mob;
		this.speed = speed;
		this.persistent = persistent;
		this.attackInterval = attackInterval;
		setMutexBits(3);
	}

	/**
	 * Hits the target with the attack damage and the enchantments of the mob, what attackEntityAsMob does for monsters.
	 */
	public static boolean hit(EntityLivingBase mob, Entity target) {
		float damage = (float) mob.getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue();
		int knockback = 0;
		if (target instanceof EntityLivingBase living) {
			damage += EnchantmentHelper.getEnchantmentModifierLiving(mob, living);
			knockback = EnchantmentHelper.getKnockbackModifier(mob, living);
		}
		if (!target.attackEntityFrom(DamageSource.causeMobDamage(mob), damage)) {
			return false;
		}
		if (knockback > 0) {
			float yaw = mob.rotationYaw * (float) Math.PI / 180F;
			target.addVelocity(-MathHelper.sin(yaw) * knockback * 0.5F, 0.1D, MathHelper.cos(yaw) * knockback * 0.5F);
		}
		int fire = EnchantmentHelper.getFireAspectModifier(mob);
		if (fire > 0) {
			target.setFire(fire * 4);
		}
		if (target instanceof EntityLivingBase living) {
			EnchantmentHelper.func_151384_a/*applyThornEnchantments*/(living, mob);
		}
		EnchantmentHelper.func_151385_b/*applyArthropodEnchantments*/(mob, target);
		return true;
	}

	private boolean hasTarget() {
		return mob.getAttackTarget() != null && mob.getAttackTarget().isEntityAlive();
	}

	protected int getCheckInterval() {
		return CHECK_INTERVAL;
	}

	@Override
	public boolean shouldExecute() {
		if (mob.ticksExisted < nextCheck) {
			return false;
		}
		nextCheck = mob.ticksExisted + getCheckInterval();
		if (!hasTarget()) {
			return false;
		}
		path = mob.getNavigator().getPathToEntityLiving(mob.getAttackTarget());
		return path != null || isInReach(mob, mob.getAttackTarget());
	}

	@Override
	public boolean continueExecuting() {
		return hasTarget() && (persistent || !mob.getNavigator().noPath());
	}

	@Override
	public void startExecuting() {
		mob.getNavigator().setPath(path, speed);
		pathDelay = 0;
		attackDelay = 0;
	}

	@Override
	public void resetTask() {
		mob.getNavigator().clearPathEntity();
	}

	@Override
	public void updateTask() {
		EntityLivingBase target = mob.getAttackTarget();
		if (target == null) {
			return;
		}
		mob.getLookHelper().setLookPositionWithEntity(target, 30, 30);
		if (mob.ticksExisted >= pathDelay && hasMoved(target)) {
			pathedTarget.xCoord = target.posX;
			pathedTarget.yCoord = target.boundingBox.minY;
			pathedTarget.zCoord = target.posZ;
			double distance = mob.getDistanceSqToEntity(target);
			pathDelay = mob.ticksExisted + PATH_INTERVAL + mob.getRNG().nextInt(7) + (distance > 1024 ? 10 : distance > 256 ? 5 : 0);
			if (!mob.getNavigator().tryMoveToEntityLiving(target, speed)) {
				pathDelay += 15;
			}
		}
		if (attackDelay > 0) {
			attackDelay--;
		}
		attackIfPossible(target);
	}

	private boolean hasMoved(EntityLivingBase target) {
		return pathedTarget.xCoord == 0 && pathedTarget.yCoord == 0 && pathedTarget.zCoord == 0
				|| pathedTarget.squareDistanceTo(target.posX, target.boundingBox.minY, target.posZ) >= 1
				|| mob.getRNG().nextFloat() < REPATH_CHANCE;
	}

	protected void attackIfPossible(EntityLivingBase target) {
		if (canAttack(target)) {
			resetAttackDelay();
			mob.attackEntityAsMob(target);
		}
	}

	protected final boolean canAttack(EntityLivingBase target) {
		return attackDelay == 0 && isInReach(mob, target) && mob.getEntitySenses().canSee(target);
	}

	public static boolean isInReach(Entity mob, Entity target) {
		return mob.boundingBox.expand(REACH, 0, REACH).intersectsWith(target.boundingBox);
	}

	protected final int getAttackDelay() {
		return attackDelay;
	}

	protected final void resetAttackDelay() {
		attackDelay = attackInterval;
	}
}
