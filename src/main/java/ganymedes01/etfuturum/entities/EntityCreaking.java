package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.core.utils.LineOfSight;
import ganymedes01.etfuturum.core.utils.helpers.BlockPos;
import ganymedes01.etfuturum.entities.ai.EntityAIIdleWalk;
import ganymedes01.etfuturum.entities.ai.EntityAIMeleeAttack;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.tileentities.TileEntityCreakingHeart;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

/**
 * Only moves while no player looks at it. The ones that belong to a creaking heart can't be hurt, they die when the heart breaks.
 */
public class EntityCreaking extends EntityMob {

	private static final int FLAGS = 16;
	private static final int FROZEN = 1;
	private static final int ACTIVE = 2;
	private static final int TEARING_DOWN = 4;

	private static final byte ATTACK_EVENT = 4;
	private static final byte INVULNERABLE_EVENT = 66;
	private static final int ATTACK_ANIMATION_TIME = 15;
	private static final int INVULNERABLE_ANIMATION_TIME = 8;
	private static final int TEAR_DOWN_TIME = 45;

	private static final double RANGE = 32;
	private static final double ACTIVATION_RANGE = 12;
	private static final double MIN_LOOK_PRECISION = 0.5D;
	private static final double IDLE_SPEED = 0.3D;
	private static final int TARGET_INTERVAL = 10;
	private static final int MAX_STUCK_CHECKS = 4;
	private static final float WALK_STRENGTH = 25;
	private static final float MAX_WALK_AMOUNT = 3;

	public final AnimationTimer attackAnimation = new AnimationTimer();
	public final AnimationTimer invulnerableAnimation = new AnimationTimer();
	public final AnimationTimer deathAnimation = new AnimationTimer();

	private BlockPos heart;
	private int attackAnimationTicks;
	private int invulnerableTicks;
	private int tearDownTicks;
	private int nextFlicker;
	private int stuckChecks;
	private boolean eyesFlickering;

	public EntityCreaking(World world) {
		super(world);
		setSize(0.9F, 2.7F);
		stepHeight = 1.0625F;
		experienceValue = 0;
		getNavigator().setCanSwim(true);
		getNavigator().setEnterDoors(true);
		tasks.addTask(0, new EntityAISwimming(this));
		tasks.addTask(1, new AttackTask());
		tasks.addTask(2, new EntityAIIdleWalk(this, IDLE_SPEED));
		tasks.addTask(3, new EntityAIWatchClosest(this, EntityPlayer.class, 8, 0.045F));
		tasks.addTask(3, new EntityAILookIdle(this));
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(1);
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.4D);
		getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(3);
		getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(RANGE);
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

	public boolean canMove() {
		return !getState(FROZEN);
	}

	public boolean isActive() {
		return getState(ACTIVE);
	}

	public boolean isTearingDown() {
		return getState(TEARING_DOWN);
	}

	public boolean hasGlowingEyes() {
		return isTearingDown() ? eyesFlickering : isActive();
	}

	/**
	 * Makes it belong to a heart.
	 */
	public void setHeart(BlockPos pos) {
		heart = pos;
		isImmuneToFire = true;
		setHomeArea(pos.getX(), pos.getY(), pos.getZ(), (int) RANGE);
	}

	private TileEntityCreakingHeart getHeart() {
		return heart != null && worldObj.getTileEntity(heart.getX(), heart.getY(), heart.getZ()) instanceof TileEntityCreakingHeart tile && tile.isProtector(this) ? tile : null;
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		if (heart != null) {
			nbt.setTag("Heart", BlockPos.writeToNBT(heart));
		}
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		if (nbt.hasKey("Heart")) {
			setHeart(BlockPos.readFromNBT(nbt.getCompoundTag("Heart")));
		}
	}

	@Override
	public boolean isAIEnabled() {
		return true;
	}

	@Override
	public float getEyeHeight() {
		return 2.3F;
	}

	/* Freezing */

