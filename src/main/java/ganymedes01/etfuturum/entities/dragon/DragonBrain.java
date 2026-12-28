package ganymedes01.etfuturum.entities.dragon;

import ganymedes01.etfuturum.client.particle.CustomParticles;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.configuration.configs.ConfigMechanics;
import ganymedes01.etfuturum.entities.EntityDragonBreath;
import ganymedes01.etfuturum.entities.EntityDragonFireball;
import ganymedes01.etfuturum.entities.EntityPlacedEndCrystal;
import ganymedes01.etfuturum.entities.EntityRespawnedDragon;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.world.end.dimension.WorldProviderEFREnd;
import ganymedes01.etfuturum.world.end.fight.EndDragonFight;
import net.minecraft.block.Block;
import net.minecraft.entity.DataWatcher;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.boss.EntityDragonPart;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldProviderEnd;
import net.minecraftforge.common.IExtendedEntityProperties;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Lets the dragons of the End circle around its middle, shoot at players, land there to breathe and take off again. Only those of the game and
 * of this mod: what another mod derives from them fights like before.
 */
public final class DragonBrain implements IExtendedEntityProperties {

	private static final String PROPERTIES_NAME = Reference.MOD_ID + ":dragon";
	private static final String TAG = "EtFuturumDragon";
	private static final int PHASE_WATCHER = 20;
	private static final int ORIGIN_X_WATCHER = 21;
	private static final int ORIGIN_Z_WATCHER = 22;

	private static final float RADIANS = (float) Math.PI / 180;
	private static final double CLOSE_SQ = 100;
	private static final int LOADED_RADIUS = 144;
	private static final double FAR_SQ = 22500;
	private static final int CRYSTAL_INTERVAL = 100;
	private static final int CRYSTAL_RANGE = 192;
	private static final double MAX_SITTING_DAMAGE = 0.25D;
	private static final int PORTAL_HEIGHT = 64;
	private static final int PODIUM_RADIUS = 4;
	private static final int PODIUM_CLEARANCE = 32;
	private static final double SHOOTING_RANGE_SQ = 4096;
	private static final int FIREBALL_CHARGE = 5;
	private static final float LOOK_ANGLE = 10;
	private static final double SCAN_RANGE = 20;
	private static final double SCAN_HEIGHT = 10;
	private static final double CHARGE_RANGE = 150;
	private static final int SCAN_WARMUP = 25;
	private static final int SCAN_TIME = 100;
	private static final int ROAR_TIME = 40;
	private static final int FLAME_WARMUP = 10;
	private static final int FLAME_TIME = 200;
	private static final int MAX_FLAMES = 4;
	private static final float FLAME_RADIUS = 5;
	private static final int CHARGE_RECOVERY = 10;
	private static final float WING_DAMAGE = 5;

	private EntityDragon dragon;
	private Random rand;
	private DragonPhase phase = DragonPhase.HOLDING_PATTERN;
	private DragonPath nodes;
	private int originX;
	private int originZ;
	private boolean hasPodium;
	private int crystals;
	private boolean hasCountedCrystals;
	private float sittingDamage;
	/** Who shot it down, until it reaches the ground. */
	private DamageSource killer;

	/* What it is doing. Which of them are used depends on the phase. */
	private List<Vec3> path;
	private Vec3 flightTarget;
	private EntityPlayer prey;
	private boolean isClockwise;
	private int fireballCharge;
	private int phaseTicks;
	private int recoveryTicks;
	private int flames;
	private EntityDragonBreath flame;

	private DragonBrain() {
	}

	/** Only while the dragon is constructed. */
	public static void register(EntityDragon dragon) {
		DataWatcher watcher = dragon.getDataWatcher();
		watcher.addObject(PHASE_WATCHER, (byte) DragonPhase.HOLDING_PATTERN.ordinal());
		watcher.addObject(ORIGIN_X_WATCHER, 0);
		watcher.addObject(ORIGIN_Z_WATCHER, 0);
		dragon.registerExtendedProperties(PROPERTIES_NAME, new DragonBrain());
	}

	public static boolean canHave(Entity entity) {
		return entity.getClass() == EntityDragon.class || entity.getClass() == EntityRespawnedDragon.class;
	}

	/**
	 * @return null if it fights like in this version, which it also does outside of the End
	 */
	public static DragonBrain get(EntityDragon dragon) {
		return ConfigMechanics.enableDragonPhases && dragon.worldObj != null && dragon.worldObj.provider instanceof WorldProviderEnd
				? (DragonBrain) dragon.getExtendedProperties(PROPERTIES_NAME) : null;
	}

	@Override
	public void init(Entity entity, World world) {
		dragon = (EntityDragon) entity;
		rand = dragon.getRNG();
	}

	/**
	 * Where it flies around and lands.
	 */
	public void setOrigin(int x, int z) {
		originX = x;
		originZ = z;
		nodes = null;
		dragon.getDataWatcher().updateObject(ORIGIN_X_WATCHER, x);
		dragon.getDataWatcher().updateObject(ORIGIN_Z_WATCHER, z);
	}

