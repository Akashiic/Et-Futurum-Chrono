package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.entities.ai.AquaticMovement;
import ganymedes01.etfuturum.entities.ai.AquaticPathNavigator;
import ganymedes01.etfuturum.entities.ai.EntityAITemptWith;
import ganymedes01.etfuturum.entities.ai.SlowMotion;
import ganymedes01.etfuturum.leash.Leashes;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.spectator.SpectatorMode;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityLookHelper;
import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * The babies are called ghastlings. They fly around players and adults, the adults carry up to four players if they wear a harness.
 */
public class EntityHappyGhast extends EntityAnimal implements SeatedMount {

	public static final int MAX_RIDERS = 4;

	private static final float RADIANS = (float) Math.PI / 180F;
	private static final int HARNESS = 16;
	private static final int STAYS_STILL = 17;

	private static final float SIZE = 4;
	private static final float BABY_SCALE = 0.2375F;
	private static final double FLYING_SPEED = 0.05D;
	private static final float ACCELERATION = (float) (FLYING_SPEED * 5 / 3);
	private static final double AIR_DRAG = 0.91D;
	private static final double WATER_DRAG = 0.8D;
	private static final double LAVA_DRAG = 0.5D;
	private static final double FLOAT_SPEED = 0.04D;

	private static final float RIDDEN_SPEED = (float) (FLYING_SPEED * 3.9D);
	private static final float RIDDEN_TURN_SPEED = 0.08F;
	private static final double RIDER_DISTANCE = 1.7D;
	private static final double DISMOUNT_HEIGHT = 0.1D;
	private static final double DISMOUNT_DISTANCE = 6;
	private static final double TOP_TOLERANCE = 0.1D;

	private static final int STILL_TIME = 10;
	private static final int STILL_TIME_AFTER_LOADING = 60;
	private static final int HOME_RADIUS = 64;
	private static final int SMALL_HOME_RADIUS = 32;
	private static final int HOME_BUFFER = 16;
	private static final int HEALING_TIME = 600;
	private static final int FAST_HEALING_TIME = 20;
	private static final int CLOUD_HEIGHT = 128;
	private static final int CLOUD_THICKNESS = 4;
	private static final float FEED_FACTOR = 0.1F;
	private static final int TICKS_PER_SECOND = 20;
	private static final int LEASH_CHECK_TIME = 10;

	/** If something is tied to it, only on the client. */
	private boolean holdingLeash;
	/** The riders behind the first one, a mob can only have one. */
	private final EntityMobSeat[] seats = new EntityMobSeat[MAX_RIDERS];
	private final FlightHelper flight;
	private final SlowMotion slowMotion = new SlowMotion();
	/** The riders of the last tick, by seat. */
	private final Entity[] lastRiders = new Entity[MAX_RIDERS];
	private int stillTimeout;

	public EntityHappyGhast(World world) {
		super(world);
		setSize(SIZE, SIZE);
		moveHelper = flight = new FlightHelper();
		lookHelper = new FlightLookHelper();
		navigator = new AquaticPathNavigator(this, world, AquaticPathNavigator.Movement.FLY);
		tasks.addTask(1, new PanicTask());
		tasks.addTask(2, new BabyTask(new EntityAITemptWith(this, 1.25D, stack -> stack.getItem() == Items.snowball)));
		tasks.addTask(3, new FollowTask(EntityPlayer.class));
		tasks.addTask(4, new FollowTask(EntityHappyGhast.class));
		tasks.addTask(5, new StrollTask());
		tasks.addTask(2, new AdultTemptTask());
		tasks.addTask(5, new FloatAroundTask());
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(20);
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(FLYING_SPEED);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(HARNESS, (byte) 0);
		dataWatcher.addObject(STAYS_STILL, (byte) 0);
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setByte("Harness", dataWatcher.getWatchableObjectByte(HARNESS));
		nbt.setInteger("StillTimeout", stillTimeout);
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		dataWatcher.updateObject(HARNESS, nbt.getByte("Harness"));
		setStillTimeout(nbt.getInteger("StillTimeout"));
	}

