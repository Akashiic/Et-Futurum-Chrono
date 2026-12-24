package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.core.utils.helpers.BlockPos;
import ganymedes01.etfuturum.entities.ai.AquaticMovement;
import ganymedes01.etfuturum.entities.ai.AquaticPathNavigator;
import ganymedes01.etfuturum.entities.ai.EntityAIBreakTurtleEgg;
import ganymedes01.etfuturum.entities.ai.EntityAIMeleeAttack;
import ganymedes01.etfuturum.entities.ai.EntityAIMoveToBlock;
import ganymedes01.etfuturum.entities.ai.EntityAITargetAround;
import ganymedes01.etfuturum.entities.ai.SlowMotion;
import ganymedes01.etfuturum.items.ItemTrident;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIArrowAttack;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;

import java.util.Random;

/**
 * A zombie that lives in water. By day it stays there and only attacks who is in the water too, at night it swims up and goes ashore.
 */
public class EntityDrowned extends EntityZombie implements IRangedAttackMob, ITridentUser {

	private static final int FLAGS = 16;
	private static final int FLAG_SWIMMING = 1;
	private static final int FLAG_AIMING = 2;
	private static final int FLAG_CONVERTING = 4;
	private static final int FLAG_NAUTILUS_SHELL = 8;

	private static final float SWIM_ACCELERATION = 0.01F;
	private static final float WALK_ACCELERATION = 0.02F;
	private static final double WALK_DRAG = 0.8D;
	private static final double WATER_GRAVITY = 0.005D;
	private static final float SWIM_POSE_STEP = 0.09F;

	private static final float THROW_SPEED = 1.6F;
	private static final int THROW_INTERVAL = 40;
	private static final float THROW_RANGE = 10;
	private static final float NAUTILUS_SHELL_CHANCE = 0.03F;

	private static final int RIVER_SPAWN_CHANCE = 15;
	private static final int OCEAN_SPAWN_CHANCE = 40;
	private static final int OCEAN_SPAWN_DEPTH = 5;

	private final SlowMotion slowMotion = new SlowMotion();
	private boolean searchingForLand;
	private boolean goingAshore;
	private float swimAmount;
	private float prevSwimAmount;
	private boolean isNatural;