	public int getOriginX() {
		return dragon.getDataWatcher().getWatchableObjectInt(ORIGIN_X_WATCHER);
	}

	public int getOriginZ() {
		return dragon.getDataWatcher().getWatchableObjectInt(ORIGIN_Z_WATCHER);
	}

	public DragonPhase getPhase() {
		return DragonPhase.byId(dragon.getDataWatcher().getWatchableObjectByte(PHASE_WATCHER));
	}

	public void setPhase(DragonPhase newPhase) {
		if (phase == newPhase) {
			return;
		}
		if (phase == DragonPhase.SITTING_FLAMING && flame != null) {
			flame.setDead();
			flame = null;
		}
		phase = newPhase;
		dragon.getDataWatcher().updateObject(PHASE_WATCHER, (byte) newPhase.ordinal());
		path = null;
		flightTarget = null;
		prey = null;
		fireballCharge = 0;
		phaseTicks = 0;
		recoveryTicks = 0;
		if (newPhase == DragonPhase.SITTING_FLAMING) {
			flames++;
		}
	}

	/* The place where it lands */

	/**
	 * @return Above the highest block
	 */
	private Vec3 getLandingPlace() {
		int x = getOriginX();
		int z = getOriginZ();
		int y = dragon.worldObj.blockExists(x, PORTAL_HEIGHT, z) ? dragon.worldObj.getPrecipitationHeight(x, z) : -1;
		return Vec3.createVectorHelper(x + 0.5D, y, z + 0.5D);
	}

	/**
	 * What will be the way home once it is dead. Only in an End that is like the one of the game, and only in place of what belongs to it.
	 */
	private void createPodium() {
		World world = dragon.worldObj;
		if (hasPodium || !world.checkChunksExist(originX - PODIUM_RADIUS, 0, originZ - PODIUM_RADIUS, originX + PODIUM_RADIUS, 0, originZ + PODIUM_RADIUS)) {
			return;
		}
		hasPodium = true;
		if (EndDragonFight.isActive(world) || dragon instanceof EntityRespawnedDragon || world.provider.getClass() != WorldProviderEnd.class && world.provider.getClass() != WorldProviderEFREnd.class || world.provider.dimensionId != 1
				|| world.getBlock(originX, PORTAL_HEIGHT, originZ) == Blocks.bedrock) {
			return;
		}
		for (int i = -PODIUM_RADIUS; i <= PODIUM_RADIUS; i++) {
			for (int k = -PODIUM_RADIUS; k <= PODIUM_RADIUS; k++) {
				int distance = i * i + k * k;
				boolean isInside = distance <= 6;
				if (distance > 12) {
					continue;
				}
				replace(originX + i, PORTAL_HEIGHT - 1, originZ + k, isInside ? Blocks.bedrock : Blocks.end_stone);
				replace(originX + i, PORTAL_HEIGHT, originZ + k, isInside ? Blocks.air : Blocks.bedrock);
				for (int j = 1; j <= PODIUM_CLEARANCE; j++) {
					replace(originX + i, PORTAL_HEIGHT + j, originZ + k, Blocks.air);
				}
			}
		}
		for (int j = 0; j < 4; j++) {
			replace(originX, PORTAL_HEIGHT + j, originZ, Blocks.bedrock);
		}
		replace(originX - 1, PORTAL_HEIGHT + 2, originZ, Blocks.torch);
		replace(originX + 1, PORTAL_HEIGHT + 2, originZ, Blocks.torch);
		replace(originX, PORTAL_HEIGHT + 2, originZ - 1, Blocks.torch);
		replace(originX, PORTAL_HEIGHT + 2, originZ + 1, Blocks.torch);
	}

	private void replace(int x, int y, int z, Block block) {
		Block old = dragon.worldObj.getBlock(x, y, z);
		if (old != block && (old == Blocks.air || old == Blocks.end_stone || old == Blocks.obsidian)) {
			dragon.worldObj.setBlock(x, y, z, block);
		}
	}

	/**
	 * It flies further away than what is loaded around a player with a short view distance, where it would stop in the air.
	 *
	 * @return If it can move
	 */
	public boolean loadChunks() {
		double x = dragon.posX - originX;
		double z = dragon.posZ - originZ;
		if (x * x + z * z > LOADED_RADIUS * LOADED_RADIUS) {
			return false;
		}
		int chunkX = MathHelper.floor_double(dragon.posX) >> 4;
		int chunkZ = MathHelper.floor_double(dragon.posZ) >> 4;
		for (int i = -1; i <= 1; i++) {
			for (int k = -1; k <= 1; k++) {
				dragon.worldObj.getChunkFromChunkCoords(chunkX + i, chunkZ + k);
			}
		}
		return true;
	}

	/* Every tick */