	@Override
	public void onUpdate() {
		if (!worldObj.isRemote && heart != null && isEntityAlive() && getHeart() == null) {
			setHealth(0);
		}
		super.onUpdate();
		if (worldObj.isRemote) {
			attackAnimation.animateWhen(attackAnimationTicks > 0, ticksExisted);
			invulnerableAnimation.animateWhen(invulnerableTicks > 0, ticksExisted);
			deathAnimation.animateWhen(isTearingDown(), ticksExisted);
		}
	}

	@Override
	public void onLivingUpdate() {
		if (invulnerableTicks > 0) {
			invulnerableTicks--;
		}
		if (attackAnimationTicks > 0) {
			attackAnimationTicks--;
		}
		if (!worldObj.isRemote && isEntityAlive()) {
			boolean couldMove = canMove();
			boolean canMove = updateActivity();
			if (canMove != couldMove) {
				setState(FROZEN, !canMove);
				playSound(getSound(canMove ? "unfreeze" : "freeze"), 1, 1);
				VibrationManager.emit(VibrationEvent.ENTITY_ACTION, this);
				if (!canMove) {
					getNavigator().clearPathEntity();
					motionX = motionY = motionZ = 0;
				}
			}
			if (isActive() && ticksExisted % TARGET_INTERVAL == 0) {
				updateTarget();
			}
		}
		super.onLivingUpdate();
	}

	/**
	 * Wakes up if a player who is near looks at it, and goes back to sleep if there are no more players.
	 *
	 * @return If it can move
	 */
	private boolean updateActivity() {
		boolean hasPlayer = false;
		for (EntityPlayer player : worldObj.playerEntities) {
			double distance = player.getDistanceSqToEntity(this);
			if (distance > RANGE * RANGE || !canAttack(player)) {
				continue;
			}
			hasPlayer = true;
			if (isActive() && isWearingPumpkin(player) || !isWatchedBy(player)) {
				continue;
			}
			if (isActive()) {
				return false;
			}
			if (distance < ACTIVATION_RANGE * ACTIVATION_RANGE) {
				setState(ACTIVE, true);
				setAttackTarget(player);
				playSound(getSound("activate"), 1, 1);
				VibrationManager.emit(VibrationEvent.ENTITY_ACTION, this);
				return false;
			}
		}
		if (!hasPlayer && isActive()) {
			setState(ACTIVE, false);
			setAttackTarget(null);
			playSound(getSound("deactivate"), 1, 1);
			VibrationManager.emit(VibrationEvent.ENTITY_ACTION, this);
		}
		return true;
	}

	private void updateTarget() {
		EntityLivingBase target = getAttackTarget();
		if (target instanceof EntityPlayer player && isVisibleTarget(player)) {
			return;
		}
		EntityPlayer nearest = null;
		for (EntityPlayer player : worldObj.playerEntities) {
			if (isVisibleTarget(player) && (nearest == null || getDistanceSqToEntity(player) < getDistanceSqToEntity(nearest))) {
				nearest = player;
			}
		}
		setAttackTarget(nearest);
	}

	private boolean isVisibleTarget(EntityPlayer player) {
		return canAttack(player) && getDistanceSqToEntity(player) < RANGE * RANGE && canEntityBeSeen(player);
	}

	private boolean canAttack(EntityPlayer player) {
		return player.isEntityAlive() && !player.capabilities.disableDamage && worldObj.difficultySetting != EnumDifficulty.PEACEFUL && !isOnSameTeam(player);
	}

	private static boolean isWearingPumpkin(EntityPlayer player) {
		return player.getCurrentArmor(3) != null && player.getCurrentArmor(3).getItem() == Item.getItemFromBlock(Blocks.pumpkin);
	}

	private boolean isWatchedBy(EntityPlayer player) {
		double eyeY = posY + getEyeHeight();
		return isWatchedBy(player, eyeY) || isWatchedBy(player, posY + 0.5D) || isWatchedBy(player, (eyeY + posY) / 2);
	}

