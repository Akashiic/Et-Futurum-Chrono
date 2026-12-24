package ganymedes01.etfuturum.entities.ai;

import ganymedes01.etfuturum.entities.ICrossbowUser;
import ganymedes01.etfuturum.items.ItemCrossbow;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.item.ItemStack;

/**
 * Goes near the target, draws the crossbow, aims for a while and shoots.
 */
public class EntityAICrossbowAttack<T extends EntityCreature & ICrossbowUser> extends EntityAIBase {

	private static final float SHOT_SPEED = 1.6F;

	private enum State {
		UNCHARGED, CHARGING, AIMING
	}

	private final T mob;
	private final double speed;
	private final double rangeSq;
	private State state = State.UNCHARGED;
	private int seenTicks;
	private int chargeTicks;
	private int aimTicks;
	private int pathDelay;

	public EntityAICrossbowAttack(T mob, double speed, float range) {
		this.mob = mob;
		this.speed = speed;
		rangeSq = range * range;
		setMutexBits(3);
	}

	private boolean hasCrossbow() {
		ItemStack held = mob.getHeldItem();
		return held != null && held.getItem() instanceof ItemCrossbow;
	}

	@Override
	public boolean shouldExecute() {
		EntityLivingBase target = mob.getAttackTarget();
		return target != null && target.isEntityAlive() && hasCrossbow();
	}

	@Override
	public boolean continueExecuting() {
		return shouldExecute();
	}

	@Override
	public void startExecuting() {
		state = ItemCrossbow.isCharged(mob.getHeldItem()) ? State.AIMING : State.UNCHARGED;
		aimTicks = 20;
		seenTicks = 0;
		pathDelay = 0;
	}

	@Override
	public void resetTask() {
		mob.setAttackTarget(null);
		mob.setChargingCrossbow(false);
		mob.getNavigator().clearPathEntity();
		seenTicks = 0;
	}

	@Override
	public void updateTask() {
		EntityLivingBase target = mob.getAttackTarget();
		if (target == null) {
			return;
		}
		boolean canSee = mob.getEntitySenses().canSee(target);
		if (canSee != seenTicks > 0) {
			seenTicks = 0;
		}
		seenTicks += canSee ? 1 : -1;

		boolean approach = (mob.getDistanceSqToEntity(target) > rangeSq || seenTicks < 5) && aimTicks == 0;
		if (approach) {
			if (--pathDelay <= 0) {
				mob.getNavigator().tryMoveToEntityLiving(target, state == State.UNCHARGED ? speed : speed * 0.5D);
				pathDelay = 20 + mob.getRNG().nextInt(20);
			}
		} else {
			pathDelay = 0;
			mob.getNavigator().clearPathEntity();
		}
		mob.getLookHelper().setLookPositionWithEntity(target, 30, 30);

		ItemStack crossbow = mob.getHeldItem();
		switch (state) {
			case UNCHARGED -> {
				aimTicks = 0;
				if (!approach) {
					state = State.CHARGING;
					chargeTicks = 0;
					mob.setChargingCrossbow(true);
				}
			}
			case CHARGING -> {
				chargeTicks++;
				ItemCrossbow.playChargeSounds(mob, crossbow, chargeTicks);
				if (chargeTicks >= ItemCrossbow.getChargeTicks(crossbow)) {
					ItemCrossbow.loadArrow(crossbow);
					mob.setChargingCrossbow(false);
					state = State.AIMING;
					aimTicks = 20 + mob.getRNG().nextInt(20);
				}
			}
			case AIMING -> {
				if (aimTicks > 0) {
					aimTicks--;
				} else if (canSee) {
					ItemCrossbow.shootAt(mob, crossbow, target, SHOT_SPEED);
					mob.onCrossbowAttackPerformed();
					state = State.UNCHARGED;
				}
			}
		}
	}
}
