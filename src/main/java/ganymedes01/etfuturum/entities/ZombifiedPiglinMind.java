package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.ducks.IZombifiedPiglin;
import ganymedes01.etfuturum.entities.ai.EntityAIMeleeAttack;
import ganymedes01.etfuturum.entities.ai.EntityAISpearAttack;
import ganymedes01.etfuturum.gamerule.ModernGameRule;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAITarget;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.EnumDifficulty;

import java.util.List;
import java.util.Random;

/**
 * The anger of a zombified piglin and what it does with it. It is only angry at the one that has hurt it or one of its kind, tells the others around it
 * as long as it sees its target, and calms down some time after it has lost it.
 */
public class ZombifiedPiglinMind {

	public static final double SPEED = 0.23D;
	public static final double FOLLOW_RANGE = 35;
	private static final AttributeModifier ANGRY_SPEED = new AttributeModifier("Zombified piglin anger speed", 0.05D, 0).setSaved(false);

	private static final int ALERT_HEIGHT = 10;
	private static final int UNSEEN_TIME = 300;
	private static final int TARGET_CHANCE = 3;
	private static final int RESTORE_TIME = 100;
	private static final int SPEAR_CHANCE = 20;

	private final EntityPigZombie mob;
	private final AngerTarget target = new AngerTarget();
	private long angerEnd;
	private int angrySoundDelay;
	private int alertDelay;

	public ZombifiedPiglinMind(EntityPigZombie mob) {
		this.mob = mob;
	}

	/**
	 * @return Null if it doesn't have one
	 */
	public static ZombifiedPiglinMind get(EntityPigZombie mob) {
		return mob instanceof IZombifiedPiglin piglin ? piglin.etfuturum$getMind() : null;
	}

	public static ItemStack getRandomWeapon(Random rand) {
		return ModItems.GOLDEN_SPEAR.isEnabled() && rand.nextInt(SPEAR_CHANCE) == 0 ? ModItems.GOLDEN_SPEAR.newItemStack() : new ItemStack(Items.golden_sword);
	}

	public void addTasks() {
		mob.tasks.taskEntries.clear();
		mob.targetTasks.taskEntries.clear();
		if (ModItems.GOLDEN_SPEAR.isEnabled()) {
			mob.tasks.addTask(1, new EntityAISpearAttack(mob, 1) {
				@Override
				public void startExecuting() {
					super.startExecuting();
					setAggressive(true);
				}

				@Override
				public void resetTask() {
					super.resetTask();
					setAggressive(false);
				}
			});
		}
		mob.tasks.addTask(2, new AttackTask());
		mob.tasks.addTask(7, new EntityAIWander(mob, 1));
		mob.tasks.addTask(8, new EntityAIWatchClosest(mob, EntityPlayer.class, 8));
		mob.tasks.addTask(8, new EntityAILookIdle(mob));
		mob.targetTasks.addTask(1, new RetaliateTask());
		mob.targetTasks.addTask(2, new AngryTargetTask());
		mob.targetTasks.addTask(3, new UniversalAngerTask());
	}

	private void setAggressive(boolean aggressive) {
		((IZombifiedPiglin) mob).etfuturum$setAggressive(aggressive);
	}

	/* Anger */

	public boolean isAngry() {
		return angerEnd > mob.worldObj.getTotalWorldTime();
	}

	private boolean hasUniversalAnger() {
		return ModernGameRule.UNIVERSAL_ANGER.isEnabled(mob.worldObj);
	}

	public boolean isAngryAt(EntityLivingBase entity) {
		if (!isAttackable(entity)) {
			return false;
		}
		return target.matches(entity) || entity instanceof EntityPlayer && !target.isSet() && isAngry() && hasUniversalAnger();
	}

	private boolean isAttackable(EntityLivingBase entity) {
		return IHoglin.isAttackable(entity) && !(entity instanceof EntityPlayer && mob.worldObj.difficultySetting == EnumDifficulty.PEACEFUL);
	}

	private EntityLivingBase getValidTarget() {
		EntityLivingBase current = mob.getAttackTarget();
		return current != null && isAttackable(current) ? current : null;
	}