	private boolean isWatchedBy(EntityPlayer player, double y) {
		double playerEyeY = player.posY + player.getEyeHeight();
		Vec3 direction = Vec3.createVectorHelper(posX - player.posX, y - playerEyeY, posZ - player.posZ).normalize();
		return player.getLook(1).dotProduct(direction) > MIN_LOOK_PRECISION && LineOfSight.findObstacle(worldObj, Vec3.createVectorHelper(player.posX, playerEyeY, player.posZ),
				Vec3.createVectorHelper(posX, y, posZ)) == null;
	}

	@Override
	protected void updateAITasks() {
		if (canMove()) {
			super.updateAITasks();
			return;
		}
		entityAge++;
		despawnEntity();
		setAIMoveSpeed(0);
		moveStrafing = 0;
		isJumping = false;
	}

	@Override
	protected float func_110146_f/*updateBodyRotation*/(float yaw, float distance) {
		return canMove() ? super.func_110146_f(yaw, distance) : distance;
	}

	@Override
	public void moveEntityWithHeading(float strafe, float forward) {
		float amount = limbSwingAmount;
		float swing = limbSwing;
		super.moveEntityWithHeading(strafe, forward);
		double x = posX - prevPosX;
		double z = posZ - prevPosZ;
		limbSwingAmount = amount + (Math.min(MathHelper.sqrt_double(x * x + z * z) * WALK_STRENGTH, MAX_WALK_AMOUNT) - amount) * 0.4F;
		limbSwing = swing + limbSwingAmount;
	}

	@Override
	public boolean canBePushed() {
		return super.canBePushed() && canMove();
	}

	@Override
	public void addVelocity(double x, double y, double z) {
		if (canMove()) {
			super.addVelocity(x, y, z);
		}
	}

	@Override
	public void knockBack(Entity attacker, float strength, double x, double z) {
		if (canMove()) {
			super.knockBack(attacker, strength, x, z);
		}
	}

	@Override
	public void setInPortal() {
		if (heart == null) {
			super.setInPortal();
		}
	}

	/**
	 * Counts how often a player was inside of it in a row, the heart takes it away then.
	 */
	public boolean isPlayerStuckInside() {
		for (EntityPlayer player : worldObj.playerEntities) {
			if (boundingBox.isVecInside(Vec3.createVectorHelper(player.posX, player.posY + player.getEyeHeight(), player.posZ))) {
				return ++stuckChecks > MAX_STUCK_CHECKS;
			}
		}
		stuckChecks = 0;
		return false;
	}

	/* Damage */

	@Override
	public boolean attackEntityAsMob(Entity target) {
		worldObj.setEntityState(this, ATTACK_EVENT);
		playSound(getSound("attack"), getSoundVolume(), getSoundPitch());
		return super.attackEntityAsMob(target);
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		if (heart == null || source.canHarmInCreative()) {
			return super.attackEntityFrom(source, amount);
		}
		if (worldObj.isRemote || isEntityInvulnerable() || invulnerableTicks > 0 || !isEntityAlive()) {
			return false;
		}
		Entity direct = source.getSourceOfDamage();
		boolean byPlayer = source.getEntity() instanceof EntityPlayer;
		if (!(direct instanceof EntityLivingBase) && !(direct instanceof IProjectile) && !(direct instanceof EntityFireball) && !byPlayer) {
			return false;
		}
		invulnerableTicks = INVULNERABLE_ANIMATION_TIME;
		worldObj.setEntityState(this, INVULNERABLE_EVENT);
		VibrationManager.emit(VibrationEvent.ENTITY_ACTION, this);
		TileEntityCreakingHeart tile = getHeart();
		if (tile != null) {
			playSound(getHurtSound(), getSoundVolume(), getSoundPitch());
			if (byPlayer) {
				tile.onCreakingHurt(this);
			}
		}
		return true;
	}

	@Override
	public void handleHealthUpdate(byte event) {
		if (event == ATTACK_EVENT) {
			attackAnimationTicks = ATTACK_ANIMATION_TIME;
		} else if (event == INVULNERABLE_EVENT) {
			invulnerableTicks = INVULNERABLE_ANIMATION_TIME;
		} else {
			super.handleHealthUpdate(event);
		}
	}

