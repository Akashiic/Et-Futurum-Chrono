package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.core.utils.helpers.BlockPos;
import ganymedes01.etfuturum.entities.ai.EntityAIMoveToBlock;
import ganymedes01.etfuturum.entities.ai.EntityAITemptWith;
import ganymedes01.etfuturum.entities.ai.LavaWalkingPathNavigator;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIFollowParent;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraftforge.common.util.FakePlayer;

import java.util.UUID;

/**
 * Walks on lava, and shivers everywhere else. A player with a warped fungus on a stick can steer it.
 */
public class EntityStrider extends EntityAnimal {

	/** How high the part of a lava block is that it stands on. */
	public static final double LAVA_HEIGHT = 0.5D;

	private static final int FLAGS = 16;
	private static final int SADDLED = 1;
	private static final int COLD = 2;

	private static final AttributeModifier COLD_MODIFIER = new AttributeModifier(UUID.fromString("9E362924-7F6C-4D1B-A1B0-0C0C1D3E1F5A"), "Strider suffocating modifier", -0.34D, 1);
	private static final float RIDDEN_SPEED = 0.55F;
	private static final float COLD_RIDDEN_SPEED = 0.35F;
	private static final int MIN_BOOST_TIME = 140;
	private static final int MAX_BOOST_TIME = 700;
	private static final float BOOST_STRENGTH = 1.15F;
	private static final float STEP_HEIGHT = 0.6F;
	/** Others make a sound every block that they walk. */
	private static final float STEP_LENGTH = 0.6F;
	private static final double FLOAT_SPEED = 0.05D;
	private static final double TOLERANCE = 0.001D;
	private static final double DISMOUNT_DISTANCE = 6;
	private static final float[] DISMOUNT_ANGLES = {0, -22.5F, 22.5F, -45, 45};

	private boolean standsOnLava;
	private boolean isTempted;
	private boolean isPanicking;
	private int boostTime;
	private int boostDuration;
	private EntityPlayer lastRider;