	private int getRandomTime(int minSeconds, int maxSeconds) {
		return (minSeconds + mob.getRNG().nextInt(maxSeconds - minSeconds + 1)) * 20;
	}

	private void renewAnger() {
		angerEnd = mob.worldObj.getTotalWorldTime() + 400 + mob.getRNG().nextInt(381);
	}

	public void calmDown() {
		mob.setRevengeTarget(null);
		target.clear();
		mob.setAttackTarget(null);
		angerEnd = 0;
	}

	public void onDeathOf(EntityPlayer player) {
		if (target.matches(player)) {
			calmDown();
		}
	}

	/**
	 * Has to be called before it gets a new target.
	 */
	public void onNewTarget(EntityLivingBase newTarget) {
		if (newTarget != null && getValidTarget() == null) {
			angrySoundDelay = mob.getRNG().nextInt(21);
			alertDelay = getAlertDelay();
		}
	}

	private int getAlertDelay() {
		return 80 + mob.getRNG().nextInt(41);
	}

	/**
	 * Has to be called in each tick, on the server.
	 */
	public void update() {
		if (!target.isSet() && angerEnd == 0 && mob.getAttackTarget() == null) {
			return;
		}
		IAttributeInstance speed = mob.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
		boolean isFast = speed.getModifier(ANGRY_SPEED.getID()) != null;
		if (isAngry()) {
			if (!isFast && !mob.isChild()) {
				speed.applyModifier(ANGRY_SPEED);
			}
			if (angrySoundDelay > 0 && --angrySoundDelay == 0) {
				((IZombifiedPiglin) mob).etfuturum$playAngrySound();
			}
		} else if (isFast) {
			speed.removeModifier(ANGRY_SPEED);
		}
		updateAnger();
		if (getValidTarget() != null && --alertDelay < 0) {
			alertDelay = getAlertDelay();
			if (mob.getEntitySenses().canSee(mob.getAttackTarget())) {
				alertOthers(mob.getAttackTarget());
			}
		}
	}

	private void updateAnger() {
		if (mob.ticksExisted < RESTORE_TIME && isAngry() && mob.getAttackTarget() == null && target.get(mob.worldObj) != null && isAttackable(target.get(mob.worldObj))) {
			mob.setAttackTarget(target.get(mob.worldObj));
		}
		EntityLivingBase old = mob.getAttackTarget();
		if (old != null && old.getHealth() <= 0 && !(old instanceof EntityPlayer) && target.matches(old)) {
			calmDown();
			return;
		}
		EntityLivingBase current = getValidTarget();
		if (current != null) {
			if (!target.matches(current)) {
				target.set(current);
			}
			renewAnger();
		}
		if (!isAngry() || target.get(mob.worldObj) instanceof EntityPlayer player && (player.capabilities.disableDamage || mob.worldObj.difficultySetting == EnumDifficulty.PEACEFUL)) {
			calmDown();
			mob.getEntityAttribute(SharedMonsterAttributes.movementSpeed).removeModifier(ANGRY_SPEED);
		}
	}

	@SuppressWarnings("unchecked")
	private List<EntityPigZombie> getOthers() {
		double range = mob.getEntityAttribute(SharedMonsterAttributes.followRange).getAttributeValue();
		AxisAlignedBB box = AxisAlignedBB.getBoundingBox(mob.posX, mob.posY, mob.posZ, mob.posX + 1, mob.posY + 1, mob.posZ + 1).expand(range, ALERT_HEIGHT, range);
		return mob.worldObj.selectEntitiesWithinAABB(EntityPigZombie.class, box, other -> other != mob && other.isEntityAlive() && get((EntityPigZombie) other) != null);
	}

	private void alertOthers(EntityLivingBase enemy) {
		for (EntityPigZombie other : getOthers()) {
			if (get(other).getValidTarget() == null && !other.isOnSameTeam(enemy)) {
				other.setAttackTarget(enemy);
			}
		}
	}

	/* Saving */

	public void write(NBTTagCompound nbt) {
		nbt.setInteger("ZombifiedAngerTime", (int) Math.max(0, angerEnd - mob.worldObj.getTotalWorldTime()));
		target.write(nbt, "ZombifiedAngryAt");
	}

