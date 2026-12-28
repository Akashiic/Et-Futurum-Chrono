package ganymedes01.etfuturum.entities;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.blocks.BlockHoney;
import ganymedes01.etfuturum.core.utils.helpers.BlockPos;
import ganymedes01.etfuturum.entities.ai.EntityAILongJump;
import ganymedes01.etfuturum.entities.ai.walking.RandomPlaces;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.potion.ModPotions;
import ganymedes01.etfuturum.spectator.SpectatorMode;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.init.Blocks;
import net.minecraft.potion.Potion;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.List;

/**
 * Jumps from place to place around its enemies and shoots wind at them. Projectiles bounce off it.
 */
public class EntityBreeze extends EntityMob implements IHeadTurnLimit {

	public enum Pose {
		STANDING, SLIDING, INHALING, LONG_JUMPING, SHOOTING;

		private static final Pose[] VALUES = values();
	}

	private static final int POSE = 16;

	private static final double RANGE = 24;
	private static final double INNER_RANGE = 4;
	private static final double INNER_RANGE_Y = 10;
	private static final double SHOOT_RANGE = 16;
	private static final double SIGHT_RANGE = 50;
	private static final int TARGET_MEMORY = 100;
	private static final int TARGET_INTERVAL = 10;

	private static final double SLIDE_SPEED = 0.6D;
	private static final int MIN_SLIDE_TIME = 20;
	private static final int MAX_SLIDE_TIME = 40;
	private static final int PATH_RETRY_TIME = 10;

	private static final int INHALE_TIME = 10;
	private static final int[] JUMP_ANGLES = {40, 55, 60, 75, 80};
	private static final double MAX_JUMP_VELOCITY = 1.4D;
	private static final int FREE_BLOCKS_ABOVE = 4;
	private static final int MAX_JUMP_TIME = 200;
	private static final int JUMP_COOLDOWN = 10;
	private static final int JUMP_COOLDOWN_HURT = 2;
	private static final int HURT_MEMORY = 100;

	private static final int SHOOT_DELAY = 15;
	private static final int SHOOT_RECOVER_TIME = 4;
	private static final int SHOOT_COOLDOWN = 10;
	private static final float CHARGE_SPEED = 0.7F;
	private static final int SHOOT_TIME_AFTER_JUMP = 100;
	private static final int SHOOT_TIME_AFTER_SLIDE = 60;

	private static final double PROJECTILE_RANGE = 5;
	private static final double DEFLECTION = -0.5D;
	/** What arrows do to their motion when they can't hurt somebody. */
	private static final double ARROW_BOUNCE = -0.1D;

	private static final int SLIDE_PARTICLES = 20;
	private static final int JUMP_PARTICLES = 3;
	private static final int JUMP_PARTICLES_TIME = 5;
	private static final int MAX_WHIRL_SOUND_DELAY = 80;

	// Only used by the client
	public final AnimationTimer idleAnimation = new AnimationTimer();
	public final AnimationTimer slideAnimation = new AnimationTimer();
	public final AnimationTimer slideBackAnimation = new AnimationTimer();
	public final AnimationTimer jumpAnimation = new AnimationTimer();
	public final AnimationTimer shootAnimation = new AnimationTimer();
	public final AnimationTimer inhaleAnimation = new AnimationTimer();
	private int jumpParticlesTime;
	private int whirlSoundDelay;

	private int poseTime;
	private int targetMemory;
	private int slideTime;
	private int restTime;
	private int slideDelay;
	private int jumpCooldown;
	private BlockPos jumpTarget;
	private boolean leavingWater;
	/** It wants to shoot as long as this is not over. */
	private int shootTime;
	private int shootCooldown;
	private int hurtMemory;

	public EntityBreeze(World world) {
		super(world);
		setSize(0.6F, 1.77F);
		experienceValue = 10;
		getNavigator().setCanSwim(true);
		tasks.addTask(0, new EntityAISwimming(this) {
			@Override
			public boolean shouldExecute() {
				return isSwimming() || handleLavaMovement();
			}
		});
	}

