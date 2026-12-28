package ganymedes01.etfuturum.entities.ai;

import ganymedes01.etfuturum.entities.IModernEnderman;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAITarget;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.player.EntityPlayer;

/**
 * Endermites make endermen attack them by themselves, so there is no task for that.
 */
public final class EndermanTasks {

	/** How far they notice players and remember who has hurt them. */
	public static final double RANGE = 64;

	private EndermanTasks() {
	}

	public static void addTo(EntityEnderman enderman) {
		IModernEnderman modern = (IModernEnderman) enderman;
		enderman.getNavigator().setAvoidsWater(true);
		enderman.tasks.addTask(0, new EntityAISwimming(enderman));
		enderman.tasks.addTask(1, new Freeze(enderman, modern));
		enderman.tasks.addTask(2, new EntityAIMeleeAttack(enderman, 1, false));
		enderman.tasks.addTask(7, new EntityAIWander(enderman, 1));
		enderman.tasks.addTask(8, new EntityAIWatchClosest(enderman, EntityPlayer.class, 8));
		enderman.tasks.addTask(8, new EntityAILookIdle(enderman));
		enderman.targetTasks.addTask(1, new AttackStaringPlayer(enderman, modern));
		enderman.targetTasks.addTask(2, new Retaliate(enderman, modern));
	}

	/**
	 * Stands still while the player that it attacks looks at it from nearby.
	 */
	private static class Freeze extends EntityAIBase {

		private static final double RANGE = 16;

		private final EntityEnderman enderman;
		private final IModernEnderman modern;

		private Freeze(EntityEnderman enderman, IModernEnderman modern) {
			this.enderman = enderman;
			this.modern = modern;
			setMutexBits(5);
		}

		@Override
		public boolean shouldExecute() {
			return enderman.getAttackTarget() instanceof EntityPlayer player && enderman.getDistanceSqToEntity(player) <= RANGE * RANGE && modern.etfuturum$isStaredAtBy(player);
		}

		@Override
		public void startExecuting() {
			enderman.getNavigator().clearPathEntity();
		}

		@Override
		public void updateTask() {
			EntityLivingBase target = enderman.getAttackTarget();
			if (target != null) {
				enderman.getLookHelper().setLookPositionWithEntity(target, 10, enderman.getVerticalFaceSpeed());
			}
		}
	}

	private static class Retaliate extends EntityAIRetaliate {

		private final EntityEnderman enderman;
		private final IModernEnderman modern;

		private Retaliate(EntityEnderman enderman, IModernEnderman modern) {
			super(enderman, RANGE, false);
			this.enderman = enderman;
			this.modern = modern;
		}

		@Override
		public boolean shouldExecute() {
			if (!super.shouldExecute()) {
				return false;
			}
			if (enderman.getAITarget() instanceof EntityPlayer && NeutralAnger.isUniversal(enderman.worldObj)) {
				ignoreLastHit();
				modern.etfuturum$getAnger().makeUniversal();
				return false;
			}
			return true;
		}
	}

	private static class AttackStaringPlayer extends EntityAITarget {

		private static final int STARE_TIME = 5;
		private static final double TOO_CLOSE = 4;
		private static final double TOO_FAR = 16;
		private static final int FOLLOW_DELAY = 30;

		private final EntityEnderman enderman;
		private final IModernEnderman modern;
		private EntityPlayer staring;
		private EntityPlayer target;
		private int stareTime;
		private int followTime;

		private AttackStaringPlayer(EntityEnderman enderman, IModernEnderman modern) {
			super(enderman, false);
			this.enderman = enderman;
			this.modern = modern;
			setMutexBits(1);
		}

		@Override
		protected double getTargetDistance() {
			return RANGE;
		}

		private boolean isProvokedBy(EntityPlayer player) {
			return enderman.riddenByEntity != player && (modern.etfuturum$getAnger().isAngryAt(player) || modern.etfuturum$isStaredAtBy(player));
		}

		@Override
		public boolean shouldExecute() {
			staring = PlayerSearch.findNearest(enderman, RANGE, player -> isProvokedBy(player) && enderman.getEntitySenses().canSee(player));
			return staring != null;
		}

		@Override
		public void startExecuting() {
			stareTime = STARE_TIME;
			followTime = 0;
			modern.etfuturum$onStaredAt();
		}

		@Override
		public boolean continueExecuting() {
			if (staring != null) {
				if (!staring.isEntityAlive() || staring.worldObj != enderman.worldObj || !isProvokedBy(staring)) {
					return false;
				}
				enderman.faceEntity(staring, 10, 10);
				return true;
			}
			if (target != null) {
				return target.worldObj == enderman.worldObj && PlayerSearch.isAttackable(target) && enderman.riddenByEntity != target;
			}
			return super.continueExecuting();
		}

		@Override
		public void resetTask() {
			staring = null;
			target = null;
			super.resetTask();
		}

		@Override
		public void updateTask() {
			if (staring != null) {
				if (--stareTime <= 0) {
					target = staring;
					staring = null;
					enderman.setAttackTarget(target);
					super.startExecuting();
				}
				return;
			}
			if (enderman.getAttackTarget() == null) {
				target = null;
			}
			if (target == null || enderman.ridingEntity != null) {
				return;
			}
			double distance = enderman.getDistanceSqToEntity(target);
			if (modern.etfuturum$isStaredAtBy(target)) {
				if (distance < TOO_CLOSE * TOO_CLOSE) {
					modern.etfuturum$teleportRandomly();
				}
				followTime = 0;
			} else if (distance > TOO_FAR * TOO_FAR && followTime++ >= FOLLOW_DELAY && modern.etfuturum$teleportTo(target)) {
				followTime = 0;
			}
		}
	}
}