	public boolean hasHarness() {
		return getHarnessColor() >= 0;
	}

	/**
	 * @return The metadata of the harness, or -1 if there is none
	 */
	public int getHarnessColor() {
		return dataWatcher.getWatchableObjectByte(HARNESS) - 1;
	}

	private void setHarnessColor(int color) {
		dataWatcher.updateObject(HARNESS, (byte) (color + 1));
	}

	/**
	 * @return If it wears the harness now
	 */
	public boolean equipHarness(ItemStack stack) {
		if (isChild() || hasHarness() || !isEntityAlive()) {
			return false;
		}
		if (!worldObj.isRemote) {
			setHarnessColor(stack.getItemDamage() & 15);
			playSound(getSound("equip"), 1, 1);
		}
		return true;
	}

	@Override
	public boolean isAIEnabled() {
		return true;
	}

	@Override
	public void setScaleForAge(boolean baby) {
		setScale(baby ? BABY_SCALE : 1);
	}

	@Override
	public float getRenderSizeModifier() {
		return isChild() ? BABY_SCALE * 2 : 1; // The shadows of babies are drawn at half their size
	}

	@Override
	public float getEyeHeight() {
		return isChild() ? 0.46875F : 2.6F;
	}

	/* Interaction */

	@Override
	public boolean interact(EntityPlayer player) {
		ItemStack stack = player.getHeldItem();
		if (isChild()) {
			if (stack != null && stack.getItem() == Items.snowball) {
				if (!worldObj.isRemote) {
					addGrowth((int) (-getGrowingAge() / TICKS_PER_SECOND * FEED_FACTOR));
					useItem(player, stack);
				}
				spawnGrowthParticles();
				return true;
			}
			return super.interact(player);
		}
		if (isRider(player)) {
			return false;
		}
		if (stack != null && ModItems.HARNESS.isEnabled() && stack.getItem() == ModItems.HARNESS.get() && equipHarness(stack)) {
			if (!worldObj.isRemote) {
				useItem(player, stack);
			}
			return true;
		}
		if (stack != null && stack.getItem() instanceof ItemShears && !player.isSneaking() && hasHarness() && !isRidden()) {
			if (!worldObj.isRemote) {
				dropHarness();
				playSound(getSound("unequip"), 1, 1);
				stack.damageItem(1, player);
			}
			return true;
		}
		if (hasHarness() && !player.isSneaking()) {
			if (!worldObj.isRemote) {
				addRider(player);
			}
			return true;
		}
		return super.interact(player);
	}

	private static void useItem(EntityPlayer player, ItemStack stack) {
		if (!player.capabilities.isCreativeMode && --stack.stackSize <= 0) {
			player.setCurrentItemOrArmor(0, null);
		}
	}

	private void spawnGrowthParticles() {
		for (int i = 0; i < 7; i++) {
			worldObj.spawnParticle("happyVillager", posX + (rand.nextDouble() * 2 - 1) * width, posY + rand.nextDouble() * height, posZ + (rand.nextDouble() * 2 - 1) * width, 0, 0, 0);
		}
	}

	private void dropHarness() {
		if (hasHarness() && ModItems.HARNESS.isEnabled()) {
			entityDropItem(ModItems.HARNESS.newItemStack(1, getHarnessColor()), 0);
		}
		setHarnessColor(-1);
	}

	@Override
	protected void dropEquipment(boolean hitByPlayer, int looting) {
		super.dropEquipment(hitByPlayer, looting);
		dropHarness();
	}

	@Override
	public boolean isBreedingItem(ItemStack stack) {
		return false;
	}

	@Override
	public boolean canMateWith(EntityAnimal mate) {
		return false;
	}

	@Override
	public EntityAgeable createChild(EntityAgeable parent) {
		return new EntityHappyGhast(worldObj);
	}

	/* Riders */

	public boolean isRidden() {
		return riddenByEntity != null;
	}

	private boolean isRider(Entity entity) {
		return entity.ridingEntity == this || entity.ridingEntity instanceof EntityMobSeat seat && seat.getMount() == this;
	}

