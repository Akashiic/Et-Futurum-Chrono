package ganymedes01.etfuturum.entities;

import com.google.common.collect.ImmutableSet;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.advancement.OverworldAdvancement;
import ganymedes01.etfuturum.core.utils.helpers.BlockPos;
import ganymedes01.etfuturum.entities.ai.AquaticMovement;
import ganymedes01.etfuturum.entities.ai.AquaticPathNavigator;
import ganymedes01.etfuturum.entities.ai.EntityAIBreed;
import ganymedes01.etfuturum.entities.ai.EntityAIFollowAdult;
import ganymedes01.etfuturum.entities.ai.EntityAIIdleWalk;
import ganymedes01.etfuturum.entities.ai.EntityAIMeleeAttack;
import ganymedes01.etfuturum.entities.ai.EntityAIMoveToBlock;
import ganymedes01.etfuturum.entities.ai.EntityAISwim;
import ganymedes01.etfuturum.entities.ai.EntityAITemptWith;
import ganymedes01.etfuturum.entities.ai.SlowMotion;
import ganymedes01.etfuturum.entities.ai.SwimmingLookHelper;
import ganymedes01.etfuturum.entities.ai.SwimmingMoveHelper;
import ganymedes01.etfuturum.items.ItemMobBucket;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFishFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;

import java.util.List;
import java.util.Random;
import java.util.Set;

public class EntityAxolotl extends EntityAnimal implements IBucketable {

	private static final DamageSource DRY_OUT = new DamageSource("dryout").setDamageBypassesArmor();
	private static final Set<String> ALWAYS_HUNTED = ImmutableSet.of("etfuturum.drowned", "etfuturum.guardian", "etfuturum.elder_guardian");
	private static final int VARIANT = 16;
	private static final int PLAYING_DEAD = 17;
	private static final int SPLASH_AIR = 1800;
	private static final int FULL_AIR = 6000;
	private static final int BABY_AGE = -24000;
	private static final int PLAY_DEAD_TICKS = 200;
	private static final double FORGET_RANGE = 16;
	private static final double HUNT_RANGE = 8;
	private static final int HUNT_COOLDOWN = 2400;
	private static final double SUPPORT_RANGE = 20;
	private static final int REGENERATION_TICKS = 100;
	private static final int MAX_REGENERATION_TICKS = 2400;
	private static final double SWIM_SPEED = 0.5D;
	private static final double CHASE_SPEED = 0.6D;
	private static final double BREED_SPEED = 0.2D;
	private static final double LAND_SPEED = 0.15D;
	private static final double CRAWLING_STUCK_DISTANCE = 0.15D;

	public final AnimationTimer swimAnimation = new AnimationTimer();
	public final AnimationTimer walkAnimation = new AnimationTimer();
	public final AnimationTimer walkUnderWaterAnimation = new AnimationTimer();
	public final AnimationTimer idleUnderWaterAnimation = new AnimationTimer();
	public final AnimationTimer idleOnGroundUnderWaterAnimation = new AnimationTimer();
	public final AnimationTimer idleOnGroundAnimation = new AnimationTimer();
	public final AnimationTimer playDeadAnimation = new AnimationTimer();
	public final Transition playingDead = new Transition();
	public final Transition inWaterPose = new Transition();
	public final Transition onGroundPose = new Transition();
	public final Transition moving = new Transition();

	private final AxolotlMoveHelper swimming;
	private final SlowMotion slowMotion = new SlowMotion();
	private int playDeadTicks;
	private int lastHit;
	private long huntCooldownEnd;