	public EntityStrider(World world) {
		super(world);
		setSize(0.9F, 1.7F);
		isImmuneToFire = true;
		preventEntitySpawning = true;
		stepHeight = STEP_HEIGHT;
		navigator = new LavaWalkingPathNavigator(this, world);
		tasks.addTask(0, new SteeredTask());
		tasks.addTask(1, new EntityAIPanic(this, 1.65D) {
			@Override
			public void startExecuting() {
				super.startExecuting();
				isPanicking = true;
			}

			@Override
			public void resetTask() {
				super.resetTask();
				isPanicking = false;
			}
		});
		tasks.addTask(2, new EntityAIMate(this, 1));
		tasks.addTask(3, new EntityAITemptWith(this, 1.4D, this::isTemptItem) {
			@Override
			public void startExecuting() {
				super.startExecuting();
				isTempted = true;
			}

			@Override
			public void resetTask() {
				super.resetTask();
				isTempted = false;
			}
		});
		tasks.addTask(4, new GoToLavaTask());
		tasks.addTask(5, new EntityAIFollowParent(this, 1));
		tasks.addTask(7, new StrollTask());
		tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 8));
		tasks.addTask(8, new EntityAILookIdle(this));
		tasks.addTask(9, new EntityAIWatchClosest(this, EntityStrider.class, 8));
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(20);
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.175D);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(FLAGS, (byte) 0);
	}

	private boolean getFlagOf(int flag) {
		return (dataWatcher.getWatchableObjectByte(FLAGS) & flag) != 0;
	}

	private void setFlagOf(int flag, boolean value) {
		byte flags = dataWatcher.getWatchableObjectByte(FLAGS);
		dataWatcher.updateObject(FLAGS, (byte) (value ? flags | flag : flags & ~flag));
	}

	public boolean isSaddled() {
		return getFlagOf(SADDLED);
	}

	public void setSaddled(boolean saddled) {
		setFlagOf(SADDLED, saddled);
	}

	/**
	 * @return If it shivers because it is not in lava
	 */
	public boolean isCold() {
		return getFlagOf(COLD);
	}

	private void setCold(boolean cold) {
		setFlagOf(COLD, cold);
		IAttributeInstance speed = getEntityAttribute(SharedMonsterAttributes.movementSpeed);
		boolean isSlow = speed.getModifier(COLD_MODIFIER.getID()) != null;
		if (cold && !isSlow) {
			speed.applyModifier(COLD_MODIFIER);
		} else if (!cold && isSlow) {
			speed.removeModifier(COLD_MODIFIER);
		}
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setBoolean("Saddle", isSaddled());
		nbt.setInteger("BoostTime", boostTime);
		nbt.setInteger("BoostDuration", boostDuration);
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		setSaddled(nbt.getBoolean("Saddle"));
		boostTime = nbt.getInteger("BoostTime");
		boostDuration = nbt.getInteger("BoostDuration");
	}

	@Override
	public boolean isAIEnabled() {
		return true;
	}

	@Override
	public float getEyeHeight() {
		return isChild() ? 0.4375F : height * 0.85F;
	}

	/* Spawning */

	@Override
	public boolean getCanSpawnHere() {
		int x = MathHelper.floor_double(posX);
		int y = MathHelper.floor_double(boundingBox.minY);
		int z = MathHelper.floor_double(posZ);
		return worldObj.getBlock(x, y, z).getMaterial() == Material.lava && worldObj.checkNoEntityCollision(boundingBox) && worldObj.getCollidingBoundingBoxes(this, boundingBox).isEmpty();
	}

	@Override
	public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
		data = super.onSpawnWithEgg(data);
		if (isChild() || riddenByEntity != null) {
			return data;
		}
		if (rand.nextInt(30) == 0 && worldObj.difficultySetting != EnumDifficulty.PEACEFUL) {
			EntityPigZombie jockey = new EntityPigZombie(worldObj);
			jockey.setLocationAndAngles(posX, posY, posZ, rotationYaw, 0);
			jockey.onSpawnWithEgg(null);
			if (jockey.ridingEntity != null) {
				jockey.ridingEntity.setDead();
			}
			if (ModItems.WARPED_FUNGUS_ON_A_STICK.isEnabled()) {
				jockey.setCurrentItemOrArmor(0, ModItems.WARPED_FUNGUS_ON_A_STICK.newItemStack());
			}
			setSaddled(true);
			mountJockey(jockey);
		} else if (rand.nextInt(10) == 0) {
			EntityStrider baby = new EntityStrider(worldObj);
			baby.setGrowingAge(-24000);
			baby.setLocationAndAngles(posX, posY, posZ, rotationYaw, 0);
			mountJockey(baby);
		}
		return data;
	}

	private void mountJockey(EntityLiving jockey) {
		worldObj.spawnEntityInWorld(jockey);
		jockey.mountEntity(this);
	}

	/* Interaction */

	private boolean isFood(ItemStack stack) {
		return ModBlocks.NETHER_FUNGUS.isEnabled() && stack.getItem() == ModBlocks.NETHER_FUNGUS.getItem() && stack.getItemDamage() == 1;
	}

	private static boolean isSteeringItem(ItemStack stack) {
		return stack != null && ModItems.WARPED_FUNGUS_ON_A_STICK.isEnabled() && stack.getItem() == ModItems.WARPED_FUNGUS_ON_A_STICK.get();
	}

	private boolean isTemptItem(ItemStack stack) {
		return isFood(stack) || isSteeringItem(stack);
	}

	@Override
	public boolean isBreedingItem(ItemStack stack) {
		return stack != null && isFood(stack);
	}

	@Override
	public boolean interact(EntityPlayer player) {
		ItemStack stack = player.getHeldItem();
		boolean hasFood = isBreedingItem(stack);
		if (super.interact(player)) {
			if (hasFood && !worldObj.isRemote) {
				playSound(getSound("eat"), 1, 1 + (rand.nextFloat() - rand.nextFloat()) * 0.2F);
			}
			return true;
		}
		if (stack != null && stack.getItem() == Items.saddle && !isSaddled() && !isChild() && isEntityAlive()) {
			if (!worldObj.isRemote) {
				setSaddled(true);
				playSound(getSound("saddle"), 1, 1);
				if (!player.capabilities.isCreativeMode && --stack.stackSize <= 0) {
					player.setCurrentItemOrArmor(0, null);
				}
			}
			return true;
		}
		if (!hasFood && isSaddled() && riddenByEntity == null && !player.isSneaking() && !(player instanceof FakePlayer) && !isInsideOfMaterial(Material.lava)) {
			if (!worldObj.isRemote) {
				player.mountEntity(this);
			}
			return true;
		}
		return false;
	}

	@Override
	public EntityAgeable createChild(EntityAgeable parent) {
		return new EntityStrider(worldObj);
	}

	private void dropSaddle() {
		setSaddled(false);
		entityDropItem(new ItemStack(Items.saddle), 0);
	}

	@Override
	protected Item getDropItem() {
		return Items.string;
	}

	@Override
	protected void dropFewItems(boolean hitByPlayer, int looting) {
		dropItem(Items.string, 2 + rand.nextInt(4) + rand.nextInt(looting + 1));
	}

	@Override
	protected void dropEquipment(boolean hitByPlayer, int looting) {
		super.dropEquipment(hitByPlayer, looting);
		if (isSaddled()) {
			dropSaddle();
		}
	}

	/* Riding */

	private EntityPlayer getPilot() {
		return isSaddled() && riddenByEntity instanceof EntityPlayer player && isSteeringItem(player.getHeldItem()) ? player : null;
	}

	/**
	 * Makes it faster for a while.
	 *
	 * @return False if it already was
	 */
	public boolean boost() {
		if (boostDuration > 0 || !isSaddled()) {
			return false;
		}
		boostTime = 0;
		boostDuration = MathHelper.getRandomIntegerInRange(rand, MIN_BOOST_TIME, MAX_BOOST_TIME);
		return true;
	}

	public boolean isBoosted() {
		return boostDuration > 0;
	}

	@Override
	public double getMountedYOffset() {
		double offset = isChild() ? 0.65625D : height;
		if (worldObj.isRemote) {
			offset += 0.24D * MathHelper.cos(limbSwing * 1.5F) * Math.min(0.25F, limbSwingAmount);
		}
		return offset;
	}

	@Override
	public void moveEntityWithHeading(float strafe, float forward) {
		EntityPlayer pilot = worldObj.isRemote ? null : getPilot();
		stepHeight = pilot == null ? STEP_HEIGHT : 1;
		if (pilot == null) {
			super.moveEntityWithHeading(strafe, forward);
			return;
		}
		rotationYaw = pilot.rotationYaw;
		prevRotationYaw = rotationYaw;
		setRotation(rotationYaw, pilot.rotationPitch * 0.5F);
		rotationYawHead = renderYawOffset = rotationYaw;
		float boost = 1;
		if (boostDuration > 0) {
			if (boostTime++ > boostDuration) {
				boostDuration = 0;
			} else {
				boost += BOOST_STRENGTH * MathHelper.sin((float) boostTime / boostDuration * (float) Math.PI);
			}
		}
		double speed = getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue();
		setAIMoveSpeed((float) speed * (isCold() ? COLD_RIDDEN_SPEED : RIDDEN_SPEED) * boost);
		super.moveEntityWithHeading(0, 1);
		moveForward = 0;
	}

	/**
	 * Vanilla would often put the player in the lava.
	 */
	private void updateRider() {
		if (lastRider != null && riddenByEntity == null && lastRider.ridingEntity == null && lastRider.isEntityAlive() && lastRider.worldObj == worldObj
				&& lastRider.getDistanceToEntity(this) < DISMOUNT_DISTANCE) {
			dismount(lastRider);
		}
		lastRider = riddenByEntity instanceof EntityPlayer player ? player : null;
	}

	private void dismount(EntityPlayer rider) {
		double distance = (width + rider.width) / 2 + 0.3D;
		double half = rider.width / 2;
		for (float offset : DISMOUNT_ANGLES) {
			float angle = (rider.rotationYaw + offset) * (float) Math.PI / 180;
			double x = posX - MathHelper.sin(angle) * distance;
			double z = posZ + MathHelper.cos(angle) * distance;
			for (int y = MathHelper.floor_double(boundingBox.maxY); y >= MathHelper.floor_double(boundingBox.minY - 0.5D); y--) {
				int blockX = MathHelper.floor_double(x);
				int blockZ = MathHelper.floor_double(z);
				AxisAlignedBB box = AxisAlignedBB.getBoundingBox(x - half, y, z - half, x + half, y + rider.height, z + half);
				if (World.doesBlockHaveSolidTopSurface(worldObj, blockX, y - 1, blockZ) && worldObj.getCollidingBoundingBoxes(rider, box).isEmpty() && !worldObj.isMaterialInBB(box, Material.lava)) {
					rider.setPositionAndUpdate(x, y, z);
					return;
				}
			}
		}
		rider.setPositionAndUpdate(posX, boundingBox.maxY, posZ);
	}

	/* Lava */

	/**
	 * @return The height that it can stand on at that place, or a very low one if it can't
	 */
	private double getLavaFloor(double x, double y, double z) {
		double floor = -Double.MAX_VALUE;
		int minX = MathHelper.floor_double(boundingBox.minX + x + TOLERANCE);
		int maxX = MathHelper.floor_double(boundingBox.maxX + x - TOLERANCE);
		int minZ = MathHelper.floor_double(boundingBox.minZ + z + TOLERANCE);
		int maxZ = MathHelper.floor_double(boundingBox.maxZ + z - TOLERANCE);
		int maxY = MathHelper.floor_double(boundingBox.minY + TOLERANCE);
		int minY = Math.max(MathHelper.floor_double(boundingBox.minY + y - LAVA_HEIGHT), maxY - 4);
		for (int i = minX; i <= maxX; i++) {
			for (int k = minZ; k <= maxZ; k++) {
				for (int j = maxY; j >= minY; j--) {
					if (!isLava(i, j, k) || isLava(i, j + 1, k)) {
						continue;
					}
					double height = j + Math.min(LAVA_HEIGHT, 1 - BlockLiquid.getLiquidHeightPercent(worldObj.getBlockMetadata(i, j, k)));
					if (height <= boundingBox.minY + TOLERANCE && height > floor) {
						floor = height;
					}
				}
			}
		}
		return floor;
	}

	private boolean isLava(int x, int y, int z) {
		return worldObj.getBlock(x, y, z).getMaterial() == Material.lava;
	}

	@Override
	public void moveEntity(double x, double y, double z) {
		float walked = distanceWalkedOnStepModified;
		standsOnLava = false;
		if (y <= 0) {
			double floor = getLavaFloor(x, y, z) - boundingBox.minY;
			if (floor >= y) {
				standsOnLava = true;
				y = floor;
			}
		}
		super.moveEntity(x, y, z);
		if (standsOnLava) {
			onGround = isCollidedVertically = true;
			motionY = 0;
			fallDistance = 0;
		}
		distanceWalkedOnStepModified = walked + (distanceWalkedOnStepModified - walked) / STEP_LENGTH;
	}

	/**
	 * On top of the lava it moves like on land.
	 */
	@Override
	public boolean handleLavaMovement() {
		return !standsOnLava && super.handleLavaMovement();
	}

	private boolean isInLava() {
		return standsOnLava || worldObj.isMaterialInBB(boundingBox, Material.lava);
	}

	private boolean isWarm() {
		if (ridingEntity instanceof EntityStrider strider && !strider.isCold()) {
			return true;
		}
		int x = MathHelper.floor_double(posX);
		int z = MathHelper.floor_double(posZ);
		return isInLava() || isLava(x, MathHelper.floor_double(boundingBox.minY - 0.2D), z);
	}

	@Override
	public void onLivingUpdate() {
		if (!worldObj.isRemote) {
			if (!ConfigEntities.enableModernDismounting) {
				updateRider();
			}
			setCold(!isWarm());
			if (isWet()) {
				attackEntityFrom(DamageSource.drown, 1);
			}
			if (isTempted && rand.nextInt(140) == 0) {
				playSound(getSound("happy"), getSoundVolume(), getSoundPitch());
			} else if (isPanicking && rand.nextInt(60) == 0) {
				playSound(getSound("retreat"), getSoundVolume(), getSoundPitch());
			}
		}
		super.onLivingUpdate();
	}

	@Override
	protected void updateAITick() {
		super.updateAITick();
		if (handleLavaMovement() && isLava(MathHelper.floor_double(posX), MathHelper.floor_double(boundingBox.minY + LAVA_HEIGHT), MathHelper.floor_double(posZ))) {
			motionY = motionY * 0.5D + FLOAT_SPEED;
		}
	}

	@Override
	public float getBlockPathWeight(int x, int y, int z) {
		if (isLava(x, y - 1, z) && !isLava(x, y, z)) {
			return 10;
		}
		return isInLava() ? Float.NEGATIVE_INFINITY : 0;
	}

	/* Sounds */

	private static String getSound(String name) {
		return Reference.MCAssetVer + ":entity.strider." + name;
	}

	@Override
	protected String getLivingSound() {
		return isPanicking || isTempted ? null : getSound("ambient");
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
		playSound(getSound(isInLava() ? "step_lava" : "step"), 1, 1);
	}

	/**
	 * Keeps the other tasks from running while a player steers it.
	 */
	private class SteeredTask extends EntityAIBase {

		private SteeredTask() {
			setMutexBits(7);
		}

		@Override
		public boolean shouldExecute() {
			return getPilot() != null;
		}

		@Override
		public void startExecuting() {
			getNavigator().clearPathEntity();
		}
	}

	private class GoToLavaTask extends EntityAIMoveToBlock {

		private GoToLavaTask() {
			super(EntityStrider.this, 1, 8, 2);
		}

		@Override
		public boolean shouldExecute() {
			return !isInLava() && super.shouldExecute();
		}

		@Override
		public boolean continueExecuting() {
			return !isInLava() && super.continueExecuting();
		}

		/**
		 * The path already ends when it is close to the lava.
		 */
		@Override
		public void updateTask() {
			super.updateTask();
			if (getNavigator().noPath()) {
				getMoveHelper().setMoveTo(destinationBlock.getX() + 0.5D, getTargetY(), destinationBlock.getZ() + 0.5D, 1);
			}
		}

		@Override
		protected boolean shouldMoveTo(World world, BlockPos pos) {
			return isLava(pos.getX(), pos.getY(), pos.getZ()) && world.isAirBlock(pos.getX(), pos.getY() + 1, pos.getZ());
		}
	}

	/**
	 * Walks around on the lava if it is in it, otherwise the vanilla task would hardly ever find a place there.
	 */
	private class StrollTask extends EntityAIBase {

		private static final int CHANCE = 20;
		private static final int TRIES = 10;
		private static final int RANGE = 10;
		private static final int HEIGHT = 7;

		private StrollTask() {
			setMutexBits(1);
		}

		@Override
		public boolean shouldExecute() {
			if (getAge() >= 100 || rand.nextInt(CHANCE) != 0) {
				return false;
			}
			boolean inLava = isInLava();
			ChunkCoordinates target = null;
			for (int i = 0; i < TRIES; i++) {
				int x = MathHelper.floor_double(posX) + rand.nextInt(2 * RANGE + 1) - RANGE;
				int y = MathHelper.floor_double(boundingBox.minY) + rand.nextInt(2 * HEIGHT + 1) - HEIGHT;
				int z = MathHelper.floor_double(posZ) + rand.nextInt(2 * RANGE + 1) - RANGE;
				if (!worldObj.blockExists(x, y, z) || !isWithinHomeDistance(x, y, z)) {
					continue;
				}
				if (isLava(x, y, z)) {
					while (isLava(x, y, z)) {
						y++;
					}
					target = new ChunkCoordinates(x, y, z);
					break;
				} else if (target == null && !inLava && isFree(worldObj.getBlock(x, y, z).getMaterial()) && worldObj.getBlock(x, y - 1, z).isOpaqueCube()) {
					target = new ChunkCoordinates(x, y, z);
				}
			}
			return target != null && getNavigator().tryMoveToXYZ(target.posX + 0.5D, target.posY, target.posZ + 0.5D, 1);
		}

		private boolean isFree(Material material) {
			return !material.isSolid() && !material.isLiquid() && material != Material.fire;
		}

		@Override
		public boolean continueExecuting() {
			return !getNavigator().noPath();
		}
	}
}