	public EntityDrowned(World world) {
		super(world);
		stepHeight = 1;
		moveHelper = new DrownedMoveHelper();
		navigator = new AquaticPathNavigator(this, world, AquaticPathNavigator.Movement.WALK);

		tasks.taskEntries.clear();
		tasks.addTask(1, new GoToWaterTask());
		tasks.addTask(2, new TridentAttackTask());
		tasks.addTask(2, new AttackTask());
		if (ModBlocks.TURTLE_EGG.isEnabled()) {
			tasks.addTask(4, new EntityAIBreakTurtleEgg(this, 1));
		}
		tasks.addTask(5, new GoToBeachTask());
		tasks.addTask(6, new SwimUpTask());
		tasks.addTask(7, new EntityAIWander(this, 1));
		tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 8));
		tasks.addTask(8, new EntityAILookIdle(this));

		targetTasks.taskEntries.clear();
		targetTasks.addTask(1, new EntityAIHurtByTarget(this, true) {
			@Override
			public boolean shouldExecute() {
				return !(getAITarget() instanceof EntityDrowned) && super.shouldExecute();
			}
		});
		addTarget(2, EntityPlayer.class, 10, true, this::isRightTarget);
		addTarget(3, EntityVillager.class, 10, false, target -> true);
		addTarget(3, EntityIronGolem.class, 10, true, target -> true);
		addTarget(3, EntityAxolotl.class, 10, true, target -> true);
		addTarget(5, EntityTurtle.class, 10, true, target -> ((EntityTurtle) target).isChild() && !target.isInWater());
	}

	/**
	 * Creates one that comes from neither a spawn egg nor a mob spawner, so it can have a mount.
	 */
	public static EntityDrowned createNatural(World world) {
		EntityDrowned drowned = new EntityDrowned(world);
		drowned.isNatural = true;
		return drowned;
	}

	private void addTarget(int priority, Class<? extends EntityLivingBase> type, int chance, boolean needsSight, IEntitySelector selector) {
		targetTasks.addTask(priority, new EntityAITargetAround(this, type, chance, needsSight, selector));
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(35);
		// The ones that EntityZombie calls for help are always normal zombies, so it never does, also with the bonus of leaders
		getEntityAttribute(field_110186_bp).setBaseValue(-1);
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

	public boolean isSwimming() {
		return getMobFlag(FLAG_SWIMMING);
	}

	@Override
	public boolean isAimingTrident() {
		return getMobFlag(FLAG_AIMING);
	}

	/**
	 * @return If powder snow is about to turn it into a zombie
	 */
	public boolean isTurningIntoZombie() {
		return getMobFlag(FLAG_CONVERTING);
	}

	/**
	 * Mobs of this version have only one hand for items, so the shell is no real equipment.
	 */
	public boolean hasNautilusShell() {
		return getMobFlag(FLAG_NAUTILUS_SHELL);
	}

	public void setHasNautilusShell(boolean hasShell) {
		setMobFlag(FLAG_NAUTILUS_SHELL, hasShell);
	}

	/**
	 * @return How much of the swimming pose it has, from 0 to 1
	 */
	public float getSwimAmount(float partialTicks) {
		return prevSwimAmount + (swimAmount - prevSwimAmount) * partialTicks;
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setBoolean("NautilusShell", hasNautilusShell());
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		setHasNautilusShell(nbt.getBoolean("NautilusShell"));
	}

	@Override
	public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
		data = super.onSpawnWithEgg(data);
		setVillager(false);
		if (ModItems.NAUTILUS_SHELL.isEnabled() && rand.nextFloat() < NAUTILUS_SHELL_CHANCE) {
			setHasNautilusShell(true);
		}
		if (isNatural && ConfigEntities.enableNautilus && !isChild() && getHeldItem() != null && getHeldItem().getItem() instanceof ItemTrident && rand.nextInt(2) == 0
				&& !isRiver(worldObj.getBiomeGenForCoords(MathHelper.floor_double(posX), MathHelper.floor_double(posZ)))) {
			mountZombieNautilus();
		}
		return data;
	}

	private void mountZombieNautilus() {
		EntityZombieNautilus nautilus = new EntityZombieNautilus(worldObj);
		nautilus.setLocationAndAngles(posX, posY, posZ, rotationYaw, 0);
		nautilus.onSpawnWithEgg(null);
		if (worldObj.spawnEntityInWorld(nautilus)) {
			mountEntity(nautilus);
		}
	}

	/**
	 * They never wear armor when they spawn.
	 */
	@Override
	protected void addRandomArmor() {
		if (rand.nextInt(10) == 0) {
			if (rand.nextInt(16) >= 10) {
				setCurrentItemOrArmor(0, new ItemStack(Items.fishing_rod));
			} else if (ModItems.TRIDENT.isEnabled()) {
				setCurrentItemOrArmor(0, ModItems.TRIDENT.newItemStack());
			}
		}
	}

	/**
	 * They don't break doors.
	 */
	@Override
	public void func_146070_a/*setCanBreakDoors*/(boolean canBreakDoors) {
	}

	private static boolean isRiver(BiomeGenBase biome) {
		return BiomeDictionary.isBiomeOfType(biome, Type.RIVER);
	}

	public static boolean isHome(BiomeGenBase biome) {
		return isRiver(biome) || BiomeDictionary.isBiomeOfType(biome, Type.OCEAN);
	}

	/**
	 * What only counts if it spawns without a mob spawner.
	 */
	public static boolean canSpawnNaturally(World world, int x, int y, int z) {
		if (world.getBlock(x, y - 1, z).getMaterial() != Material.water) {
			return false;
		}
		Random random = world.rand;
		if (isRiver(world.getBiomeGenForCoords(x, z))) {
			return random.nextInt(RIVER_SPAWN_CHANCE) == 0;
		}
		return y < getSeaLevel(world) - OCEAN_SPAWN_DEPTH && random.nextInt(OCEAN_SPAWN_CHANCE) == 0;
	}

	private static int getSeaLevel(World world) {
		return world.provider.getAverageGroundLevel() - 1;
	}

	@Override
	public boolean getCanSpawnHere() {
		return worldObj.difficultySetting.getDifficultyId() > 0 && isValidLightLevel() && worldObj.checkNoEntityCollision(boundingBox)
				&& worldObj.getCollidingBoundingBoxes(this, boundingBox).isEmpty();
	}

	@Override
	public boolean canBreatheUnderwater() {
		return true;
	}

	@Override
	public double getYOffset() {
		return super.getYOffset() - (isChild() ? 0 : 0.6D);
	}

	@Override
	public boolean isPushedByWater() {
		return !isSwimming();
	}

	/**
	 * By day they only attack what is in the water.
	 */
	private boolean isRightTarget(Entity target) {
		return !worldObj.isDaytime() || target.isInWater();
	}

	private boolean isUnderwater() {
		return isInsideOfMaterial(Material.water);
	}

	private boolean wantsToSwim() {
		return searchingForLand || goingAshore || getAttackTarget() != null && getAttackTarget().isInWater();
	}

	@Override
	public void onUpdate() {
		super.onUpdate();
		prevSwimAmount = swimAmount;
		swimAmount = MathHelper.clamp_float(swimAmount + (isSwimming() && !isRiding() ? SWIM_POSE_STEP : -SWIM_POSE_STEP), 0, 1);
		if (worldObj.isRemote) {
			return;
		}
		if (MobConversion.FREEZING.tick(this)) {
			if (MobConversion.convert(this, new EntityZombie(worldObj), "entity.drowned.converted_to_zombie") && hasNautilusShell() && ModItems.NAUTILUS_SHELL.isEnabled()) {
				dropItem(ModItems.NAUTILUS_SHELL.get(), 1);
			}
			return;
		}
		setMobFlag(FLAG_CONVERTING, MobConversion.FREEZING.isConverting(this));
		setMobFlag(FLAG_SWIMMING, isEntityAlive() && isUnderwater() && wantsToSwim());
	}

	@Override
	protected void updateAITick() {
		slowMotion.restore(this);
	}

	@Override
	public void moveEntityWithHeading(float strafe, float forward) {
		if (!isInWater()) {
			super.moveEntityWithHeading(strafe, forward);
		} else if (isUnderwater() && wantsToSwim()) {
			AquaticMovement.swim(this, strafe, 0, forward, SWIM_ACCELERATION);
		} else {
			walkInWater(strafe, forward);
		}
		slowMotion.remember(this);
	}

	private void walkInWater(float strafe, float forward) {
		double y = posY;
		moveFlying(strafe, forward, WALK_ACCELERATION);
		moveEntity(motionX, motionY, motionZ);
		motionX *= WALK_DRAG;
		motionY = motionY * WALK_DRAG - WATER_GRAVITY;
		motionZ *= WALK_DRAG;
		if (isCollidedHorizontally && isOffsetPositionInLiquid(motionX, motionY + 0.6D - posY + y, motionZ)) {
			motionY = 0.3D;
		}
		AquaticMovement.updateLimbs(this, 4);
	}

	/**
	 * Throws a trident, the drowned keeps its own.
	 */
	@Override
	public void attackEntityWithRangedAttack(EntityLivingBase target, float power) {
		ItemStack held = getHeldItem();
		ItemStack stack = held != null && held.getItem() instanceof ItemTrident ? held.copy() : ModItems.TRIDENT.newItemStack();
		EntityThrownTrident trident = new EntityThrownTrident(worldObj, this, stack, THROW_SPEED);
		double x = target.posX - posX;
		double y = target.boundingBox.minY + target.height / 3 - trident.posY;
		double z = target.posZ - posZ;
		trident.setThrowableHeading(x, y + Math.sqrt(x * x + z * z) * 0.2D, z, THROW_SPEED, 14 - worldObj.difficultySetting.getDifficultyId() * 4);
		playSound(getSound("shoot"), 1, 1 / (rand.nextFloat() * 0.4F + 0.8F));
		worldObj.spawnEntityInWorld(trident);
	}

	@Override
	protected void dropFewItems(boolean hitByPlayer, int looting) {
		int count = rand.nextInt(3) + rand.nextInt(looting + 1);
		if (count > 0) {
			dropItem(Items.rotten_flesh, count);
		}
		if (hitByPlayer && ModItems.COPPER_INGOT.isEnabled() && rand.nextFloat() < 0.11F + looting * 0.02F) {
			dropItem(ModItems.COPPER_INGOT.get(), 1);
		}
	}

	@Override
	protected void dropRareDrop(int looting) {
	}

	@Override
	protected void dropEquipment(boolean hitByPlayer, int looting) {
		super.dropEquipment(hitByPlayer, looting);
		if (hasNautilusShell() && ModItems.NAUTILUS_SHELL.isEnabled()) {
			dropItem(ModItems.NAUTILUS_SHELL.get(), 1);
		}
	}

	private static String getSound(String name) {
		return Reference.MCAssetVer + ":entity.drowned." + name;
	}

	private String getSoundForPlace(String name) {
		return getSound(isInWater() ? name + "_water" : name);
	}

	@Override
	protected String getLivingSound() {
		return getSoundForPlace("ambient");
	}

	@Override
	protected String getHurtSound() {
		return getSoundForPlace("hurt");
	}

	@Override
	protected String getDeathSound() {
		return getSoundForPlace("death");
	}

	@Override
	protected String getSwimSound() {
		return getSound("swim");
	}

	@Override
	protected void func_145780_a/*playStepSound*/(int x, int y, int z, Block block) {
		playSound(getSound("step"), 0.15F, 1);
	}

	@Override
	public ItemStack getPickedResult(MovingObjectPosition target) {
		return ModEntityList.getEggFromEntity(this);
	}

	private class DrownedMoveHelper extends EntityMoveHelper {

		private DrownedMoveHelper() {
			super(EntityDrowned.this);
		}

		@Override
		public void onUpdateMoveHelper() {
			if (!wantsToSwim() || !isInWater()) {
				if (!onGround) {
					motionY -= 0.008D;
				}
				super.onUpdateMoveHelper();
				return;
			}
			if (searchingForLand || goingAshore || getAttackTarget() != null && getAttackTarget().boundingBox.minY > boundingBox.minY) {
				motionY += 0.002D;
			}
			double x = posX - EntityDrowned.this.posX;
			double y = posY - boundingBox.minY;
			double z = posZ - EntityDrowned.this.posZ;
			double distance = Math.sqrt(x * x + y * y + z * z);
			if (getNavigator().noPath() || distance < 1.0E-5D) {
				setAIMoveSpeed(0);
				return;
			}
			float yaw = (float) (Math.atan2(z, x) * 180 / Math.PI) - 90;
			rotationYaw += MathHelper.clamp_float(MathHelper.wrapAngleTo180_float(yaw - rotationYaw), -90, 90);
			renderYawOffset = rotationYaw;
			float targetSpeed = (float) (speed * getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue());
			float newSpeed = getAIMoveSpeed() + (targetSpeed - getAIMoveSpeed()) * 0.125F;
			setAIMoveSpeed(newSpeed);
			motionX += newSpeed * x * 0.005D;
			motionY += newSpeed * y / distance * 0.1D;
			motionZ += newSpeed * z * 0.005D;
		}
	}

	private class TridentAttackTask extends EntityAIArrowAttack {

		private TridentAttackTask() {
			super(EntityDrowned.this, 1, THROW_INTERVAL, THROW_RANGE);
		}

		private boolean canThrow() {
			return getHeldItem() != null && getHeldItem().getItem() instanceof ItemTrident && getAttackTarget() != null && getAttackTarget().isEntityAlive();
		}

		@Override
		public boolean shouldExecute() {
			return canThrow() && super.shouldExecute();
		}

		@Override
		public boolean continueExecuting() {
			return canThrow() && super.continueExecuting();
		}

		@Override
		public void startExecuting() {
			super.startExecuting();
			setMobFlag(FLAG_AIMING, true);
		}

		@Override
		public void resetTask() {
			super.resetTask();
			setMobFlag(FLAG_AIMING, false);
		}
	}

	private class AttackTask extends EntityAIMeleeAttack {

		private AttackTask() {
			super(EntityDrowned.this, 1);
		}

		@Override
		public boolean shouldExecute() {
			return getAttackTarget() != null && isRightTarget(getAttackTarget()) && super.shouldExecute();
		}

		@Override
		public boolean continueExecuting() {
			return super.continueExecuting() && isRightTarget(getAttackTarget());
		}
	}

	private class GoToWaterTask extends EntityAIBase {

		private static final int TRIES = 10;

		private Vec3 destination;

		private GoToWaterTask() {
			setMutexBits(1);
		}

		@Override
		public boolean shouldExecute() {
			if (!worldObj.isDaytime() || isInWater()) {
				return false;
			}
			destination = findWater();
			return destination != null;
		}

		private Vec3 findWater() {
			for (int i = 0; i < TRIES; i++) {
				int x = MathHelper.floor_double(posX) + rand.nextInt(20) - 10;
				int y = MathHelper.floor_double(boundingBox.minY) + 2 - rand.nextInt(8);
				int z = MathHelper.floor_double(posZ) + rand.nextInt(20) - 10;
				if (worldObj.blockExists(x, y, z) && worldObj.getBlock(x, y, z).getMaterial() == Material.water) {
					return Vec3.createVectorHelper(x + 0.5D, y, z + 0.5D);
				}
			}
			return null;
		}

		@Override
		public boolean continueExecuting() {
			return !getNavigator().noPath();
		}

		@Override
		public void startExecuting() {
			getNavigator().tryMoveToXYZ(destination.xCoord, destination.yCoord, destination.zCoord, 1);
		}
	}

	private class GoToBeachTask extends EntityAIMoveToBlock {

		private GoToBeachTask() {
			super(EntityDrowned.this, 1, 8, 2);
		}

		@Override
		public boolean shouldExecute() {
			// The shore is out of its reach from further down. Counts three at a time because this is only asked in every third tick.
			runDelay = Math.max(runDelay - 3, 0);
			return runDelay == 0 && !worldObj.isDaytime() && isInWater() && boundingBox.minY >= getSeaLevel(worldObj) - 2 && super.shouldExecute();
		}

		@Override
		public void startExecuting() {
			goingAshore = true;
			super.startExecuting();
		}

		@Override
		public void resetTask() {
			goingAshore = false;
		}

		@Override
		protected boolean shouldMoveTo(World world, BlockPos pos) {
			int x = pos.getX();
			int y = pos.getY();
			int z = pos.getZ();
			return world.blockExists(x, y, z) && world.isAirBlock(x, y + 1, z) && world.isAirBlock(x, y + 2, z) && World.doesBlockHaveSolidTopSurface(world, x, y, z);
		}
	}

	private class SwimUpTask extends EntityAIBase {

		private static final int COOLDOWN = 40;

		private boolean stuck;
		private int nextTry;

		@Override
		public boolean shouldExecute() {
			return ticksExisted >= nextTry && !goingAshore && !worldObj.isDaytime() && isInWater() && boundingBox.minY < getSeaLevel(worldObj) - 2;
		}

		@Override
		public boolean continueExecuting() {
			return !stuck && shouldExecute();
		}

		@Override
		public void startExecuting() {
			searchingForLand = true;
			stuck = false;
		}

		@Override
		public void resetTask() {
			searchingForLand = false;
		}

		@Override
		public void updateTask() {
			if (!getNavigator().noPath() && !isCloseToDestination()) {
				return;
			}
			Vec3 next = AquaticMovement.findTarget(EntityDrowned.this, 4, 8, null, Math.PI,
					target -> target.yCoord > boundingBox.minY && target.yCoord < getSeaLevel(worldObj) && AquaticMovement.isWater(worldObj, target));
			if (next == null || !getNavigator().tryMoveToXYZ(next.xCoord, next.yCoord, next.zCoord, 1)) {
				stuck = true;
				nextTry = ticksExisted + COOLDOWN;
			}
		}

		private boolean isCloseToDestination() {
			PathEntity path = getNavigator().getPath();
			PathPoint end = path == null ? null : path.getFinalPathPoint();
			return end != null && getDistanceSq(end.xCoord, end.yCoord, end.zCoord) < 4;
		}
	}
}
