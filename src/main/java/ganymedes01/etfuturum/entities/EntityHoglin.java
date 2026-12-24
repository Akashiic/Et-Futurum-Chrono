package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.entities.ai.EntityAIHeadbutt;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIFollowParent;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntityFlowerPot;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import java.util.List;

/**
 * An animal that attacks players, but not near warped fungi, portals and respawn anchors.
 */
public class EntityHoglin extends EntityAnimal implements IMob, IHoglin {

	private static final int IMMUNE = 16;

	private static final float BABY_SCALE = 0.57F;
	private static final double IDLE_SPEED = 0.4D;
	private static final double FOLLOW_SPEED = 0.6D;
	private static final double AVOID_SPEED = 1;
	private static final double RETREAT_SPEED = 1.3D;
	private static final int TARGET_RANGE = 16;
	private static final int TARGET_INTERVAL = 10;
	private static final int SENSE_INTERVAL = 40;
	private static final int REPELLENT_RANGE = 8;
	private static final int REPELLENT_HEIGHT = 4;
	private static final int PACIFY_TIME = 200;
	private static final int MIN_RETREAT_TIME = 100;
	private static final int MAX_RETREAT_TIME = 400;
	private static final int RETREAT_DISTANCE = 15;
	private static final int HUNTER_DISTANCE = 8;
	private static final int MAX_IDLE_AGE = 100;
	private static final int CONVERSION_TIME = 300;

	private int attackAnimationTicks;
	private int timeInOverworld;
	private boolean cannotBeHunted;
	private boolean isBreeding;
	private int pacifiedTime;
	private ChunkCoordinates repellent;
	private EntityLivingBase avoidTarget;
	private int avoidTime;
	private EntityLivingBase hunter;
	private boolean wasFighting;
	private boolean wasRetreating;