	public void addRider(EntityPlayer player) {
		if (riddenByEntity == null) {
			playSound(getSound("harness_goggles_down"), 1, 1);
			player.mountEntity(this);
		} else {
			int slot = getFreeSeat();
			if (slot < 0) {
				return;
			}
			EntityMobSeat seat = new EntityMobSeat(worldObj, this, slot);
			seats[slot] = seat;
			worldObj.spawnEntityInWorld(seat);
			player.mountEntity(seat);
		}
		setStillTimeout(isPlayerAbove() ? Math.min(stillTimeout, STILL_TIME) : 0);
	}

	private int getFreeSeat() {
		for (int i = 1; i < MAX_RIDERS; i++) {
			if (seats[i] == null) {
				return i;
			}
		}
		return -1;
	}

	private void updateRiders() {
		boolean riderLeft = false;
		boolean hasRiders = riddenByEntity != null;
		for (int i = 0; i < MAX_RIDERS; i++) {
			Entity rider = lastRiders[i];
			if (rider != null && !isRider(rider)) {
				riderLeft = true;
				if (rider.ridingEntity == null && rider.isEntityAlive() && rider.worldObj == worldObj && rider.getDistanceToEntity(this) < DISMOUNT_DISTANCE) {
					// A bit above the top, the client doesn't know the exact position of the ghast
					((EntityPlayer) rider).setPositionAndUpdate(posX, boundingBox.maxY + DISMOUNT_HEIGHT, posZ);
				}
			}
		}
		for (int i = 1; i < MAX_RIDERS; i++) {
			EntityMobSeat seat = seats[i];
			if (seat == null) {
				continue;
			}
			Entity rider = seat.riddenByEntity;
			if (seat.isDead || rider == null) {
				seat.setDead();
				seats[i] = null;
			} else {
				hasRiders = true;
				if (riddenByEntity == null && seat.canMoveToFront()) {
					rider.mountEntity(this);
					seat.setDead();
					seats[i] = null;
				}
			}
		}
		if (riderLeft) {
			setStillTimeout(STILL_TIME);
			if (!hasRiders) {
				detachHome();
				playSound(getSound("harness_goggles_up"), 1, 1);
			}
		}
		lastRiders[0] = riddenByEntity instanceof EntityPlayer ? riddenByEntity : null;
		for (int i = 1; i < MAX_RIDERS; i++) {
			lastRiders[i] = seats[i] == null ? null : seats[i].riddenByEntity;
		}
	}

	@Override
	public void onRiderLogout(EntityPlayer player) {
		for (EntityMobSeat seat : seats) {
			if (seat != null) {
				player.mountEntity(null);
				return;
			}
		}
	}

	@Override
	public void updateRiderPosition() {
		if (riddenByEntity != null) {
			placeRider(riddenByEntity, 0);
		}
	}

	/**
	 * Puts a rider on one of the four sides: front, right, back and left.
	 */
	@Override
	public void placeRider(Entity rider, int slot) {
		float angle = (renderYawOffset + slot * 90) * RADIANS;
		rider.setPosition(posX - MathHelper.sin(angle) * RIDER_DISTANCE, boundingBox.maxY + RidingHeights.getRiderOffset(rider, this), posZ + MathHelper.cos(angle) * RIDER_DISTANCE);
	}

	@Override
	protected void collideWithEntity(Entity entity) {
		if (!isRider(entity)) {
			super.collideWithEntity(entity);
		}
	}

	@Override
	public void applyEntityCollision(Entity entity) {
		if (!isRider(entity) && !staysStill()) {
			super.applyEntityCollision(entity);
		}
	}

	private EntityPlayer getPilot() {
		return hasHarness() && !staysStill() && riddenByEntity instanceof EntityPlayer player ? player : null;
	}

	/* Staying still for the players on top of it */

	public boolean staysStill() {
		return dataWatcher.getWatchableObjectByte(STAYS_STILL) != 0;
	}

