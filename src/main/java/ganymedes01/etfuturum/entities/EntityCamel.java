package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.core.utils.Utils;
import cpw.mods.fml.relauncher.ReflectionHelper;
import ganymedes01.etfuturum.entities.ai.EntityAIFollowAdult;
import ganymedes01.etfuturum.entities.ai.EntityAIIdleWalk;
import ganymedes01.etfuturum.entities.ai.EntityAITemptWith;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.common.util.FakePlayer;

import java.util.List;
import java.util.UUID;

/**
 * A horse for the game, which gives it the saddle, the inventory screen and the bar for the strength of the jump, but it dashes instead.
 */
public class EntityCamel extends EntityHorse implements SeatedMount {

	private static final int DASHING = 17;
	/** The world time of the last change between sitting and standing, negative if it sat down. */
	private static final int POSE_TICK = 18;

	private static final float WIDTH = 1.7F;
	private static final float HEIGHT = 2.375F;
	private static final float BABY_WIDTH = 0.95F;
	private static final float BABY_HEIGHT = 1.4F;
	private static final float BABY_SITTING_HEIGHT = 0.425F;
	private static final float SITTING_DIFFERENCE = 1.43F;
	private static final float SITTING_SEAT_HEIGHT = 0.2F;
	private static final float SEAT_DEPTH = 0.375F;
	/** Newer versions put a rider this much lower than the ones that still have the height of a seat in {@link Entity#getYOffset()}. */
	private static final float RIDER_OFFSET = 0.1F;
	private static final double SITTING_OFFSET = -0.5D;
	private static final float FRONT_SEAT = 0.5F;
	private static final float BACK_SEAT = -0.7F;
	private static final float STEP_HEIGHT = 1.5F;

	public static final int DASH_COOLDOWN = 55;
	private static final int MIN_DASH_TIME = 5;
	private static final float DASH_SPEED = 22.2222F;
	private static final float DASH_HEIGHT = 1.4285F * 0.42F;

	private static final int SIT_DOWN_TIME = 40;
	private static final int STAND_UP_TIME = 52;
	private static final int MIN_POSE_TIME = 400;
	private static final int SIT_DOWN_CHANCE = 180;
	private static final int STAND_UP_CHANCE = 90;
	private static final int LEASH_PULL_DISTANCE = 6;
	private static final float MAX_HEAD_YAW = 30;
	private static final int FIND_PASSENGER_TIME = 100;
	private static final double FIND_PASSENGER_RANGE = 8;
	private static final int CACTUS_GROWTH = 200;
	private static final int CACTUS_HEALING = 2;
	private static final int NATURAL_SPAWN_CHANCE = 4;
	private static final int MIN_LIGHT = 8;
	private static final float RADIANS = (float) Math.PI / 180;

	private static final AttributeModifier SPRINT_BONUS = new AttributeModifier(UUID.fromString("5b7bb5a4-3f0e-4b53-9f0a-6cd8b7f4f6a1"), "Sprinting rider", 0.1D, 0).setSaved(false);

	public final AnimationTimer sitAnimation = new AnimationTimer();
	public final AnimationTimer sitPoseAnimation = new AnimationTimer();
	public final AnimationTimer standUpAnimation = new AnimationTimer();
	public final AnimationTimer idleAnimation = new AnimationTimer();
	public final AnimationTimer dashAnimation = new AnimationTimer();
	private int idleTimeout;

	private EntityMobSeat seat;
	/** The mob that sat behind when the camel was saved. */
	private UUID passengerId;
	private int dashCooldown;
	private boolean ignoresSaddle;

	public EntityCamel(World world) {
		super(world);
		tasks.taskEntries.clear();
		tasks.addTask(0, new EntityAISwimming(this));
		addMovementTasks();
		tasks.addTask(7, new EntityAIWatchClosest(this, EntityPlayer.class, 6, 0.045F));
		tasks.addTask(8, new EntityAILookIdle(this));
		updateSize();
	}

