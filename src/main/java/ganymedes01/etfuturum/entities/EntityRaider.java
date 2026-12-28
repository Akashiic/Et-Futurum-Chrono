package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.entities.ai.EntityAIPatrol;
import ganymedes01.etfuturum.world.raid.RaidTasks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * An illager or a ravager. They walk around in patrols, which a captain with a banner leads. What they do in raids is in {@link RaidTasks}.
 * Its subclasses can use the data watcher from {@link #NEXT_DATA_ID} on.
 */
public abstract class EntityRaider extends EntityMob {

	private static final int FLAGS = 16;
	protected static final int NEXT_DATA_ID = 17;

	private static final int AGGRESSIVE = 1;
	private static final int CELEBRATING = 2;

	/** How seldom it looks for targets, there is one chance every three ticks. */
	private static final int TARGET_CHANCE = 3;
	/** For how many ticks some mobs still attack a target they don't see. */
	protected static final int LONG_MEMORY = 300;
	private static final int HEAD_SLOT = 4;
	private static final float CAPTAIN_CHANCE = 0.06F;
	private static final float BANNER_DROP_CHANCE = 2;
	private static final int PATROL_DISTANCE = 500;
	private static final int PATROL_DESPAWN_DISTANCE = 128;

	private boolean isPatrolLeader;
	private boolean isPatrolling;
	private ChunkCoordinates patrolTarget;
	private boolean isRaiding;
	private boolean cantBecomeCaptain;

	public EntityRaider(World world) {
		super(world);
		tasks.addTask(0, new EntityAISwimming(this));
		tasks.addTask(4, new EntityAIPatrol(this));
		targetTasks.addTask(1, new EntityAIHurtByTarget(this, true) {
			@Override
			public boolean shouldExecute() {
				return super.shouldExecute() && !(getAITarget() instanceof EntityRaider);
			}
		});
	}

	/**
	 * Adds a task that attacks mobs of that class.
	 */
	protected final void addTarget(int priority, Class<? extends Entity> type, boolean checkSight) {
		targetTasks.addTask(priority, createTargetTask(type, TARGET_CHANCE, checkSight));
	}

	protected final void addVillagerTargets(int priority, boolean checkSight) {
		addTarget(priority, EntityVillager.class, checkSight);
		if (ConfigEntities.enableWanderingTraders) {
			addTarget(priority, EntityWanderingTrader.class, checkSight);
		}
	}

	/**
	 * @param memory For how many ticks it still attacks a target it doesn't see
	 */
	protected final void addTarget(int priority, Class<? extends Entity> type, int memory) {
		targetTasks.addTask(priority, new EntityAINearestAttackableTarget(this, type, TARGET_CHANCE, true, false, target -> canAttack((EntityLivingBase) target)) {
			private int unseenTicks;

			@Override
			public void startExecuting() {
				super.startExecuting();
				unseenTicks = 0;
			}

			@Override
			public boolean continueExecuting() {
				shouldCheckSight = false;
				boolean canContinue = super.continueExecuting();
				shouldCheckSight = true;
				if (!canContinue) {
					return false;
				}
				unseenTicks = getEntitySenses().canSee(getAttackTarget()) ? 0 : unseenTicks + 1;
				return unseenTicks <= memory;
			}
		});
	}

	protected final EntityAIBase createTargetTask(Class<? extends Entity> type, int chance, boolean checkSight) {
		return new EntityAINearestAttackableTarget(this, type, chance, checkSight, false, target -> canAttack((EntityLivingBase) target));
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(FLAGS, (byte) 0);
	}

	private boolean getState(int flag) {
		return (dataWatcher.getWatchableObjectByte(FLAGS) & flag) != 0;
	}

	private void setState(int flag, boolean value) {
		byte flags = dataWatcher.getWatchableObjectByte(FLAGS);
		dataWatcher.updateObject(FLAGS, (byte) (value ? flags | flag : flags & ~flag));
	}

	/**
	 * If it raises its weapon. The tasks for fighting set it.
	 */
	public final boolean isAggressive() {
		return getState(AGGRESSIVE);
	}

	public final void setAggressive(boolean aggressive) {
		setState(AGGRESSIVE, aggressive);
	}

	public final boolean isCelebrating() {
		return getState(CELEBRATING);
	}

	public final void setCelebrating(boolean celebrating) {
		setState(CELEBRATING, celebrating);
	}

	public final boolean isRaiding() {
		return isRaiding;
	}

	/**
	 * Is not saved, the raid sets it again.
	 */
	public final void setRaiding(boolean raiding) {
		isRaiding = raiding;
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setBoolean("PatrolLeader", isPatrolLeader);
		nbt.setBoolean("Patrolling", isPatrolling);
		if (patrolTarget != null) {
			NBTTagCompound target = new NBTTagCompound();
			target.setInteger("X", patrolTarget.posX);
			target.setInteger("Y", patrolTarget.posY);
			target.setInteger("Z", patrolTarget.posZ);
			nbt.setTag("PatrolTarget", target);
		}
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		isPatrolLeader = nbt.getBoolean("PatrolLeader");
		isPatrolling = nbt.getBoolean("Patrolling");
		NBTTagCompound target = nbt.getCompoundTag("PatrolTarget");
		patrolTarget = target.hasNoTags() ? null : new ChunkCoordinates(target.getInteger("X"), target.getInteger("Y"), target.getInteger("Z"));
	}

	@Override
	public boolean isAIEnabled() {
		return true;
	}

	/* Patrols */

	public boolean canBeLeader() {
		return true;
	}

	/**
	 * Only those that spawn alone can turn out to be captains. Call it before {@link #onSpawnWithEgg}.
	 */
	public final void spawnAsMember() {
		cantBecomeCaptain = true;
	}

	public final boolean isPatrolLeader() {
		return isPatrolLeader;
	}

	/**
	 * Call it before {@link #onSpawnWithEgg}, which gives the leader its banner.
	 */
	public final void setPatrolLeader(boolean leader) {
		isPatrolLeader = leader;
		isPatrolling = true;
	}

	/**
	 * @return If it leads a patrol, and its banner was not taken away
	 */
	public final boolean isCaptain() {
		return isPatrolLeader && (!ModBlocks.BANNER.isEnabled() || OminousBanner.isOminous(getEquipmentInSlot(HEAD_SLOT)));
	}

	public final boolean isPatrolling() {
		return isPatrolling;
	}

	public final void setPatrolling(boolean patrolling) {
		isPatrolling = patrolling;
	}

	public final boolean canJoinPatrol() {
		return !isRaiding;
	}

	public final ChunkCoordinates getPatrolTarget() {
		return patrolTarget;
	}

	public final void setPatrolTarget(ChunkCoordinates target) {
		patrolTarget = target;
		isPatrolling = true;
	}

	public final void findPatrolTarget() {
		setPatrolTarget(new ChunkCoordinates(MathHelper.floor_double(posX) + rand.nextInt(PATROL_DISTANCE * 2) - PATROL_DISTANCE, MathHelper.floor_double(posY),
				MathHelper.floor_double(posZ) + rand.nextInt(PATROL_DISTANCE * 2) - PATROL_DISTANCE));
	}

	/**
	 * Gives it its equipment when it spawns.
	 */
	protected void addEquipment() {
	}

	@Override
	public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
		data = super.onSpawnWithEgg(data);
		addEquipment();
		enchantEquipment();
		if (!isPatrolling && !cantBecomeCaptain && canBeLeader() && rand.nextFloat() < CAPTAIN_CHANCE) {
			isPatrolLeader = true;
		}
		if (isPatrolLeader) {
			ItemStack banner = OminousBanner.create();
			if (banner != null) {
				setCurrentItemOrArmor(HEAD_SLOT, banner);
				setEquipmentDropChance(HEAD_SLOT, BANNER_DROP_CHANCE);
			}
		}
		return data;
	}

	/**
	 * They get bored faster, also in the dark.
	 */
	@Override
	public void onLivingUpdate() {
		int age = entityAge;
		super.onLivingUpdate();
		if (entityAge == age + 1) {
			entityAge += 2;
		}
	}

	@Override
	protected boolean canDespawn() {
		return !isRaiding && (!isPatrolling || worldObj.getClosestPlayerToEntity(this, PATROL_DESPAWN_DISTANCE) == null);
	}

	/**
	 * Better weapons for raids of players with a worse omen.
	 *
	 * @param stage 0 for the first waves, 2 for the last ones
	 */
	public void enchantForRaid(int stage) {
	}

	/**
	 * It leads the others from then on.
	 */
	public final void takeBanner(ItemStack banner) {
		ItemStack old = getEquipmentInSlot(HEAD_SLOT);
		if (old != null) {
			entityDropItem(old, 0);
		}
		setCurrentItemOrArmor(HEAD_SLOT, banner);
		setEquipmentDropChance(HEAD_SLOT, BANNER_DROP_CHANCE);
		isPatrolLeader = true;
	}

	/* Fighting */

	/**
	 * @return From how far away villagers run from it
	 */
	public float getFearRange() {
		return 12;
	}

	public boolean canAttack(EntityLivingBase target) {
		return !(target instanceof EntityArmourStand) && !isOnSameTeam(target);
	}

	@Override
	public void setAttackTarget(EntityLivingBase target) {
		if (target == null || canAttack(target)) {
			super.setAttackTarget(target);
		}
	}
}