	public EntityHoglin(World world) {
		super(world);
		setSize(1.3964844F, 1.4F);
		tasks.addTask(1, new MoveAwayTask(RETREAT_SPEED, RETREAT_DISTANCE) {
			@Override
			protected Vec3 getThreat() {
				return avoidTarget == null ? null : Vec3.createVectorHelper(avoidTarget.posX, avoidTarget.posY, avoidTarget.posZ);
			}
		});
		tasks.addTask(2, new EntityAIMate(this, FOLLOW_SPEED) {
			@Override
			public void startExecuting() {
				super.startExecuting();
				isBreeding = true;
				setAttackTarget(null);
			}

			@Override
			public void resetTask() {
				super.resetTask();
				isBreeding = false;
			}
		});
		tasks.addTask(3, new MoveAwayTask(AVOID_SPEED, REPELLENT_RANGE) {
			@Override
			protected Vec3 getThreat() {
				return repellent == null ? null : Vec3.createVectorHelper(repellent.posX + 0.5D, repellent.posY, repellent.posZ + 0.5D);
			}
		});
		tasks.addTask(4, new EntityAIHeadbutt(this));
		tasks.addTask(5, new MoveAwayTask(IDLE_SPEED, HUNTER_DISTANCE) {
			@Override
			protected Vec3 getThreat() {
				return hunter == null || !hunter.isEntityAlive() || isChild() ? null : Vec3.createVectorHelper(hunter.posX, hunter.posY, hunter.posZ);
			}
		});
		tasks.addTask(6, new EntityAIFollowParent(this, FOLLOW_SPEED));
		tasks.addTask(7, new EntityAIWander(this, IDLE_SPEED));
		tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 8));
		tasks.addTask(9, new EntityAILookIdle(this));
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage);
		IHoglin.applyAttributes(this);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(IMMUNE, (byte) 0);
	}

	public boolean isAdult() {
		return !isChild();
	}

	/**
	 * @return If piglins may hunt it. They don't hunt those that belong to a bastion.
	 */
	public boolean canBeHunted() {
		return isAdult() && !cannotBeHunted;
	}

	public void setCannotBeHunted(boolean cannotBeHunted) {
		this.cannotBeHunted = cannotBeHunted;
	}

	public boolean isImmuneToZombification() {
		return dataWatcher.getWatchableObjectByte(IMMUNE) != 0;
	}

	public void setImmuneToZombification(boolean immune) {
		dataWatcher.updateObject(IMMUNE, (byte) (immune ? 1 : 0));
	}

	/**
	 * @return If it turns into a zoglin, which happens everywhere but in the Nether
	 */
	public boolean isConverting() {
		return !worldObj.provider.isHellWorld && !isImmuneToZombification();
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setBoolean("IsImmuneToZombification", isImmuneToZombification());
		nbt.setInteger("TimeInOverworld", timeInOverworld);
		nbt.setBoolean("CannotBeHunted", cannotBeHunted);
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		setImmuneToZombification(nbt.getBoolean("IsImmuneToZombification"));
		timeInOverworld = nbt.getInteger("TimeInOverworld");
		cannotBeHunted = nbt.getBoolean("CannotBeHunted");
		updateAttackDamage();
	}

	@Override
	public boolean isAIEnabled() {
		return true;
	}

	@Override
	public void setScaleForAge(boolean isBaby) {
		setScale(isBaby ? BABY_SCALE : 1);
	}

	@Override
	public void setGrowingAge(int age) {
		super.setGrowingAge(age);
		if (!worldObj.isRemote) {
			updateAttackDamage();
		}
	}

	private void updateAttackDamage() {
		getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(isChild() ? BABY_ATTACK_DAMAGE : ATTACK_DAMAGE);
	}

	/* Spawning */

	/**
	 * It counts as a monster, although it is an animal.
	 */
	@Override
	public boolean isCreatureType(EnumCreatureType type, boolean forSpawnCount) {
		return forSpawnCount ? type == EnumCreatureType.monster : super.isCreatureType(type, false);
	}

	@Override
	public boolean getCanSpawnHere() {
		int x = MathHelper.floor_double(posX);
		int y = MathHelper.floor_double(boundingBox.minY);
		int z = MathHelper.floor_double(posZ);
		Block ground = worldObj.getBlock(x, y - 1, z);
		boolean isRightGround = worldObj.getBiomeGenForCoords(x, z) == BiomeGenBase.hell ? ground == Blocks.netherrack || ground == ModBlocks.NYLIUM.get() : ground != ModBlocks.NETHER_WART.get();
		return isRightGround && worldObj.difficultySetting != EnumDifficulty.PEACEFUL && worldObj.checkNoEntityCollision(boundingBox)
				&& worldObj.getCollidingBoundingBoxes(this, boundingBox).isEmpty() && !worldObj.isAnyLiquid(boundingBox);
	}

	@Override
	public int getMaxSpawnedInChunk() {
		return 4;
	}

	@Override
	public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
		if (rand.nextFloat() < BABY_CHANCE) {
			setGrowingAge(-24000);
		}
		return super.onSpawnWithEgg(data);
	}

	@Override
	protected boolean canDespawn() {
		return true;
	}

	/* Interaction */

	@Override
	public boolean isBreedingItem(ItemStack stack) {
		return stack != null && ModBlocks.NETHER_FUNGUS.isEnabled() && stack.getItem() == ModBlocks.NETHER_FUNGUS.getItem() && stack.getItemDamage() == 0;
	}

	@Override
	public boolean interact(EntityPlayer player) {
		if (isPacified() && getGrowingAge() == 0 && isBreedingItem(player.getHeldItem())) {
			return false;
		}
		if (super.interact(player)) {
			func_110163_bv/*enablePersistence*/();
			return true;
		}
		return false;
	}

	@Override
	public boolean allowLeashing() {
		return !getLeashed();
	}

	@Override
	public EntityAgeable createChild(EntityAgeable parent) {
		EntityHoglin child = new EntityHoglin(worldObj);
		child.func_110163_bv/*enablePersistence*/();
		return child;
	}

	/* Fighting */

	private boolean isPacified() {
		return pacifiedTime > 0;
	}

	@Override
	public int getAttackAnimationTicks() {
		return attackAnimationTicks;
	}

	@Override
	public void handleHealthUpdate(byte id) {
		if (id == ATTACK_EVENT) {
			attackAnimationTicks = ATTACK_ANIMATION_DURATION;
		} else {
			super.handleHealthUpdate(id);
		}
	}

	@Override
	public boolean attackEntityAsMob(Entity target) {
		attackAnimationTicks = ATTACK_ANIMATION_DURATION;
		worldObj.setEntityState(this, ATTACK_EVENT);
		playSound(getSound("attack"), getSoundVolume(), getSoundPitch());
		boolean hurt = IHoglin.hurtAndThrow(this, target);
		if (isAdult() && target instanceof EntityLivingBase living) {
			if (target instanceof IHoglinHunter && isOutnumbered()) {
				retreatFrom(living);
				for (EntityHoglin hoglin : getVisibleAdults()) {
					hoglin.retreatFromNearest(living);
				}
			} else {
				callOthers(living);
			}
		}
		return hurt;
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		boolean hurt = super.attackEntityFrom(source, amount);
		if (hurt && !worldObj.isRemote && isEntityAlive() && source.getEntity() instanceof EntityLivingBase attacker && attacker != this) {
			pacifiedTime = 0;
			if (isChild()) {
				retreatFromNearest(attacker);
			} else if ((avoidTarget == null || !(attacker instanceof IHoglinHunter)) && !(attacker instanceof EntityHoglin) && !IHoglin.isMuchFurtherThanTarget(this, attacker) && IHoglin.isAttackable(attacker)) {
				setAttackTarget(attacker);
				callOthers(attacker);
			}
		}
		return hurt;
	}

	private void callOthers(EntityLivingBase target) {
		for (EntityHoglin hoglin : getVisibleAdults()) {
			if (!hoglin.isPacified() && IHoglin.isAttackable(target)) {
				hoglin.setAttackTarget(getNearer(hoglin, hoglin.getAttackTarget(), target));
			}
		}
	}

	@SuppressWarnings("unchecked")
	private List<EntityHoglin> getVisibleAdults() {
		return worldObj.selectEntitiesWithinAABB(EntityHoglin.class, boundingBox.expand(TARGET_RANGE, TARGET_RANGE, TARGET_RANGE),
				other -> other != this && ((EntityHoglin) other).isAdult() && other.isEntityAlive() && canEntityBeSeen(other));
	}

	@SuppressWarnings("unchecked")
	private List<EntityLivingBase> getVisibleHunters() {
		return worldObj.selectEntitiesWithinAABB(EntityLivingBase.class, boundingBox.expand(TARGET_RANGE, TARGET_RANGE, TARGET_RANGE),
				other -> other instanceof IHoglinHunter piglin && piglin.isAdult() && other.isEntityAlive() && canEntityBeSeen(other));
	}

	private boolean isOutnumbered() {
		return isAdult() && getVisibleHunters().size() > getVisibleAdults().size() + 1;
	}

	private static EntityLivingBase getNearer(EntityHoglin hoglin, EntityLivingBase first, EntityLivingBase second) {
		return first != null && first.isEntityAlive() && hoglin.getDistanceSqToEntity(first) < hoglin.getDistanceSqToEntity(second) ? first : second;
	}

	private void retreatFromNearest(EntityLivingBase target) {
		retreatFrom(getNearer(this, getAttackTarget(), getNearer(this, avoidTarget, target)));
	}

	private void retreatFrom(EntityLivingBase target) {
		setAttackTarget(null);
		getNavigator().clearPathEntity();
		avoidTarget = target;
		avoidTime = MathHelper.getRandomIntegerInRange(rand, MIN_RETREAT_TIME, MAX_RETREAT_TIME);
	}

	/* Ticks */

	@Override
	public void onUpdate() {
		super.onUpdate();
		if (!worldObj.isRemote && worldObj.difficultySetting == EnumDifficulty.PEACEFUL) {
			setDead();
		}
	}

	@Override
	public void onLivingUpdate() {
		if (attackAnimationTicks > 0) {
			attackAnimationTicks--;
		}
		super.onLivingUpdate();
	}

	@Override
	protected void updateAITasks() {
		if (pacifiedTime > 0) {
			pacifiedTime--;
		}
		if ((ticksExisted + getEntityId()) % SENSE_INTERVAL == 0 && getAge() < MAX_IDLE_AGE) {
			look();
		}
		if (avoidTarget != null && (--avoidTime <= 0 || !avoidTarget.isEntityAlive())) {
			avoidTarget = null;
		}
		EntityLivingBase target = getAttackTarget();
		if (target != null && !IHoglin.isAttackable(target)) {
			setAttackTarget(null);
		} else if (target == null && avoidTarget == null && !isPacified() && !isBreeding && (ticksExisted + getEntityId()) % TARGET_INTERVAL == 0) {
			EntityPlayer player = worldObj.getClosestVulnerablePlayerToEntity(this, TARGET_RANGE);
			if (player != null && canEntityBeSeen(player)) {
				setAttackTarget(player);
			}
		}
		super.updateAITasks();
		if (!isConverting()) {
			timeInOverworld = 0;
		} else if (++timeInOverworld > CONVERSION_TIME) {
			convert();
			return;
		}

		boolean isFighting = getAttackTarget() != null;
		boolean isRetreating = !isFighting && avoidTarget != null;
		if (isFighting != wasFighting || isRetreating != wasRetreating) {
			playSound(getLivingSound(), getSoundVolume(), getSoundPitch());
		}
		wasFighting = isFighting;
		wasRetreating = isRetreating;
	}

	private void convert() {
		EntityZoglin zoglin = new EntityZoglin(worldObj);
		zoglin.copyLocationAndAnglesFrom(this);
		zoglin.rotationYawHead = rotationYawHead;
		zoglin.renderYawOffset = renderYawOffset;
		zoglin.setChild(isChild());
		zoglin.setCanPickUpLoot(canPickUpLoot());
		if (hasCustomNameTag()) {
			zoglin.setCustomNameTag(getCustomNameTag());
			zoglin.setAlwaysRenderNameTag(getAlwaysRenderNameTag());
		}
		if (isNoDespawnRequired()) {
			zoglin.func_110163_bv/*enablePersistence*/();
		}
		for (int i = 0; i < 5; i++) {
			zoglin.setCurrentItemOrArmor(i, getEquipmentInSlot(i));
		}
		for (Object effect : getActivePotionEffects()) {
			zoglin.addPotionEffect(new PotionEffect((PotionEffect) effect));
		}
		zoglin.addPotionEffect(new PotionEffect(Potion.confusion.id, 200));
		if (!worldObj.spawnEntityInWorld(zoglin)) {
			timeInOverworld = 0;
			return;
		}
		playSound(getSound("converted_to_zombified"), getSoundVolume(), getSoundPitch());
		if (getLeashed()) {
			Entity holder = getLeashedToEntity();
			clearLeashed(true, false);
			zoglin.setLeashedToEntity(holder, true);
		}
		if (ridingEntity != null) {
			zoglin.mountEntity(ridingEntity);
		}
		if (riddenByEntity != null) {
			riddenByEntity.mountEntity(zoglin);
		}
		setDead();
	}

	/**
	 * Looks for the things that it is afraid of.
	 */
	private void look() {
		repellent = findRepellent();
		if (repellent != null) {
			pacifiedTime = PACIFY_TIME;
			if (getAttackTarget() != null) {
				setAttackTarget(null);
				getNavigator().clearPathEntity();
			}
		}
		if (avoidTarget != null && isAdult() && !isOutnumbered()) {
			avoidTarget = null;
		}
		hunter = null;
		for (EntityLivingBase other : getVisibleHunters()) {
			hunter = getNearer(this, hunter, other);
		}
	}

	private ChunkCoordinates findRepellent() {
		int x = MathHelper.floor_double(posX);
		int y = MathHelper.floor_double(boundingBox.minY);
		int z = MathHelper.floor_double(posZ);
		ChunkCoordinates nearest = null;
		int nearestDistance = Integer.MAX_VALUE;
		if (!worldObj.checkChunksExist(x - REPELLENT_RANGE, y, z - REPELLENT_RANGE, x + REPELLENT_RANGE, y, z + REPELLENT_RANGE)) {
			return null;
		}
		for (int i = -REPELLENT_RANGE; i <= REPELLENT_RANGE; i++) {
			for (int k = -REPELLENT_RANGE; k <= REPELLENT_RANGE; k++) {
				for (int j = -REPELLENT_HEIGHT; j <= REPELLENT_HEIGHT; j++) {
					int distance = i * i + j * j + k * k;
					if (distance < nearestDistance && isRepellent(x + i, y + j, z + k)) {
						nearest = new ChunkCoordinates(x + i, y + j, z + k);
						nearestDistance = distance;
					}
				}
			}
		}
		return nearest;
	}

	private boolean isRepellent(int x, int y, int z) {
		Block block = worldObj.getBlock(x, y, z);
		if (block == Blocks.air || block == Blocks.netherrack) {
			return false;
		}
		if (block == Blocks.portal || block == ModBlocks.RESPAWN_ANCHOR.get()) {
			return true;
		}
		if (block == ModBlocks.NETHER_FUNGUS.get()) {
			return worldObj.getBlockMetadata(x, y, z) == 1;
		}
		return block == Blocks.flower_pot && worldObj.getTileEntity(x, y, z) instanceof TileEntityFlowerPot pot && pot.getFlowerPotItem() != null
				&& pot.getFlowerPotItem() == ModBlocks.NETHER_FUNGUS.getItem() && pot.getFlowerPotData() == 1;
	}

	@Override
	public float getBlockPathWeight(int x, int y, int z) {
		if (repellent != null && repellent.getDistanceSquared(x, y, z) < REPELLENT_RANGE * REPELLENT_RANGE) {
			return -1;
		}
		return worldObj.getBlock(x, y - 1, z) == ModBlocks.NYLIUM.get() && worldObj.getBlockMetadata(x, y - 1, z) == 0 ? 10 : 0;
	}

	/* Drops */

	/**
	 * Unlike other babies it gives experience.
	 */
	@Override
	protected boolean func_146066_aG() {
		return true;
	}

	@Override
	protected int getExperiencePoints(EntityPlayer player) {
		return isChild() ? 3 : 5;
	}

	@Override
	protected Item getDropItem() {
		return isBurning() ? Items.cooked_porkchop : Items.porkchop;
	}

	@Override
	protected void dropFewItems(boolean hitByPlayer, int looting) {
		if (isChild()) {
			return;
		}
		dropItem(getDropItem(), 2 + rand.nextInt(3) + rand.nextInt(looting + 1));
		int leather = rand.nextInt(2) + rand.nextInt(looting + 1);
		if (leather > 0) {
			dropItem(Items.leather, leather);
		}
	}

	/* Sounds */

	private static String getSound(String name) {
		return Reference.MCAssetVer + ":entity.hoglin." + name;
	}

	@Override
	protected String getLivingSound() {
		if (isConverting() || avoidTarget != null && getAttackTarget() == null) {
			return getSound("retreat");
		}
		if (getAttackTarget() != null) {
			return getSound("angry");
		}
		return getSound(repellent == null ? "ambient" : "retreat");
	}

	@Override
	protected String getHurtSound() {
		return getSound("hurt");
	}

	@Override
	protected String getDeathSound() {
		return getSound("death");
	}

	@Override
	protected String getSwimSound() {
		return "game.hostile.swim";
	}

	@Override
	protected String getSplashSound() {
		return "game.hostile.swim.splash";
	}

	@Override
	protected void func_145780_a/*playStepSound*/(int x, int y, int z, Block block) {
		playSound(getSound("step"), 0.15F, 1);
	}

	/**
	 * Walks to a place that is further away from something, as long as it is too close to it.
	 */
	private abstract class MoveAwayTask extends EntityAIBase {

		private static final int RANGE = 16;
		private static final int HEIGHT = 7;
		private static final int RETRY_DELAY = 3;

		private final double speed;
		private final int distance;
		private int delay;

		private MoveAwayTask(double speed, int distance) {
			this.speed = speed;
			this.distance = distance;
			setMutexBits(1);
		}

		/**
		 * @return Where the thing to avoid is, or null if there is none
		 */
		protected abstract Vec3 getThreat();

		private boolean isTooClose(Vec3 threat) {
			return threat != null && getDistanceSq(threat.xCoord, threat.yCoord, threat.zCoord) < distance * distance;
		}

		@Override
		public boolean shouldExecute() {
			if (--delay > 0) {
				return false;
			}
			Vec3 threat = getThreat();
			if (!isTooClose(threat)) {
				return false;
			}
			delay = RETRY_DELAY;
			Vec3 target = RandomPositionGenerator.findRandomTargetBlockAwayFrom(EntityHoglin.this, RANGE, HEIGHT, threat);
			return target != null && threat.squareDistanceTo(target) > threat.squareDistanceTo(posX, posY, posZ) && getNavigator().tryMoveToXYZ(target.xCoord, target.yCoord, target.zCoord, speed);
		}

		@Override
		public boolean continueExecuting() {
			return !getNavigator().noPath() && getThreat() != null;
		}

		@Override
		public void resetTask() {
			getNavigator().clearPathEntity();
			delay = 0;
		}
	}
}