	private void setStillTimeout(int timeout) {
		stillTimeout = timeout;
		dataWatcher.updateObject(STAYS_STILL, (byte) (timeout > 0 ? 1 : 0));
	}

	private boolean isAbove(EntityPlayer player, double margin, double height) {
		return !SpectatorMode.isSpectator(player) && !(player.ridingEntity instanceof EntityHappyGhast) && !(player.ridingEntity instanceof EntityMobSeat)
				&& player.boundingBox.minY >= boundingBox.maxY - TOP_TOLERANCE && player.boundingBox.minY <= boundingBox.maxY + height
				&& Math.abs(player.posX - posX) <= width / 2 + margin && Math.abs(player.posZ - posZ) <= width / 2 + margin;
	}

	private boolean isPlayerAbove() {
		boolean above = false;
		for (EntityPlayer player : worldObj.playerEntities) {
			if (isAbove(player, 1, height / 2)) {
				above = true;
				if (player instanceof EntityPlayerMP playerMP && playerMP.playerNetServerHandler != null && isAbove(player, player.width / 2, 0.5D)) {
					// The server only looks for blocks below players, so it would think that they fly
					playerMP.playerNetServerHandler.floatingTickCount = 0;
				}
			}
		}
		return above;
	}

	/**
	 * The ghast is as solid as a block when somebody could stand on it.
	 */
	@Override
	public AxisAlignedBB getBoundingBox() {
		if (isChild() || !isEntityAlive()) {
			return null;
		}
		if (staysStill()) {
			return boundingBox;
		}
		if (worldObj.isRemote) {
			for (EntityPlayer player : worldObj.playerEntities) {
				if (isAbove(player, 1, height)) {
					return boundingBox;
				}
			}
		}
		return null;
	}

	@Override
	public boolean canBePushed() {
		return super.canBePushed() && !staysStill();
	}

	/* Movement */

	@Override
	public void onLivingUpdate() {
		if (worldObj.isRemote) {
			if (ticksExisted % LEASH_CHECK_TIME == 0) {
				holdingLeash = hasHarness() && !Leashes.getTiedTo(this).isEmpty();
			}
		} else {
			if (isChild()) {
				setStillTimeout(0);
			} else {
				updateRiders();
				if (stillTimeout > 0 && ticksExisted > STILL_TIME_AFTER_LOADING) {
					setStillTimeout(stillTimeout - 1);
				}
				if (isPlayerAbove()) {
					setStillTimeout(STILL_TIME);
				}
			}
			heal();
		}
		super.onLivingUpdate();
	}

	/**
	 * @return If something is tied to it, only on the client
	 */
	public boolean isHoldingLeash() {
		return holdingLeash;
	}

	private void heal() {
		if (getHealth() < getMaxHealth() && isEntityAlive() && ticksExisted % (isInCloudsOrRain() ? FAST_HEALING_TIME : HEALING_TIME) == 0) {
			heal(1);
		}
	}

	private boolean isInCloudsOrRain() {
		if (worldObj.provider.isSurfaceWorld() && boundingBox.maxY >= CLOUD_HEIGHT && boundingBox.minY <= CLOUD_HEIGHT + CLOUD_THICKNESS) {
			return true;
		}
		int x = MathHelper.floor_double(posX);
		int y = MathHelper.floor_double(boundingBox.maxY);
		int z = MathHelper.floor_double(posZ);
		if (!worldObj.isRaining() || worldObj.getPrecipitationHeight(x, z) > y) {
			return false;
		}
		BiomeGenBase biome = worldObj.getBiomeGenForCoords(x, z);
		return biome.canSpawnLightningBolt() || biome.getEnableSnow();
	}

	@Override
	protected void updateAITick() {
		if (isChild()) {
			slowMotion.restore(this);
		}
		if ((isInWater() && !isChild() || handleLavaMovement()) && !staysStill()) {
			motionY += FLOAT_SPEED;
		}
		updateHome();
	}