	/**
	 * In place of what dragons of this version do.
	 */
	public void tick() {
		World world = dragon.worldObj;
		if (world.isRemote && MathHelper.cos(dragon.prevAnimTime * (float) Math.PI * 2) <= -0.3F && MathHelper.cos(dragon.animTime * (float) Math.PI * 2) >= -0.3F) {
			world.playSound(dragon.posX, dragon.posY, dragon.posZ, "mob.enderdragon.wings", 5, 0.8F + rand.nextFloat() * 0.3F, false);
		}
		dragon.prevAnimTime = dragon.animTime;
		if (dragon.getHealth() <= 0) {
			spawnExplosion("largeexplode");
			return;
		}

		((DragonAccess) dragon).etfuturum$updateCrystal();
		if (getPhase().isSitting()) {
			dragon.animTime += 0.1F;
		} else {
			float flap = 0.2F / (MathHelper.sqrt_double(dragon.motionX * dragon.motionX + dragon.motionZ * dragon.motionZ) * 10 + 1) * (float) Math.pow(2, dragon.motionY);
			dragon.animTime += dragon.slowed ? flap * 0.5F : flap;
		}
		dragon.rotationYaw = MathHelper.wrapAngleTo180_float(dragon.rotationYaw);
		recordFlight();
		if (world.isRemote) {
			((DragonAccess) dragon).etfuturum$interpolate();
			tickPhaseOnClient();
		} else {
			tickPhaseOnServer();
			fly();
			EndDragonFight fight = EndDragonFight.get(world);
			if (fight != null) {
				fight.update(dragon);
			}
		}
		dragon.renderYawOffset = dragon.rotationYaw;
		moveParts();
		if (!world.isRemote) {
			dragon.slowed = ((DragonAccess) dragon).etfuturum$destroyBlocks(dragon.dragonPartHead.boundingBox) | ((DragonAccess) dragon).etfuturum$destroyBlocks(((DragonAccess) dragon).etfuturum$getNeck().boundingBox) | ((DragonAccess) dragon).etfuturum$destroyBlocks(dragon.dragonPartBody.boundingBox);
		}
	}

	private void spawnExplosion(String name) {
		dragon.worldObj.spawnParticle(name, dragon.posX + (rand.nextFloat() - 0.5F) * 8, dragon.posY + 2 + (rand.nextFloat() - 0.5F) * 4, dragon.posZ + (rand.nextFloat() - 0.5F) * 8, 0, 0, 0);
	}

	private void recordFlight() {
		double[][] history = dragon.ringBuffer;
		if (dragon.ringBufferIndex < 0) {
			for (double[] entry : history) {
				entry[0] = dragon.rotationYaw;
				entry[1] = dragon.posY;
			}
		}
		if (++dragon.ringBufferIndex == history.length) {
			dragon.ringBufferIndex = 0;
		}
		history[dragon.ringBufferIndex][0] = dragon.rotationYaw;
		history[dragon.ringBufferIndex][1] = dragon.posY;
	}

	private void fly() {
		Vec3 target = flightTarget;
		if (target == null || dragon.getHealth() <= 0) {
			return;
		}
		double x = target.xCoord - dragon.posX;
		double y = target.yCoord - dragon.posY;
		double z = target.zCoord - dragon.posZ;
		double distanceSq = x * x + y * y + z * z;
		double horizontal = Math.sqrt(x * x + z * z);
		float maxSpeed = phase == DragonPhase.CHARGING_PLAYER || phase == DragonPhase.DYING ? 3 : phase == DragonPhase.LANDING ? 1.5F : 0.6F;
		if (horizontal > 0) {
			y = MathHelper.clamp_double(y / horizontal, -maxSpeed, maxSpeed);
		}
		dragon.motionY += y * 0.1D;
		dragon.rotationYaw = MathHelper.wrapAngleTo180_float(dragon.rotationYaw);
		Vec3 aim = Vec3.createVectorHelper(x, target.yCoord - dragon.posY, z).normalize();
		Vec3 direction = Vec3.createVectorHelper(MathHelper.sin(dragon.rotationYaw * RADIANS), dragon.motionY, -MathHelper.cos(dragon.rotationYaw * RADIANS)).normalize();
		float ahead = Math.max(((float) direction.dotProduct(aim) + 0.5F) / 1.5F, 0);
		DragonAccess access = (DragonAccess) dragon;
		if (Math.abs(x) > 1.0E-5F || Math.abs(z) > 1.0E-5F) {
			float speed = MathHelper.sqrt_double(dragon.motionX * dragon.motionX + dragon.motionZ * dragon.motionZ) + 1;
			float turnSpeed = phase == DragonPhase.LANDING ? Math.min(speed, 40) / speed : 0.7F / Math.min(speed, 40) / speed;
			float turn = (float) MathHelper.clamp_double(getYawTo(x, z), -50, 50);
			access.etfuturum$setYawVelocity(access.etfuturum$getYawVelocity() * 0.8F + turn * turnSpeed);
			dragon.rotationYaw += access.etfuturum$getYawVelocity() * 0.1F;
		}
		float span = (float) (2 / (distanceSq + 1));
		dragon.moveFlying(0, -1, 0.06F * (ahead * span + 1 - span));
		double slow = dragon.slowed ? 0.8D : 1;
		dragon.moveEntity(dragon.motionX * slow, dragon.motionY * slow, dragon.motionZ * slow);
		Vec3 actual = Vec3.createVectorHelper(dragon.motionX, dragon.motionY, dragon.motionZ).normalize();
		double slide = 0.8D + 0.15D * (actual.dotProduct(direction) + 1) / 2;
		dragon.motionX *= slide;
		dragon.motionZ *= slide;
		dragon.motionY *= 0.91D;
	}

