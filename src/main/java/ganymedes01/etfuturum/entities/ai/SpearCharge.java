package ganymedes01.etfuturum.entities.ai;

import ganymedes01.etfuturum.entities.ai.walking.RandomPlaces;
import ganymedes01.etfuturum.items.ItemSpear;
import ganymedes01.etfuturum.spear.SpearCombat;
import ganymedes01.etfuturum.spear.SpearType;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.Vec3;

/**
 * How mobs fight with a spear: they run at the target with it, move away to run at it again, and take a break once the spear is up.
 */
public final class SpearCharge {

	private static final double APPROACH_RANGE = 10;
	private static final double CLOSE_RANGE = 2;
	private static final int MIN_RETREAT_RANGE = 6;
	private static final int MAX_RETREAT_RANGE = 7;
	private static final int MIN_BREAK_RANGE = 9;
	private static final int MAX_BREAK_RANGE = 11;
	private static final int MAX_BREAK = 100;
	private static final int MOUNTED_RANGE = 2;
	private static final int PATH_INTERVAL = 5;
	private static final int HEIGHT_RANGE = 7;
	private static final float TURN_SPEED = 30;

	private final EntityLiving mob;
	private final EntityCreature mover;
	private final double speed;
	private boolean isCharging;
	private int chargeTicks;
	private int breakTicks;
	private int pathDelay;
	private Vec3 away;

	/**
	 * @param mover The mob itself or what it rides
	 */
	public SpearCharge(EntityLiving mob, EntityCreature mover, double speed) {
		this.mob = mob;
		this.mover = mover;
		this.speed = speed;
	}

	public static boolean canCharge(EntityLiving mob) {
		return ItemSpear.isSpear(mob.getHeldItem()) && mob.getAttackTarget() != null && mob.getAttackTarget().isEntityAlive();
	}

	/**
	 * Only while {@link #canCharge}, {@link #stop} has to follow.
	 */
	public void update() {
		EntityLivingBase target = mob.getAttackTarget();
		double distance = mob.getDistanceToEntity(target);
		mob.faceEntity(target, TURN_SPEED, TURN_SPEED);
		mob.rotationYawHead = mob.rotationYaw;
		mob.getLookHelper().setLookPositionWithEntity(target, TURN_SPEED, TURN_SPEED);
		pathDelay--;
		if (breakTicks > 0) {
			if (--breakTicks == 0 || mover.getNavigator().noPath()) {
				breakTicks = 0;
				away = null;
			}
			return;
		}
		if (!isCharging) {
			if (distance > APPROACH_RANGE) {
				follow(target);
				return;
			}
			isCharging = true;
			chargeTicks = 0;
			mob.setEating(true);
			SpearCombat.startCharge(mob);
		}
		SpearType type = ((ItemSpear) mob.getHeldItem().getItem()).getType();
		SpearCombat.charge(mob, mob.getHeldItem(), chargeTicks);
		if (++chargeTicks > type.delayTicks + type.damageTicks) {
			lowerSpear();
			if (moveAway(target, MIN_BREAK_RANGE, MAX_BREAK_RANGE)) {
				breakTicks = MAX_BREAK;
			}
		} else if (away == null) {
			follow(target);
			if (distance < CLOSE_RANGE) {
				moveAway(target, MIN_RETREAT_RANGE, MAX_RETREAT_RANGE);
			}
		} else if (mover.getNavigator().noPath()) {
			away = null;
		}
	}

	private void follow(EntityLivingBase target) {
		if (pathDelay <= 0) {
			pathDelay = PATH_INTERVAL;
			mover.getNavigator().tryMoveToEntityLiving(target, speed);
		}
	}

	/**
	 * @param min How far from the target it wants to be at least
	 */
	private boolean moveAway(EntityLivingBase target, int min, int max) {
		double distance = mob.getDistanceToEntity(target) - (mob == mover ? 0 : MOUNTED_RANGE);
		away = RandomPlaces.onLandAwayFrom(mover, Math.max(0, min - distance), Math.max(1, max - distance), HEIGHT_RANGE, Vec3.createVectorHelper(target.posX, target.posY, target.posZ));
		if (away != null && !mover.getNavigator().tryMoveToXYZ(away.xCoord, away.yCoord, away.zCoord, speed)) {
			away = null;
		}
		return away != null;
	}

	private void lowerSpear() {
		isCharging = false;
		mob.setEating(false);
	}

	public void stop() {
		lowerSpear();
		breakTicks = 0;
		away = null;
		mover.getNavigator().clearPathEntity();
	}
}
