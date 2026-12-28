package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.advancement.OverworldAdvancement;
import ganymedes01.etfuturum.blocks.BlockPowderSnow;
import ganymedes01.etfuturum.entities.ai.EntityAIFollowAdult;
import ganymedes01.etfuturum.entities.ai.EntityAIIdleWalk;
import ganymedes01.etfuturum.entities.ai.EntityAITemptWith;
import ganymedes01.etfuturum.entities.ai.walking.RandomPlaces;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.spectator.SpectatorMode;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.List;
import java.util.Locale;

/**
 * Rolls up when it is scared, and loses scutes.
 */
public class EntityArmadillo extends EntityAnimal implements IHeadTurnLimit {

	private static final int STATE = 16;
	private static final byte PEEK_EVENT = 64;
	private static final float BABY_SCALE = 0.6F;
	private static final int DANGER_TICKS = 80;
	private static final int DANGER_CHECK_INTERVAL = 5;
	private static final double SCARE_DISTANCE = 7;
	private static final double SCARE_HEIGHT = 2;
	private static final int MIN_SCUTE_TICKS = 6000;
	public static final int BRUSH_DAMAGE = 16;
	private static final double SLOW = 0.01D;

	public final AnimationTimer rollOutAnimation = new AnimationTimer();
	public final AnimationTimer rollUpAnimation = new AnimationTimer();
	public final AnimationTimer peekAnimation = new AnimationTimer();

	private int stateTicks;
	private int dangerTicks;
	private boolean curlsUp;
	private int panicTicks;
	private boolean panicking;
	private int scuteTicks;
	private State lastState = State.IDLE;

	public EntityArmadillo(World world) {
		super(world);
		setSize(0.7F, 0.65F);
		scuteTicks = pickScuteTicks();
		getNavigator().setCanSwim(true);
		tasks.addTask(0, new EntityAISwimming(this));
		tasks.addTask(1, new PanicTask());
		tasks.addTask(2, new RollUpTask());
		tasks.addTask(3, new EntityAIMate(this, 1));
		tasks.addTask(4, new EntityAITemptWith(this, 1.25D, this::isBreedingItem) {
			@Override
			protected double getStopDistance() {
				return isChild() ? 1 : 2;
			}
		});
		tasks.addTask(5, new EntityAIFollowAdult(this, 1.25D));
		tasks.addTask(6, new EntityAIIdleWalk(this, 1, 1, 1, 1, EntityPlayer.class, 6));
		tasks.addTask(7, new EntityAIWatchClosest(this, EntityPlayer.class, 6, 0.045F));
		tasks.addTask(8, new EntityAILookIdle(this));
	}