	/**
	 * @return How far it has to turn. The model of dragons looks backwards.
	 */
	private double getYawTo(double x, double z) {
		return MathHelper.wrapAngleTo180_double(180 - Math.atan2(x, z) * 180 / Math.PI - dragon.rotationYaw);
	}

	@SuppressWarnings("unchecked")
	private void moveParts() {
		boolean isSitting = getPhase().isSitting();
		EntityDragonPart neckPart = ((DragonAccess) dragon).etfuturum$getNeck();
		dragon.dragonPartHead.width = dragon.dragonPartHead.height = 1;
		neckPart.width = neckPart.height = 3;
		dragon.dragonPartTail1.width = dragon.dragonPartTail1.height = 2;
		dragon.dragonPartTail2.width = dragon.dragonPartTail2.height = 2;
		dragon.dragonPartTail3.width = dragon.dragonPartTail3.height = 2;
		dragon.dragonPartBody.height = 3;
		dragon.dragonPartBody.width = 5;
		dragon.dragonPartWing1.height = 2;
		dragon.dragonPartWing1.width = 4;
		dragon.dragonPartWing2.height = 2;
		dragon.dragonPartWing2.width = 4;

		double[] neck = dragon.getMovementOffsets(5, 1);
		float tilt = (float) (neck[1] - dragon.getMovementOffsets(10, 1)[1]) * 10 * RADIANS;
		float tiltX = MathHelper.cos(tilt);
		float tiltY = MathHelper.sin(tilt);
		float x = MathHelper.sin(dragon.rotationYaw * RADIANS);
		float z = MathHelper.cos(dragon.rotationYaw * RADIANS);
		movePart(dragon.dragonPartBody, x * 0.5F, 0, -z * 0.5F);
		movePart(dragon.dragonPartWing1, z * 4.5F, 2, x * 4.5F);
		movePart(dragon.dragonPartWing2, -z * 4.5F, 2, -x * 4.5F);

		World world = dragon.worldObj;
		if (!world.isRemote && dragon.hurtTime == 0) {
			DragonAccess access = (DragonAccess) dragon;
			for (EntityDragonPart wing : new EntityDragonPart[]{dragon.dragonPartWing1, dragon.dragonPartWing2}) {
				List<Entity> hit = getVictims(wing.boundingBox.expand(4, 2, 4).offset(0, -2, 0));
				push(hit);
				if (!isSitting) {
					for (Entity entity : hit) {
						if (entity instanceof EntityLivingBase living && living.func_142015_aE/*getRevengeTimer*/() < living.ticksExisted - 2) {
							living.attackEntityFrom(DamageSource.causeMobDamage(dragon), WING_DAMAGE);
						}
					}
				}
			}
			access.etfuturum$bite(getVictims(dragon.dragonPartHead.boundingBox.expand(1, 1, 1)));
			access.etfuturum$bite(getVictims(neckPart.boundingBox.expand(1, 1, 1)));
		}

		float yaw = dragon.rotationYaw * RADIANS - ((DragonAccess) dragon).etfuturum$getYawVelocity() * 0.01F;
		double headY = isSitting ? -1 : dragon.getMovementOffsets(0, 1)[1] - neck[1];
		movePart(dragon.dragonPartHead, MathHelper.sin(yaw) * 6.5F * tiltX, headY + tiltY * 6.5F, -MathHelper.cos(yaw) * 6.5F * tiltX);
		movePart(neckPart, MathHelper.sin(yaw) * 5.5F * tiltX, headY + tiltY * 5.5F, -MathHelper.cos(yaw) * 5.5F * tiltX);

		EntityDragonPart[] tail = {dragon.dragonPartTail1, dragon.dragonPartTail2, dragon.dragonPartTail3};
		for (int i = 0; i < tail.length; i++) {
			double[] offset = dragon.getMovementOffsets(12 + i * 2, 1);
			float angle = dragon.rotationYaw * RADIANS + MathHelper.wrapAngleTo180_float((float) (offset[0] - neck[0])) * RADIANS;
			float distance = (i + 1) * 2;
			movePart(tail[i], -(x * 1.5F + MathHelper.sin(angle) * distance) * tiltX, offset[1] - neck[1] - (distance + 1.5F) * tiltY + 1.5D, (z * 1.5F + MathHelper.cos(angle) * distance) * tiltX);
		}
	}

	private void push(List<Entity> entities) {
		AxisAlignedBB body = dragon.dragonPartBody.boundingBox;
		for (Entity entity : entities) {
			if (entity instanceof EntityLivingBase) {
				double x = entity.posX - (body.minX + body.maxX) / 2;
				double z = entity.posZ - (body.minZ + body.maxZ) / 2;
				double distance = Math.max(x * x + z * z, 0.1D);
				entity.addVelocity(x / distance * 4, 0.2D, z / distance * 4);
			}
		}
	}

