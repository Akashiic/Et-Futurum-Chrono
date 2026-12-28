package ganymedes01.etfuturum.entities;

import cpw.mods.fml.common.network.NetworkRegistry;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.combat.ExtraKnockback;
import ganymedes01.etfuturum.combat.ModernArmor;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.core.utils.helpers.BlockPos;
import ganymedes01.etfuturum.entities.ai.WalkLimit;
import ganymedes01.etfuturum.entities.ai.walking.RandomPlaces;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.network.SonicBoomMessage;
import ganymedes01.etfuturum.potion.ModPotions;
import ganymedes01.etfuturum.spectator.SpectatorMode;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationEventHandler;
import ganymedes01.etfuturum.vibration.VibrationListener;
import ganymedes01.etfuturum.vibration.VibrationManager;
import ganymedes01.etfuturum.vibration.VibrationReceiver;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.common.util.FakePlayer;

import java.util.List;

/**
 * Can't see. It finds its victims by the vibrations they make, by their smell and by touching them, and gets angrier with each of those.
 * If nothing disturbs it for a minute, it digs itself back into the ground.
 */
public class EntityWarden extends EntityMob implements VibrationListener {

	public enum Pose {
		STANDING(0), EMERGING(134), DIGGING(100), ROARING(84), SNIFFING(84);

		private static final Pose[] VALUES = values();

		private final int duration;

		Pose(int duration) {
			this.duration = duration;
		}
	}

	private static final int ANGER = 16;
	private static final int POSE = 17;

	private static final byte ATTACK_EVENT = 4;
	private static final byte TENDRIL_EVENT = 61;
	private static final byte SONIC_BOOM_EVENT = 62;

	private static final double RANGE = 24;
	private static final double IDLE_SPEED = 0.5D;
	private static final double INVESTIGATE_SPEED = 0.7D;
	private static final double FIGHT_SPEED = 1.2D;

	private static final int CALM_TIME = 1200;
	private static final int VIBRATION_COOLDOWN = 40;
	private static final int DISTURBANCE_TIME = 100;
	private static final int PROJECTILE_TIME = 100;
	private static final double PROJECTILE_RANGE = 30;
	private static final int TOUCH_COOLDOWN = 20;
	private static final int SMELL_INTERVAL = 20;
	private static final int PATH_INTERVAL = 6;

	private static final int DEFAULT_ANGER = 35;
	private static final int PROJECTILE_ANGER = 10;
	private static final int ROAR_ANGER = 20;
	private static final int HURT_ANGER = WardenAnger.ANGRY + 20;
	private static final double AMBUSH_RANGE = 5;

	private static final int ROAR_SOUND_TIME = 25;
	private static final int MELEE_COOLDOWN = 18;
	private static final double MELEE_REACH = 0.83D;
	private static final float KNOCKBACK = 1.5F;

	private static final int SONIC_BOOM_TIME = 60;
	private static final int SONIC_BOOM_DELAY = 34;
	private static final int SONIC_BOOM_COOLDOWN = 40;
	private static final int FIRST_SONIC_BOOM_COOLDOWN = 200;
	private static final double SONIC_BOOM_RANGE = 15;
	private static final double SONIC_BOOM_RANGE_Y = 20;
	private static final float SONIC_BOOM_DAMAGE = 10;
	private static final double CHEST_HEIGHT = 1.6D;
	private static final double PARTICLE_RANGE = 64;

	private static final int DARKNESS_INTERVAL = 120;
	private static final double DARKNESS_RANGE = 20;
	private static final int DARKNESS_TIME = 260;
	private static final int DARKNESS_REFRESH_TIME = 200;

	private static final int DIG_PARTICLES_TIME = 90;
	private static final int DIG_PARTICLES = 30;
	private static final float STEP_DISTANCE = 0.55F;
	private static final int GLOW_TIME = 10;

	// Only used by the client
	public final AnimationTimer emergeAnimation = new AnimationTimer();
	public final AnimationTimer digAnimation = new AnimationTimer();
	public final AnimationTimer roarAnimation = new AnimationTimer();
	public final AnimationTimer sniffAnimation = new AnimationTimer();
	public final AnimationTimer attackAnimation = new AnimationTimer();
	public final AnimationTimer sonicBoomAnimation = new AnimationTimer();
	private Pose shownPose = Pose.STANDING;
	private int tendrilTime, prevTendrilTime;
	private int heartTime, prevHeartTime;