	/**
	 * It twitches for a while before it falls apart.
	 */
	public void dieWithHeart(DamageSource source) {
		setState(TEARING_DOWN, true);
		onDeath(source);
		playSound(getSound("twitch"), 1, 1);
		setHealth(0);
	}

	@Override
	protected void onDeathUpdate() {
		if (!isTearingDown()) {
			super.onDeathUpdate();
			return;
		}
		// Not deathTime, it would make it red and fall over
		tearDownTicks++;
		if (worldObj.isRemote) {
			if (tearDownTicks > nextFlicker) {
				int min = eyesFlickering ? 2 : tearDownTicks / 4;
				int max = eyesFlickering ? 8 : tearDownTicks / 2;
				nextFlicker = tearDownTicks + MathHelper.getRandomIntegerInRange(rand, min, max);
				eyesFlickering = !eyesFlickering;
			}
		} else if (tearDownTicks > TEAR_DOWN_TIME) {
			tearDown();
		}
	}

	/**
	 * Removes it and leaves only some wood particles.
	 */
	public void tearDown() {
		if (worldObj instanceof WorldServer world) {
			spawnCrumbs(world, ModBlocks.PALE_OAK_LOG.isEnabled() ? ModBlocks.PALE_OAK_LOG.get() : Blocks.log, 0, 100);
			if (ModBlocks.CREAKING_HEART.isEnabled()) {
				spawnCrumbs(world, ModBlocks.CREAKING_HEART.get(), 2, 10);
			}
		}
		playSound(getDeathSound(), 1, 1);
		setDead();
	}

	private void spawnCrumbs(WorldServer world, Block block, int meta, int count) {
		world.func_147487_a/*spawnParticle*/("blockcrack_" + Block.getIdFromBlock(block) + "_" + meta, posX, posY + height / 2, posZ, count, width * 0.3D, height * 0.3D, width * 0.3D, 0);
	}

	@Override
	protected Item getDropItem() {
		return null;
	}

	/* Sounds */

	private static String getSound(String name) {
		return Reference.MCAssetVer + ":entity.creaking." + name;
	}

	@Override
	protected String getLivingSound() {
		return isActive() ? null : getSound("ambient");
	}

	@Override
	protected String getHurtSound() {
		return heart == null ? super.getHurtSound() : getSound("sway");
	}

	@Override
	protected String getDeathSound() {
		return getSound("death");
	}

	@Override
	protected void func_145780_a/*playStepSound*/(int x, int y, int z, Block block) {
		playSound(getSound("step"), 0.15F, 1);
	}

	private class AttackTask extends EntityAIBase {

		private static final int ATTACK_INTERVAL = 40;
		private static final int PATH_INTERVAL = 5;

		private int attackDelay;
		private int pathDelay;

		private AttackTask() {
			setMutexBits(3);
		}

		@Override
		public boolean shouldExecute() {
			return getAttackTarget() != null && getAttackTarget().isEntityAlive();
		}

		@Override
		public void startExecuting() {
			pathDelay = 0;
		}

		@Override
		public void updateTask() {
			EntityLivingBase target = getAttackTarget();
			getLookHelper().setLookPositionWithEntity(target, 45, 90);
			if (EntityAIMeleeAttack.isInReach(EntityCreaking.this, target)) {
				getNavigator().clearPathEntity();
				if (ticksExisted >= attackDelay && canEntityBeSeen(target)) {
					attackDelay = ticksExisted + ATTACK_INTERVAL;
					attackEntityAsMob(target);
				}
			} else if (isTooFarFromHeart(target)) {
				getNavigator().clearPathEntity();
			} else if (--pathDelay <= 0) {
				pathDelay = PATH_INTERVAL;
				getNavigator().tryMoveToEntityLiving(target, 1);
			}
		}

		private boolean isTooFarFromHeart(EntityLivingBase target) {
			if (heart == null || isWithinHomeDistanceCurrentPosition()) {
				return false;
			}
			return target.getDistanceSq(heart.getX(), heart.getY(), heart.getZ()) > getDistanceSq(heart.getX(), heart.getY(), heart.getZ());
		}

		@Override
		public void resetTask() {
			getNavigator().clearPathEntity();
		}
	}
}