	private void updateHome() {
		if (getLeashed() || isRidden()) {
			return;
		}
		int radius = isChild() || hasHarness() ? SMALL_HOME_RADIUS : HOME_RADIUS;
		ChunkCoordinates home = getHomePosition();
		int distance = radius + HOME_BUFFER;
		if (!hasHome() || func_110174_bM/*getMaximumHomeDistance*/() != radius || home.getDistanceSquared(MathHelper.floor_double(posX), MathHelper.floor_double(posY), MathHelper.floor_double(posZ)) >= distance * distance) {
			setHomeArea(MathHelper.floor_double(posX), MathHelper.floor_double(posY), MathHelper.floor_double(posZ), radius);
		}
	}

	@Override
	public void moveEntityWithHeading(float strafe, float forward) {
		float vertical = flight.vertical;
		EntityPlayer pilot = getPilot();
		if (pilot != null) {
			rotationYaw += MathHelper.wrapAngleTo180_float(pilot.rotationYaw - rotationYaw) * RIDDEN_TURN_SPEED;
			rotationPitch = pilot.rotationPitch * 0.5F;
			strafe = pilot.moveStrafing * RIDDEN_SPEED;
			forward = vertical = 0;
			if (pilot.moveForward != 0) {
				float speed = pilot.moveForward < 0 ? -0.5F : 1;
				forward = MathHelper.cos(pilot.rotationPitch * RADIANS) * speed;
				vertical = -MathHelper.sin(pilot.rotationPitch * RADIANS) * speed;
			}
			if (pilot.isJumping) {
				vertical += 0.5F;
			}
			forward *= RIDDEN_SPEED;
			vertical *= RIDDEN_SPEED;
		}
		if (!worldObj.isRemote) {
			moveFlying(strafe, forward, ACCELERATION);
			motionY += vertical * ACCELERATION;
			moveEntity(motionX, motionY, motionZ);
			double drag = isInWater() ? WATER_DRAG : handleLavaMovement() ? LAVA_DRAG : AIR_DRAG;
			motionX *= drag;
			motionY *= drag;
			motionZ *= drag;
			slowMotion.remember(this);
		}
		AquaticMovement.updateLimbs(this, 4);
	}

	/**
	 * Adults always look where their body points to.
	 */
	@Override
	protected float func_110146_f/*updateBodyRotation*/(float yaw, float distance) {
		if (isChild()) {
			return super.func_110146_f(yaw, distance);
		}
		renderYawOffset = rotationYawHead = rotationYaw;
		return distance;
	}

	@Override
	protected void fall(float distance) {
	}

	@Override
	protected void updateFallState(double distance, boolean onGround) {
	}

	@Override
	public boolean isOnLadder() {
		return false;
	}

	@Override
	public boolean canBreatheUnderwater() {
		return isChild();
	}

	@Override
	protected boolean canTriggerWalking() {
		return false;
	}

	@Override
	public float getBlockPathWeight(int x, int y, int z) {
		if (!worldObj.isAirBlock(x, y, z)) {
			return 0;
		}
		return worldObj.isAirBlock(x, y - 1, z) && !worldObj.isAirBlock(x, y - 2, z) ? 10 : 5;
	}

	/* Sounds */