	private final WardenAnger anger = new WardenAnger(this::canTarget);
	private final VibrationReceiver receiver = new VibrationReceiver(this);
	private boolean registered;

	private int poseTime;
	private int calmTime = CALM_TIME;
	private int vibrationCooldown;
	private int projectileTime;
	private int touchCooldown;
	private int sniffCooldown;
	private int attackCooldown;
	private int sonicBoomCooldown;
	private int sonicBoomTime;
	private int idleTime;
	private final WalkLimit walkLimit = new WalkLimit();
	private int pathDelay;
	private EntityLivingBase roarTarget;
	private BlockPos disturbance;
	private int disturbanceTime;
	private float stepDistance;

	public EntityWarden(World world) {
		super(world);
		setSize(0.9F, 2.9F);
		isImmuneToFire = true;
		experienceValue = 5;
		getNavigator().setCanSwim(true);
		tasks.addTask(0, new EntityAISwimming(this));
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(500);
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.3D);
		getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(1);
		getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(30);
		getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(RANGE);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(ANGER, 0);
		dataWatcher.addObject(POSE, (byte) 0);
	}

	@Override
	public boolean isAIEnabled() {
		return true;
	}

	@Override
	public float getEyeHeight() {
		return 2.465F;
	}

	@Override
	public float getBlockPathWeight(int x, int y, int z) {
		return 0;
	}

	@Override
	protected boolean canDespawn() {
		return false;
	}

	@Override
	public void mountEntity(Entity vehicle) {
		if (vehicle == null) {
			super.mountEntity(null);
		}
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setTag("Anger", anger.write());
		nbt.setInteger("DigCooldown", calmTime);
		if (getPose() == Pose.EMERGING) {
			nbt.setInteger("EmergeTime", poseTime);
		}
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		anger.read(nbt.getTagList("Anger", Constants.NBT.TAG_COMPOUND));
		if (nbt.hasKey("DigCooldown", Constants.NBT.TAG_ANY_NUMERIC)) {
			calmTime = nbt.getInteger("DigCooldown");
		}
		if (nbt.getInteger("EmergeTime") > 0) {
			setPose(Pose.EMERGING);
			poseTime = nbt.getInteger("EmergeTime");
		}
	}

	/* Poses */

	public Pose getPose() {
		return Pose.VALUES[MathHelper.clamp_int(dataWatcher.getWatchableObjectByte(POSE), 0, Pose.VALUES.length - 1)];
	}

	private void setPose(Pose pose) {
		dataWatcher.updateObject(POSE, (byte) pose.ordinal());
		poseTime = pose.duration;
		updateSize();
		if (pose != Pose.STANDING) {
			getNavigator().clearPathEntity();
		}
	}

	private boolean isInGround() {
		Pose pose = getPose();
		return pose == Pose.EMERGING || pose == Pose.DIGGING;
	}

	private void updateSize() {
		setSize(0.9F, isInGround() ? 1 : 2.9F);
	}

	/**
	 * Lets it come out of the ground, call it before it is spawned.
	 */
	public void emerge() {
		setPose(Pose.EMERGING);
	}

	/* Anger */

	/**
	 * @return How angry it is at its target, or at the one it suspects the most if it has none
	 */
	public int getAnger() {
		return dataWatcher.getWatchableObjectInt(ANGER);
	}

	private int getActiveAnger() {
		EntityLivingBase target = getAttackTarget();
		return target == null ? anger.getHighest() : anger.get(target);
	}

	private void updateAnger() {
		dataWatcher.updateObject(ANGER, getActiveAnger());
	}

	private EntityLivingBase getAngryAt() {
		if (getActiveAnger() < WardenAnger.ANGRY) {
			return null;
		}
		return anger.getMainSuspect();
	}

	public int getAngerAt(EntityLivingBase entity) {
		return anger.get(entity);
	}

	public boolean canTarget(Entity entity) {
		if (!(entity instanceof EntityLivingBase living) || entity.worldObj != worldObj || !living.isEntityAlive() || living.isEntityInvulnerable()
				|| entity instanceof EntityWarden || entity instanceof EntityArmourStand || entity instanceof FakePlayer || isOnSameTeam(living)) {
			return false;
		}
		return !(entity instanceof EntityPlayer player) || !player.capabilities.disableDamage && !SpectatorMode.isSpectator(player);
	}

	public void increaseAnger(Entity entity, int amount, boolean makeSound) {
		if (!canTarget(entity)) {
			return;
		}
		resetCalmTime();
		int newAnger = anger.increase((EntityLivingBase) entity, amount);
		//It prefers players
		if (entity instanceof EntityPlayer && getAttackTarget() != null && !(getAttackTarget() instanceof EntityPlayer) && newAnger >= WardenAnger.ANGRY) {
			setAttackTarget(null);
		}
		if (makeSound && getPose() != Pose.ROARING) {
			playSound(getSound(getActiveAnger() >= WardenAnger.AGITATED ? "listening_angry" : "listening"), 10, getSoundPitch());
		}
	}

	private void resetCalmTime() {
		if (calmTime > 0) {
			calmTime = CALM_TIME;
		}
	}

	private void investigate(BlockPos pos) {
		if (getAttackTarget() == null && getAngryAt() == null) {
			resetCalmTime();
			sniffCooldown = Math.max(sniffCooldown, DISTURBANCE_TIME);
			disturbance = pos;
			disturbanceTime = DISTURBANCE_TIME;
			pathDelay = 0;
		}
	}

	@Override
	protected void collideWithEntity(Entity entity) {
		if (!worldObj.isRemote && touchCooldown == 0 && !isInGround() && isEntityAlive()) {
			touchCooldown = TOUCH_COOLDOWN;
			increaseAnger(entity, DEFAULT_ANGER, true);
			investigate(new BlockPos(entity));
		}
		super.collideWithEntity(entity);
	}

	@Override
	public boolean canBePushed() {
		return !isInGround() && super.canBePushed();
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		if (isInGround() && !source.canHarmInCreative()) {
			return false;
		}
		boolean hurt = super.attackEntityFrom(source, amount);
		if (!worldObj.isRemote && !isInGround() && isEntityAlive()) {
			Entity attacker = source.getEntity();
			increaseAnger(attacker, HURT_ANGER, false);
			if (getAttackTarget() == null && canTarget(attacker) && (source.getSourceOfDamage() == attacker || getDistanceSqToEntity(attacker) < AMBUSH_RANGE * AMBUSH_RANGE)) {
				startFight((EntityLivingBase) attacker);
			}
		}
		return hurt;
	}

	/* Vibrations */

	@Override
	public double getListenerX() {
		return posX;
	}

	@Override
	public double getListenerY() {
		return posY + getEyeHeight();
	}

	@Override
	public double getListenerZ() {
		return posZ;
	}

	@Override
	public int getListenerRadius() {
		return 16;
	}

	@Override
	public boolean isListening() {
		return !isDead && worldObj.getEntityByID(getEntityId()) == this;
	}

	@Override
	public boolean canReceiveVibration(VibrationEvent event, int x, int y, int z, Entity source) {
		return event != VibrationEvent.FLAP && isEntityAlive() && vibrationCooldown == 0 && !isInGround() && (!(source instanceof EntityLivingBase) || canTarget(source));
	}

	@Override
	public void scheduleVibration(VibrationEvent event, double x, double y, double z, Entity source) {
		receiver.schedule(worldObj, event, x, y, z, source);
	}

	@Override
	public void onVibrationArrived(VibrationEvent event, int x, int y, int z, Entity source) {
		if (!isEntityAlive() || isInGround()) {
			return;
		}
		vibrationCooldown = VIBRATION_COOLDOWN;
		worldObj.setEntityState(this, TENDRIL_EVENT);
		playSound(getSound("tendril_clicks"), 5, getSoundPitch());
		BlockPos suspiciousPos = new BlockPos(x, y, z);
		Entity shooter = VibrationEventHandler.getShooter(source);
		if (shooter != null) {
			//The first projectile distracts it, a second one tells it who shoots
			if (getDistanceSqToEntity(shooter) < PROJECTILE_RANGE * PROJECTILE_RANGE) {
				if (projectileTime > 0 && canTarget(shooter)) {
					suspiciousPos = new BlockPos(shooter);
				}
				increaseAnger(shooter, projectileTime > 0 ? DEFAULT_ANGER : PROJECTILE_ANGER, true);
			}
			projectileTime = PROJECTILE_TIME;
		} else {
			increaseAnger(source, DEFAULT_ANGER, true);
		}
		if (getActiveAnger() < WardenAnger.ANGRY) {
			EntityLivingBase suspect = anger.getMainSuspect();
			if (shooter != null || suspect == null || suspect == source) {
				investigate(suspiciousPos);
			}
		}
	}

	/* Behaviour */

	@Override
	public void onUpdate() {
		super.onUpdate();
		if (worldObj.isRemote) {
			updateAnimations();
		}
	}

	@Override
	protected void updateAITick() {
		super.updateAITick();
		if (!registered) {
			registered = true;
			VibrationManager.addListener(worldObj, this);
		}
		if (vibrationCooldown > 0) {
			vibrationCooldown--;
		}
		if (projectileTime > 0) {
			projectileTime--;
		}
		if (touchCooldown > 0) {
			touchCooldown--;
		}
		if (sniffCooldown > 0) {
			sniffCooldown--;
		}
		if (attackCooldown > 0) {
			attackCooldown--;
		}
		if (sonicBoomCooldown > 0) {
			sonicBoomCooldown--;
		}
		if (disturbanceTime > 0 && --disturbanceTime == 0) {
			disturbance = null;
		}
		receiver.update(worldObj);

		if ((ticksExisted + getEntityId()) % DARKNESS_INTERVAL == 0) {
			spreadDarkness(worldObj, posX, posY, posZ, DARKNESS_RANGE, this);
		}
		if (ticksExisted % 20 == 0) {
			anger.update(worldObj);
			updateAnger();
		}

		if (isNoDespawnRequired()) {
			resetCalmTime();
		}
		switch (getPose()) {
			case EMERGING -> {
				if (poseTime == Pose.EMERGING.duration) {
					playSound(getSound("emerge"), 5, 1);
				}
				if (--poseTime <= 0) {
					setPose(Pose.STANDING);
				}
			}
			case DIGGING -> {
				if (--poseTime <= 0) {
					setDead();
				}
			}
			case ROARING -> updateRoar();
			default -> {
				if (calmTime > 0) {
					calmTime--;
				}
				if (getAttackTarget() != null) {
					fight();
				} else if (!lookForTarget()) {
					if (calmTime == 0) {
						dig();
					} else if (getPose() == Pose.SNIFFING) {
						if (--poseTime <= 0) {
							finishSniffing();
						}
					} else if (disturbance != null) {
						goToDisturbance();
					} else {
						idle();
					}
				}
			}
		}
	}

	@Override
	protected void updateAITasks() {
		if (isInGround()) {
			setAIMoveSpeed(0);
		}
		super.updateAITasks();
	}

	private void dig() {
		if (onGround) {
			setPose(Pose.DIGGING);
			playSound(getSound("dig"), 5, 1);
		} else if (isInWater() || handleLavaMovement()) {
			playSound(getSound("agitated"), 5, 1);
			setDead();
		}
	}

	/**
	 * @return If it is angry at anyone, it roars before it attacks
	 */
	private boolean lookForTarget() {
		EntityLivingBase target = getAngryAt();
		if (target == null) {
			return false;
		}
		roarTarget = target;
		setPose(Pose.ROARING);
		increaseAnger(target, ROAR_ANGER, false);
		updateAnger();
		return true;
	}

	private void updateRoar() {
		if (roarTarget != null) {
			getLookHelper().setLookPositionWithEntity(roarTarget, 45, 90);
		}
		if (poseTime == Pose.ROARING.duration - ROAR_SOUND_TIME) {
			playSound(getSound("roar"), 3, 1);
		}
		if (--poseTime <= 0) {
			setPose(Pose.STANDING);
			EntityLivingBase target = roarTarget;
			roarTarget = null;
			//Someone may have hit it while it was roaring
			if (getAttackTarget() == null && target != null) {
				startFight(target);
			}
		}
	}

	private void startFight(EntityLivingBase target) {
		if (getPose() == Pose.SNIFFING) {
			setPose(Pose.STANDING);
		}
		roarTarget = null;
		disturbance = null;
		setAttackTarget(target);
		sonicBoomCooldown = FIRST_SONIC_BOOM_COOLDOWN;
		sonicBoomTime = 0;
		pathDelay = 0;
		updateAnger();
	}

	private void fight() {
		EntityLivingBase target = getAttackTarget();
		resetCalmTime();
		if (!canTarget(target)) {
			anger.clear(target);
			stopFight();
			return;
		}
		if (anger.get(target) < WardenAnger.ANGRY) {
			stopFight();
			return;
		}
		getLookHelper().setLookPositionWithEntity(target, 45, 90);
		boolean isInReach = boundingBox.expand(MELEE_REACH, 0, MELEE_REACH).intersectsWith(target.boundingBox) && canEntityBeSeen(target);
		if (isInReach) {
			getNavigator().clearPathEntity();
		} else if (--pathDelay <= 0) {
			pathDelay = PATH_INTERVAL;
			getNavigator().tryMoveToEntityLiving(target, FIGHT_SPEED);
		}
		if (sonicBoomTime > 0) {
			sonicBoomTime--;
			if (sonicBoomTime == SONIC_BOOM_TIME - SONIC_BOOM_DELAY && isInSonicBoomRange(target)) {
				shootSonicBoom(target);
			}
			if (sonicBoomTime == 0) {
				sonicBoomCooldown = SONIC_BOOM_COOLDOWN;
			}
		} else if (sonicBoomCooldown == 0 && isInSonicBoomRange(target)) {
			sonicBoomTime = attackCooldown = SONIC_BOOM_TIME;
			worldObj.setEntityState(this, SONIC_BOOM_EVENT);
			playSound(getSound("sonic_charge"), 3, 1);
		} else if (isInReach && attackCooldown == 0) {
			attackCooldown = MELEE_COOLDOWN;
			attackEntityAsMob(target);
		}
	}

	private void stopFight() {
		setAttackTarget(null);
		sonicBoomTime = 0;
		getNavigator().clearPathEntity();
		updateAnger();
	}

	private boolean isInSonicBoomRange(Entity target) {
		double x = target.posX - posX;
		double z = target.posZ - posZ;
		return x * x + z * z < SONIC_BOOM_RANGE * SONIC_BOOM_RANGE && Math.abs(target.boundingBox.minY - posY) < SONIC_BOOM_RANGE_Y;
	}

	/**
	 * Goes through walls and armour.
	 */
	private void shootSonicBoom(EntityLivingBase target) {
		Vec3 start = Vec3.createVectorHelper(posX, posY + CHEST_HEIGHT, posZ);
		Vec3 end = Vec3.createVectorHelper(target.posX, target.boundingBox.minY + target.getEyeHeight(), target.posZ);
		Vec3 direction = start.subtract(end).normalize();
		EtFuturum.networkWrapper.sendToAllAround(new SonicBoomMessage(start, end), new NetworkRegistry.TargetPoint(dimension, posX, posY, posZ, PARTICLE_RANGE));
		playSound(getSound("sonic_boom"), 3, 1);
		DamageSource source = new EntityDamageSource(ModernArmor.SONIC_BOOM, this).setDamageBypassesArmor().setDifficultyScaled();
		float damage = SONIC_BOOM_DAMAGE;
		if (!ConfigFunctions.enableModernArmor) {
			//Only absolute damage ignores the enchantments then, but it also ignores the effect of resistance, unlike this
			source.setDamageIsAbsolute();
			if (target.isPotionActive(Potion.resistance)) {
				damage *= Math.max(0, 1 - 0.2F * (target.getActivePotionEffect(Potion.resistance).getAmplifier() + 1));
			}
		}
		if (target.attackEntityFrom(source, damage)) {
			double strength = 1 - target.getEntityAttribute(SharedMonsterAttributes.knockbackResistance).getAttributeValue();
			target.addVelocity(direction.xCoord * 2.5D * strength, direction.yCoord * 0.5D * strength, direction.zCoord * 2.5D * strength);
			target.velocityChanged = true;
		}
	}

	@Override
	public boolean attackEntityAsMob(Entity target) {
		worldObj.setEntityState(this, ATTACK_EVENT);
		playSound(getSound("attack_impact"), 10, getSoundPitch());
		sonicBoomCooldown = SONIC_BOOM_COOLDOWN;
		if (!super.attackEntityAsMob(target)) {
			return false;
		}
		ExtraKnockback.push(this, target, KNOCKBACK * 0.5F);
		return true;
	}

	private void goToDisturbance() {
		getLookHelper().setLookPosition(disturbance.getX() + 0.5D, disturbance.getY() + 0.5D, disturbance.getZ() + 0.5D, 45, 90);
		if (--pathDelay <= 0) {
			pathDelay = SMELL_INTERVAL;
			if (getDistanceSq(disturbance.getX() + 0.5D, disturbance.getY(), disturbance.getZ() + 0.5D) > 4) {
				getNavigator().tryMoveToXYZ(disturbance.getX() + 0.5D, disturbance.getY(), disturbance.getZ() + 0.5D, INVESTIGATE_SPEED);
			}
		}
	}

	private void idle() {
		if (sniffCooldown == 0) {
			if (findNearest() != null) {
				sniffCooldown = 100 + rand.nextInt(101);
				setPose(Pose.SNIFFING);
				playSound(getSound("sniff"), 5, 1);
				return;
			}
			sniffCooldown = SMELL_INTERVAL;
		}
		if (idleTime > 0) {
			idleTime--;
		} else if (!walkLimit.isWalking(this)) {
			walkLimit.stop(this);
			Vec3 target = rand.nextInt(3) == 0 ? null : RandomPlaces.onLand(this, 10, 7);
			if (target == null) {
				idleTime = 30 + rand.nextInt(31);
			} else {
				getNavigator().tryMoveToXYZ(target.xCoord, target.yCoord, target.zCoord, IDLE_SPEED);
				walkLimit.start(this);
			}
		}
	}

	private void finishSniffing() {
		setPose(Pose.STANDING);
		EntityLivingBase nearest = findNearest();
		if (nearest != null) {
			double x = nearest.posX - posX;
			double z = nearest.posZ - posZ;
			if (x * x + z * z < 6 * 6 && Math.abs(nearest.boundingBox.minY - posY) < 20) {
				increaseAnger(nearest, DEFAULT_ANGER, true);
			}
			if (disturbance == null) {
				investigate(new BlockPos(nearest));
			}
		}
	}

	/**
	 * @return Whom it smells, players before mobs
	 */
	@SuppressWarnings("unchecked")
	private EntityLivingBase findNearest() {
		EntityLivingBase nearest = null;
		for (EntityLivingBase entity : (List<EntityLivingBase>) worldObj.getEntitiesWithinAABB(EntityLivingBase.class, boundingBox.expand(RANGE, RANGE, RANGE))) {
			if (entity == this || !canTarget(entity)) {
				continue;
			}
			boolean isPlayer = entity instanceof EntityPlayer;
			boolean isNearestPlayer = nearest instanceof EntityPlayer;
			if (nearest == null || isPlayer && !isNearestPlayer || isPlayer == isNearestPlayer && getDistanceSqToEntity(entity) < getDistanceSqToEntity(nearest)) {
				nearest = entity;
			}
		}
		return nearest;
	}

	/**
	 * @param source The warden, or null. It spares those who are in its team.
	 */
	public static void spreadDarkness(World world, double x, double y, double z, double range, EntityLivingBase source) {
		if (ModPotions.darkness == null) {
			return;
		}
		for (Object object : world.playerEntities) {
			EntityPlayer player = (EntityPlayer) object;
			if (player.getDistanceSq(x, y, z) >= range * range || player.capabilities.isCreativeMode || SpectatorMode.isSpectator(player) || source != null && source.isOnSameTeam(player)) {
				continue;
			}
			PotionEffect effect = player.getActivePotionEffect(ModPotions.darkness);
			if (effect == null || effect.getDuration() < DARKNESS_REFRESH_TIME) {
				player.addPotionEffect(new PotionEffect(ModPotions.darkness.id, DARKNESS_TIME, 0, true));
			}
		}
	}

	/* Animations */

	private void updateAnimations() {
		Pose pose = getPose();
		if (pose != shownPose) {
			shownPose = pose;
			updateSize();
			animate(emergeAnimation, pose == Pose.EMERGING);
			animate(digAnimation, pose == Pose.DIGGING);
			animate(roarAnimation, pose == Pose.ROARING);
			animate(sniffAnimation, pose == Pose.SNIFFING);
			poseTime = 0;
		}
		if (isInGround() && poseTime++ < DIG_PARTICLES_TIME) {
			spawnDigParticles();
		}
		prevTendrilTime = tendrilTime;
		if (tendrilTime > 0) {
			tendrilTime--;
		}
		prevHeartTime = heartTime;
		if (heartTime > 0) {
			heartTime--;
		}
		if (isEntityAlive() && ticksExisted % getHeartbeatInterval() == 0) {
			heartTime = GLOW_TIME;
			worldObj.playSound(posX, posY, posZ, getSound("heartbeat"), 5, getSoundPitch(), false);
		}
	}

	private void animate(AnimationTimer timer, boolean start) {
		if (start) {
			timer.start(ticksExisted);
		} else {
			timer.stop();
		}
	}

	public int getHeartbeatInterval() {
		return 40 - MathHelper.floor_float(MathHelper.clamp_float((float) getAnger() / WardenAnger.ANGRY, 0, 1) * 30);
	}

	private void spawnDigParticles() {
		int x = MathHelper.floor_double(posX);
		int y = MathHelper.floor_double(boundingBox.minY - 0.2D);
		int z = MathHelper.floor_double(posZ);
		Block block = worldObj.getBlock(x, y, z);
		if (block.getMaterial() == Material.air) {
			return;
		}
		String particle = "blockcrack_" + Block.getIdFromBlock(block) + "_" + worldObj.getBlockMetadata(x, y, z);
		for (int i = 0; i < DIG_PARTICLES; i++) {
			worldObj.spawnParticle(particle, posX + (rand.nextFloat() - 0.5F) * 1.4F, boundingBox.minY, posZ + (rand.nextFloat() - 0.5F) * 1.4F, 0, 0, 0);
		}
	}

	public float getTendrilGlow(float partialTicks) {
		return (prevTendrilTime + (tendrilTime - prevTendrilTime) * partialTicks) / GLOW_TIME;
	}

	public float getHeartGlow(float partialTicks) {
		return (prevHeartTime + (heartTime - prevHeartTime) * partialTicks) / GLOW_TIME;
	}

	@Override
	public void handleHealthUpdate(byte event) {
		if (event == ATTACK_EVENT) {
			roarAnimation.stop();
			attackAnimation.start(ticksExisted);
		} else if (event == TENDRIL_EVENT) {
			tendrilTime = GLOW_TIME;
		} else if (event == SONIC_BOOM_EVENT) {
			sonicBoomAnimation.start(ticksExisted);
		} else {
			super.handleHealthUpdate(event);
		}
	}

	/* Drops */

	@Override
	protected Item getDropItem() {
		return ModBlocks.SCULK_CATALYST.isEnabled() ? ModBlocks.SCULK_CATALYST.getItem() : null;
	}

	@Override
	protected void dropFewItems(boolean hitByPlayer, int looting) {
		if (getDropItem() != null) {
			dropItem(getDropItem(), 1);
		}
	}

	/* Sounds */

	private static String getSound(String name) {
		return Reference.MCAssetVer + ":entity.warden." + name;
	}

	@Override
	protected float getSoundVolume() {
		return 4;
	}

	@Override
	protected String getLivingSound() {
		if (getPose() == Pose.ROARING || isInGround()) {
			return null;
		}
		int current = getAnger();
		return getSound(current >= WardenAnger.ANGRY ? "angry" : current >= WardenAnger.AGITATED ? "agitated" : "ambient");
	}

	@Override
	protected String getHurtSound() {
		return getSound("hurt");
	}

	@Override
	protected String getDeathSound() {
		return getSound("death");
	}

	/**
	 * Its steps are shorter than those of other mobs, so they are counted here.
	 */
	@Override
	protected void func_145780_a/*playStepSound*/(int x, int y, int z, Block block) {
	}

	@Override
	public void moveEntity(double x, double y, double z) {
		double oldX = posX;
		double oldZ = posZ;
		super.moveEntity(x, y, z);
		if (!worldObj.isRemote && onGround) {
			stepDistance += MathHelper.sqrt_double((posX - oldX) * (posX - oldX) + (posZ - oldZ) * (posZ - oldZ)) * 0.6F;
			if (stepDistance > STEP_DISTANCE) {
				stepDistance = 0;
				playSound(getSound("step"), 10, 1);
			}
		}
	}
}
