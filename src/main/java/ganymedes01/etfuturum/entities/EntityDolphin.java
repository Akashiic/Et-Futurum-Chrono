package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.core.utils.Utils;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.particle.CustomParticles;
import ganymedes01.etfuturum.command.CommandLocate;
import ganymedes01.etfuturum.entities.ai.AquaticMovement;
import ganymedes01.etfuturum.entities.ai.AquaticPathNavigator;
import ganymedes01.etfuturum.entities.ai.EntityAIMeleeAttack;
import ganymedes01.etfuturum.entities.ai.EntityAISwim;
import ganymedes01.etfuturum.entities.ai.EntityAISwimAway;
import ganymedes01.etfuturum.entities.ai.SlowMotion;
import ganymedes01.etfuturum.entities.ai.SwimmingLookHelper;
import ganymedes01.etfuturum.entities.ai.SwimmingMoveHelper;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.potion.ModPotions;
import ganymedes01.etfuturum.world.map.ExplorationMaps;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.IAnimals;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;

import java.util.List;

public class EntityDolphin extends EntityAgeable implements IAnimals {

	private static final DamageSource DRY_OUT = new DamageSource("dryout").setDamageBypassesArmor();
	private static final float BABY_SCALE = 0.65F;
	private static final float BABY_CHANCE = 0.1F;
	private static final int FULL_AIR = 4800;
	private static final int LOW_AIR = 140;
	private static final int FULL_MOISTNESS = 2400;
	private static final int SPAWN_DEPTH = 13;
	private static final float COLD_OCEAN = 0.4F;
	private static final double WATER_DRAG = 0.9D;
	private static final double TRAIL_SPEED = 0.17D;
	private static final double ITEM_RANGE = 8;
	private static final int THROWN_ITEM_DELAY = 40;
	private static final int SWIM_CHANCE = 4;
	private static final float RADIANS = (float) Math.PI / 180F;

	private final SwimmingMoveHelper swimming;
	private final SlowMotion slowMotion = new SlowMotion();
	private int moistness = FULL_MOISTNESS;
	private boolean dropsCooked;
	private boolean fetchingItem;
	private boolean gotFish;

	public EntityDolphin(World world) {
		super(world);
		setSize(0.9F, 0.6F);
		moveHelper = swimming = new SwimmingMoveHelper(this, 85, 10, 0.02F, 0.1F);
		lookHelper = new SwimmingLookHelper(this, 10);
		navigator = new AquaticPathNavigator(this, world, AquaticPathNavigator.Movement.SWIM);
		tasks.addTask(0, new BreatheTask());
		tasks.addTask(1, new SwimToStructureTask());
		tasks.addTask(2, new SwimWithPlayerTask());
		tasks.addTask(4, new EntityAISwim(this, 1) {
			@Override
			public boolean shouldExecute() {
				return rand.nextInt(SWIM_CHANCE) == 0 && getAttackTarget() == null && !fetchingItem && super.shouldExecute();
			}
		});
		tasks.addTask(4, new EntityAILookIdle(this));
		tasks.addTask(5, new EntityAIWatchClosest(this, EntityPlayer.class, 6));
		tasks.addTask(5, new JumpTask());
		tasks.addTask(6, new EntityAIMeleeAttack(this, 1.2D));
		tasks.addTask(7, new FetchItemTask());
		tasks.addTask(8, new PlayWithItemTask());
		tasks.addTask(8, new FollowBoatTask());
		tasks.addTask(9, new EntityAISwimAway(this, EntityGuardian.class, 8, 1, 1));
		targetTasks.addTask(1, new EntityAIHurtByTarget(this, true));
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(3);
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(10);
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(1.2D);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		setAir(FULL_AIR);
	}

	/**
	 * @return How many ticks it can still be out of the water
	 */
	public int getMoistness() {
		return moistness;
	}

	public void setMoistness(int moistness) {
		this.moistness = moistness;
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setInteger("Moistness", moistness);
		nbt.setBoolean("GotFish", gotFish);
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		moistness = nbt.hasKey("Moistness") ? nbt.getInteger("Moistness") : FULL_MOISTNESS;
		gotFish = nbt.getBoolean("GotFish");
	}