	@Override
	public float getMaxHeadTurn() {
		return 30;
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(30);
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.63D);
		getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(RANGE);
		getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(3);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(POSE, (byte) 0);
	}

	@Override
	public boolean isAIEnabled() {
		return true;
	}

	@Override
	public float getEyeHeight() {
		return 1.3452F;
	}

	@Override
	public float getBlockPathWeight(int x, int y, int z) {
		return 0;
	}

	/**
	 * It spawns at any brightness.
	 */
	@Override
	protected boolean isValidLightLevel() {
		return true;
	}

	public Pose getPose() {
		return Pose.VALUES[MathHelper.clamp_int(dataWatcher.getWatchableObjectByte(POSE), 0, Pose.VALUES.length - 1)];
	}

	private void setPose(Pose pose) {
		dataWatcher.updateObject(POSE, (byte) pose.ordinal());
		poseTime = 0;
		if (pose != Pose.SLIDING) {
			getNavigator().clearPathEntity();
		}
	}

	/* Behaviour */

	@Override
	protected void updateAITick() {
		super.updateAITick();
		poseTime++;
		slideDelay = Math.max(0, slideDelay - 1);
		jumpCooldown = Math.max(0, jumpCooldown - 1);
		shootTime = Math.max(0, shootTime - 1);
		shootCooldown = Math.max(0, shootCooldown - 1);
		hurtMemory = Math.max(0, hurtMemory - 1);
		updateTarget();
		switch (getPose()) {
			case STANDING -> updateStanding();
			case SLIDING -> updateSliding();
			case INHALING -> updateInhaling();
			case LONG_JUMPING -> updateJumping();
			case SHOOTING -> updateShooting();
		}
	}

	private boolean canTarget(EntityLivingBase entity) {
		return entity != null && entity.isEntityAlive() && entity.worldObj == worldObj && getDistanceSqToEntity(entity) < RANGE * RANGE
				&& (entity instanceof EntityIronGolem || entity instanceof EntityPlayer player && !player.capabilities.disableDamage && !SpectatorMode.isSpectator(player));
	}

	private void updateTarget() {
		EntityLivingBase target = getAttackTarget();
		if (target != null) {
			targetMemory = getEntitySenses().canSee(target) ? TARGET_MEMORY : targetMemory - 1;
			if (targetMemory > 0 && canTarget(target)) {
				return;
			}
			setAttackTarget(null);
		}
		if (canTarget(getAITarget())) {
			target = getAITarget();
		} else if ((ticksExisted + getEntityId()) % TARGET_INTERVAL == 0) {
			target = findTarget();
		} else {
			return;
		}
		if (target != null) {
			targetMemory = TARGET_MEMORY;
			setAttackTarget(target);
		}
	}

	@SuppressWarnings("unchecked")
	private EntityLivingBase findTarget() {
		EntityLivingBase nearest = null;
		for (EntityLivingBase entity : (List<EntityLivingBase>) worldObj.getEntitiesWithinAABB(EntityLivingBase.class, boundingBox.expand(RANGE, RANGE, RANGE))) {
			if (canTarget(entity) && (nearest == null || getDistanceSqToEntity(entity) < getDistanceSqToEntity(nearest)) && getEntitySenses().canSee(entity)) {
				nearest = entity;
			}
		}
		return nearest;
	}

	private void updateStanding() {
		EntityLivingBase target = getAttackTarget();
		if (target == null) {
			updateIdle();
			return;
		}
		getLookHelper().setLookPositionWithEntity(target, 45, 90);
		if (shootTime > 0) {
			if (getDistanceSqToEntity(target) >= SHOOT_RANGE * SHOOT_RANGE) {
				shootTime = 0;
			} else if (shootCooldown == 0) {
				setPose(Pose.SHOOTING);
				playSound(getSound("inhale"), 1, 1);
			}
		} else if (jumpCooldown == 0 && chooseJump(target)) {
			setPose(Pose.INHALING);
			playSound(getSound("charge"), 1, 1);
			lookAt(jumpTarget.getX() + 0.5D, jumpTarget.getY() + 0.5D, jumpTarget.getZ() + 0.5D);
		} else if (isRiding() || isInWater() || ModPotions.levitation != null && isPotionActive(ModPotions.levitation)) {
			shootTime = SHOOT_TIME_AFTER_SLIDE;
		} else if (jumpCooldown == 0 && slideDelay == 0 && onGround) {
			slideAround(target);
		}
	}

	private void updateIdle() {
		if (--restTime > 0 || !onGround || slideDelay > 0) {
			return;
		}
		Vec3 pos = rand.nextInt(3) == 0 ? null : RandomPlaces.onLand(this, 10, 7);
		if (pos != null) {
			slideTo(pos.xCoord, pos.yCoord, pos.zCoord);
		}
		//It rests from the start of the slide
		restTime = MathHelper.getRandomIntegerInRange(rand, 20, 100);
	}

	private void lookAt(double x, double y, double z) {
		double distanceX = x - posX;
		double distanceY = y - posY - getEyeHeight();
		double distanceZ = z - posZ;
		rotationYaw = renderYawOffset = rotationYawHead = (float) Math.toDegrees(Math.atan2(distanceZ, distanceX)) - 90;
		rotationPitch = (float) -Math.toDegrees(Math.atan2(distanceY, Math.sqrt(distanceX * distanceX + distanceZ * distanceZ)));
	}

	private boolean canSee(double x, double y, double z) {
		return getDistanceSq(x, y, z) <= SIGHT_RANGE * SIGHT_RANGE && rayTrace(posX, boundingBox.minY, posZ, x, y, z) == null;
	}

	private MovingObjectPosition rayTrace(double x, double y, double z, double endX, double endY, double endZ) {
		return worldObj.func_147447_a/*rayTraceBlocks*/(Vec3.createVectorHelper(x, y, z), Vec3.createVectorHelper(endX, endY, endZ), false, true, false);
	}

	private Vec3 getRandomPointBehind(EntityLivingBase target) {
		double yaw = Math.toRadians(target.getRotationYawHead() + 180 + rand.nextGaussian() * 45);
		double distance = INNER_RANGE + rand.nextFloat() * INNER_RANGE;
		return Vec3.createVectorHelper(target.posX - Math.sin(yaw) * distance, target.boundingBox.minY, target.posZ + Math.cos(yaw) * distance);
	}

	/* Slides */

	private void slideAround(EntityLivingBase target) {
		Vec3 pos = null;
		double distanceX = target.posX - MathHelper.floor_double(posX) - 0.5D;
		double distanceZ = target.posZ - MathHelper.floor_double(posZ) - 0.5D;
		if (distanceX * distanceX + distanceZ * distanceZ < INNER_RANGE * INNER_RANGE && Math.abs(target.boundingBox.minY - boundingBox.minY) < INNER_RANGE_Y) {
			pos = RandomPositionGenerator.findRandomTargetBlockAwayFrom(this, 5, 5, Vec3.createVectorHelper(target.posX, target.posY, target.posZ));
			if (pos != null && (!canSee(pos.xCoord, pos.yCoord, pos.zCoord) || target.getDistanceSq(pos.xCoord, pos.yCoord, pos.zCoord) <= target.getDistanceSqToEntity(this))) {
				pos = null;
			}
		}
		if (pos == null) {
			if (rand.nextBoolean()) {
				pos = getRandomPointBehind(target);
			} else {
				Vec3 way = Vec3.createVectorHelper(target.posX - posX, target.boundingBox.minY - boundingBox.minY, target.posZ - posZ);
				double part = 1 - (INNER_RANGE + rand.nextDouble() * INNER_RANGE) / Math.max(way.lengthVector(), 0.1D);
				pos = Vec3.createVectorHelper(posX + way.xCoord * part, boundingBox.minY + way.yCoord * part, posZ + way.zCoord * part);
			}
		}
		slideTo(pos.xCoord, pos.yCoord, pos.zCoord);
	}

	private void slideTo(double x, double y, double z) {
		if (!getNavigator().tryMoveToXYZ(x, y, z, SLIDE_SPEED)) {
			slideDelay = PATH_RETRY_TIME;
			return;
		}
		setPose(Pose.SLIDING);
		slideTime = MathHelper.getRandomIntegerInRange(rand, MIN_SLIDE_TIME, MAX_SLIDE_TIME);
		playSound(getSound("slide"), 1, 1);
	}

	private void updateSliding() {
		if (--slideTime <= 0 || getNavigator().noPath()) {
			setPose(Pose.STANDING);
			slideTime = 0;
			if (getAttackTarget() != null) {
				shootTime = SHOOT_TIME_AFTER_SLIDE;
			}
		}
	}

	/* Jumps */

	private boolean chooseJump(EntityLivingBase target) {
		if (!onGround && !isInWater() || getDistanceSqToEntity(target) <= INNER_RANGE * INNER_RANGE || handleLavaMovement() || !hasRoomToJump()) {
			return false;
		}
		jumpTarget = findSurface(getRandomPointBehind(target));
		if (jumpTarget == null) {
			return false;
		}
		int x = jumpTarget.getX();
		int y = jumpTarget.getY();
		int z = jumpTarget.getZ();
		return !isDangerous(x, y - 1, z) && !isDangerous(x, y - 2, z) && (canSee(x + 0.5D, y + 0.5D, z + 0.5D) || canSee(x + 0.5D, y + 4.5D, z + 0.5D));
	}

	/**
	 * It stands in water until that reaches its eyes.
	 */
	private boolean isSwimming() {
		return worldObj.getBlock(MathHelper.floor_double(posX), MathHelper.floor_double(boundingBox.minY + getEyeHeight()), MathHelper.floor_double(posZ)).getMaterial() == Material.water;
	}

	/**
	 * It can start in shallow water, but not while it swims.
	 */
	private boolean hasRoomToJump() {
		int x = MathHelper.floor_double(posX);
		int y = MathHelper.floor_double(boundingBox.minY);
		int z = MathHelper.floor_double(posZ);
		if (isSwimming() || worldObj.getBlock(x, y, z) instanceof BlockHoney) {
			return false;
		}
		for (int i = 1; i <= FREE_BLOCKS_ABOVE; i++) {
			if (!worldObj.isAirBlock(x, y + i, z) && worldObj.getBlock(x, y + i, z).getMaterial() != Material.water) {
				return false;
			}
		}
		return true;
	}

	private BlockPos findSurface(Vec3 pos) {
		MovingObjectPosition hit = rayTrace(pos.xCoord, pos.yCoord, pos.zCoord, pos.xCoord, pos.yCoord - 10, pos.zCoord);
		if (hit == null) {
			hit = rayTrace(pos.xCoord, pos.yCoord, pos.zCoord, pos.xCoord, pos.yCoord + 10, pos.zCoord);
		}
		return hit == null ? null : new BlockPos(MathHelper.floor_double(pos.xCoord), MathHelper.floor_double(hit.hitVec.yCoord) + 1, MathHelper.floor_double(pos.zCoord));
	}

	private boolean isDangerous(int x, int y, int z) {
		Block block = worldObj.getBlock(x, y, z);
		return block.getMaterial() == Material.lava || block.getMaterial() == Material.fire || block == Blocks.cactus;
	}

	private void updateInhaling() {
		if (poseTime < INHALE_TIME) {
			return;
		}
		Vec3 velocity = null;
		int first = rand.nextInt(JUMP_ANGLES.length);
		for (int i = 0; i < JUMP_ANGLES.length && velocity == null; i++) {
			velocity = EntityAILongJump.getVelocity(this, jumpTarget.getX() + 0.5D, jumpTarget.getY(), jumpTarget.getZ() + 0.5D, JUMP_ANGLES[(first + i) % JUMP_ANGLES.length], MAX_JUMP_VELOCITY, false);
		}
		if (velocity == null) {
			setPose(Pose.STANDING);
			return;
		}
		if (isPotionActive(Potion.jump)) {
			velocity.yCoord += velocity.normalize().yCoord * 0.1D * (getActivePotionEffect(Potion.jump).getAmplifier() + 1);
		}
		playSound(getSound("jump"), 1, 1);
		setPose(Pose.LONG_JUMPING);
		leavingWater = isInWater();
		onGround = false;
		isAirBorne = true;
		motionX = velocity.xCoord;
		motionY = velocity.yCoord;
		motionZ = velocity.zCoord;
	}

	private void updateJumping() {
		if (!isInWater()) {
			leavingWater = false;
		}
		boolean landed = poseTime > 1 && onGround || isInWater() && !leavingWater;
		if (!landed && poseTime < MAX_JUMP_TIME) {
			return;
		}
		setPose(Pose.STANDING);
		if (landed) {
			playSound(getSound("land"), 1, 1);
			jumpCooldown = hurtMemory > 0 ? JUMP_COOLDOWN_HURT : JUMP_COOLDOWN;
			shootTime = SHOOT_TIME_AFTER_JUMP;
		}
	}

	/**
	 * The air does not slow it down while it jumps.
	 */
	@Override
	public void moveEntityWithHeading(float strafe, float forward) {
		if (getPose() == Pose.LONG_JUMPING && !isInWater() && !worldObj.isRemote) {
			EntityAILongJump.move(this);
		} else {
			super.moveEntityWithHeading(strafe, forward);
		}
	}

	@Override
	protected void fall(float distance) {
		if (distance > 3) {
			playSound(getSound("land"), 1, 1);
		}
	}

	/* Shoots */

	private void updateShooting() {
		EntityLivingBase target = getAttackTarget();
		if (target == null || shootTime == 0 || poseTime > SHOOT_DELAY + SHOOT_RECOVER_TIME) {
			setPose(Pose.STANDING);
			shootCooldown = SHOOT_COOLDOWN;
			shootTime = 0;
			return;
		}
		lookAt(target.posX, target.boundingBox.minY, target.posZ);
		if (poseTime == SHOOT_DELAY) {
			double y = boundingBox.minY + height / 2 + 0.3D;
			EntityBreezeWindCharge charge = new EntityBreezeWindCharge(worldObj, this, posX, y, posZ);
			double targetY = target.boundingBox.minY + target.height * (target.isRiding() ? 0.8D : 0.3D);
			charge.setThrowableHeading(target.posX - posX, targetY - y, target.posZ - posZ, CHARGE_SPEED, 5 - worldObj.difficultySetting.getDifficultyId() * 4);
			worldObj.spawnEntityInWorld(charge);
			playSound(getSound("shoot"), 1.5F, 1);
		}
	}

	/* Defence */

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		if (source.getEntity() instanceof EntityBreeze) {
			return false;
		}
		Entity projectile = source.getSourceOfDamage();
		if (!worldObj.isRemote && source.isProjectile() && canDeflect(projectile)) {
			//It was too fast to turn it around in time
			if (projectile instanceof EntityArrow) {
				projectile.motionX *= DEFLECTION / ARROW_BOUNCE;
				projectile.motionY *= DEFLECTION / ARROW_BOUNCE;
				projectile.motionZ *= DEFLECTION / ARROW_BOUNCE;
				projectile.extinguish();
			}
			playSound(getSound("deflect"), 1, 1);
			return false;
		}
		boolean hurt = super.attackEntityFrom(source, amount);
		if (hurt) {
			hurtMemory = HURT_MEMORY;
		}
		return hurt;
	}

	private static boolean canDeflect(Entity entity) {
		if (entity instanceof EntityAbstractWindCharge || entity == null || entity.noClip || entity.isDead) {
			return false;
		}
		return entity instanceof EntityFireball || entity instanceof IProjectile && !(entity instanceof EntityArrow arrow && arrow.inGround);
	}

	/**
	 * Turns around what would hit it next.
	 */
	@SuppressWarnings("unchecked")
	private void deflectProjectiles() {
		AxisAlignedBB target = boundingBox.expand(0.3D, 0.3D, 0.3D);
		for (Entity entity : (List<Entity>) worldObj.getEntitiesWithinAABBExcludingEntity(this, boundingBox.expand(PROJECTILE_RANGE, PROJECTILE_RANGE, PROJECTILE_RANGE))) {
			if (!canDeflect(entity)) {
				continue;
			}
			Vec3 start = Vec3.createVectorHelper(entity.posX, entity.posY, entity.posZ);
			//Not if it flies away
			if (entity.motionX * (posX - entity.posX) + entity.motionY * (posY + height / 2 - entity.posY) + entity.motionZ * (posZ - entity.posZ) <= 0
					|| !target.isVecInside(start) && target.calculateIntercept(start, start.addVector(entity.motionX, entity.motionY, entity.motionZ)) == null) {
				continue;
			}
			entity.motionX *= DEFLECTION;
			entity.motionY *= DEFLECTION;
			entity.motionZ *= DEFLECTION;
			if (entity instanceof EntityFireball fireball) {
				fireball.accelerationX *= DEFLECTION;
				fireball.accelerationY *= DEFLECTION;
				fireball.accelerationZ *= DEFLECTION;
			}
			float turn = 170 + rand.nextFloat() * 20;
			entity.rotationYaw += turn;
			entity.prevRotationYaw += turn;
			entity.velocityChanged = true;
			entity.isAirBorne = true;
			playSound(getSound("deflect"), 1, 1);
		}
	}

	@Override
	public void onUpdate() {
		if (worldObj.isRemote) {
			updateAnimations();
			spawnParticles();
		} else if (isEntityAlive()) {
			deflectProjectiles();
		}
		super.onUpdate();
	}

	/* Sounds, particles and drops */

	private static String getSound(String name) {
		return Reference.MCAssetVer + ":entity.breeze." + name;
	}

	@Override
	protected String getLivingSound() {
		if (!onGround) {
			return getSound("idle_air");
		}
		return getAttackTarget() == null ? getSound("idle_ground") : null;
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
	protected void func_145780_a/*playStepSound*/(int x, int y, int z, Block block) {
	}

	@SideOnly(Side.CLIENT)
	private void updateAnimations() {
		Pose pose = getPose();
		idleAnimation.startIfStopped(ticksExisted);
		shootAnimation.animateWhen(pose == Pose.SHOOTING, ticksExisted);
		inhaleAnimation.animateWhen(pose == Pose.INHALING, ticksExisted);
		jumpAnimation.animateWhen(pose == Pose.LONG_JUMPING, ticksExisted);
		if (pose != Pose.SLIDING && slideAnimation.isStarted()) {
			slideBackAnimation.start(ticksExisted);
		}
		slideAnimation.animateWhen(pose == Pose.SLIDING, ticksExisted);
		if (--whirlSoundDelay <= 0) {
			whirlSoundDelay = 1 + rand.nextInt(MAX_WHIRL_SOUND_DELAY);
			worldObj.playSound(posX, posY, posZ, getSound("whirl"), 0.8F + 0.2F * rand.nextFloat(), 0.7F + 0.4F * rand.nextFloat(), false);
		}
	}

	@SideOnly(Side.CLIENT)
	private void spawnParticles() {
		if (getPose() == Pose.LONG_JUMPING) {
			if (++jumpParticlesTime <= JUMP_PARTICLES_TIME) {
				spawnBlockParticles(JUMP_PARTICLES, posX - prevPosX, posY - prevPosY + 0.1D, posZ - prevPosZ);
			}
			return;
		}
		jumpParticlesTime = 0;
		if (!isRiding()) {
			spawnBlockParticles(getPose() == Pose.SLIDING ? SLIDE_PARTICLES : 1, 0, 0, 0);
		}
	}

	@SideOnly(Side.CLIENT)
	private void spawnBlockParticles(int amount, double offsetX, double offsetY, double offsetZ) {
		int x = MathHelper.floor_double(posX);
		int y = MathHelper.floor_double(boundingBox.minY);
		int z = MathHelper.floor_double(posZ);
		if (worldObj.isAirBlock(x, y, z)) {
			y = MathHelper.floor_double(boundingBox.minY - 0.2D);
		}
		Block block = worldObj.getBlock(x, y, z);
		if (block.getMaterial() == Material.air) {
			return;
		}
		String particle = "blockcrack_" + Block.getIdFromBlock(block) + "_" + worldObj.getBlockMetadata(x, y, z);
		for (int i = 0; i < amount; i++) {
			worldObj.spawnParticle(particle, posX + offsetX, boundingBox.minY + offsetY, posZ + offsetZ, 0, 0, 0);
		}
	}

	@Override
	protected void dropFewItems(boolean hitByPlayer, int looting) {
		if (hitByPlayer) {
			dropItem(ModItems.BREEZE_ROD.get(), 1 + rand.nextInt(2) + Math.round(looting * (1 + rand.nextFloat())));
		}
	}
}
