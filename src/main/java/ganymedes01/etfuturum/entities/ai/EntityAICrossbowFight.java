package ganymedes01.etfuturum.entities.ai;

import ganymedes01.etfuturum.entities.ICrossbowUser;
import ganymedes01.etfuturum.items.ItemCrossbow;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.item.ItemStack;

/**
 * How piglins use a crossbow. Unlike pillagers, see {@link EntityAICrossbowAttack}, they always run, and only draw it while they see a target in range.
 */
public class EntityAICrossbowFight<T extends EntityCreature & ICrossbowUser> extends EntityAIBase {

	private static final float SHOT_SPEED = 1.6F;
	private static final int RANGE = 8;
	private static final int STOP_RANGE = RANGE - 1;
	private static final int PATH_INTERVAL = 10;

	private enum State {
		UNCHARGED, CHARGING, CHARGED, READY
	}

	private final T mob;
	private final double speed;
	private State state = State.UNCHARGED;
	private int chargeTicks;
	private int delay;
	private int pathDelay;

	public EntityAICrossbowFight(T mob, double speed) {
		this.mob = mob;
		this.speed = speed;
		setMutexBits(3);
	}

	private static boolean isCrossbow(ItemStack stack) {
		return stack != null && stack.getItem() instanceof ItemCrossbow;
	}

	@Override
	public boolean shouldExecute() {
		EntityLivingBase target = mob.getAttackTarget();
		return target != null && target.isEntityAlive() && isCrossbow(mob.getHeldItem());
	}

	@Override
	public void startExecuting() {
		pathDelay = 0;
	}

	@Override
	public void resetTask() {
		stopCharging();
		mob.getNavigator().clearPathEntity();
	}

	/**
	 * It forgets how far it has drawn it, but an arrow that is already loaded stays there.
	 */
	private void stopCharging() {
		if (state == State.CHARGING) {
			state = State.UNCHARGED;
			mob.setChargingCrossbow(false);
		}
	}

	@Override
	public void updateTask() {
		EntityLivingBase target = mob.getAttackTarget();
		if (target == null) {
			return;
		}
		boolean canSee = mob.getEntitySenses().canSee(target);
		double distance = mob.getDistanceSqToEntity(target);
		mob.getLookHelper().setLookPositionWithEntity(target, 30, 30);
		if (canSee && distance < STOP_RANGE * STOP_RANGE) {
			mob.getNavigator().clearPathEntity();
			pathDelay = 0;
		} else if (--pathDelay <= 0) {
			pathDelay = PATH_INTERVAL;
			mob.getNavigator().tryMoveToEntityLiving(target, speed);
		}
		if (canSee && distance < RANGE * RANGE) {
			useCrossbow(target, mob.getHeldItem());
		} else {
			stopCharging();
		}
	}

	private void useCrossbow(EntityLivingBase target, ItemStack crossbow) {
		switch (state) {
			case UNCHARGED -> {
				state = State.CHARGING;
				chargeTicks = 0;
				mob.setChargingCrossbow(true);
			}
			case CHARGING -> {
				chargeTicks++;
				ItemCrossbow.playChargeSounds(mob, crossbow, chargeTicks);
				if (chargeTicks >= ItemCrossbow.getChargeTicks(crossbow)) {
					ItemCrossbow.loadArrow(crossbow);
					mob.setChargingCrossbow(false);
					state = State.CHARGED;
					delay = 20 + mob.getRNG().nextInt(20);
				}
			}
			case CHARGED -> {
				if (--delay <= 0) {
					state = State.READY;
				}
			}
			case READY -> {
				state = State.UNCHARGED;
				if (ItemCrossbow.isCharged(crossbow)) {
					ItemCrossbow.shootAt(mob, crossbow, target, SHOT_SPEED);
					mob.onCrossbowAttackPerformed();
				}
			}
		}
	}
}
