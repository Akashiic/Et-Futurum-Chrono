package ganymedes01.etfuturum.entities.ai;

import ganymedes01.etfuturum.entities.INeutralMob;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAITarget;
import net.minecraft.entity.player.EntityPlayer;

import java.util.List;

/**
 * What mobs with a {@link NeutralAnger} do.
 */
public final class NeutralTasks {

	private NeutralTasks() {
	}

	/**
	 * Attacks a player again who comes back before it has calmed down.
	 */
	public static class AttackAngryAt extends EntityAITarget {

		private static final int CHANCE = 3;

		private final NeutralAnger anger;
		private EntityPlayer target;

		public AttackAngryAt(EntityCreature mob, NeutralAnger anger) {
			super(mob, true);
			this.anger = anger;
			setMutexBits(1);
		}

		@Override
		public boolean shouldExecute() {
			if (!anger.isAngry() || taskOwner.getRNG().nextInt(CHANCE) != 0) {
				return false;
			}
			target = PlayerSearch.findNearest(taskOwner, getTargetDistance(), player -> anger.isAngryAt(player) && isSuitableTarget(player, false));
			return target != null;
		}

		@Override
		public void startExecuting() {
			taskOwner.setAttackTarget(target);
			super.startExecuting();
		}
	}

	/**
	 * With the game rule universalAnger, a player who hurts it makes it angry at all players.
	 */
	public static class BlameEveryone extends EntityAIBase {

		private static final double ALERT_HEIGHT = 10;

		private final EntityCreature mob;
		private final NeutralAnger anger;
		private final double alertRange;
		private int lastHurtTime;

		/**
		 * @param alertRange How far others of its kind get angry too, or 0
		 */
		public BlameEveryone(EntityCreature mob, NeutralAnger anger, double alertRange) {
			this.mob = mob;
			this.anger = anger;
			this.alertRange = alertRange;
		}

		@Override
		public boolean shouldExecute() {
			return mob.func_142015_aE/*getRevengeTimer*/() > lastHurtTime && mob.getAITarget() instanceof EntityPlayer && NeutralAnger.isUniversal(mob.worldObj);
		}

		@Override
		public boolean continueExecuting() {
			return false;
		}

		@Override
		@SuppressWarnings("unchecked")
		public void startExecuting() {
			lastHurtTime = mob.func_142015_aE/*getRevengeTimer*/();
			anger.makeUniversal();
			if (alertRange <= 0) {
				return;
			}
			for (EntityCreature other : (List<EntityCreature>) mob.worldObj.getEntitiesWithinAABB(mob.getClass(), mob.boundingBox.expand(alertRange, ALERT_HEIGHT, alertRange))) {
				if (other != mob && ((INeutralMob) other).etfuturum$getAnger() != null) {
					((INeutralMob) other).etfuturum$getAnger().makeUniversal();
				}
			}
		}
	}
}