	private String getSound(String name) {
		return Reference.MCAssetVer + (isChild() ? ":entity.ghastling." : ":entity.happy_ghast.") + name;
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
	protected float getSoundVolume() {
		return isChild() ? 1 : 4;
	}

	@Override
	protected float getSoundPitch() {
		return 1;
	}

	@Override
	public int getTalkInterval() {
		return super.getTalkInterval() * (isRidden() ? 6 : 1);
	}

	/**
	 * Adults give themselves small pushes to where they want to go, babies move forward all the time.
	 */
	private class FlightHelper extends EntityMoveHelper {

		private static final float MAX_TURN = 90;

		private double targetX, targetY, targetZ;
		private boolean hasTarget;
		private int pushDelay;
		private float vertical;

		private FlightHelper() {
			super(EntityHappyGhast.this);
		}

		private void floatTo(double x, double y, double z) {
			targetX = x;
			targetY = y;
			targetZ = z;
			hasTarget = true;
		}

		private void stop() {
			hasTarget = false;
		}

		@Override
		public void onUpdateMoveHelper() {
			vertical = 0;
			moveForward = 0;
			if (isChild()) {
				moveBaby();
			} else {
				moveAdult();
			}
		}

		private void moveBaby() {
			double x = posX - EntityHappyGhast.this.posX;
			double y = posY - boundingBox.minY;
			double z = posZ - EntityHappyGhast.this.posZ;
			if (getNavigator().noPath() || x * x + y * y + z * z < 2.5E-7D) {
				return;
			}
			float yaw = (float) (Math.atan2(z, x) / RADIANS) - 90;
			rotationYaw += MathHelper.clamp_float(MathHelper.wrapAngleTo180_float(yaw - rotationYaw), -MAX_TURN, MAX_TURN);
			float moveSpeed = (float) (speed * FLYING_SPEED);
			moveForward = moveSpeed;
			if (Math.abs(y) > 0.05D) {
				vertical = y > 0 ? moveSpeed : -moveSpeed;
			}
		}

		private void moveAdult() {
			if (staysStill()) {
				hasTarget = false;
				motionX = motionY = motionZ = 0;
				return;
			}
			if (!hasTarget || isRidden() || pushDelay-- > 0) {
				return;
			}
			pushDelay += rand.nextInt(5) + 2;
			Vec3 way = Vec3.createVectorHelper(targetX - EntityHappyGhast.this.posX, targetY - EntityHappyGhast.this.posY, targetZ - EntityHappyGhast.this.posZ);
			if (!canFly(way)) {
				hasTarget = false;
				return;
			}
			Vec3 direction = way.normalize();
			motionX += direction.xCoord * ACCELERATION;
			motionY += direction.yCoord * ACCELERATION;
			motionZ += direction.zCoord * ACCELERATION;
		}

		private boolean canFly(Vec3 way) {
			double distance = way.lengthVector();
			if (!isFree(boundingBox.getOffsetBoundingBox(way.xCoord, way.yCoord, way.zCoord).expand(1, 1, 1), false, false)) {
				return false;
			}
			boolean inWater = isInWater();
			boolean inLava = handleLavaMovement();
			for (double step = 1; step < distance; step++) {
				double part = step / distance;
				if (!isFree(boundingBox.getOffsetBoundingBox(way.xCoord * part, way.yCoord * part, way.zCoord * part), inWater, inLava)) {
					return false;
				}
			}
			return true;
		}

		/**
		 * Blocks that touch the ghast already don't stop it.
		 */
		private boolean isFree(AxisAlignedBB box, boolean inWater, boolean inLava) {
			int maxX = MathHelper.floor_double(box.maxX);
			int maxY = MathHelper.floor_double(box.maxY);
			int maxZ = MathHelper.floor_double(box.maxZ);
			for (int x = MathHelper.floor_double(box.minX); x <= maxX; x++) {
				for (int z = MathHelper.floor_double(box.minZ); z <= maxZ; z++) {
					if (!worldObj.blockExists(x, 0, z)) {
						return false;
					}
					for (int y = MathHelper.floor_double(box.minY); y <= maxY; y++) {
						Block block = worldObj.getBlock(x, y, z);
						Material material = block.getMaterial();
						if (material == Material.air || boundingBox.intersectsWith(AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1))) {
							continue;
						}
						if (material == Material.water ? !inWater : material == Material.lava ? !inLava
								: isAvoided(block) || block.getCollisionBoundingBoxFromPool(worldObj, x, y, z) != null) {
							return false;
						}
					}
				}
			}
			return true;
		}

		private boolean isAvoided(Block block) {
			return block.getMaterial() == Material.fire || block == Blocks.cactus || block.getMaterial() == Material.portal || block == Blocks.web;
		}
	}

	private class FlightLookHelper extends EntityLookHelper {

		private int lookTime;
		private double lookX, lookZ;

		private FlightLookHelper() {
			super(EntityHappyGhast.this);
		}

		private void lookAt(Entity entity) {
			lookX = entity.posX;
			lookZ = entity.posZ;
			lookTime = 2;
		}

