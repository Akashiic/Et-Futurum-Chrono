package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.core.utils.helpers.BlockPos;
import ganymedes01.etfuturum.entities.ai.AquaticMovement;
import ganymedes01.etfuturum.entities.ai.AquaticPathNavigator;
import ganymedes01.etfuturum.entities.ai.EntityAIBreed;
import ganymedes01.etfuturum.entities.ai.EntityAIMoveToBlock;
import ganymedes01.etfuturum.entities.ai.EntityAIPanicToWater;
import ganymedes01.etfuturum.entities.ai.EntityAIStroll;
import ganymedes01.etfuturum.entities.ai.EntityAITemptWith;
import ganymedes01.etfuturum.entities.ai.SlowMotion;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class EntityTurtle extends EntityAnimal {

	private static final int FLAGS = 16;
	private static final int FLAG_HAS_EGG = 1;
	private static final int FLAG_LAYING_EGG = 2;
	private static final float BABY_SCALE = 0.3F;
	private static final float SWIM_ACCELERATION = 0.1F;
	private static final float STEP_SOUND_DISTANCE = 0.15F;
	private static final int LAY_EGG_TICKS = 200;
	private static final int BEACH_HEIGHT = 4;
	/** Turtles don't swim to where the world ends for now. */
	private static final int LOADED_RANGE = 34;
	private static final float SWIM_VOLUME = 1.5F;

	private final SlowMotion slowMotion = new SlowMotion();
	private BlockPos homePos = BlockPos.ORIGIN;
	private BlockPos travelPos;
	private boolean goingHome;
	private boolean wasChild;
	private boolean struckByLightning;
	private int layEggCounter;
	private float lastStepSound;

	public EntityTurtle(World world) {
		super(world);
		setSize(1.2F, 0.4F);
		stepHeight = 1;
		moveHelper = new TurtleMoveHelper();
		navigator = new AquaticPathNavigator(this, world, AquaticPathNavigator.Movement.WALK);
		tasks.addTask(0, new EntityAIPanicToWater(this, 1.2D));
		tasks.addTask(1, new EntityAIBreed(this, 1, mate -> setHasEgg(true)));
		tasks.addTask(1, new LayEggTask());
		tasks.addTask(2, new EntityAITemptWith(this, 1.1D, this::isBreedingItem));
		tasks.addTask(3, new GoToWaterTask());
		tasks.addTask(4, new GoHomeTask());
		tasks.addTask(7, new TravelTask());
		tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 8));
		tasks.addTask(9, new WanderTask());
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(30);
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.25D);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(FLAGS, (byte) 0);
	}

	private boolean getMobFlag(int flag) {
		return (dataWatcher.getWatchableObjectByte(FLAGS) & flag) != 0;
	}

	private void setMobFlag(int flag, boolean value) {
		byte flags = dataWatcher.getWatchableObjectByte(FLAGS);
		dataWatcher.updateObject(FLAGS, (byte) (value ? flags | flag : flags & ~flag));
	}

	public boolean hasEgg() {
		return getMobFlag(FLAG_HAS_EGG);
	}

	public void setHasEgg(boolean hasEgg) {
		setMobFlag(FLAG_HAS_EGG, hasEgg);
	}

	public boolean isLayingEgg() {
		return getMobFlag(FLAG_LAYING_EGG);
	}

	private void setLayingEgg(boolean layingEgg) {
		layEggCounter = layingEgg ? 1 : 0;
		setMobFlag(FLAG_LAYING_EGG, layingEgg);
	}

	/**
	 * Turtles go back to where they hatched to lay their eggs.
	 */
	public void setHomePos(BlockPos pos) {
		homePos = pos;
	}

	public BlockPos getHomePos() {
		return homePos;
	}

	private boolean isNearHome(double distance) {
		return getDistanceSq(homePos.getX() + 0.5D, homePos.getY() + 0.5D, homePos.getZ() + 0.5D) < distance * distance;
	}

	private static boolean isSand(World world, int x, int y, int z) {
		return world.getBlock(x, y, z).getMaterial() == Material.sand;
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setTag("HomePos", BlockPos.writeToNBT(homePos));
		nbt.setBoolean("HasEgg", hasEgg());
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		homePos = nbt.hasKey("HomePos") ? BlockPos.readFromNBT(nbt.getCompoundTag("HomePos")) : new BlockPos(this);
		setHasEgg(nbt.getBoolean("HasEgg"));
	}

	@Override
	public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
		homePos = new BlockPos(this);
		return super.onSpawnWithEgg(data);
	}

	@Override
	public boolean getCanSpawnHere() {
		int x = MathHelper.floor_double(posX);
		int y = MathHelper.floor_double(boundingBox.minY);
		int z = MathHelper.floor_double(posZ);
		return y < worldObj.provider.getAverageGroundLevel() - 1 + BEACH_HEIGHT && isSand(worldObj, x, y - 1, z) && worldObj.getFullBlockLightValue(x, y, z) > 8
				&& worldObj.checkNoEntityCollision(boundingBox) && worldObj.getCollidingBoundingBoxes(this, boundingBox).isEmpty() && !worldObj.isAnyLiquid(boundingBox);
	}

	@Override
	public boolean isAIEnabled() {
		return true;
	}

	@Override
	public boolean canBreatheUnderwater() {
		return true;
	}

	@Override
	public boolean handleWaterMovement() {
		inWater = AquaticMovement.isTouchingWater(this);
		if (inWater) {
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
	public boolean allowLeashing() {
		return false;
	}

	@Override
	public void setScaleForAge(boolean child) {
		setScale(child ? BABY_SCALE : 1);
	}

	@Override
	public boolean isBreedingItem(ItemStack stack) {
		return ModBlocks.SEAGRASS.isEnabled() && stack.getItem() == ModBlocks.SEAGRASS.getItem();
	}

	@Override
	public boolean interact(EntityPlayer player) {
		return (player.getHeldItem() == null || !hasEgg() || isChild() || !isBreedingItem(player.getHeldItem())) && super.interact(player);
	}

	@Override
	public boolean canMateWith(EntityAnimal other) {
		return super.canMateWith(other) && !hasEgg() && !((EntityTurtle) other).hasEgg();
	}

	@Override
	public EntityAgeable createChild(EntityAgeable parent) {
		EntityTurtle child = new EntityTurtle(worldObj);
		child.setHomePos(new BlockPos(this));
		return child;
	}

	@Override
	public float getBlockPathWeight(int x, int y, int z) {
		if (!goingHome && worldObj.getBlock(x, y, z).getMaterial() == Material.water || isSand(worldObj, x, y - 1, z)) {
			return 10;
		}
		return worldObj.getLightBrightness(x, y, z) - 0.5F;
	}

	@Override
	public void onLivingUpdate() {
		super.onLivingUpdate();
		if (worldObj.isRemote) {
			return;
		}
		if (wasChild && !isChild() && isEntityAlive() && worldObj.getGameRules().getGameRuleBooleanValue("doMobLoot")) {
			dropItem(ModItems.TURTLE_SCUTE.get(), 1);
		}
		wasChild = isChild();
		if (isLayingEgg() && layEggCounter % 5 == 0) {
			int x = MathHelper.floor_double(posX);
			int y = MathHelper.floor_double(boundingBox.minY) - 1;
			int z = MathHelper.floor_double(posZ);
			if (isSand(worldObj, x, y, z)) {
				int data = Block.getIdFromBlock(worldObj.getBlock(x, y, z)) + (worldObj.getBlockMetadata(x, y, z) << 12);
				VibrationManager.runMuted(() -> worldObj.playAuxSFX(2001, x, y, z, data));
				VibrationManager.emit(VibrationEvent.ENTITY_ACTION, this);
			}
		}
	}

	@Override
	protected void updateAITick() {
		slowMotion.restore(this);
	}

	@Override
	public void moveEntityWithHeading(float strafe, float forward) {
		if (isInWater()) {
			AquaticMovement.swim(this, strafe, 0, forward, SWIM_ACCELERATION);
			if (!goingHome || !isNearHome(20)) {
				motionY -= 0.005D;
			}
		} else {
			super.moveEntityWithHeading(strafe, forward);
		}
		slowMotion.remember(this);
	}

	@Override
	public void onStruckByLightning(EntityLightningBolt lightning) {
		struckByLightning = true;
		attackEntityFrom(DamageSource.generic, Float.MAX_VALUE);
		struckByLightning = false;
	}

	@Override
	protected void dropFewItems(boolean hitByPlayer, int looting) {
		if (ModBlocks.SEAGRASS.isEnabled()) {
			int count = rand.nextInt(3) + rand.nextInt(looting + 1);
			for (int i = 0; i < count; i++) {
				dropItem(ModBlocks.SEAGRASS.getItem(), 1);
			}
		}
		if (struckByLightning) {
			dropItem(Items.bowl, 1);
		}
	}

	@Override
	protected Item getDropItem() {
		return ModBlocks.SEAGRASS.getItem();
	}

	@Override
	public int getTalkInterval() {
		return 200;
	}

	private static String getSound(String name) {
		return Reference.MCAssetVer + ":entity.turtle." + name;
	}

	@Override
	protected String getLivingSound() {
		return !isInWater() && onGround && !isChild() ? getSound("ambient_land") : null;
	}

	@Override
	protected String getHurtSound() {
		return getSound(isChild() ? "hurt_baby" : "hurt");
	}

	@Override
	protected String getDeathSound() {
		return getSound(isChild() ? "death_baby" : "death");
	}

	@Override
	public void playSound(String sound, float volume, float pitch) {
		super.playSound(sound, sound.equals(getSwimSound()) ? volume * SWIM_VOLUME : volume, pitch);
	}

	@Override
	protected String getSwimSound() {
		return getSound("swim");
	}

	@Override
	protected void func_145780_a/*playStepSound*/(int x, int y, int z, Block block) {
		// Turtles shamble much more often than others take a step, see moveEntity
	}

	@Override
	public void moveEntity(double x, double y, double z) {
		super.moveEntity(x, y, z);
		if (onGround && !isInWater() && distanceWalkedOnStepModified - lastStepSound > STEP_SOUND_DISTANCE) {
			lastStepSound = distanceWalkedOnStepModified;
			playSound(getSound(isChild() ? "shamble_baby" : "shamble"), 0.15F, 1);
		}
	}

	/**
	 * Looks for the next position on the way to one that is far away.
	 *
	 * @return If there is a way
	 */
	private boolean moveTowards(BlockPos destination, boolean onlyWater) {
		Vec3 towards = Vec3.createVectorHelper(destination.getX() + 0.5D, destination.getY(), destination.getZ() + 0.5D);
		Vec3 next = AquaticMovement.findTarget(this, 16, 3, towards, Math.PI / 10, this::isStable);
		if (next == null) {
			next = AquaticMovement.findTarget(this, 8, 7, towards, Math.PI / 2, this::isStable);
		}
		if (next != null && onlyWater && !AquaticMovement.isWater(worldObj, next)) {
			next = AquaticMovement.findTarget(this, 16, 5, towards, Math.PI / 2, this::isStable);
		}
		if (next == null || travelPos != null && !isLoadedAround(next)) {
			return false;
		}
		getNavigator().tryMoveToXYZ(next.xCoord, next.yCoord, next.zCoord, 1);
		return true;
	}

	private boolean isLoadedAround(Vec3 position) {
		int x = MathHelper.floor_double(position.xCoord);
		int z = MathHelper.floor_double(position.zCoord);
		return worldObj.checkChunksExist(x - LOADED_RANGE, 0, z - LOADED_RANGE, x + LOADED_RANGE, 0, z + LOADED_RANGE);
	}

	private boolean isStable(Vec3 position) {
		return travelPos != null ? AquaticMovement.isWater(worldObj, position) : AquaticMovement.isReachable(worldObj, position);
	}

	private class TurtleMoveHelper extends EntityMoveHelper {

		private TurtleMoveHelper() {
			super(EntityTurtle.this);
		}

		@Override
		public void onUpdateMoveHelper() {
			float lastSpeed = getAIMoveSpeed();
			if (isInWater()) {
				motionY += 0.005D;
				if (!isNearHome(16)) {
					lastSpeed = Math.max(lastSpeed / 2, 0.08F);
				}
				if (isChild()) {
					lastSpeed = Math.max(lastSpeed / 3, 0.06F);
				}
			} else if (onGround) {
				lastSpeed = Math.max(lastSpeed / 2, 0.06F);
			}
			double x = posX - EntityTurtle.this.posX;
			double y = posY - EntityTurtle.this.posY;
			double z = posZ - EntityTurtle.this.posZ;
			double distance = Math.sqrt(x * x + y * y + z * z);
			if (getNavigator().noPath() || distance < 1.0E-5D) {
				setAIMoveSpeed(0);
				return;
			}
			float yaw = (float) (Math.atan2(z, x) * 180 / Math.PI) - 90;
			rotationYaw += MathHelper.clamp_float(MathHelper.wrapAngleTo180_float(yaw - rotationYaw), -90, 90);
			renderYawOffset = rotationYaw;
			float targetSpeed = (float) (speed * getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue());
			setAIMoveSpeed(lastSpeed + (targetSpeed - lastSpeed) * 0.125F);
			motionY += getAIMoveSpeed() * y / distance * 0.1D;
		}
	}

	private class LayEggTask extends EntityAIMoveToBlock {

		private LayEggTask() {
			super(EntityTurtle.this, 1, 16);
		}

		@Override
		public boolean shouldExecute() {
			return hasEgg() && isNearHome(9) && super.shouldExecute();
		}

		@Override
		public boolean continueExecuting() {
			return hasEgg() && isNearHome(9) && super.continueExecuting();
		}

		@Override
		public void resetTask() {
			setLayingEgg(false);
		}

		@Override
		public void updateTask() {
			super.updateTask();
			if (isInWater() || !getIsAboveDestination()) {
				return;
			}
			if (!isLayingEgg()) {
				setLayingEgg(true);
			} else if (++layEggCounter > LAY_EGG_TICKS) {
				layEggs();
			}
		}

		private void layEggs() {
			int x = destinationBlock.getX();
			int y = destinationBlock.getY() + 1;
			int z = destinationBlock.getZ();
			worldObj.playSoundAtEntity(EntityTurtle.this, getSound("lay_egg"), 0.3F, 0.9F + rand.nextFloat() * 0.2F);
			worldObj.setBlock(x, y, z, ModBlocks.TURTLE_EGG.get(), rand.nextInt(4), 3);
			VibrationManager.emit(worldObj, VibrationEvent.BLOCK_PLACE, x + 0.5D, y + 0.5D, z + 0.5D, null, ModBlocks.TURTLE_EGG.get());
			setHasEgg(false);
			setLayingEgg(false);
			func_146082_f/*setInLove*/(null);
		}

		@Override
		protected boolean shouldMoveTo(World world, BlockPos pos) {
			return ModBlocks.TURTLE_EGG.isEnabled() && isSand(world, pos.getX(), pos.getY(), pos.getZ()) && world.isAirBlock(pos.getX(), pos.getY() + 1, pos.getZ());
		}
	}

	private class GoToWaterTask extends EntityAIMoveToBlock {

		private GoToWaterTask() {
			super(EntityTurtle.this, 1, 24);
		}

		@Override
		public boolean shouldExecute() {
			if (isInWater() || !isChild() && (goingHome || hasEgg())) {
				return false;
			}
			return super.shouldExecute();
		}

		@Override
		public boolean continueExecuting() {
			return !isInWater() && super.continueExecuting();
		}

		/**
		 * Newer versions only look two blocks below it too. It finds other water when it wanders.
		 */
		@Override
		protected int getSearchStart() {
			return -1;
		}

		@Override
		protected int getTargetY() {
			return destinationBlock.getY();
		}

		@Override
		protected boolean shouldMoveTo(World world, BlockPos pos) {
			// The path only ends in the water if there is enough of it for the whole turtle
			int size = MathHelper.floor_float(width + 1);
			for (int x = 0; x < size; x++) {
				for (int z = 0; z < size; z++) {
					if (world.getBlock(pos.getX() - x, pos.getY(), pos.getZ() - z).getMaterial() != Material.water) {
						return false;
					}
				}
			}
			return true;
		}
	}

	private class GoHomeTask extends EntityAIBase {

		private static final int GIVE_UP_TICKS = 600;

		private boolean stuck;
		private int closeToHomeTicks;

		private GoHomeTask() {
			setMutexBits(1);
		}

		@Override
		public boolean shouldExecute() {
			if (isChild() || isNearHome(7)) {
				return false;
			}
			return hasEgg() || rand.nextInt(233) == 0 && !isNearHome(64);
		}

		@Override
		public void startExecuting() {
			goingHome = true;
			stuck = false;
			closeToHomeTicks = 0;
		}

		@Override
		public void resetTask() {
			goingHome = false;
		}

		@Override
		public boolean continueExecuting() {
			return !stuck && !isNearHome(7) && closeToHomeTicks <= GIVE_UP_TICKS;
		}

		@Override
		public void updateTask() {
			boolean close = isNearHome(16);
			if (close) {
				closeToHomeTicks++;
			}
			if (getNavigator().noPath()) {
				stuck = !moveTowards(homePos, !close);
			}
		}
	}

	private class TravelTask extends EntityAIBase {

		private static final int DISTANCE = 512;
		private static final int HEIGHT = 4;

		private boolean stuck;

		private TravelTask() {
			setMutexBits(1);
		}

		@Override
		public boolean shouldExecute() {
			return !goingHome && !hasEgg() && isInWater();
		}

		@Override
		public void startExecuting() {
			int y = rand.nextInt(2 * HEIGHT + 1) - HEIGHT;
			if (y + posY > worldObj.provider.getAverageGroundLevel() - 2) {
				y = 0;
			}
			travelPos = new BlockPos(posX + rand.nextInt(2 * DISTANCE + 1) - DISTANCE, posY + y, posZ + rand.nextInt(2 * DISTANCE + 1) - DISTANCE);
			stuck = !moveTowards(travelPos, false);
		}

		@Override
		public boolean continueExecuting() {
			return !stuck && !getNavigator().noPath() && !goingHome && !isInLove() && !hasEgg();
		}

		@Override
		public void resetTask() {
			travelPos = null;
		}
	}

	private class WanderTask extends EntityAIStroll {

		private WanderTask() {
			super(EntityTurtle.this, 1, false, 100);
		}

		@Override
		public boolean shouldExecute() {
			return !isInWater() && !goingHome && !hasEgg() && super.shouldExecute();
		}
	}
}