	private void movePart(EntityDragonPart part, double x, double y, double z) {
		part.onUpdate();
		part.setLocationAndAngles(dragon.posX + x, dragon.posY + y, dragon.posZ + z, 0, 0);
	}

	@SuppressWarnings("unchecked")
	private List<Entity> getVictims(AxisAlignedBB box) {
		List<Entity> victims = new ArrayList<>((List<Entity>) dragon.worldObj.getEntitiesWithinAABBExcludingEntity(dragon, box));
		victims.removeIf(entity -> entity instanceof EntityPlayer player && player.capabilities.disableDamage);
		return victims;
	}

	/* Phases */

	private void tickPhaseOnClient() {
		DragonPhase current = getPhase();
		if (current != phase) {
			phase = current;
			phaseTicks = 0;
		}
		phaseTicks++;
		EntityDragonPart head = dragon.dragonPartHead;
		switch (current) {
			case LANDING -> {
				Vec3 look = getHeadLook();
				for (int i = 0; i < 8; i++) {
					spawnBreath(head, -look.xCoord * 0.08D + dragon.motionX, -look.yCoord * 0.3D + dragon.motionY, -look.zCoord * 0.08D + dragon.motionZ);
				}
			}
			case SITTING_FLAMING -> {
				if (phaseTicks % 2 == 0 && phaseTicks < FLAME_WARMUP) {
					Vec3 look = getHeadLook();
					for (int i = 0; i < 48; i++) {
						int speed = i % 6;
						spawnBreath(head, -look.xCoord * 0.08D * speed, -look.yCoord * 0.6D, -look.zCoord * 0.08D * speed);
					}
				}
			}
			case SITTING_ATTACKING -> dragon.worldObj.playSound(dragon.posX, dragon.posY, dragon.posZ, "mob.enderdragon.growl", 2.5F, 0.8F + rand.nextFloat() * 0.3F, false);
			case DYING -> {
				if (phaseTicks % 10 == 1) {
					spawnExplosion("hugeexplosion");
				}
			}
			default -> {
			}
		}
	}

	private void spawnBreath(EntityDragonPart head, double x, double y, double z) {
		CustomParticles.spawnDragonBreath(dragon.worldObj, head.posX + rand.nextGaussian() / 2, head.posY + head.height / 2 + rand.nextGaussian() / 2, head.posZ + rand.nextGaussian() / 2, x, y, z);
	}

	/**
	 * @return Away from where its head looks to
	 */
	private Vec3 getHeadLook() {
		float pitch = dragon.rotationPitch;
		if (getPhase() == DragonPhase.LANDING || getPhase() == DragonPhase.TAKEOFF) {
			Vec3 place = getLandingPlace();
			pitch = -45 / Math.max(MathHelper.sqrt_double(place.squareDistanceTo(dragon.posX, dragon.posY, dragon.posZ)) / 4, 1);
		} else if (getPhase().isSitting()) {
			pitch = -45;
		}
		float horizontal = MathHelper.cos(pitch * RADIANS);
		return Vec3.createVectorHelper(-MathHelper.sin(dragon.rotationYaw * RADIANS) * horizontal, -MathHelper.sin(pitch * RADIANS), MathHelper.cos(dragon.rotationYaw * RADIANS) * horizontal);
	}

	private void tickPhaseOnServer() {
		createPodium();
		countCrystals();
		if (nodes == null) {
			nodes = new DragonPath(dragon.worldObj, originX, originZ);
		}
		DragonPhase before = phase;
		tickPhase();
		if (phase != before) {
			tickPhase();
		}
	}

	private void tickPhase() {
		phaseTicks++;
		switch (phase) {
			case HOLDING_PATTERN -> {
				if (hasArrived()) {
					circle();
				}
			}
			case STRAFE_PLAYER -> strafe();
			case LANDING_APPROACH -> {
				if (hasArrived()) {
					approach();
				}
			}
			case LANDING -> {
				if (flightTarget == null) {
					flightTarget = getLandingPlace();
				}
				if (getDistanceSq(flightTarget) < 1) {
					flames = 0;
					setPhase(DragonPhase.SITTING_SCANNING);
				}
			}
			case TAKEOFF -> takeOff();
			case SITTING_FLAMING -> breathe();
			case SITTING_SCANNING -> scan();
			case SITTING_ATTACKING -> {
				if (phaseTicks > ROAR_TIME) {
					setPhase(DragonPhase.SITTING_FLAMING);
				}
			}
			case CHARGING_PLAYER -> {
				if (flightTarget == null || recoveryTicks > 0 && recoveryTicks++ >= CHARGE_RECOVERY) {
					setPhase(DragonPhase.HOLDING_PATTERN);
				} else if (hasArrived()) {
					recoveryTicks++;
				}
			}
			case DYING -> die();
			default -> {
			}
		}
	}

	private double getDistanceSq(Vec3 pos) {
		return pos.squareDistanceTo(dragon.posX, dragon.posY, dragon.posZ);
	}