		@Override
		public void onUpdateLook() {
			if (isChild()) {
				super.onUpdateLook();
				return;
			}
			if (staysStill()) {
				rotationYaw = Math.round(rotationYaw / 90) * 90;
			} else if (isRidden()) {
				return;
			} else if (lookTime > 0) {
				lookTime--;
				rotationYaw = (float) (-Math.atan2(lookX - posX, lookZ - posZ) / RADIANS);
			} else if (motionX * motionX + motionZ * motionZ > 1.0E-6D) {
				rotationYaw = (float) (-Math.atan2(motionX, motionZ) / RADIANS);
			}
			rotationPitch = 0;
			rotationYawHead = rotationYaw;
		}
	}

	/**
	 * Only runs another task for babies.
	 */
	private class BabyTask extends EntityAIBase {

		private final EntityAIBase task;

		private BabyTask(EntityAIBase task) {
			this.task = task;
			setMutexBits(task.getMutexBits());
		}

		@Override
		public boolean shouldExecute() {
			return isChild() && task.shouldExecute();
		}

		@Override
		public boolean continueExecuting() {
			return isChild() && task.continueExecuting();
		}

		@Override
		public void startExecuting() {
			task.startExecuting();
		}

		@Override
		public void updateTask() {
			task.updateTask();
		}

		@Override
		public void resetTask() {
			task.resetTask();
		}
	}

	private abstract class BabyFlightTask extends EntityAIBase {

		private BabyFlightTask() {
			setMutexBits(3);
		}

		protected boolean flyAround(int range, int height, double speed) {
			Vec3 target = AquaticMovement.findTarget(EntityHappyGhast.this, range, height, null, 0, pos -> {
				int x = MathHelper.floor_double(pos.xCoord);
				int y = MathHelper.floor_double(pos.yCoord);
				int z = MathHelper.floor_double(pos.zCoord);
				return worldObj.isAirBlock(x, y, z) && isWithinHomeDistance(x, y, z);
			});
			return target != null && getNavigator().tryMoveToXYZ(target.xCoord, target.yCoord, target.zCoord, speed);
		}

		@Override
		public boolean continueExecuting() {
			return isChild() && !getNavigator().noPath();
		}
	}

	private class PanicTask extends BabyFlightTask {

		@Override
		public boolean shouldExecute() {
			return isChild() && (getAITarget() != null || PanicCauses.isAlarmed(EntityHappyGhast.this)) && flyAround(5, 4, 2);
		}
	}

	private class StrollTask extends BabyFlightTask {

		private static final int CHANCE = 2;

		@Override
		public boolean shouldExecute() {
			return isChild() && rand.nextInt(CHANCE) == 0 && flyAround(10, 7, 1);
		}
	}

	private class FollowTask extends EntityAIBase {

		private static final double SPEED = 1.1D;
		private static final double MIN_DISTANCE = 3;
		private static final double MAX_DISTANCE = 16;

		private final Class<? extends EntityLivingBase> type;
		private EntityLivingBase leader;
		private int pathDelay;

		private FollowTask(Class<? extends EntityLivingBase> type) {
			this.type = type;
			setMutexBits(3);
		}

		@Override
		public boolean shouldExecute() {
			if (!isChild()) {
				return false;
			}
			leader = null;
			double nearest = MAX_DISTANCE * MAX_DISTANCE;
			for (Object object : worldObj.getEntitiesWithinAABB(type, boundingBox.expand(MAX_DISTANCE, MAX_DISTANCE, MAX_DISTANCE))) {
				EntityLivingBase entity = (EntityLivingBase) object;
				double distance = getDistanceSqToEntity(entity);
				if (distance < nearest && !entity.isChild() && !entity.isInvisible() && canEntityBeSeen(entity)) {
					nearest = distance;
					leader = entity;
				}
			}
			return leader != null && getGap() > MIN_DISTANCE;
		}

		private double getGap() {
			return getDistanceToEntity(leader) - leader.width / 2;
		}

		@Override
		public boolean continueExecuting() {
			return isChild() && leader.isEntityAlive() && getGap() > MIN_DISTANCE && getGap() < MAX_DISTANCE;
		}