	@Override
	public float getMaxHeadTurn() {
		return isScared() ? 0 : 32;
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(12);
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.14D);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(STATE, (byte) State.IDLE.ordinal());
	}

	private State getState() {
		return State.VALUES[dataWatcher.getWatchableObjectByte(STATE)];
	}

	private void setState(State state) {
		dataWatcher.updateObject(STATE, (byte) state.ordinal());
		lastState = state;
		stateTicks = 0;
	}

	public boolean isScared() {
		return getState() != State.IDLE;
	}

	/**
	 * @return If only the ball can be seen
	 */
	public boolean isInShell() {
		return switch (getState()) {
			case IDLE -> false;
			case ROLLING -> stateTicks > 5;
			case SCARED -> true;
			case UNROLLING -> stateTicks < 26;
		};
	}

	private int pickScuteTicks() {
		return MIN_SCUTE_TICKS + rand.nextInt(MIN_SCUTE_TICKS);
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setString("State", getState().name().toLowerCase(Locale.ROOT));
		nbt.setInteger("ScuteTime", scuteTicks);
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		for (State state : State.VALUES) {
			if (state.name().equalsIgnoreCase(nbt.getString("State"))) {
				setState(state);
			}
		}
		if (nbt.hasKey("ScuteTime")) {
			scuteTicks = nbt.getInteger("ScuteTime");
		}
	}

	@Override
	public boolean isAIEnabled() {
		return true;
	}

	@Override
	public void setScaleForAge(boolean child) {
		setScale(child ? BABY_SCALE : 1);
	}

	@Override
	public float getEyeHeight() {
		return isChild() ? 0.21875F : 0.26F;
	}

	@Override
	public int getVerticalFaceSpeed() {
		return isScared() ? 0 : super.getVerticalFaceSpeed();
	}

	/* Spawning */

	@Override
	public boolean getCanSpawnHere() {
		int x = MathHelper.floor_double(posX);
		int y = MathHelper.floor_double(boundingBox.minY);
		int z = MathHelper.floor_double(posZ);
		return canSpawnOn(worldObj.getBlock(x, y - 1, z), worldObj.getBlockMetadata(x, y - 1, z)) && worldObj.getFullBlockLightValue(x, y, z) > 8
				&& worldObj.checkNoEntityCollision(boundingBox) && worldObj.getCollidingBoundingBoxes(this, boundingBox).isEmpty() && !worldObj.isAnyLiquid(boundingBox);
	}

	private static boolean canSpawnOn(Block block, int meta) {
		if (block == Blocks.stained_hardened_clay) {
			// The colors that mesas are made of
			return meta == 0 || meta == 1 || meta == 4 || meta == 8 || meta == 12 || meta == 14;
		}
		return block == Blocks.grass || block == Blocks.hardened_clay || block == Blocks.sand && meta == 1 || block == Blocks.dirt && meta == 1 || block == ModBlocks.COARSE_DIRT.get();
	}

	/* Danger */

	private boolean canStayRolledUp() {
		return !panicking && panicTicks == 0 && !isInWater() && !handleLavaMovement() && !getLeashed() && ridingEntity == null && riddenByEntity == null;
	}

	private boolean isScaredBy(EntityLivingBase entity) {
		if (entity == this || !entity.isEntityAlive()) {
			return false;
		}
		if (entity.getCreatureAttribute() == EnumCreatureAttribute.UNDEAD || entity == getAITarget()) {
			return true;
		}
		return entity instanceof EntityPlayer player && !SpectatorMode.isSpectator(player) && (player.isSprinting() || player.isRiding());
	}

	@SuppressWarnings("unchecked")
	private boolean isDangerNear() {
		for (EntityLivingBase entity : (List<EntityLivingBase>) worldObj.getEntitiesWithinAABB(EntityLivingBase.class, boundingBox.expand(SCARE_DISTANCE, SCARE_HEIGHT, SCARE_DISTANCE))) {
			if (isScaredBy(entity)) {
				return true;
			}
		}
		return false;
	}

	private void rollUp() {
		if (!isScared()) {
			getNavigator().clearPathEntity();
			resetInLove();
			playSound(getSound("roll"), getSoundVolume(), getSoundPitch());
			setState(State.ROLLING);
			VibrationManager.emit(VibrationEvent.ENTITY_ACTION, this);
		}
	}

	private void rollOut() {
		if (isScared()) {
			playSound(getSound("unroll_finish"), getSoundVolume(), getSoundPitch());
			VibrationManager.emit(VibrationEvent.ENTITY_ACTION, this);
			setState(State.IDLE);
		}
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		//It curls up before the sound
		curlsUp = source.getEntity() instanceof EntityLivingBase && canStayRolledUp();
		boolean isHurt = super.attackEntityFrom(source, isScared() ? Math.max(0, (amount - 1) / 2) : amount);
		curlsUp = false;
		if (isHurt) {
			reactTo(source);
		}
		return isHurt;
	}

	private void reactTo(DamageSource source) {
		if (worldObj.isRemote || getHealth() <= 0) {
			return;
		}
		if (source.getEntity() instanceof EntityLivingBase) {
			dangerTicks = DANGER_TICKS;
			if (canStayRolledUp()) {
				rollUp();
			}
		} else if (source.isFireDamage() || source == DamageSource.cactus || source == BlockPowderSnow.FREEZE) {
			panicTicks = DANGER_TICKS;
			rollOut();
		}
	}

	@Override
	protected void updateAITick() {
		super.updateAITick();
		if (panicTicks > 0) {
			panicTicks--;
		}
		if (dangerTicks > 0) {
			dangerTicks--;
		}
		if ((ticksExisted + getEntityId()) % DANGER_CHECK_INTERVAL == 0) {
			if (!canStayRolledUp()) {
				dangerTicks = 0;
			} else if (isDangerNear()) {
				dangerTicks = DANGER_TICKS;
			}
		}
		if (dangerTicks == 0) {
			rollOut();
		}
		if (--scuteTicks <= 0) {
			scuteTicks = pickScuteTicks();
			if (!isChild() && worldObj.getGameRules().getGameRuleBooleanValue("doMobLoot")) {
				dropItem(ModItems.ARMADILLO_SCUTE.get(), 1);
				playSound(getSound("scute_drop"), 1, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1);
				VibrationManager.emit(VibrationEvent.ENTITY_PLACE, this);
			}
		}
	}

	@Override
	public void onUpdate() {
		super.onUpdate();
		if (worldObj.isRemote) {
			updateAnimations();
		}
		if (isScared()) {
			rotationYawHead = renderYawOffset;
		}
		stateTicks++;
	}

	private void updateAnimations() {
		State state = getState();
		if (state != lastState) {
			lastState = state;
			stateTicks = 0;
			peekAnimation.stop();
			if (state == State.SCARED) {
				// Skips the animation, it only plays when it peeks
				peekAnimation.start(ticksExisted - State.PEEK_TICKS);
			}
		}
		rollUpAnimation.animateWhen(state == State.ROLLING, ticksExisted);
		rollOutAnimation.animateWhen(state == State.UNROLLING, ticksExisted);
		if (state == State.SCARED) {
			peekAnimation.startIfStopped(ticksExisted - State.PEEK_TICKS);
		}
	}

	@Override
	public void handleHealthUpdate(byte event) {
		if (event == PEEK_EVENT) {
			peekAnimation.start(ticksExisted);
			worldObj.playSound(posX, posY, posZ, getSound("peek"), 1, 1, false);
		} else {
			super.handleHealthUpdate(event);
		}
	}

	@Override
	protected void jump() {
		super.jump();
		// It is so slow that it would not get up the block otherwise
		if (getMoveHelper().getSpeed() > 0 && motionX * motionX + motionZ * motionZ < SLOW) {
			moveFlying(0, 1, 0.1F);
		}
	}

	/* Interactions */

	/**
	 * @return false if it has no scute to give
	 */
	public boolean brushOffScute(EntityPlayer player) {
		if (isChild()) {
			return false;
		}
		if (!worldObj.isRemote) {
			dropItem(ModItems.ARMADILLO_SCUTE.get(), 1);
			if (player != null) {
				OverworldAdvancement.BRUSH_ARMADILLO.award(player);
			}
			playSound(getSound("brush"), 1, 1);
			VibrationManager.emit(worldObj, VibrationEvent.ENTITY_INTERACT, posX, boundingBox.minY, posZ, player, null);
		}
		return true;
	}

	@Override
	public boolean interact(EntityPlayer player) {
		ItemStack stack = player.getHeldItem();
		if (stack != null && stack.getItem() == ModItems.BRUSH.get() && brushOffScute(player)) {
			if (!worldObj.isRemote) {
				stack.damageItem(BRUSH_DAMAGE, player);
				if (stack.stackSize <= 0) {
					player.destroyCurrentEquippedItem();
				}
			}
			return true;
		}
		if (isScared()) {
			return false;
		}
		boolean food = stack != null && isBreedingItem(stack);
		boolean used = super.interact(player);
		if (used && food && !worldObj.isRemote) {
			playSound(getSound("eat"), 1, getSoundPitch());
		}
		return used;
	}

	@Override
	public boolean isBreedingItem(ItemStack stack) {
		return stack != null && stack.getItem() == Items.spider_eye;
	}

	@Override
	public boolean canMateWith(EntityAnimal other) {
		return super.canMateWith(other) && !isScared() && !((EntityArmadillo) other).isScared();
	}

	@Override
	public EntityAgeable createChild(EntityAgeable parent) {
		return new EntityArmadillo(worldObj);
	}

	@Override
	protected Item getDropItem() {
		return null;
	}

	/* Sounds */

	private static String getSound(String name) {
		return Reference.MCAssetVer + ":entity.armadillo." + name;
	}

	@Override
	protected String getLivingSound() {
		return isScared() ? null : getSound("ambient");
	}

	@Override
	protected String getHurtSound() {
		return getSound(isScared() || curlsUp ? "hurt_reduced" : "hurt");
	}

	@Override
	protected String getDeathSound() {
		return getSound("death");
	}

	@Override
	protected void func_145780_a/*playStepSound*/(int x, int y, int z, Block block) {
		playSound(getSound("step"), 0.15F, 1);
	}

	private enum State {
		IDLE,
		ROLLING,
		SCARED,
		UNROLLING;

		private static final State[] VALUES = values();
		private static final int ROLL_TICKS = 10;
		private static final int PEEK_TICKS = 50;
		private static final int UNROLL_TICKS = 30;
	}

	/**
	 * Only runs from fire and such, everything else makes it roll up.
	 */
	private class PanicTask extends EntityAIBase {

		private PanicTask() {
			setMutexBits(1);
		}

		@Override
		public boolean shouldExecute() {
			return (panicTicks > 0 || isBurning()) && move();
		}

		private boolean move() {
			Vec3 target = RandomPlaces.onLand(EntityArmadillo.this, 5, 4);
			return target != null && getNavigator().tryMoveToXYZ(target.xCoord, target.yCoord, target.zCoord, 2);
		}

		@Override
		public void startExecuting() {
			panicking = true;
			dangerTicks = 0;
			rollOut();
		}

		@Override
		public boolean continueExecuting() {
			return !getNavigator().noPath();
		}

		@Override
		public void resetTask() {
			panicking = false;
		}
	}

	/**
	 * Stays a ball as long as there is danger, and has a look now and then.
	 */
	private class RollUpTask extends EntityAIBase {

		private static final int NEAR_DANGER_TICKS = DANGER_TICKS - DANGER_CHECK_INTERVAL;

		private int peekTicks;
		private boolean wasDangerNear;

		private RollUpTask() {
			setMutexBits(7);
		}

		@Override
		public boolean shouldExecute() {
			return dangerTicks > 0 && onGround && canStayRolledUp();
		}

		@Override
		public boolean continueExecuting() {
			return isScared() && dangerTicks > 0 && canStayRolledUp();
		}

		@Override
		public void startExecuting() {
			getNavigator().clearPathEntity();
			rollUp();
		}

		@Override
		public void resetTask() {
			if (!canStayRolledUp()) {
				rollOut();
			}
		}

		private int pickPeekTicks() {
			return State.PEEK_TICKS + 100 + rand.nextInt(301);
		}

		@Override
		public void updateTask() {
			if (peekTicks > 0) {
				peekTicks--;
			}
			State state = getState();
			if (state == State.ROLLING) {
				if (stateTicks > State.ROLL_TICKS) {
					setState(State.SCARED);
					if (onGround) {
						playSound(getSound("land"), 1, 1);
					}
				}
				return;
			}
			boolean isDangerNear = dangerTicks > NEAR_DANGER_TICKS;
			if (isDangerNear != wasDangerNear) {
				peekTicks = pickPeekTicks();
				wasDangerNear = isDangerNear;
			}
			if (state == State.SCARED) {
				if (peekTicks == 0 && onGround && isDangerNear) {
					worldObj.setEntityState(EntityArmadillo.this, PEEK_EVENT);
					peekTicks = pickPeekTicks();
				}
				if (dangerTicks < State.UNROLL_TICKS) {
					playSound(getSound("unroll_start"), 1, 1);
					setState(State.UNROLLING);
				}
			} else if (dangerTicks > State.UNROLL_TICKS) {
				setState(State.SCARED);
			}
		}
	}
}