	public void read(NBTTagCompound nbt) {
		int time = nbt.getInteger("ZombifiedAngerTime");
		angerEnd = time > 0 ? mob.worldObj.getTotalWorldTime() + time : 0;
		target.read(nbt, "ZombifiedAngryAt");
		//The attributes that were saved without this behavior
		mob.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(SPEED);
		mob.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(FOLLOW_RANGE);
	}

	/* Tasks */

	/**
	 * It raises its arms just before it hits.
	 */
	private class AttackTask extends EntityAIMeleeAttack {

		private static final int INTERVAL = 20;

		private int ticks;

		private AttackTask() {
			super(ZombifiedPiglinMind.this.mob, 1, false, INTERVAL);
		}

		@Override
		public void startExecuting() {
			super.startExecuting();
			ticks = 0;
		}

		@Override
		public void updateTask() {
			super.updateTask();
			setAggressive(++ticks >= 5 && getAttackDelay() < INTERVAL / 2);
		}

		@Override
		public void resetTask() {
			super.resetTask();
			setAggressive(false);
		}
	}

	private class RetaliateTask extends EntityAITarget {

		private int revengeTime;
		private int lastSeen;

		private RetaliateTask() {
			super(ZombifiedPiglinMind.this.mob, false);
			setMutexBits(1);
		}

		@Override
		public boolean shouldExecute() {
			EntityLivingBase attacker = mob.getAITarget();
			return attacker != null && mob.func_142015_aE/*getRevengeTimer*/() != revengeTime && !(attacker instanceof EntityPlayer && hasUniversalAnger())
					&& isSuitableTarget(attacker, false);
		}

		@Override
		public void startExecuting() {
			super.startExecuting();
			revengeTime = mob.func_142015_aE/*getRevengeTimer*/();
			lastSeen = mob.ticksExisted;
			mob.setAttackTarget(mob.getAITarget());
			alertOthers(mob.getAttackTarget());
		}

		@Override
		public boolean continueExecuting() {
			if (!super.continueExecuting()) {
				return false;
			}
			if (mob.getEntitySenses().canSee(mob.getAttackTarget())) {
				lastSeen = mob.ticksExisted;
			}
			return mob.ticksExisted - lastSeen <= UNSEEN_TIME;
		}
	}

	private class AngryTargetTask extends EntityAITarget {

		private EntityPlayer player;

		private AngryTargetTask() {
			super(ZombifiedPiglinMind.this.mob, true);
			setMutexBits(1);
		}

		@Override
		public boolean shouldExecute() {
			if (!isAngry() || mob.getRNG().nextInt(TARGET_CHANCE) != 0) {
				return false;
			}
			player = null;
			double nearest = getTargetDistance() * getTargetDistance();
			for (Object other : mob.worldObj.playerEntities) {
				EntityPlayer otherPlayer = (EntityPlayer) other;
				double distance = mob.getDistanceSqToEntity(otherPlayer);
				if (distance < nearest && isAngryAt(otherPlayer) && isSuitableTarget(otherPlayer, false)) {
					player = otherPlayer;
					nearest = distance;
				}
			}
			return player != null;
		}

		@Override
		public void startExecuting() {
			mob.setAttackTarget(player);
			super.startExecuting();
		}
	}

	/**
	 * With universal anger, it is angry at all players instead of the one that has hurt it.
	 */
	private class UniversalAngerTask extends EntityAIBase {

		private int revengeTime;

		@Override
		public boolean shouldExecute() {
			return mob.getAITarget() instanceof EntityPlayer && mob.func_142015_aE/*getRevengeTimer*/() > revengeTime && hasUniversalAnger();
		}

		@Override
		public boolean continueExecuting() {
			return false;
		}

		@Override
		public void startExecuting() {
			revengeTime = mob.func_142015_aE/*getRevengeTimer*/();
			calmDown();
			renewAnger();
			for (EntityPigZombie other : getOthers()) {
				ZombifiedPiglinMind mind = get(other);
				mind.calmDown();
				mind.renewAnger();
			}
		}
	}
}