		@Override
		public void startExecuting() {
			pathDelay = 0;
		}

		@Override
		public void updateTask() {
			getLookHelper().setLookPositionWithEntity(leader, 45, 90);
			if (--pathDelay <= 0) {
				pathDelay = 10;
				getNavigator().tryMoveToXYZ(leader.posX, leader.boundingBox.minY + leader.getEyeHeight(), leader.posZ, SPEED);
			}
		}

		@Override
		public void resetTask() {
			leader = null;
			getNavigator().clearPathEntity();
		}
	}

	private class AdultTemptTask extends EntityAIBase {

		private static final double RANGE = 16;
		private static final double STOP_DISTANCE = 7;

		private EntityPlayer player;

		private AdultTemptTask() {
			setMutexBits(3);
		}

		@Override
		public boolean shouldExecute() {
			if (isChild() || isRidden() || staysStill()) {
				return false;
			}
			player = worldObj.getClosestPlayerToEntity(EntityHappyGhast.this, RANGE);
			return player != null && isTempting(player.getHeldItem());
		}

		private boolean isTempting(ItemStack stack) {
			return stack != null && (stack.getItem() == Items.snowball || !hasHarness() && ModItems.HARNESS.isEnabled() && stack.getItem() == ModItems.HARNESS.get());
		}

		@Override
		public void updateTask() {
			((FlightLookHelper) lookHelper).lookAt(player);
			if (getDistanceSqToEntity(player) < STOP_DISTANCE * STOP_DISTANCE) {
				flight.stop();
			} else {
				double part = rand.nextDouble();
				flight.floatTo(posX + (player.posX - posX) * part, posY + (player.boundingBox.minY + player.getEyeHeight() - posY) * part, posZ + (player.posZ - posZ) * part);
			}
		}

		@Override
		public void resetTask() {
			player = null;
			flight.stop();
		}
	}

	/**
	 * Floats around near blocks.
	 */
	private class FloatAroundTask extends EntityAIBase {

		private static final int TRIES = 64;
		private static final int RANGE = 16;
		private static final double MAX_TARGET_DISTANCE = 60;

		private FloatAroundTask() {
			setMutexBits(1);
		}

		@Override
		public boolean shouldExecute() {
			if (isChild() || isRidden() || staysStill()) {
				return false;
			}
			double distance = getDistanceSq(flight.targetX, flight.targetY, flight.targetZ);
			return !flight.hasTarget || distance < 1 || distance > MAX_TARGET_DISTANCE * MAX_TARGET_DISTANCE;
		}

		@Override
		public boolean continueExecuting() {
			return false;
		}

		@Override
		public void startExecuting() {
			double x = posX;
			double y = posY;
			double z = posZ;
			for (int i = 0; i < TRIES; i++) {
				x = posX + (rand.nextFloat() * 2 - 1) * RANGE;
				y = posY + (rand.nextFloat() * 2 - 1) * RANGE;
				z = posZ + (rand.nextFloat() * 2 - 1) * RANGE;
				if (isGoodTarget(MathHelper.floor_double(x), MathHelper.floor_double(y), MathHelper.floor_double(z))) {
					flight.floatTo(x, y, z);
					return;
				}
			}
			// Goes down if there is something below
			int ground = worldObj.getPrecipitationHeight(MathHelper.floor_double(x), MathHelper.floor_double(z));
			flight.floatTo(x, ground > 0 && ground < y ? posY - Math.abs(posY - y) : y, z);
		}

		private boolean isGoodTarget(int x, int y, int z) {
			if (!isWithinHomeDistance(x, y, z) || !worldObj.blockExists(x, 0, z) || !worldObj.isAirBlock(x, y, z)) {
				return false;
			}
			for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
				for (int i = 1; i < RANGE; i++) {
					if (!worldObj.isAirBlock(x + side.offsetX * i, y + side.offsetY * i, z + side.offsetZ * i)) {
						return true;
					}
				}
			}
			return false;
		}
	}
}