	private boolean hasArrived() {
		double distance = flightTarget == null ? 0 : getDistanceSq(flightTarget);
		return distance < CLOSE_SQ || distance > FAR_SQ;
	}

	private int getFirstNode() {
		return crystals > 0 ? 0 : DragonPath.OUTER_NODES;
	}

	private int getClosestNode() {
		return nodes.findClosest(dragon.posX, dragon.posY, dragon.posZ, getFirstNode());
	}

	/**
	 * @return A place next to the one where it is, or sometimes one further away
	 */
	private int chooseNextNode(boolean usesOuterRing) {
		int node = getClosestNode();
		if (rand.nextInt(8) == 0) {
			isClockwise = !isClockwise;
			node += 6;
		}
		return toRing(node + (isClockwise ? 1 : -1), usesOuterRing);
	}

	private static int toRing(int node, boolean isOuterRing) {
		return isOuterRing ? (node + DragonPath.OUTER_NODES) % DragonPath.OUTER_NODES : (node - DragonPath.OUTER_NODES & 7) + DragonPath.OUTER_NODES;
	}

	private void followPath() {
		if (path != null && !path.isEmpty()) {
			Vec3 next = path.remove(0);
			flightTarget = Vec3.createVectorHelper(next.xCoord, next.yCoord + rand.nextFloat() * 20, next.zCoord);
		}
	}

	private void circle() {
		if (path != null && path.isEmpty()) {
			Vec3 place = getLandingPlace();
			if (place.yCoord > 0 && rand.nextInt(crystals + 3) == 0) {
				setPhase(DragonPhase.LANDING_APPROACH);
				return;
			}
			EntityPlayer player = getClosestPlayer(place, Double.MAX_VALUE, Double.MAX_VALUE);
			if (player != null && (rand.nextInt((int) (player.getDistanceSq(place.xCoord, Math.max(place.yCoord, PORTAL_HEIGHT), place.zCoord) / 512 + 2)) == 0 || rand.nextInt(crystals + 2) == 0)) {
				startStrafing(player);
				return;
			}
		}
		if (path == null || path.isEmpty()) {
			path = nodes.find(getClosestNode(), chooseNextNode(true), null, getFirstNode());
		}
		followPath();
	}

	private void startStrafing(EntityPlayer player) {
		setPhase(DragonPhase.STRAFE_PLAYER);
		prey = player;
		path = nodes.find(getClosestNode(), nodes.findClosest(player.posX, player.posY, player.posZ, getFirstNode()), getStrafingTarget(), getFirstNode());
		followPath();
	}

	private Vec3 getStrafingTarget() {
		double x = prey.posX - dragon.posX;
		double z = prey.posZ - dragon.posZ;
		return Vec3.createVectorHelper(prey.posX, prey.boundingBox.minY + Math.min(0.4D + Math.sqrt(x * x + z * z) / 80 - 1, 10), prey.posZ);
	}

	private void strafe() {
		if (prey == null || !isPrey(prey)) {
			setPhase(DragonPhase.HOLDING_PATTERN);
			return;
		}
		if (path != null && path.isEmpty()) {
			flightTarget = getStrafingTarget();
		}
		if (hasArrived()) {
			if (path == null || path.isEmpty()) {
				path = nodes.find(getClosestNode(), chooseNextNode(crystals > 0), null, getFirstNode());
			}
			followPath();
		}
		if (prey.getDistanceSqToEntity(dragon) >= SHOOTING_RANGE_SQ || !dragon.canEntityBeSeen(prey)) {
			fireballCharge = Math.max(fireballCharge - 1, 0);
		} else if (++fireballCharge >= FIREBALL_CHARGE && getAngleTo(prey) < LOOK_ANGLE) {
			if (ConfigEntities.enableDragonFireball) {
				shoot(dragon, prey);
			}
			setPhase(DragonPhase.HOLDING_PATTERN);
		}
	}

	private float getAngleTo(Entity target) {
		Vec3 aim = Vec3.createVectorHelper(target.posX - dragon.posX, 0, target.posZ - dragon.posZ).normalize();
		double dot = aim.xCoord * MathHelper.sin(dragon.rotationYaw * RADIANS) - aim.zCoord * MathHelper.cos(dragon.rotationYaw * RADIANS);
		return (float) (Math.acos(MathHelper.clamp_double(dot, -1, 1)) / RADIANS) + 0.5F;
	}

	public static void shoot(EntityDragon dragon, EntityPlayer target) {
		double x = dragon.dragonPartHead.posX;
		double y = dragon.dragonPartHead.posY + dragon.dragonPartHead.height / 2 + 0.5D;
		double z = dragon.dragonPartHead.posZ;
		dragon.worldObj.spawnEntityInWorld(new EntityDragonFireball(dragon.worldObj, dragon, x, y, z, target.posX - x, target.boundingBox.minY + target.height / 2 - y, target.posZ - z));
		dragon.worldObj.playSoundAtEntity(dragon, Reference.MCAssetVer + ":entity.ender_dragon.shoot", 10, (dragon.getRNG().nextFloat() - dragon.getRNG().nextFloat()) * 0.2F + 1);
	}