	@Override
	public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
		return AgeableGroupData.join(this, super.onSpawnWithEgg(data), BABY_CHANCE);
	}

	@Override
	public EntityAgeable createChild(EntityAgeable parent) {
		return new EntityDolphin(worldObj);
	}

	@Override
	public void setScaleForAge(boolean child) {
		setScale(child ? BABY_SCALE : 1);
	}

	/**
	 * @return If dolphins live there, which are all oceans that are not cold
	 */
	public static boolean isHome(BiomeGenBase biome) {
		return BiomeDictionary.isBiomeOfType(biome, Type.OCEAN) && !biome.getEnableSnow() && biome.temperature >= COLD_OCEAN
				&& !BiomeDictionary.isBiomeOfType(biome, Type.SNOWY) && !BiomeDictionary.isBiomeOfType(biome, Type.COLD);
	}

	@Override
	public boolean getCanSpawnHere() {
		int x = MathHelper.floor_double(posX);
		int y = MathHelper.floor_double(boundingBox.minY);
		int z = MathHelper.floor_double(posZ);
		int seaLevel = worldObj.provider.getAverageGroundLevel() - 1;
		return y >= seaLevel - SPAWN_DEPTH && y <= seaLevel && isWater(x, y - 1, z) && isWater(x, y, z) && isWater(x, y + 1, z)
				&& worldObj.checkNoEntityCollision(boundingBox) && worldObj.getCollidingBoundingBoxes(this, boundingBox).isEmpty();
	}

	private boolean isWater(int x, int y, int z) {
		return worldObj.getBlock(x, y, z).getMaterial() == Material.water;
	}

	@Override
	public boolean isAIEnabled() {
		return true;
	}

	@Override
	public float getEyeHeight() {
		return isChild() ? 0.09375F : height * 0.5F;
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

	/**
	 * Needed for the sound of swimming.
	 */
	@Override
	protected boolean canTriggerWalking() {
		return isInWater();
	}

	/* Air and moistness */

	@Override
	public void onEntityUpdate() {
		super.onEntityUpdate();
		if (!isInsideOfMaterial(Material.water)) {
			setAir(FULL_AIR);
		}
	}

	@Override
	public void onLivingUpdate() {
		super.onLivingUpdate();
		if (worldObj.isRemote) {
			if (isInWater()) {
				spawnTrail();
			}
			return;
		}
		if (!isEntityAlive()) {
			return;
		}
		if (isWet()) {
			moistness = FULL_MOISTNESS;
		} else {
			dryOut();
		}
		pickUpItem();
	}

	private void dryOut() {
		if (--moistness <= 0) {
			attackEntityFrom(DRY_OUT, 1);
		}
		if (onGround) {
			motionX += (rand.nextFloat() * 2 - 1) * 0.2F;
			motionY += 0.5D;
			motionZ += (rand.nextFloat() * 2 - 1) * 0.2F;
			rotationYaw = rand.nextFloat() * 360;
			onGround = false;
			isAirBorne = true;
		}
	}

	private void spawnTrail() {
		double x = posX - prevPosX;
		double y = posY - prevPosY;
		double z = posZ - prevPosZ;
		if (x * x + y * y + z * z <= TRAIL_SPEED * TRAIL_SPEED) {
			return;
		}
		Vec3 look = getLook(1);
		float sideX = MathHelper.cos(rotationYaw * RADIANS) * 0.3F;
		float sideZ = MathHelper.sin(rotationYaw * RADIANS) * 0.3F;
		float distance = 1.2F - rand.nextFloat() * 0.7F;
		for (int side = -1; side <= 1; side += 2) {
			for (int i = 0; i < 2; i++) {
				CustomParticles.spawnDolphinTrail(worldObj, posX - look.xCoord * distance + sideX * side, boundingBox.minY - look.yCoord,
						posZ - look.zCoord * distance + sideZ * side);
			}
		}
	}

	/* Movement */

	@Override
	protected void updateAITick() {
		slowMotion.restore(this);
	}

	@Override
	public void moveEntityWithHeading(float strafe, float forward) {
		if (isInWater()) {
			accelerate(getAIMoveSpeed());
			moveEntity(motionX, motionY, motionZ);
			motionX *= WATER_DRAG;
			motionY *= WATER_DRAG;
			motionZ *= WATER_DRAG;
			if (getAttackTarget() == null) {
				motionY -= 0.005D;
			}
			AquaticMovement.updateLimbs(this, 4);
		} else {
			super.moveEntityWithHeading(strafe, forward);
		}
		slowMotion.remember(this);
	}

	private void accelerate(float acceleration) {
		float vertical = worldObj.isRemote ? 0 : swimming.getVertical();
		float length = Math.max(MathHelper.sqrt_float(moveForward * moveForward + vertical * vertical), 1);
		moveFlying(0, moveForward / length, acceleration);
		motionY += vertical / length * acceleration;
	}

	/**
	 * Moves a second time in this tick.
	 */
	private void hurry(float acceleration) {
		accelerate(acceleration);
		moveEntity(motionX, motionY, motionZ);
	}

	@Override
	public int getVerticalFaceSpeed() {
		return 1;
	}

	/* Attacks */

	@Override
	public boolean canAttackClass(Class targetClass) {
		return !isChild() && super.canAttackClass(targetClass);
	}

	@Override
	public void setAttackTarget(EntityLivingBase target) {
		super.setAttackTarget(isChild() ? null : target);
	}

	@Override
	public boolean attackEntityAsMob(Entity target) {
		if (!EntityAIMeleeAttack.hit(this, target)) {
			return false;
		}
		playSound(getSound("attack"), 1, 1);
		return true;
	}

	/* Items */

	@Override
	public boolean interact(EntityPlayer player) {
		ItemStack stack = player.getHeldItem();
		if (stack == null || stack.getItem() != Items.fish && stack.getItem() != Items.cooked_fished) {
			return super.interact(player);
		}
		if (!worldObj.isRemote) {
			playSound(getSound("eat"), 1, 1);
			if (isChild()) {
				addGrowth(-getGrowingAge() / 20 / 10);
				Utils.spawnHappyParticles(this, 7, 0.2D, 0.01D);
			} else {
				gotFish = true;
			}
			if (!player.capabilities.isCreativeMode && --stack.stackSize <= 0) {
				player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
			}
		}
		return true;
	}

	@SuppressWarnings("unchecked")
	private void pickUpItem() {
		if (getHeldItem() != null || !worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing")) {
			return;
		}
		for (EntityItem item : (List<EntityItem>) worldObj.getEntitiesWithinAABB(EntityItem.class, boundingBox.expand(1, 0, 1))) {
			ItemStack stack = item.getEntityItem();
			if (!item.isDead && item.delayBeforeCanPickup <= 0 && stack != null && stack.stackSize > 0) {
				onItemPickup(item, stack.stackSize);
				setCurrentItemOrArmor(0, stack);
				equipmentDropChances[0] = 2;
				item.setDead();
				return;
			}
		}
	}

	/**
	 * Throws the item it holds away.
	 *
	 * @return If there was one
	 */
	private boolean throwItem() {
		ItemStack stack = getHeldItem();
		if (stack == null) {
			return false;
		}
		setCurrentItemOrArmor(0, null);
		EntityItem item = new EntityItem(worldObj, posX, boundingBox.minY + getEyeHeight() - 0.3D, posZ, stack);
		item.delayBeforeCanPickup = THROWN_ITEM_DELAY;
		float angle = rand.nextFloat() * (float) Math.PI * 2;
		float spread = 0.02F * rand.nextFloat();
		float yaw = rotationYaw * RADIANS;
		float pitch = rotationPitch * RADIANS;
		item.motionX = -0.3F * MathHelper.sin(yaw) * MathHelper.cos(pitch) + MathHelper.cos(angle) * spread;
		item.motionY = 0.45F * MathHelper.sin(pitch);
		item.motionZ = 0.3F * MathHelper.cos(yaw) * MathHelper.cos(pitch) + MathHelper.sin(angle) * spread;
		worldObj.spawnEntityInWorld(item);
		return true;
	}

	@Override
	public void onDeath(DamageSource source) {
		dropsCooked = isBurning() || source.getSourceOfDamage() instanceof EntityLivingBase attacker && EnchantmentHelper.getFireAspectModifier(attacker) > 0;
		if (!worldObj.isRemote) {
			throwItem();
		}
		super.onDeath(source);
	}

	@Override
	protected Item getDropItem() {
		return Items.fish;
	}

	@Override
	protected void dropFewItems(boolean hitByPlayer, int looting) {
		int count = rand.nextInt(2) + rand.nextInt(looting + 1);
		if (count > 0) {
			dropItem(dropsCooked ? Items.cooked_fished : Items.fish, count);
		}
	}

	@Override
	protected int getExperiencePoints(EntityPlayer player) {
		return 1 + rand.nextInt(3);
	}

	/* Sounds */

	@Override
	public int getTalkInterval() {
		return 120;
	}

	private static String getSound(String name) {
		return Reference.MCAssetVer + ":entity.dolphin." + name;
	}

	@Override
	protected String getLivingSound() {
		return getSound(isInWater() ? "ambient_water" : "ambient");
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

	/**
	 * Swims to the surface in time.
	 */
	private class BreatheTask extends EntityAIBase {

		private static final int MAX_HEIGHT = 8;
		private static final int PATH_INTERVAL = 10;

		private int ticks;

		private BreatheTask() {
			setMutexBits(3);
		}

		@Override
		public boolean shouldExecute() {
			return getAir() < LOW_AIR;
		}

		@Override
		public boolean isInterruptible() {
			return false;
		}

		@Override
		public void startExecuting() {
			ticks = 0;
		}

		@Override
		public void updateTask() {
			if (ticks++ % PATH_INTERVAL == 0) {
				swimUp();
			}
			hurry(0.02F);
			int x = MathHelper.floor_double(posX);
			int y = MathHelper.floor_double(boundingBox.minY + getEyeHeight());
			int z = MathHelper.floor_double(posZ);
			// The path ends in the highest block of water, where the blowhole is still below the surface
			if (isWater(x, y, z) && givesAir(x, y + 1, z)) {
				motionY = Math.max(motionY, 0.1D);
			}
		}

		private void swimUp() {
			int x = MathHelper.floor_double(posX);
			int y = MathHelper.floor_double(boundingBox.minY);
			int z = MathHelper.floor_double(posZ);
			for (int height = 0; height <= MAX_HEIGHT; height++) {
				for (int offsetX = -1; offsetX <= 1; offsetX++) {
					for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
						if (givesAir(x + offsetX, y + height, z + offsetZ)) {
							getNavigator().tryMoveToXYZ(x + offsetX + 0.5D, y + height, z + offsetZ + 0.5D, 1);
							return;
						}
					}
				}
			}
			getNavigator().tryMoveToXYZ(posX, posY + MAX_HEIGHT, posZ, 1);
		}

		private boolean givesAir(int x, int y, int z) {
			Block block = worldObj.getBlock(x, y, z);
			return !block.getMaterial().isLiquid() && block.getBlocksMovement(worldObj, x, y, z);
		}
	}

	/**
	 * Leads players to a shipwreck or to ruins in the ocean after it was fed.
	 */
	private class SwimToStructureTask extends EntityAIBase {

		private static final int MIN_AIR = 100;
		/** In cells of the grid of the structures. */
		private static final int SEARCH_RADIUS = 50;
		private static final int ARRIVED = 4;
		private static final int NEXT_POSITION = 12;
		private static final int PARTICLE_CHANCE = 40;
		private static final int INTERVAL = 2;
		private static final double SPEED = 1.3D;

		private int[] structure;
		private Vec3 position;
		private boolean stuck;

		private SwimToStructureTask() {
			setMutexBits(3);
		}

		private int[] findStructure() {
			int x = MathHelper.floor_double(posX);
			int y = MathHelper.floor_double(boundingBox.minY);
			int z = MathHelper.floor_double(posZ);
			int[] nearest = CommandLocate.findNearest("shipwreck", worldObj, x, z);
			for (String name : new String[]{"shipwreck", "shipwreck_beached", "ocean_ruin_cold", "ocean_ruin_warm"}) {
				int[] found = ExplorationMaps.findStructure(worldObj, name, x, y, z, SEARCH_RADIUS, false);
				if (found != null && (nearest == null || getDistanceSq(found[0], posY, found[1]) < getDistanceSq(nearest[0], posY, nearest[1]))) {
					nearest = found;
				}
			}
			return nearest;
		}

		private boolean hasArrived() {
			return getDistanceSq(structure[0] + 0.5D, posY, structure[1] + 0.5D) < ARRIVED * ARRIVED;
		}

		@Override
		public boolean shouldExecute() {
			return gotFish && getAir() >= MIN_AIR;
		}

		@Override
		public boolean continueExecuting() {
			return structure != null && !stuck && getAir() >= MIN_AIR && !hasArrived();
		}

		@Override
		public boolean isInterruptible() {
			return false;
		}

		@Override
		public void startExecuting() {
			stuck = false;
			position = null;
			getNavigator().clearPathEntity();
			int[] found = findStructure();
			if (found == null) {
				stuck = true;
			} else {
				structure = found;
				Utils.spawnHappyParticles(EntityDolphin.this, 7, 0.2D, 0.01D);
			}
		}

		@Override
		public void resetTask() {
			if (structure == null || stuck || hasArrived()) {
				gotFish = false;
			}
		}

		@Override
		public void updateTask() {
			if (ticksExisted % INTERVAL != 0) {
				return;
			}
			boolean isNear = position != null && getDistanceSq(position.xCoord, position.yCoord, position.zCoord) < NEXT_POSITION * NEXT_POSITION;
			if (structure == null || !isNear && !getNavigator().noPath()) {
				return;
			}
			position = findPosition();
			if (position == null) {
				stuck = true;
				return;
			}
			getLookHelper().setLookPosition(position.xCoord, position.yCoord, position.zCoord, 21, 1);
			getNavigator().tryMoveToXYZ(position.xCoord, position.yCoord, position.zCoord, SPEED);
			if (rand.nextInt(PARTICLE_CHANCE) == 0) {
				Utils.spawnHappyParticles(EntityDolphin.this, 7, 0.2D, 0.01D);
			}
		}

		private Vec3 findPosition() {
			Vec3 towards = Vec3.createVectorHelper(structure[0] + 0.5D, posY, structure[1] + 0.5D);
			Vec3 found = findPosition(16, 1, towards, Math.PI / 8);
			if (found == null) {
				found = findPosition(8, 4, towards, Math.PI / 2);
			}
			return found == null ? findPosition(8, 5, towards, Math.PI / 2) : found;
		}

		private Vec3 findPosition(int range, int height, Vec3 towards, double maxAngle) {
			return AquaticMovement.findTarget(EntityDolphin.this, range, height, towards, maxAngle, place -> AquaticMovement.isWater(worldObj, place));
		}
	}

	/**
	 * Remembers where something was, because the server doesn't know the speed of players.
	 */
	private class MovementTracker {

		private static final int TIMEOUT = 20;

		private Entity tracked;
		private double x, z;
		private int lastMovement;

		private boolean isMoving(Entity entity) {
			if (entity != tracked) {
				tracked = entity;
				lastMovement = ticksExisted - TIMEOUT;
			} else if (Math.abs(entity.posX - x) > 0.01D || Math.abs(entity.posZ - z) > 0.01D) {
				lastMovement = ticksExisted;
			}
			x = entity.posX;
			z = entity.posZ;
			return ticksExisted - lastMovement < TIMEOUT;
		}
	}

	/**
	 * Follows players that swim, and makes them faster.
	 */
	private class SwimWithPlayerTask extends EntityAIBase {

		private static final double SPEED = 4;
		private static final double RANGE = 10;
		private static final double MAX_DISTANCE = 16;
		private static final double MIN_DISTANCE = 2.5D;
		private static final int GRACE_TICKS = 100;

		private final MovementTracker movement = new MovementTracker();
		private EntityPlayer player;

		private SwimWithPlayerTask() {
			setMutexBits(3);
		}

		private boolean isSwimming() {
			return player.isEntityAlive() && player.isInWater() && !player.isRiding() && !player.capabilities.isFlying && movement.isMoving(player);
		}

		private void giveGrace() {
			if (ModPotions.dolphinsGrace != null) {
				player.addPotionEffect(new PotionEffect(ModPotions.dolphinsGrace.id, GRACE_TICKS));
			}
		}

		@Override
		public boolean shouldExecute() {
			player = worldObj.getClosestPlayerToEntity(EntityDolphin.this, RANGE);
			return player != null && isSwimming() && getAttackTarget() != player;
		}

		@Override
		public boolean continueExecuting() {
			return isSwimming() && getDistanceSqToEntity(player) < MAX_DISTANCE * MAX_DISTANCE;
		}

		@Override
		public void startExecuting() {
			giveGrace();
		}

		@Override
		public void resetTask() {
			player = null;
			getNavigator().clearPathEntity();
		}

		@Override
		public void updateTask() {
			getLookHelper().setLookPositionWithEntity(player, 21, 1);
			if (getDistanceSqToEntity(player) < MIN_DISTANCE * MIN_DISTANCE) {
				getNavigator().clearPathEntity();
			} else if (ticksExisted % 4 == 0 || getNavigator().noPath()) {
				getNavigator().tryMoveToEntityLiving(player, SPEED);
			}
			if (rand.nextInt(6) == 0) {
				giveGrace();
			}
		}
	}

	/**
	 * Jumps out of the water when there is enough space in front of it.
	 */
	private class JumpTask extends EntityAIBase {

		private static final int CHANCE = 4;
		private static final double MIN_SPEED = 0.03D;

		private boolean inWaterAgain;

		private JumpTask() {
			setMutexBits(5);
		}

		private int getStepX() {
			return -Math.round(MathHelper.sin(getDirection()));
		}

		private int getStepZ() {
			return Math.round(MathHelper.cos(getDirection()));
		}

		private float getDirection() {
			return (MathHelper.floor_double(rotationYaw / 90 + 0.5D) & 3) * (float) Math.PI / 2;
		}

		@Override
		public boolean shouldExecute() {
			if (rand.nextInt(CHANCE) != 0) {
				return false;
			}
			for (int step = 0; step <= 7; step++) {
				if (step != 2 && step != 3 && !isClear(step)) {
					return false;
				}
			}
			return true;
		}

		private boolean isClear(int step) {
			int x = MathHelper.floor_double(posX) + getStepX() * step;
			int y = MathHelper.floor_double(boundingBox.minY);
			int z = MathHelper.floor_double(posZ) + getStepZ() * step;
			return isWater(x, y, z) && worldObj.isAirBlock(x, y + 1, z) && worldObj.isAirBlock(x, y + 2, z);
		}

		@Override
		public boolean continueExecuting() {
			boolean landed = motionY * motionY < MIN_SPEED && rotationPitch != 0 && Math.abs(rotationPitch) < 10 && isInWater();
			return !landed && !onGround;
		}

		@Override
		public boolean isInterruptible() {
			return false;
		}

		@Override
		public void startExecuting() {
			motionX += getStepX() * 0.6D;
			motionY += 0.7D;
			motionZ += getStepZ() * 0.6D;
			isAirBorne = true;
			inWaterAgain = false;
			getNavigator().clearPathEntity();
		}

		@Override
		public void resetTask() {
			rotationPitch = 0;
		}

		@Override
		public void updateTask() {
			if (!inWaterAgain && isWater(MathHelper.floor_double(posX), MathHelper.floor_double(boundingBox.minY), MathHelper.floor_double(posZ))) {
				inWaterAgain = true;
				playSound(getSound("jump"), 1, 1);
			}
			if (motionY * motionY < MIN_SPEED && rotationPitch != 0) {
				rotationPitch *= 0.8F;
			} else {
				rotationPitch = (float) (Math.atan2(-motionY, Math.sqrt(motionX * motionX + motionZ * motionZ)) / RADIANS);
			}
		}
	}

	private class FetchItemTask extends EntityAIBase {

		private static final double SPEED = 1.2D;
		private static final int MAX_COOLDOWN = 100;
		private static final int PATH_INTERVAL = 5;

		private int cooldownEnd;

		private FetchItemTask() {
			setMutexBits(1);
		}

		@SuppressWarnings("unchecked")
		private EntityItem findItem() {
			for (EntityItem item : (List<EntityItem>) worldObj.getEntitiesWithinAABB(EntityItem.class, boundingBox.expand(ITEM_RANGE, ITEM_RANGE, ITEM_RANGE))) {
				if (!item.isDead && item.delayBeforeCanPickup <= 0 && AquaticMovement.isTouchingWater(item)) {
					return item;
				}
			}
			return null;
		}

		private void swimTo(EntityItem item) {
			if (item != null) {
				getNavigator().tryMoveToXYZ(item.posX, item.posY, item.posZ, SPEED);
			}
		}

		@Override
		public boolean shouldExecute() {
			return ticksExisted >= cooldownEnd && findItem() != null;
		}

		@Override
		public void startExecuting() {
			fetchingItem = true;
			swimTo(findItem());
			playSound(getSound("play"), 1, 1);
			cooldownEnd = 0;
		}

		@Override
		public void updateTask() {
			if (ticksExisted % PATH_INTERVAL == 0) {
				swimTo(findItem());
			}
		}

		@Override
		public void resetTask() {
			fetchingItem = false;
			if (throwItem()) {
				cooldownEnd = ticksExisted + rand.nextInt(MAX_COOLDOWN);
			}
		}
	}

	private class PlayWithItemTask extends EntityAIBase {

		@Override
		public boolean shouldExecute() {
			return getHeldItem() != null;
		}

		@Override
		public void updateTask() {
			throwItem();
		}

		@Override
		public void resetTask() {
			throwItem();
		}
	}

	/**
	 * Swims behind a boat until it is near, and then in front of it.
	 */
	private class FollowBoatTask extends EntityAIBase {

		private static final double RANGE = 5;
		private static final int PATH_INTERVAL = 10;

		private final MovementTracker movement = new MovementTracker();
		private EntityPlayer player;
		private boolean isInFront;
		private int pathDelay;

		private boolean isMovingBoat() {
			Entity vehicle = player.ridingEntity;
			return (vehicle instanceof EntityBoat || vehicle instanceof EntityNewBoat || vehicle instanceof EntityAbstractNautilus nautilus && nautilus.isSaddled())
					&& movement.isMoving(vehicle);
		}

		@Override
		public boolean shouldExecute() {
			player = isInWater() ? worldObj.getClosestPlayerToEntity(EntityDolphin.this, RANGE) : null;
			return player != null && isMovingBoat();
		}

		@Override
		public boolean continueExecuting() {
			return player.isEntityAlive() && isMovingBoat();
		}

		@Override
		public void startExecuting() {
			isInFront = false;
			pathDelay = 0;
		}

		@Override
		public void resetTask() {
			player = null;
		}

		@Override
		public void updateTask() {
			hurry(isInFront ? 0.01F : 0.015F);
			if (--pathDelay > 0) {
				return;
			}
			pathDelay = PATH_INTERVAL;
			Entity boat = player.ridingEntity;
			float yaw = player.rotationYaw * RADIANS;
			int distance = isInFront ? 10 : -1;
			getNavigator().tryMoveToXYZ(boat.posX - MathHelper.sin(yaw) * distance, MathHelper.floor_double(boat.posY) - 1, boat.posZ + MathHelper.cos(yaw) * distance, 1);
			float distanceToPlayer = getDistanceToEntity(player);
			if (isInFront ? distanceToPlayer > 12 : distanceToPlayer < 4) {
				isInFront = !isInFront;
				pathDelay = 0;
			}
		}
	}
}
