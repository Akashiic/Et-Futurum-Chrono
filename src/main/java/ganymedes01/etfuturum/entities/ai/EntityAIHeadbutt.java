package ganymedes01.etfuturum.entities.ai;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.AxisAlignedBB;

/**
 * Runs to the target and attacks it as soon as it is next to it, which is not that often. Gives up when it can't be reached for too long.
 */
public class EntityAIHeadbutt extends EntityAIBase {

	private static final int INTERVAL = 40;
	private static final int BABY_INTERVAL = 15;
	private static final int MAX_UNREACHABLE_TIME = 200;
	private static final int PATH_INTERVAL = 10;
	private static final double REACH = 0.828D;
	private static final double MAX_DISTANCE = 24;
	/** Paths end a bit too early for something this wide. */
	private static final double STRAIGHT_DISTANCE = 3;

	private final EntityCreature entity;
	private int cooldown;
	private int pathDelay;
	private int unreachableTime;

	public EntityAIHeadbutt(EntityCreature entity) {
		this.entity = entity;
		setMutexBits(3);
	}

	private boolean isValid(EntityLivingBase target) {
		return target != null && target.isEntityAlive() && target.worldObj == entity.worldObj && entity.getDistanceSqToEntity(target) < MAX_DISTANCE * MAX_DISTANCE;
	}

	@Override
	public boolean shouldExecute() {
		EntityLivingBase target = entity.getAttackTarget();
		if (target != null && !isValid(target)) {
			entity.setAttackTarget(null);
			return false;
		}
		return target != null;
	}

	@Override
	public void startExecuting() {
		pathDelay = 0;
		unreachableTime = 0;
	}

	@Override
	public boolean continueExecuting() {
		return unreachableTime < MAX_UNREACHABLE_TIME && isValid(entity.getAttackTarget());
	}

	@Override
	public void resetTask() {
		entity.setAttackTarget(null);
		entity.getNavigator().clearPathEntity();
	}

	@Override
	public void updateTask() {
		EntityLivingBase target = entity.getAttackTarget();
		entity.getLookHelper().setLookPositionWithEntity(target, 30, 30);
		cooldown--;
		AxisAlignedBB reach = entity.boundingBox.expand(REACH, 0, REACH);
		if (reach.intersectsWith(target.boundingBox) && entity.getEntitySenses().canSee(target)) {
			unreachableTime = 0;
			entity.getNavigator().clearPathEntity();
			if (cooldown <= 0) {
				cooldown = entity.isChild() ? BABY_INTERVAL : INTERVAL;
				entity.attackEntityAsMob(target);
			}
			return;
		}
		if (--pathDelay <= 0) {
			pathDelay = PATH_INTERVAL + entity.getRNG().nextInt(PATH_INTERVAL);
			entity.getNavigator().tryMoveToEntityLiving(target, 1);
		}
		if (entity.getNavigator().noPath()) {
			unreachableTime++;
			if (entity.getDistanceSqToEntity(target) < STRAIGHT_DISTANCE * STRAIGHT_DISTANCE) {
				entity.getMoveHelper().setMoveTo(target.posX, target.posY, target.posZ, 1);
			}
		} else {
			unreachableTime = 0;
		}
	}
}