	private void approach() {
		if (path == null || path.isEmpty()) {
			Vec3 place = getLandingPlace();
			EntityPlayer player = getClosestPlayer(place, Double.MAX_VALUE, Double.MAX_VALUE);
			int to;
			if (player == null) {
				to = nodes.findClosest(originX + 40, place.yCoord, originZ, getFirstNode());
			} else {
				//Comes from the other side
				Vec3 aim = Vec3.createVectorHelper(player.posX - originX, 0, player.posZ - originZ).normalize();
				to = nodes.findClosest(originX - aim.xCoord * 40, 105, originZ - aim.zCoord * 40, getFirstNode());
			}
			path = nodes.find(getClosestNode(), to, place, getFirstNode());
		}
		followPath();
		if (path != null && path.isEmpty()) {
			setPhase(DragonPhase.LANDING);
		}
	}

	private void takeOff() {
		if (phaseTicks > 1 && path != null) {
			if (getDistanceSq(getLandingPlace()) > CLOSE_SQ) {
				setPhase(DragonPhase.HOLDING_PATTERN);
			}
			return;
		}
		Vec3 look = getHeadLook();
		int to = nodes.findClosest(originX - look.xCoord * 40, 105, originZ - look.zCoord * 40, getFirstNode());
		path = nodes.find(getClosestNode(), toRing(to, crystals > 0), null, getFirstNode());
		followPath();
		if (flightTarget == null) {
			setPhase(DragonPhase.HOLDING_PATTERN);
		}
	}

	private void breathe() {
		if (phaseTicks >= FLAME_TIME) {
			setPhase(flames >= MAX_FLAMES ? DragonPhase.TAKEOFF : DragonPhase.SITTING_SCANNING);
		} else if (phaseTicks == FLAME_WARMUP && ConfigEntities.enableDragonFireball) {
			EntityDragonPart head = dragon.dragonPartHead;
			Vec3 look = Vec3.createVectorHelper(head.posX - dragon.posX, 0, head.posZ - dragon.posZ).normalize();
			double x = head.posX + look.xCoord * FLAME_RADIUS / 2;
			double z = head.posZ + look.zCoord * FLAME_RADIUS / 2;
			int start = MathHelper.floor_double(head.posY + head.height / 2);
			int y = start;
			while (y >= 0 && dragon.worldObj.isAirBlock(MathHelper.floor_double(x), y, MathHelper.floor_double(z))) {
				y--;
			}
			flame = EntityDragonBreath.createFlame(dragon.worldObj, dragon, FLAME_RADIUS, FLAME_TIME);
			flame.setPosition(x, (y < 0 ? start : y) + 1, z);
			dragon.worldObj.spawnEntityInWorld(flame);
		}
	}

	private void scan() {
		Vec3 pos = Vec3.createVectorHelper(dragon.posX, dragon.posY, dragon.posZ);
		EntityPlayer player = getClosestPlayer(pos, SCAN_RANGE, SCAN_HEIGHT);
		if (player != null) {
			if (phaseTicks > SCAN_WARMUP) {
				setPhase(DragonPhase.SITTING_ATTACKING);
			} else if (getAngleTo(player) > LOOK_ANGLE) {
				double x = player.posX - dragon.dragonPartHead.posX;
				double z = player.posZ - dragon.dragonPartHead.posZ;
				float distance = MathHelper.sqrt_double(x * x + z * z) + 1;
				DragonAccess access = (DragonAccess) dragon;
				access.etfuturum$setYawVelocity(access.etfuturum$getYawVelocity() * 0.8F + (float) MathHelper.clamp_double(getYawTo(x, z), -100, 100) * 0.7F / Math.min(distance, 40) / distance);
				dragon.rotationYaw += access.etfuturum$getYawVelocity();
			}
		} else if (phaseTicks >= SCAN_TIME) {
			player = getClosestPlayer(pos, CHARGE_RANGE, Double.MAX_VALUE);
			setPhase(DragonPhase.TAKEOFF);
			if (player != null) {
				setPhase(DragonPhase.CHARGING_PLAYER);
				flightTarget = Vec3.createVectorHelper(player.posX, player.boundingBox.minY, player.posZ);
			}
		}
	}

	private void die() {
		if (flightTarget == null) {
			flightTarget = getLandingPlace();
			if (flightTarget.yCoord <= 0) {
				flightTarget.yCoord = PORTAL_HEIGHT;
			}
		}
		if (hasArrived()) {
			dragon.setHealth(0);
			dragon.onDeath(killer == null ? DamageSource.generic : killer);
		} else {
			dragon.setHealth(1);
		}
	}

	private boolean isPrey(EntityPlayer player) {
		return player.isEntityAlive() && !player.capabilities.disableDamage && player.worldObj == dragon.worldObj;
	}

	private EntityPlayer getClosestPlayer(Vec3 pos, double range, double height) {
		EntityPlayer closest = null;
		double closestDistance = range == Double.MAX_VALUE ? range : range * range;
		for (Object object : dragon.worldObj.playerEntities) {
			EntityPlayer player = (EntityPlayer) object;
			double distance = player.getDistanceSq(pos.xCoord, pos.yCoord, pos.zCoord);
			if (distance <= closestDistance && isPrey(player) && Math.abs(player.posY - pos.yCoord) <= height) {
				closestDistance = distance;
				closest = player;
			}
		}
		return closest;
	}

