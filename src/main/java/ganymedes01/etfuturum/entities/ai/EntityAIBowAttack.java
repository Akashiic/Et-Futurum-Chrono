package ganymedes01.etfuturum.entities.ai;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.item.ItemBow;

import java.util.function.IntSupplier;

/**
 * Walks sideways around the target while it shoots, as in newer versions. The mob needs an {@link ExtendedEntityMoveHelper}.
 */
public class EntityAIBowAttack<T extends EntityCreature & IRangedAttackMob> extends EntityAIBase {

	public static final int DRAW_TIME = 20;
	private static final int PATH_INTERVAL = 10;
	private static final int AIM_TIME = 20;
	private static final int MEMORY = 60;
	private static final int STRAFE_INTERVAL = 20;
	private static final float STRAFE_CHANGE_CHANCE = 0.3F;
	private static final float STRAFE_SPEED = 0.5F;

	private final T mob;
	private final double speed;
	private final IntSupplier restTime;
	private final float rangeSq;
	/** For how long it has seen the target, or negative if it has not. */
	private int sightTicks;
	private int pathTicks;
	private int restTicks;
	/** -1 if the bow is not drawn. */
	private int drawTicks = -1;
	/** -1 if it walks to the target. */
	private int strafeTicks = -1;
	private boolean strafesLeft;
	private boolean strafesBack;

	public EntityAIBowAttack(T mob, double speed, int restTime, float range) {
		this(mob, speed, () -> restTime, range);
	}

	/**
	 * @param restTime The ticks after a shot before it draws the bow again
	 */
	public EntityAIBowAttack(T mob, double speed, IntSupplier restTime, float range) {
		this.mob = mob;
		this.speed = speed;
		this.restTime = restTime;
		rangeSq = range * range;
		setMutexBits(3);
	}

	private boolean hasBow() {
		return mob.getHeldItem() != null && mob.getHeldItem().getItem() instanceof ItemBow;
	}

	@Override
	public boolean shouldExecute() {
		return hasBow() && mob.getAttackTarget() != null && mob.getAttackTarget().isEntityAlive();
	}

	@Override
	public void resetTask() {
		mob.getNavigator().clearPathEntity();
		mob.moveStrafing = 0;
		sightTicks = 0;
		pathTicks = 0;
		restTicks = 0;
		drawTicks = -1;
		strafeTicks = -1;
	}

	@Override
	public void updateTask() {
		EntityLivingBase target = mob.getAttackTarget();
		if (target == null) {
			return;
		}
		boolean canSee = mob.getEntitySenses().canSee(target);
		if (canSee != sightTicks > 0) {
			sightTicks = 0;
		}
		sightTicks += canSee ? 1 : -1;
		move(target);
		if (drawTicks >= 0) {
			drawTicks++;
			if (!canSee && sightTicks < -MEMORY) {
				drawTicks = -1;
			} else if (canSee && drawTicks >= DRAW_TIME) {
				drawTicks = -1;
				restTicks = restTime.getAsInt();
				mob.attackEntityWithRangedAttack(target, 1);
			}
		} else if (--restTicks <= 0 && sightTicks >= -MEMORY) {
			drawTicks = 0;
		}
	}

	private void move(EntityLivingBase target) {
		double distance = mob.getDistanceSqToEntity(target);
		if (distance > rangeSq || sightTicks < AIM_TIME) {
			if (--pathTicks <= 0) {
				pathTicks = PATH_INTERVAL;
				mob.getNavigator().tryMoveToEntityLiving(target, speed);
			}
			mob.getLookHelper().setLookPositionWithEntity(target, 30, 30);
			mob.moveStrafing = 0;
			strafeTicks = -1;
			return;
		}
		mob.getNavigator().clearPathEntity();
		pathTicks = 0;
		if (++strafeTicks >= STRAFE_INTERVAL) {
			strafeTicks = 0;
			strafesLeft ^= mob.getRNG().nextFloat() < STRAFE_CHANGE_CHANCE;
			strafesBack ^= mob.getRNG().nextFloat() < STRAFE_CHANGE_CHANCE;
		}
		if (distance > rangeSq * 0.75F) {
			strafesBack = false;
		} else if (distance < rangeSq * 0.25F) {
			strafesBack = true;
		}
		((ExtendedEntityMoveHelper) mob.getMoveHelper()).setStrafe(strafesBack ? -STRAFE_SPEED : STRAFE_SPEED, strafesLeft ? STRAFE_SPEED : -STRAFE_SPEED);
		mob.faceEntity(target, 30, 30);
		mob.getLookHelper().setLookPositionWithEntity(target, 30, 30);
	}
}