	protected void addMovementTasks() {
		tasks.addTask(1, new EntityAIPanic(this, 4));
		tasks.addTask(2, new EntityAIMate(this, 1));
		tasks.addTask(3, new EntityAITemptWith(this, 2.5D, this::isFood) {
			@Override
			protected double getStopDistance() {
				return isChild() ? super.getStopDistance() : 3.5D;
			}
		});
		tasks.addTask(4, new EntityAIFollowAdult(this, 2.5D) {
			@Override
			public boolean shouldExecute() {
				return !refusesToMove() && super.shouldExecute();
			}
		});
		tasks.addTask(6, new EntityAIIdleWalk(this, 2, 1, 1, 1, EntityPlayer.class, 6) {
			@Override
			public boolean shouldExecute() {
				return !refusesToMove() && super.shouldExecute();
			}
		});
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(DASHING, (byte) 0);
		dataWatcher.addObject(POSE_TICK, 0);
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		setBaseAttributes();
	}

	private void setBaseAttributes() {
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(32);
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.09D);
	}

	@Override
	public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
		int age = getGrowingAge();
		super.onSpawnWithEgg(null);
		// That made a random horse of it
		setHorseType(0);
		setHorseVariant(0);
		setGrowingAge(age);
		setBaseAttributes();
		setHealth(getMaxHealth());
		setStanding();
		return data;
	}

	@Override
	public boolean getCanSpawnHere() {
		int x = MathHelper.floor_double(posX);
		int y = MathHelper.floor_double(boundingBox.minY);
		int z = MathHelper.floor_double(posZ);
		// There are few animals in the deserts of this version, so it would be more than one of a lot of them
		return worldObj.getBlock(x, y - 1, z) == Blocks.sand && worldObj.getFullBlockLightValue(x, y, z) > MIN_LIGHT && rand.nextInt(NATURAL_SPAWN_CHANCE) == 0 && hasSpace();
	}

	public boolean hasSpace() {
		return worldObj.checkNoEntityCollision(boundingBox) && worldObj.getCollidingBoundingBoxes(this, boundingBox).isEmpty() && !worldObj.isAnyLiquid(boundingBox);
	}

	@Override
	public int getMaxSpawnedInChunk() {
		return 1;
	}

	/* What it doesn't have in common with horses */

	@Override
	public boolean isTame() {
		return true;
	}

	/**
	 * @return If it can wear horse armor
	 */
	@Override
	public boolean func_110259_cr() {
		return false;
	}

	/**
	 * @return If it can carry a chest
	 */
	@Override
	public boolean func_110229_cs() {
		return false;
	}

	@Override
	public void setEating(boolean eating) {
	}

	@Override
	public void setRearing(boolean rearing) {
	}

	@Override
	public String getCommandSenderName() {
		return hasCustomNameTag() ? getCustomNameTag() : StatCollector.translateToLocal("entity.etfuturum." + getMobName() + ".name");
	}

	/* Sounds */

	/**
	 * @return The name that its sounds and translations have
	 */
	protected String getMobName() {
		return "camel";
	}

	protected final String getSound(String sound) {
		return Reference.MCAssetVer + ":entity." + getMobName() + "." + sound;
	}

	@Override
	protected String getLivingSound() {
		return getSound("ambient");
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
	protected String getAngrySoundName() {
		return null;
	}

	protected float getStepVolume() {
		return 1;
	}

	@Override
	protected void func_145780_a/*playStepSound*/(int x, int y, int z, Block block) {
		if (!block.getMaterial().isLiquid()) {
			boolean sand = block.stepSound == Block.soundTypeSand && block != Blocks.soul_sand;
			playSound(getSound(sand ? "step_sand" : "step"), getStepVolume(), 1);
		}
	}

	@Override
	public void playSound(String name, float volume, float pitch) {
		super.playSound(name.equals("mob.horse.leather") ? getSound("saddle") : name, volume, pitch);
	}

	/* Interaction */

	public boolean isFood(ItemStack stack) {
		return stack.getItem() == Item.getItemFromBlock(Blocks.cactus);
	}

	@Override
	public boolean isBreedingItem(ItemStack stack) {
		return stack != null && isFood(stack);
	}

	@Override
	public boolean interact(EntityPlayer player) {
		ItemStack stack = player.inventory.getCurrentItem();
		if (stack != null && stack.getItem() == Items.spawn_egg) {
			return super.interact(player);
		}
		if (player.isSneaking() && !isChild()) {
			openGUI(player);
			return true;
		}
		if (stack != null) {
			if (stack.getItem() == Items.saddle && !isChild() && !isHorseSaddled()) {
				if (!worldObj.isRemote) {
					ItemStack saddle = stack.copy();
					saddle.stackSize = 1;
					saddle(saddle);
					consume(player, stack);
				}
				return true;
			}
			if (isFood(stack)) {
				return worldObj.isRemote || eat(player, stack);
			}
			if (stack.interactWithEntity(player, this)) {
				return true;
			}
		}
		if (isChild() || player instanceof FakePlayer || player.ridingEntity != null || getSecondRider() != null) {
			return false;
		}
		if (!worldObj.isRemote) {
			player.rotationYaw = rotationYaw;
			player.rotationPitch = rotationPitch;
			addRider(player);
		}
		return true;
	}

	public void saddle(ItemStack saddle) {
		IInventory inventory = ReflectionHelper.getPrivateValue(EntityHorse.class, this, "horseChest", "field_110296_bG");
		inventory.setInventorySlotContents(0, saddle);
	}

	private static void consume(EntityPlayer player, ItemStack stack) {
		if (!player.capabilities.isCreativeMode && --stack.stackSize <= 0) {
			player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
		}
	}

	private boolean eat(EntityPlayer player, ItemStack stack) {
		boolean eats = false;
		if (getHealth() < getMaxHealth()) {
			heal(CACTUS_HEALING);
			eats = true;
		}
		if (canFallInLove() && getGrowingAge() == 0 && !isInLove()) {
			func_146082_f/*setInLove*/(player);
			eats = true;
		}
		if (isChild()) {
			setGrowingAge(Math.min(0, getGrowingAge() + CACTUS_GROWTH));
			Utils.spawnHappyParticles(this, 1, 0.5D, 0);
			eats = true;
		}
		if (eats) {
			playSound(getSound("eat"), 1, 1 + (rand.nextFloat() - rand.nextFloat()) * 0.2F);
			VibrationManager.emit(VibrationEvent.EAT, this);
			consume(player, stack);
		}
		return eats;
	}

	protected boolean canFallInLove() {
		return true;
	}

	private boolean canBecomeParent() {
		return riddenByEntity == null && ridingEntity == null && !isChild() && getHealth() >= getMaxHealth() && isInLove();
	}

	@Override
	public boolean canMateWith(EntityAnimal mate) {
		return mate != this && mate.getClass() == getClass() && canBecomeParent() && ((EntityCamel) mate).canBecomeParent();
	}

	@Override
	public EntityAgeable createChild(EntityAgeable parent) {
		return new EntityCamel(worldObj);
	}

	@Override
	protected void dropFewItems(boolean hitByPlayer, int looting) {
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		if (source.getEntity() != null && isRider(source.getEntity()) || !super.attackEntityFrom(source, amount)) {
			return false;
		}
		setStanding();
		return true;
	}

	@Override
	protected void fall(float distance) {
		Entity second = getSecondRider();
		super.fall(distance);
		int damage = MathHelper.ceiling_float_int(distance * 0.5F - 3);
		if (second != null && damage > 0) {
			second.attackEntityFrom(DamageSource.fall, damage);
		}
	}

	/* Riders */

	public Entity getSecondRider() {
		if (worldObj.isRemote) {
			// Only the server knows the seat
			for (Object player : worldObj.playerEntities) {
				if (((Entity) player).ridingEntity instanceof EntityMobSeat other && other.getMount() == this) {
					return (Entity) player;
				}
			}
			return null;
		}
		return seat == null || seat.isDead ? null : seat.riddenByEntity;
	}

	public boolean isRider(Entity entity) {
		return entity.ridingEntity == this || entity.ridingEntity instanceof EntityMobSeat other && other.getMount() == this;
	}

	/**
	 * Puts it on the first free place.
	 */
	public void addRider(EntityLivingBase rider) {
		if (riddenByEntity == null) {
			rider.mountEntity(this);
		} else if (getSecondRider() == null) {
			seat = new EntityMobSeat(worldObj, this, 1);
			worldObj.spawnEntityInWorld(seat);
			rider.mountEntity(seat);
		}
	}

	private void updateRiders() {
		if (passengerId != null) {
			findPassenger();
		}
		if (seat == null) {
			return;
		}
		Entity rider = getSecondRider();
		if (rider == null) {
			seat.setDead();
			seat = null;
		} else if (riddenByEntity == null && seat.canMoveToFront()) {
			rider.mountEntity(this);
			seat.setDead();
			seat = null;
		}
	}

	/**
	 * Mobs are saved with what they ride, but the one that sits behind can't be.
	 */
	private void findPassenger() {
		if (ticksExisted > FIND_PASSENGER_TIME || getSecondRider() != null) {
			passengerId = null;
			return;
		}
		List<?> mobs = worldObj.getEntitiesWithinAABB(EntityLivingBase.class, boundingBox.expand(FIND_PASSENGER_RANGE, FIND_PASSENGER_RANGE, FIND_PASSENGER_RANGE));
		for (Object mob : mobs) {
			EntityLivingBase passenger = (EntityLivingBase) mob;
			if (passenger.getUniqueID().equals(passengerId) && passenger.ridingEntity == null) {
				addRider(passenger);
				passengerId = null;
				return;
			}
		}
	}

	@Override
	public void onRiderLogout(EntityPlayer player) {
		if (getSecondRider() != null) {
			player.mountEntity(null);
		}
	}

	@Override
	public double getMountedYOffset() {
		return getSeatHeight(true) - RIDER_OFFSET;
	}

	@Override
	public void updateRiderPosition() {
		if (riddenByEntity != null) {
			placeRider(riddenByEntity, 0);
		}
	}

	@Override
	public void placeRider(Entity rider, int slot) {
		float distance = slot == 0 ? FRONT_SEAT : BACK_SEAT;
		float angle = renderYawOffset * RADIANS;
		// Most mobs of this version never sit
		double offset = rider instanceof EntityLiving && rider.getYOffset() == 0 ? SITTING_OFFSET : rider.getYOffset();
		rider.setPosition(posX - MathHelper.sin(angle) * distance, posY + getSeatHeight(slot == 0) - RIDER_OFFSET + offset, posZ + MathHelper.cos(angle) * distance);
	}

	/**
	 * The height of its back, which goes up and down in two parts when it sits down or stands up.
	 */
	private float getSeatHeight(boolean front) {
		boolean sitting = isSitting();
		float standing = HEIGHT - SEAT_DEPTH;
		float drop = SITTING_DIFFERENCE - SITTING_SEAT_HEIGHT;
		if (!isChangingPose()) {
			return sitting ? standing - drop : standing;
		}
		int duration = sitting ? SIT_DOWN_TIME : STAND_UP_TIME;
		int half = sitting ? 28 : front ? 24 : 32;
		float flex = drop * (sitting ? front ? 0.5F : 0.1F : front ? 0.4F : 0.65F);
		float time = MathHelper.clamp_float(getPoseTime(), 0, duration);
		float start = sitting ? 0 : drop;
		float end = sitting ? drop : 0;
		return standing - (time < half ? start + (flex - start) * time / half : flex + (end - flex) * (time - half) / (duration - half));
	}

	@Override
	protected void collideWithEntity(Entity entity) {
		if (!isRider(entity)) {
			super.collideWithEntity(entity);
		}
	}

	@Override
	public void applyEntityCollision(Entity entity) {
		if (!isRider(entity)) {
			super.applyEntityCollision(entity);
		}
	}

	/* Sitting */

	public boolean isSitting() {
		return dataWatcher.getWatchableObjectInt(POSE_TICK) < 0;
	}

	public int getPoseTime() {
		return (int) worldObj.getTotalWorldTime() - Math.abs(dataWatcher.getWatchableObjectInt(POSE_TICK));
	}

	private boolean isChangingPose() {
		return getPoseTime() < (isSitting() ? SIT_DOWN_TIME : STAND_UP_TIME);
	}

	public boolean refusesToMove() {
		return isSitting() || isChangingPose();
	}

	private void setPoseTick(int tick) {
		dataWatcher.updateObject(POSE_TICK, tick);
		updateSize();
	}

	public void sitDown() {
		if (!isSitting()) {
			playSound(getSound("sit"), 1, 1);
			VibrationManager.emit(VibrationEvent.ENTITY_ACTION, this);
			setPoseTick(-Math.max(1, (int) worldObj.getTotalWorldTime()));
		}
	}

	public void standUp() {
		if (isSitting()) {
			playSound(getSound("stand"), 1, 1);
			VibrationManager.emit(VibrationEvent.ENTITY_ACTION, this);
			setPoseTick((int) worldObj.getTotalWorldTime());
		}
	}

	/**
	 * Makes it stand without the time that this usually takes.
	 */
	public void setStanding() {
		if (refusesToMove()) {
			setPoseTick(Math.max(0, (int) worldObj.getTotalWorldTime() - STAND_UP_TIME));
			VibrationManager.emit(VibrationEvent.ENTITY_ACTION, this);
		}
	}

	private boolean canChangePose() {
		return !isSitting() || worldObj.getCollidingBoundingBoxes(this,
				AxisAlignedBB.getBoundingBox(boundingBox.minX, boundingBox.minY, boundingBox.minZ, boundingBox.maxX, boundingBox.minY + (isChild() ? BABY_HEIGHT : HEIGHT), boundingBox.maxZ)).isEmpty();
	}

	@Override
	public void setScaleForAge(boolean child) {
		setScale(1);
	}

	private void updateSize() {
		float newWidth = isChild() ? BABY_WIDTH : WIDTH;
		float newHeight = isSitting() ? isChild() ? BABY_SITTING_HEIGHT : HEIGHT - SITTING_DIFFERENCE : isChild() ? BABY_HEIGHT : HEIGHT;
		if (newWidth != width || newHeight != height) {
			setSize(newWidth, newHeight);
			setScale(1);
		}
	}

	@Override
	public float getEyeHeight() {
		if (isChild()) {
			return isSitting() ? 0.41F : 1.38F;
		}
		return isSitting() ? 0.845F : 2.275F;
	}

	@Override
	protected void func_142017_o/*onLeashDistance*/(float distance) {
		if (distance > LEASH_PULL_DISTANCE && isSitting() && !isChangingPose() && canChangePose()) {
			standUp();
		}
	}

	@Override
	protected float func_110146_f/*updateDistance*/(float yaw, float speed) {
		if (refusesToMove()) {
			float turn = MathHelper.wrapAngleTo180_float(rotationYawHead - renderYawOffset);
			rotationYawHead = renderYawOffset + MathHelper.clamp_float(turn, -MAX_HEAD_YAW, MAX_HEAD_YAW);
			return speed;
		}
		return super.func_110146_f(yaw, speed);
	}

	/* Dashing */

	public boolean isDashing() {
		return dataWatcher.getWatchableObjectByte(DASHING) != 0;
	}

	private void setDashing(boolean dashing) {
		dataWatcher.updateObject(DASHING, (byte) (dashing ? 1 : 0));
	}

	public int getDashCooldown() {
		return dashCooldown;
	}

	/**
	 * Called when the rider lets go of the jump key.
	 */
	@Override
	public void setJumpPower(int percent) {
		if (worldObj.isRemote || !isHorseSaddled() || dashCooldown > 0 || !onGround || refusesToMove()) {
			return;
		}
		dash(percent >= 90 ? 1 : 0.4F + 0.4F * Math.max(0, percent) / 90);
	}

	private void dash(float strength) {
		IAttributeInstance speed = getEntityAttribute(SharedMonsterAttributes.movementSpeed);
		speed.removeModifier(SPRINT_BONUS);
		double distance = DASH_SPEED * strength * speed.getAttributeValue();
		motionX -= MathHelper.sin(rotationYaw * RADIANS) * distance;
		motionY += DASH_HEIGHT * strength;
		motionZ += MathHelper.cos(rotationYaw * RADIANS) * distance;
		isAirBorne = true;
		dashCooldown = DASH_COOLDOWN;
		setDashing(true);
		playSound(getSound("dash"), 1, 1);
		VibrationManager.emit(VibrationEvent.ENTITY_ACTION, this);
	}

	/* Movement */

	@Override
	public boolean isHorseSaddled() {
		return !ignoresSaddle && super.isHorseSaddled();
	}

	private EntityPlayer getSteeringPlayer() {
		return riddenByEntity instanceof EntityPlayer player && isHorseSaddled() ? player : null;
	}

	@Override
	protected boolean isMovementBlocked() {
		return getSteeringPlayer() != null;
	}

	/**
	 * It just walks over what other mobs have to jump on.
	 */
	@Override
	protected void jump() {
	}

	@Override
	public void moveEntity(double x, double y, double z) {
		stepHeight = STEP_HEIGHT;
		super.moveEntity(x, y, z);
	}

	@Override
	public void moveEntityWithHeading(float strafe, float forward) {
		float swing = limbSwing;
		float swingAmount = limbSwingAmount;
		EntityPlayer player = getSteeringPlayer();
		boolean still = refusesToMove();
		if (still && onGround) {
			motionX = 0;
			motionZ = 0;
			strafe = 0;
			forward = 0;
		}
		if (!worldObj.isRemote) {
			if (player != null && player.moveForward > 0 && isSitting() && !isChangingPose() && canChangePose()) {
				standUp();
			}
			setSprintBonus(player != null && player.isSprinting() && dashCooldown == 0);
		}
		// Horses would do what the rider wants
		ignoresSaddle = still || player == null;
		super.moveEntityWithHeading(strafe, forward);
		ignoresSaddle = false;
		double x = posX - prevPosX;
		double z = posZ - prevPosZ;
		float target = isSitting() || isDashing() ? 0 : Math.min(MathHelper.sqrt_double(x * x + z * z) * 6, 1);
		limbSwingAmount = swingAmount + (target - swingAmount) * 0.2F;
		limbSwing = swing + limbSwingAmount;
	}

	private void setSprintBonus(boolean sprinting) {
		IAttributeInstance speed = getEntityAttribute(SharedMonsterAttributes.movementSpeed);
		if (sprinting != (speed.getModifier(SPRINT_BONUS.getID()) != null)) {
			if (sprinting) {
				speed.applyModifier(SPRINT_BONUS);
			} else {
				speed.removeModifier(SPRINT_BONUS);
			}
		}
	}

	@Override
	protected void updateAITick() {
		super.updateAITick();
		if (isChangingPose() || !canChangePose()) {
			return;
		}
		if (isSitting() && !getLeashed() && !getNavigator().noPath()) {
			standUp();
		} else if (getPoseTime() >= MIN_POSE_TIME && rand.nextInt(isSitting() ? STAND_UP_CHANCE : SIT_DOWN_CHANCE) == 0 && canRest() && !isInWater() && !getLeashed() && onGround) {
			if (isSitting()) {
				standUp();
			} else if (getAITarget() == null && !isBurning() && getNavigator().noPath()) {
				sitDown();
			}
		}
	}

	protected boolean canRest() {
		return true;
	}

	@Override
	public void onUpdate() {
		super.onUpdate();
		updateSize();
		if (worldObj.isRemote) {
			if (isDashing() && dashCooldown == 0) {
				dashCooldown = DASH_COOLDOWN;
			}
			updateAnimations();
		} else {
			updateRiders();
			if (isDashing() && dashCooldown < DASH_COOLDOWN - MIN_DASH_TIME && (onGround || isInWater() || handleLavaMovement() || ridingEntity != null)) {
				setDashing(false);
			}
			if (isSitting() && isInWater()) {
				setStanding();
			}
		}
		if (dashCooldown > 0 && --dashCooldown == 0 && !worldObj.isRemote) {
			playSound(getSound("dash_ready"), 1, 1);
		}
	}

	private void updateAnimations() {
		if (--idleTimeout <= 0) {
			idleTimeout = rand.nextInt(40) + 80;
			idleAnimation.start(ticksExisted);
		}
		boolean sitting = isSitting();
		boolean changing = isChangingPose() && getPoseTime() >= 0;
		sitAnimation.animateWhen(sitting && changing, ticksExisted);
		sitPoseAnimation.animateWhen(sitting && !changing, ticksExisted);
		standUpAnimation.animateWhen(!sitting && changing, ticksExisted);
		dashAnimation.animateWhen(!sitting && isDashing(), ticksExisted);
	}

	/* Saving */

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setLong("LastPoseTick", dataWatcher.getWatchableObjectInt(POSE_TICK));
		Entity passenger = getSecondRider();
		UUID id = passenger instanceof EntityPlayer ? null : passenger != null ? passenger.getUniqueID() : passengerId;
		if (id != null) {
			nbt.setString("Passenger", id.toString());
		}
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		//The time of another world can be lower, and it would not move until then
		int now = Math.max(1, (int) worldObj.getTotalWorldTime());
		setPoseTick((int) MathHelper.clamp_double(nbt.getLong("LastPoseTick"), -now, now));
		if (nbt.hasKey("Passenger")) {
			try {
				passengerId = UUID.fromString(nbt.getString("Passenger"));
			} catch (IllegalArgumentException e) {
				passengerId = null;
			}
		}
	}
}