	public EntityAxolotl(World world) {
		super(world);
		setSize(0.75F, 0.42F);
		stepHeight = 1;
		moveHelper = swimming = new AxolotlMoveHelper();
		lookHelper = new SwimmingLookHelper(this, 20);
		navigator = new AquaticPathNavigator(this, world, AquaticPathNavigator.Movement.WALK) {
			@Override
			protected double getStuckDistance() {
				return isInWater() ? super.getStuckDistance() : CRAWLING_STUCK_DISTANCE;
			}
		};
		tasks.addTask(0, new PlayDeadTask());
		tasks.addTask(1, new EntityAIBreed(this, BREED_SPEED, mate -> spawnChild((EntityAxolotl) mate)));
		tasks.addTask(2, new FightTask());
		tasks.addTask(3, new EntityAITemptWith(this, SWIM_SPEED, this::isBreedingItem));
		tasks.addTask(3, new EntityAIFollowAdult(this, CHASE_SPEED));
		tasks.addTask(4, new FindWaterTask());
		tasks.addTask(5, new EntityAISwim(this, SWIM_SPEED));
		tasks.addTask(5, new EntityAIIdleWalk(this, LAND_SPEED, 1, 0, 0, EntityPlayer.class, 0) {
			@Override
			public boolean shouldExecute() {
				return !isInWater() && super.shouldExecute();
			}
		});
		tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 6, 0.045F));
		targetTasks.addTask(0, new HuntTask());
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(2);
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(14);
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(1);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(VARIANT, (byte) Variant.LUCY.ordinal());
		dataWatcher.addObject(PLAYING_DEAD, (byte) 0);
		setAir(FULL_AIR);
	}

	public Variant getVariant() {
		return Variant.byId(dataWatcher.getWatchableObjectByte(VARIANT));
	}

	public void setVariant(Variant variant) {
		dataWatcher.updateObject(VARIANT, (byte) variant.ordinal());
	}

	public boolean isPlayingDead() {
		return dataWatcher.getWatchableObjectByte(PLAYING_DEAD) != 0;
	}

	private int getHuntCooldown() {
		return (int) Math.max(huntCooldownEnd - worldObj.getTotalWorldTime(), 0);
	}

	private void setHuntCooldown(int ticks) {
		huntCooldownEnd = worldObj.getTotalWorldTime() + ticks;
	}

	/* Saving and spawning */

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setInteger("Variant", getVariant().ordinal());
		nbt.setInteger("HuntingCooldown", getHuntCooldown());
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		setVariant(Variant.byId(nbt.getInteger("Variant")));
		setHuntCooldown(nbt.getInteger("HuntingCooldown"));
	}

	@Override
	public void writeToBucket(NBTTagCompound nbt) {
		nbt.setInteger("Variant", getVariant().ordinal());
		nbt.setInteger("Age", getGrowingAge());
		nbt.setInteger("HuntingCooldown", getHuntCooldown());
	}

	@Override
	public void readFromBucket(NBTTagCompound nbt) {
		setVariant(Variant.byId(nbt.getInteger("Variant")));
		setGrowingAge(nbt.getInteger("Age"));
		setHuntCooldown(nbt.getInteger("HuntingCooldown"));
	}

	/**
	 * The axolotls of a group have up to two colours, and all after the first two are babies.
	 */
	@Override
	public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
		super.onSpawnWithEgg(data);
		GroupData group = data instanceof GroupData groupData ? groupData : new GroupData(rand);
		setVariant(rand.nextBoolean() ? group.first : group.second);
		if (group.size++ >= 2) {
			setGrowingAge(BABY_AGE);
		}
		return group;
	}

	/**
	 * They live in lush caves, in water with clay below it.
	 */
	@Override
	public boolean getCanSpawnHere() {
		int x = MathHelper.floor_double(posX);
		int y = MathHelper.floor_double(boundingBox.minY);
		int z = MathHelper.floor_double(posZ);
		return y < worldObj.provider.getAverageGroundLevel() - 1 && worldObj.getBlock(x, y - 1, z) == Blocks.clay && worldObj.getBlock(x, y, z).getMaterial() == Material.water
				&& worldObj.getSavedLightValue(EnumSkyBlock.Sky, x, y, z) == 0 && worldObj.checkNoEntityCollision(boundingBox)
				&& worldObj.getCollidingBoundingBoxes(this, boundingBox).isEmpty();
	}

	/**
	 * WaterSpawner has a limit of its own for them.
	 */
	@Override
	public boolean isCreatureType(EnumCreatureType type, boolean forSpawnCount) {
		return !forSpawnCount && super.isCreatureType(type, false);
	}

	@Override
	protected boolean canDespawn() {
		return true;
	}

	/* Breeding */

	/** When someone throws a bottle of water. */
	public void rehydrate() {
		setAir(Math.min(getAir() + SPLASH_AIR, FULL_AIR));
	}

	@Override
	public boolean interact(EntityPlayer player) {
		if (ItemMobBucket.catchMob(player, this, ModItems.AXOLOTL_BUCKET)) {
			return true;
		}
		ItemStack stack = player.getHeldItem();
		if (!isBreedingItem(stack)) {
			return super.interact(player);
		}
		if (isChild() || getGrowingAge() == 0 && !isInLove()) {
			if (worldObj.isRemote) {
				return true;
			}
			if (isChild()) {
				addGrowth(-getGrowingAge() / 20 / 10);
			} else {
				func_146082_f/*setInLove*/(player);
			}
			useFood(player, stack);
			return true;
		}
		return false;
	}

	@Override
	public boolean isBreedingItem(ItemStack stack) {
		if (ModItems.TROPICAL_FISH_BUCKET.isEnabled()) {
			return stack != null && stack.getItem() == ModItems.TROPICAL_FISH_BUCKET.get();
		}
		return stack != null && stack.getItem() == Items.fish && stack.getItemDamage() == ItemFishFood.FishType.CLOWNFISH.func_150976_a/*getMeta*/();
	}

	/**
	 * Gives the water back.
	 */
	private static void useFood(EntityPlayer player, ItemStack stack) {
		if (!player.capabilities.isCreativeMode && --stack.stackSize <= 0) {
			player.inventory.setInventorySlotContents(player.inventory.currentItem, stack.getItem() == Items.fish ? null : new ItemStack(Items.water_bucket));
		}
	}

	private void spawnChild(EntityAxolotl mate) {
		EntityAxolotl child = createChild(mate);
		child.setGrowingAge(BABY_AGE);
		child.setLocationAndAngles(posX, boundingBox.minY, posZ, 0, 0);
		worldObj.spawnEntityInWorld(child);
	}

	@Override
	public EntityAxolotl createChild(EntityAgeable parent) {
		EntityAxolotl child = new EntityAxolotl(worldObj);
		if (rand.nextInt(Variant.RARE_CHANCE) == 0) {
			child.setVariant(Variant.BLUE);
		} else {
			child.setVariant(rand.nextBoolean() || !(parent instanceof EntityAxolotl) ? getVariant() : ((EntityAxolotl) parent).getVariant());
		}
		child.func_110163_bv/*enablePersistence*/();
		return child;
	}

	/* Movement */

	@Override
	public boolean isAIEnabled() {
		return true;
	}

	@Override
	public float getEyeHeight() {
		return isChild() ? 0.09375F : height * 0.655F;
	}

	@Override
	public float getBlockPathWeight(int x, int y, int z) {
		return 0;
	}

	@Override
	public boolean canBreatheUnderwater() {
		return true;
	}

	@Override
	public boolean handleWaterMovement() {
		boolean wasInWater = inWater;
		inWater = AquaticMovement.isTouchingWater(this);
		if (inWater) {
			if (!wasInWater && ticksExisted > 1) {
				AquaticMovement.splash(this, getSplashSound());
			}
			fallDistance = 0;
			extinguish();
		}
		return inWater;
	}

	@Override
	public boolean isPushedByWater() {
		return false;
	}

	@Override
	public int getVerticalFaceSpeed() {
		return 1;
	}

	@Override
	protected void updateAITick() {
		slowMotion.restore(this);
	}

	@Override
	public void moveEntityWithHeading(float strafe, float forward) {
		if (isInWater()) {
			AquaticMovement.swim(this, strafe, worldObj.isRemote ? 0 : swimming.getVertical(), forward, getAIMoveSpeed());
		} else {
			super.moveEntityWithHeading(strafe, forward);
		}
		slowMotion.remember(this);
	}

	@Override
	public void onEntityUpdate() {
		int air = getAir();
		super.onEntityUpdate();
		if (!worldObj.isRemote) {
			AquaticMovement.updateAir(this, air, FULL_AIR, isWet(), DRY_OUT);
		}
	}

	@Override
	public void onUpdate() {
		super.onUpdate();
		if (worldObj.isRemote) {
			boolean isMoving = limbSwingAmount > 1.0E-5F || rotationPitch != prevRotationPitch || rotationYaw != prevRotationYaw;
			moving.update(isMoving);
			if (isChild()) {
				updateBabyAnimations(isMoving);
			} else {
				playingDead.update(isPlayingDead());
				inWaterPose.update(!isPlayingDead() && isInWater());
				onGroundPose.update(!isPlayingDead() && !isInWater() && onGround);
			}
		}
	}

	private void updateBabyAnimations(boolean isMoving) {
		boolean dead = isPlayingDead();
		boolean water = isInWater();
		playDeadAnimation.animateWhen(dead, ticksExisted);
		swimAnimation.animateWhen(!dead && isMoving && water && !onGround, ticksExisted);
		walkAnimation.animateWhen(!dead && isMoving && !water && onGround, ticksExisted);
		walkUnderWaterAnimation.animateWhen(!dead && isMoving && water == onGround, ticksExisted);
		idleUnderWaterAnimation.animateWhen(!dead && !isMoving && water && !onGround, ticksExisted);
		idleOnGroundUnderWaterAnimation.animateWhen(!dead && !isMoving && water && onGround, ticksExisted);
		idleOnGroundAnimation.animateWhen(!dead && !isMoving && !water, ticksExisted);
	}

	/* Fighting */

	@Override
	public boolean attackEntityFrom(DamageSource source, float damage) {
		float health = getHealth();
		boolean playsDead = !worldObj.isRemote && rand.nextInt(3) == 0 && (rand.nextInt(3) < damage || health < getMaxHealth() * 0.5F) && damage < health && isInWater()
				&& source.getEntity() != null && !isPlayingDead();
		if (!super.attackEntityFrom(source, damage)) {
			return false;
		}
		if (playsDead && isEntityAlive()) {
			playDeadTicks = PLAY_DEAD_TICKS;
		}
		return true;
	}

	@Override
	public boolean attackEntityAsMob(Entity target) {
		if (!EntityAIMeleeAttack.hit(this, target)) {
			return false;
		}
		lastHit = ticksExisted;
		playSound(getSound("attack"), 1, 1);
		return true;
	}

	private boolean isPrey(EntityLivingBase entity) {
		if (ALWAYS_HUNTED.contains(String.valueOf(EntityList.getEntityString(entity)))) {
			return true;
		}
		return getHuntCooldown() == 0 && (entity instanceof EntityFish || entity instanceof EntitySquid || entity instanceof EntityGlowSquid || entity instanceof EntityTadpole);
	}

	/**
	 * Axolotls thank players that have killed what they were fighting with.
	 */
	private void stopFighting(EntityLivingBase target) {
		setHuntCooldown(HUNT_COOLDOWN);
		if (!target.isEntityAlive() && target.getAITarget() instanceof EntityPlayer player && getDistanceSqToEntity(player) <= SUPPORT_RANGE * SUPPORT_RANGE) {
			PotionEffect regeneration = player.getActivePotionEffect(Potion.regeneration);
			int duration = regeneration == null ? 0 : regeneration.getDuration();
			if (duration < MAX_REGENERATION_TICKS) {
				player.addPotionEffect(new PotionEffect(Potion.regeneration.id, Math.min(MAX_REGENERATION_TICKS, REGENERATION_TICKS + duration)));
			}
			player.removePotionEffect(Potion.digSlowdown.id);
			OverworldAdvancement.KILL_AXOLOTL_TARGET.award(player);
		}
	}

	/* Sounds and drops */

	@Override
	protected Item getDropItem() {
		return null;
	}

	private static String getSound(String name) {
		return Reference.MCAssetVer + ":entity.axolotl." + name;
	}

	@Override
	protected String getLivingSound() {
		return isPlayingDead() ? null : getSound(isInWater() ? "idle_water" : "idle_air");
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
		return getSound("swim");
	}

	@Override
	protected String getSplashSound() {
		return getSound("splash");
	}

	@Override
	protected void func_145780_a/*playStepSound*/(int x, int y, int z, Block block) {
	}

	public enum Variant {
		LUCY,
		WILD,
		GOLD,
		CYAN,
		/** Only appears when axolotls are bred. */
		BLUE;

		private static final Variant[] VALUES = values();
		private static final int COMMON_VARIANTS = 4;
		private static final int RARE_CHANCE = 1200;

		private static Variant byId(int id) {
			return id >= 0 && id < VALUES.length ? VALUES[id] : LUCY;
		}

		private static Variant getCommon(Random random) {
			return VALUES[random.nextInt(COMMON_VARIANTS)];
		}
	}

	private static class GroupData implements IEntityLivingData {

		private final Variant first, second;
		private int size;

		private GroupData(Random random) {
			first = Variant.getCommon(random);
			second = Variant.getCommon(random);
		}
	}

	/**
	 * Goes smoothly from one pose to another.
	 */
	public static class Transition {

		private static final int TICKS = 10;

		private int progress;
		private int prevProgress;

		private void update(boolean active) {
			prevProgress = progress;
			progress = MathHelper.clamp_int(progress + (active ? 1 : -1), 0, TICKS);
		}

		/**
		 * @return 1 if the pose is reached, and 0 if there is nothing of it
		 */
		public float get(float partialTicks) {
			float value = (prevProgress + (progress - prevProgress) * partialTicks) / TICKS;
			return (1 - MathHelper.cos(value * (float) Math.PI)) / 2;
		}
	}

	/**
	 * Axolotls neither rise nor sink, and they are slow on land.
	 */
	private class AxolotlMoveHelper extends SwimmingMoveHelper {

		private AxolotlMoveHelper() {
			super(EntityAxolotl.this, 85, 10, 0.1F, 0.5F);
		}

		@Override
		public void setMoveTo(double x, double y, double z, double speed) {
			super.setMoveTo(x, y, z, isInWater() || speed <= BREED_SPEED ? speed : LAND_SPEED);
		}

		@Override
		public void onUpdateMoveHelper() {
			double motion = motionY;
			super.onUpdateMoveHelper();
			motionY = motion;
		}
	}

	/**
	 * Lies there for ten seconds and heals.
	 */
	private class PlayDeadTask extends EntityAIBase {

		private PlayDeadTask() {
			setMutexBits(7);
		}

		@Override
		public boolean shouldExecute() {
			return playDeadTicks > 0;
		}

		@Override
		public boolean isInterruptible() {
			return false;
		}

		@Override
		@SuppressWarnings("unchecked")
		public void startExecuting() {
			dataWatcher.updateObject(PLAYING_DEAD, (byte) 1);
			getNavigator().clearPathEntity();
			setAttackTarget(null);
			addPotionEffect(new PotionEffect(Potion.regeneration.id, PLAY_DEAD_TICKS));
			for (EntityLiving enemy : (List<EntityLiving>) worldObj.getEntitiesWithinAABB(EntityLiving.class, boundingBox.expand(FORGET_RANGE, FORGET_RANGE, FORGET_RANGE))) {
				if (enemy.getAttackTarget() == EntityAxolotl.this) {
					enemy.setAttackTarget(null);
					enemy.setRevengeTarget(null);
				}
			}
		}

		@Override
		public void updateTask() {
			playDeadTicks = isInLove() ? 0 : playDeadTicks - 1;
		}

		@Override
		public void resetTask() {
			dataWatcher.updateObject(PLAYING_DEAD, (byte) 0);
			setRevengeTarget(null);
		}
	}

	private class HuntTask extends EntityAIBase {

		private static final int SEARCH_INTERVAL = 20;
		private static final int MAX_CHASE_TICKS = 200;

		private EntityLivingBase target;
		private int nextSearch;

		@Override
		@SuppressWarnings("unchecked")
		public boolean shouldExecute() {
			if (ticksExisted < nextSearch || isInLove() || isPlayingDead()) {
				return false;
			}
			nextSearch = ticksExisted + SEARCH_INTERVAL;
			target = null;
			double closest = HUNT_RANGE * HUNT_RANGE;
			for (EntityLiving entity : (List<EntityLiving>) worldObj.getEntitiesWithinAABB(EntityLiving.class, boundingBox.expand(HUNT_RANGE, HUNT_RANGE, HUNT_RANGE))) {
				double distance = getDistanceSqToEntity(entity);
				if (distance < closest && entity.isEntityAlive() && entity.isInWater() && isPrey(entity) && getEntitySenses().canSee(entity)) {
					target = entity;
					closest = distance;
				}
			}
			return target != null;
		}

		@Override
		public boolean continueExecuting() {
			return target.isEntityAlive() && !isInLove() && !isPlayingDead() && ticksExisted - lastHit < MAX_CHASE_TICKS && getAttackTarget() == target
					&& getDistanceSqToEntity(target) < FORGET_RANGE * FORGET_RANGE;
		}

		@Override
		public void startExecuting() {
			setAttackTarget(target);
			lastHit = ticksExisted;
		}

		@Override
		public void resetTask() {
			setAttackTarget(null);
			stopFighting(target);
			target = null;
		}
	}

	private class FightTask extends EntityAIMeleeAttack {

		private FightTask() {
			super(EntityAxolotl.this, CHASE_SPEED);
		}

		@Override
		public boolean shouldExecute() {
			return !isPlayingDead() && super.shouldExecute();
		}
	}

	private class FindWaterTask extends EntityAIMoveToBlock {

		private static final int INTERVAL = 40;

		private FindWaterTask() {
			super(EntityAxolotl.this, LAND_SPEED, 7);
		}

		@Override
		public boolean shouldExecute() {
			if (isInWater()) {
				return false;
			}
			return super.shouldExecute();
		}

		@Override
		protected int getSearchDelay() {
			return INTERVAL;
		}

		@Override
		public boolean continueExecuting() {
			return !isInWater() && super.continueExecuting();
		}

		/**
		 * Goes on until it is in the water, the edge isn't enough.
		 */
		@Override
		public void updateTask() {
			super.updateTask();
			if (getNavigator().noPath() && ticksExisted % 10 == 0) {
				getNavigator().tryMoveToXYZ(destinationBlock.getX() + 0.5D, getTargetY(), destinationBlock.getZ() + 0.5D, LAND_SPEED);
			}
		}

		@Override
		protected int getTargetY() {
			return destinationBlock.getY();
		}

		@Override
		protected boolean shouldMoveTo(World world, BlockPos pos) {
			return world.getBlock(pos.getX(), pos.getY(), pos.getZ()).getMaterial() == Material.water;
		}
	}
}