	/**
	 * It chases who destroys a crystal, also if that one didn't heal it.
	 */
	private void countCrystals() {
		if (hasCountedCrystals && dragon.ticksExisted % CRYSTAL_INTERVAL != 0) {
			return;
		}
		int count = findCrystals();
		boolean isLess = hasCountedCrystals && count < crystals;
		crystals = count;
		hasCountedCrystals = true;
		if (isLess && phase == DragonPhase.HOLDING_PATTERN && nodes != null) {
			EntityPlayer player = getClosestPlayer(Vec3.createVectorHelper(dragon.posX, dragon.posY, dragon.posZ), CHARGE_RANGE, Double.MAX_VALUE);
			if (player != null) {
				startStrafing(player);
			}
		}
	}

	/**
	 * @return How many protect it, which those that players have placed don't
	 */
	private int findCrystals() {
		int count = 0;
		for (Object entity : dragon.worldObj.loadedEntityList) {
			if (entity instanceof EntityEnderCrystal crystal && !crystal.isDead && !(crystal instanceof EntityPlacedEndCrystal placed && !placed.showsBottom())
					&& Math.abs(crystal.posX - originX) < CRYSTAL_RANGE && Math.abs(crystal.posZ - originZ) < CRYSTAL_RANGE) {
				count++;
			}
		}
		return count;
	}

	/**
	 * Has to be called at once, so that it knows who did it.
	 */
	public void onCrystalDestroyed(EntityPlayer player) {
		crystals = findCrystals();
		hasCountedCrystals = true;
		if (player != null && isPrey(player) && phase == DragonPhase.HOLDING_PATTERN && nodes != null) {
			startStrafing(player);
		}
	}

	/* Damage */

	/**
	 * In place of what dragons of this version do.
	 */
	public boolean hurt(EntityDragonPart part, DamageSource source, float amount) {
		if (phase == DragonPhase.DYING) {
			return false;
		}
		if (phase.isSitting() && source.isProjectile() && !(source.getSourceOfDamage() instanceof EntityFireball)) {
			if (source.getSourceOfDamage() != null && source.getSourceOfDamage() != source.getEntity()) {
				source.getSourceOfDamage().setFire(1);
			}
			return false;
		}
		if (part != dragon.dragonPartHead && part != ((DragonAccess) dragon).etfuturum$getNeck()) {
			amount = amount / 4 + Math.min(amount, 1);
		}
		if (amount < 0.01F) {
			return false;
		}
		if (source.getEntity() instanceof EntityPlayer || source.isExplosion()) {
			float before = dragon.getHealth();
			((DragonAccess) dragon).etfuturum$hurt(source, amount);
			if (phase.isSitting()) {
				sittingDamage += before - dragon.getHealth();
				if (sittingDamage > MAX_SITTING_DAMAGE * dragon.getMaxHealth() && dragon.getHealth() > 0) {
					sittingDamage = 0;
					setPhase(DragonPhase.TAKEOFF);
				}
			}
		}
		return true;
	}

	/**
	 * In the air, it flies to the ground before it dies.
	 *
	 * @return If it doesn't die yet
	 */
	public boolean survives(DamageSource source) {
		if (dragon.worldObj.isRemote || phase.isSitting() || phase == DragonPhase.DYING) {
			return false;
		}
		killer = source;
		dragon.setHealth(1);
		setPhase(DragonPhase.DYING);
		return true;
	}

	/**
	 * @param part Of its neck, from the body to the head
	 * @return How far it bends down, on the client
	 */
	public double getNeckBend(int part) {
		DragonPhase current = getPhase();
		if (current.isSitting()) {
			return part;
		}
		if (current == DragonPhase.LANDING || current == DragonPhase.TAKEOFF) {
			return part / Math.max(getDistanceSq(getLandingPlace()) / 4, 1);
		}
		return -1;
	}

	/* Saving */

	@Override
	public void saveNBTData(NBTTagCompound compound) {
		NBTTagCompound nbt = new NBTTagCompound();
		nbt.setInteger("Phase", phase.ordinal());
		nbt.setFloat("SittingDamage", sittingDamage);
		nbt.setInteger("OriginX", originX);
		nbt.setInteger("OriginZ", originZ);
		nbt.setInteger("DeathTicks", dragon.deathTicks);
		compound.setTag(TAG, nbt);
	}

	@Override
	public void loadNBTData(NBTTagCompound compound) {
		if (compound.hasKey(TAG)) {
			NBTTagCompound nbt = compound.getCompoundTag(TAG);
			setPhase(DragonPhase.byId(nbt.getInteger("Phase")));
			sittingDamage = nbt.getFloat("SittingDamage");
			setOrigin(nbt.getInteger("OriginX"), nbt.getInteger("OriginZ"));
			dragon.deathTicks = nbt.getInteger("DeathTicks");
		}
	}
}
