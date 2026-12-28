package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.api.BeePlantRegistry;
import ganymedes01.etfuturum.blocks.BaseCaveVines;
import ganymedes01.etfuturum.blocks.BlockPitcherCrop;
import ganymedes01.etfuturum.blocks.BlockTorchflowerCrop;
import ganymedes01.etfuturum.client.particle.CustomParticles;
import ganymedes01.etfuturum.core.handlers.BeeStingerHandler;
import ganymedes01.etfuturum.core.utils.helpers.BlockPos;
import ganymedes01.etfuturum.entities.ai.AirPositions;
import ganymedes01.etfuturum.entities.ai.AquaticMovement;
import ganymedes01.etfuturum.entities.ai.AquaticPathNavigator;
import ganymedes01.etfuturum.entities.ai.EntityAIFollowAdult;
import ganymedes01.etfuturum.entities.ai.EntityAIMeleeAttack;
import ganymedes01.etfuturum.entities.ai.EntityAIRetaliate;
import ganymedes01.etfuturum.entities.ai.EntityAITemptWith;
import ganymedes01.etfuturum.entities.ai.ExtendedEntityLookHelper;
import ganymedes01.etfuturum.entities.ai.FlyMoveHelper;
import ganymedes01.etfuturum.entities.ai.NearbyBlocks;
import ganymedes01.etfuturum.entities.ai.NeutralAnger;
import ganymedes01.etfuturum.entities.ai.NeutralTasks;
import ganymedes01.etfuturum.entities.ai.SlowMotion;
import ganymedes01.etfuturum.entities.attributes.EtFuturumEntityAttributes;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.tileentities.TileEntityBeeHive;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoublePlant;
import net.minecraft.block.IGrowable;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Credit to thedarkcolour for permission for thedarkcolour to see how FutureMC bees work in 1.12 to see what makes bees work without 1.15 mechanics present, and what part of 1.15 mechanics need to be changed or cut.
 * FutureMC was only referenced; no code was actually used from it; It is ARR but visible source.
 */
public class EntityBee extends EntityAnimal implements INoGravityEntity, INeutralMob {

	private static final int FLAGS = 13;
	private static final int ANGRY = 14;

	private static final int POLLINATING = 1;
	private static final int ROLLING = 2;
	private static final int STUNG = 4;
	private static final int NECTAR = 8;
	private static final int LANDED = 16;

	private static final int STING_DEATH_TIME = 1200;
	private static final int MAX_AIR_TICKS = 20;
	private static final int POISON_NORMAL = 200;
	private static final int POISON_HARD = 360;
	private static final int EYEBLOSSOM_POISON = 25;
	private static final int WITHER_ROSE_WITHER = 40;
	private static final double ROLL_DISTANCE = 2;
	private static final double ALERT_RANGE = 16;

	private static final int MAX_CROPS = 10;
	private static final int KNOWN_FLOWER_TICKS = 600;
	private static final int TIRED_TICKS = 3600;
	private static final int HIVE_COOLDOWN = 200;
	private static final int FLOWER_COOLDOWN = 200;
	private static final int MIN_FLOWER_RETRY = 20;
	private static final int MAX_FLOWER_RETRY = 60;
	private static final int MAX_TRAVEL_TICKS = 2400;
	private static final int TOO_FAR = 48;
	private static final int HIVE_SEARCH_RANGE = 20;
	private static final int VALIDATE_INTERVAL = 20;

	private static final int PATH_POINTS = 768;
	private static final int HIVE_PATH_POINTS = 4096;

	private static final float LIQUID_ACCELERATION = 0.02F;
	private static final float AIR_ACCELERATION = 0.02F;
	private static final double WATER_DRAG = 0.8D;
	private static final double LAVA_DRAG = 0.5D;
	private static final double AIR_DRAG = 0.91D;
	private static final double GRAVITY = 0.08D;

	private final NeutralAnger anger = new NeutralAnger(this);
	private final SlowMotion slowMotion = new SlowMotion();
	private final PollinateTask pollinateTask;
	private final GoToHiveTask goToHiveTask;

	private float rollAmount, prevRollAmount;
	private float moveVertical;
	private int timeSinceSting;
	private int ticksWithoutNectar;
	private int stayOutOfHiveCountdown;
	private int cropsGrown;
	private int hiveCooldown;
	private int flowerCooldown;
	private int underWaterTicks;
	/** It falls until it flies for the first time. */
	private boolean hasNoGravity;
	private BlockPos flowerPos;
	private BlockPos hivePos;

	public EntityBee(World world) {
		super(world);
		setSize(0.55F, 0.5F);
		dropFlower();
		navigator = new BeeNavigator();
		lookHelper = new BeeLookHelper();
		moveHelper = new FlyMoveHelper(this, 20, true);
		pollinateTask = new PollinateTask();
		goToHiveTask = new GoToHiveTask();
		tasks.addTask(0, new StingTask());
		tasks.addTask(1, new EnterHiveTask());
		tasks.addTask(2, new EntityAIMate(this, 1));
		tasks.addTask(3, new EntityAITemptWith(this, 1.25D, this::isBreedingItem));
		tasks.addTask(4, pollinateTask);
		tasks.addTask(5, new EntityAIFollowAdult(this, 1.25D));
		tasks.addTask(5, new LocateHiveTask());
		tasks.addTask(5, goToHiveTask);
		tasks.addTask(6, new GoToKnownFlowerTask());
		tasks.addTask(7, new GrowCropsTask());
		tasks.addTask(8, new WanderTask());
		tasks.addTask(9, new FloatTask());
		targetTasks.addTask(1, new RetaliateTask());
		targetTasks.addTask(2, new AttackAngryPlayerTask());
		targetTasks.addTask(3, new NeutralTasks.BlameEveryone(this, anger, ALERT_RANGE));
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getAttributeMap().registerAttribute(EtFuturumEntityAttributes.flyingSpeed).setBaseValue(0.6000000238418579D);
		getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(2);
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(10);
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.30000001192092896D);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(FLAGS, (byte) 0);
		dataWatcher.addObject(ANGRY, (byte) 0);
	}

	@Override
	protected boolean isAIEnabled() {
		return true;
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		if (hivePos != null) {
			nbt.setTag("HivePos", BlockPos.writeToNBT(hivePos));
		}
		if (flowerPos != null) {
			nbt.setTag("FlowerPos", BlockPos.writeToNBT(flowerPos));
		}
		nbt.setBoolean("NoGravity", hasNoGravity);
		nbt.setBoolean("HasNectar", hasNectar());
		nbt.setBoolean("HasStung", hasStung());
		nbt.setInteger("TicksSincePollination", ticksWithoutNectar);
		nbt.setInteger("CannotEnterHiveTicks", stayOutOfHiveCountdown);
		nbt.setInteger("CropsGrownSincePollination", cropsGrown);
		anger.writeToNBT(nbt);
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		hivePos = nbt.hasKey("HivePos") ? BlockPos.readFromNBT(nbt.getCompoundTag("HivePos")) : null;
		flowerPos = nbt.hasKey("FlowerPos") ? BlockPos.readFromNBT(nbt.getCompoundTag("FlowerPos")) : null;
		//Bees from before this was saved have flown already
		hasNoGravity = !nbt.hasKey("NoGravity") || nbt.getBoolean("NoGravity");
		setHasNectar(nbt.getBoolean("HasNectar"));
		setBeeFlag(STUNG, nbt.getBoolean("HasStung"));
		ticksWithoutNectar = nbt.getInteger("TicksSincePollination");
		stayOutOfHiveCountdown = nbt.getInteger("CannotEnterHiveTicks");
		cropsGrown = nbt.getInteger("CropsGrownSincePollination");
		anger.readFromNBT(nbt);
	}

	/* State */

	private void setBeeFlag(int flag, boolean value) {
		byte flags = dataWatcher.getWatchableObjectByte(FLAGS);
		dataWatcher.updateObject(FLAGS, (byte) (value ? flags | flag : flags & ~flag));
	}

	private boolean getBeeFlag(int flag) {
		return (dataWatcher.getWatchableObjectByte(FLAGS) & flag) != 0;
	}

	@Override
	public NeutralAnger etfuturum$getAnger() {
		return anger;
	}

	public boolean isAngry() {
		return worldObj.isRemote ? dataWatcher.getWatchableObjectByte(ANGRY) != 0 : anger.isAngry();
	}

	public boolean hasNectar() {
		return getBeeFlag(NECTAR);
	}

	private void setHasNectar(boolean value) {
		if (value) {
			resetTicksWithoutNectar();
		}
		setBeeFlag(NECTAR, value);
	}

	public boolean hasStung() {
		return getBeeFlag(STUNG);
	}

	public boolean isPollinating() {
		return getBeeFlag(POLLINATING);
	}

	public void resetTicksWithoutNectar() {
		ticksWithoutNectar = 0;
	}

	public void onHoneyDelivered() {
		setHasNectar(false);
		cropsGrown = 0;
	}

	public BlockPos getFlowerPos() {
		return flowerPos;
	}

	public boolean hasFlower() {
		return flowerPos != null;
	}

	public void setFlowerPos(BlockPos pos) {
		flowerPos = pos;
	}

	private void dropFlower() {
		flowerPos = null;
		flowerCooldown = MathHelper.getRandomIntegerInRange(rand, MIN_FLOWER_RETRY, MAX_FLOWER_RETRY);
	}

	public BlockPos getHivePos() {
		return hivePos;
	}

	public boolean hasHive() {
		return hivePos != null;
	}

	public void setHivePos(BlockPos pos) {
		hivePos = pos;
	}

	private void dropHive() {
		hivePos = null;
		hiveCooldown = HIVE_COOLDOWN;
	}

	public void setStayOutOfHiveCountdown(int ticks) {
		stayOutOfHiveCountdown = ticks;
	}

	private boolean isNear(BlockPos pos, int distance) {
		double x = pos.getX() - MathHelper.floor_double(posX);
		double y = pos.getY() - MathHelper.floor_double(boundingBox.minY);
		double z = pos.getZ() - MathHelper.floor_double(posZ);
		return x * x + y * y + z * z < distance * distance;
	}

	private int getSteps(int x, int y, int z, BlockPos to) {
		return Math.abs(x - to.getX()) + Math.abs(y - to.getY()) + Math.abs(z - to.getZ());
	}

	private int getSteps(BlockPos to) {
		return getSteps(MathHelper.floor_double(posX), MathHelper.floor_double(boundingBox.minY), MathHelper.floor_double(posZ), to);
	}

	/**
	 * @return If the path gets that close to the block, without one if the bee is already there
	 */
	private boolean reaches(PathEntity path, BlockPos pos, int distance) {
		PathPoint end = path == null ? null : path.getFinalPathPoint();
		return end == null ? getSteps(pos) <= distance : getSteps(end.xCoord, end.yCoord, end.zCoord, pos) <= distance;
	}

	private TileEntityBeeHive getHive() {
		if (hivePos == null || !isNear(hivePos, TOO_FAR) || !worldObj.blockExists(hivePos.getX(), hivePos.getY(), hivePos.getZ())) {
			return null;
		}
		return hivePos.getTileEntity(worldObj) instanceof TileEntityBeeHive hive ? hive : null;
	}

	/**
	 * A hive that is not loaded can still be there.
	 */
	private boolean hasLostHive() {
		return hivePos != null && getHive() == null && (!isNear(hivePos, TOO_FAR) || worldObj.blockExists(hivePos.getX(), hivePos.getY(), hivePos.getZ()));
	}

	private boolean wantsToEnterHive() {
		if (stayOutOfHiveCountdown > 0 || isPollinating() || hasStung() || getAttackTarget() != null) {
			return false;
		}
		if (!hasNectar() && ticksWithoutNectar <= TIRED_TICKS && worldObj.isDaytime() && !worldObj.isRaining()) {
			return false;
		}
		TileEntityBeeHive hive = getHive();
		return hive == null || !hive.isNearFire();
	}

	/**
	 * Tall flowers are fine with both halves, except for sunflowers, where bees go to the head.
	 */
	public static boolean isValidFlower(World world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		int meta = world.getBlockMetadata(x, y, z);
		if (block instanceof BlockDoublePlant) {
			if (BlockDoublePlant.func_149887_c/*isTopHalf*/(meta)) {
				return world.getBlock(x, y - 1, z) == block && BeePlantRegistry.isFlower(block, world.getBlockMetadata(x, y - 1, z));
			}
			if (block == Blocks.double_plant && meta == 0) {
				return false;
			}
		}
		return BeePlantRegistry.isFlower(block, meta);
	}

	/* Animal */

	@Override
	public EntityBee createChild(EntityAgeable parent) {
		return new EntityBee(worldObj);
	}

	@Override
	public boolean isBreedingItem(ItemStack stack) {
		return stack != null && stack.getItem() instanceof ItemBlock && Block.getBlockFromItem(stack.getItem()) != ModBlocks.GOLDEN_DANDELION.get() && BeePlantRegistry.isFlower(Block.getBlockFromItem(stack.getItem()), stack.getItemDamage());
	}

	/**
	 * Some flowers are not good for bees.
	 */
	private static PotionEffect getFlowerEffect(Block flower) {
		if (flower == ModBlocks.OPEN_EYEBLOSSOM.get()) {
			return new PotionEffect(Potion.poison.id, EYEBLOSSOM_POISON);
		}
		return flower == ModBlocks.WITHER_ROSE.get() ? new PotionEffect(Potion.wither.id, WITHER_ROSE_WITHER) : null;
	}

	@Override
	public boolean interact(EntityPlayer player) {
		ItemStack held = player.getHeldItem();
		if (!isPoisonedBy(held)) {
			return super.interact(player);
		}
		PotionEffect effect = getFlowerEffect(Block.getBlockFromItem(held.getItem()));
		if (!player.capabilities.isCreativeMode && --held.stackSize <= 0) {
			player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
		}
		if (!worldObj.isRemote) {
			addPotionEffect(effect);
		}
		return true;
	}

	/**
	 * @return If it is food that hurts it, instead of what it breeds or grows with
	 */
	public boolean isPoisonedBy(ItemStack stack) {
		return isBreedingItem(stack) && getFlowerEffect(Block.getBlockFromItem(stack.getItem())) != null;
	}

	@Override
	public EnumCreatureAttribute getCreatureAttribute() {
		return EnumCreatureAttribute.ARTHROPOD;
	}

	@Override
	public float getBlockPathWeight(int x, int y, int z) {
		return worldObj.isAirBlock(x, y, z) ? 10 : 0;
	}

	@Override
	public float getEyeHeight() {
		return height * 0.6F;
	}

	/* Sounds */

	@Override
	protected void func_145780_a/*playStepSound*/(int x, int y, int z, Block block) {
	}

	@Override
	public void playLivingSound() {
	}

	@Override
	protected String getHurtSound() {
		return Reference.MCAssetVer + ":entity.bee.hurt";
	}

	@Override
	protected String getDeathSound() {
		return Reference.MCAssetVer + ":entity.bee.death";
	}

	@Override
	protected float getSoundVolume() {
		return 0.4F;
	}

	/* Fighting */

	@Override
	public boolean attackEntityAsMob(Entity target) {
		if (!target.attackEntityFrom(new EntityDamageSource("sting", this), (int) getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue())) {
			return false;
		}
		if (target instanceof EntityLivingBase living) {
			EnchantmentHelper.func_151384_a/*applyThornEnchantments*/(living, this);
			if (living instanceof EntityPlayerMP player) {
				BeeStingerHandler.addStinger(player);
			}
			int poison = worldObj.difficultySetting == EnumDifficulty.NORMAL ? POISON_NORMAL : worldObj.difficultySetting == EnumDifficulty.HARD ? POISON_HARD : 0;
			if (poison > 0) {
				living.addPotionEffect(new PotionEffect(Potion.poison.id, poison));
			}
		}
		setBeeFlag(STUNG, true);
		anger.calmDown();
		playSound(Reference.MCAssetVer + ":entity.bee.sting", 1, 1);
		return true;
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		if (!worldObj.isRemote && !isEntityInvulnerable()) {
			setBeeFlag(POLLINATING, false);
		}
		return super.attackEntityFrom(source, amount);
	}

	/**
	 * What flies is only pushed to the side.
	 */
	@Override
	public void knockBack(Entity attacker, float amount, double x, double z) {
		boolean wasOnGround = onGround;
		double y = motionY;
		super.knockBack(attacker, amount, x, z);
		if (!wasOnGround) {
			motionY = y;
		}
	}

	/* Updates */

	@Override
	protected void updateAITick() {
		super.updateAITick();
		slowMotion.restore(this);
		underWaterTicks = isInWater() ? underWaterTicks + 1 : 0;
		if (underWaterTicks > MAX_AIR_TICKS) {
			attackEntityFrom(DamageSource.drown, 1);
		}
		if (hasStung()) {
			timeSinceSting++;
			if (timeSinceSting % 5 == 0 && rand.nextInt(MathHelper.clamp_int(STING_DEATH_TIME - timeSinceSting, 1, STING_DEATH_TIME)) == 0) {
				attackEntityFrom(DamageSource.generic, getHealth());
			}
		}
		if (!hasNectar()) {
			ticksWithoutNectar++;
		}
		anger.update();
		dataWatcher.updateObject(ANGRY, (byte) (anger.isAngry() ? 1 : 0));
	}

	@Override
	public void onLivingUpdate() {
		super.onLivingUpdate();
		prevRollAmount = rollAmount;
		rollAmount = getBeeFlag(ROLLING) ? Math.min(1, rollAmount + 0.2F) : Math.max(0, rollAmount - 0.24F);
		if (worldObj.isRemote) {
			if (hasNectar() && rand.nextFloat() < 0.05F) {
				for (int i = 0; i < rand.nextInt(2) + 1; i++) {
					CustomParticles.spawnBeeNectarParticle(worldObj, posX + (rand.nextDouble() - 0.5D) * 0.6D, posY + height * 0.5F, posZ + (rand.nextDouble() - 0.5D) * 0.6D);
				}
			}
			return;
		}
		if (stayOutOfHiveCountdown > 0) {
			stayOutOfHiveCountdown--;
		}
		if (hiveCooldown > 0) {
			hiveCooldown--;
		}
		if (flowerCooldown > 0) {
			flowerCooldown--;
		}
		EntityLivingBase target = getAttackTarget();
		setBeeFlag(ROLLING, isAngry() && !hasStung() && target != null && getDistanceSqToEntity(target) < ROLL_DISTANCE * ROLL_DISTANCE);
		setBeeFlag(LANDED, onGround);
		if (ticksExisted % VALIDATE_INTERVAL == 0) {
			if (hasLostHive()) {
				dropHive();
			}
			if (flowerPos != null && worldObj.blockExists(flowerPos.getX(), flowerPos.getY(), flowerPos.getZ()) && !isValidFlower(worldObj, flowerPos.getX(), flowerPos.getY(), flowerPos.getZ())) {
				dropFlower();
			}
		}
	}

	public float getBodyPitch(float partialTicks) {
		return prevRollAmount + (rollAmount - prevRollAmount) * partialTicks;
	}

	/* Movement */

	@Override
	public void setMoveVertical(float vertical) {
		moveVertical = vertical;
	}

	@Override
	public void setNoGravity(boolean value) {
		hasNoGravity = value;
	}

	@Override
	public boolean hasNoGravity() {
		return hasNoGravity;
	}

	@Override
	public void moveEntityWithHeading(float strafe, float forward) {
		if (worldObj.isRemote) {
			// The server says where it is, the motion is only for the sound and the wings
			motionX *= 0.98D;
			motionY *= 0.98D;
			motionZ *= 0.98D;
			onGround = getBeeFlag(LANDED);
		} else {
			boolean inWater = isInWater();
			boolean inLava = !inWater && handleLavaMovement();
			double drag = inWater ? WATER_DRAG : inLava ? LAVA_DRAG : AIR_DRAG;
			double groundDrag = drag;
			float acceleration = inWater || inLava ? LIQUID_ACCELERATION : AIR_ACCELERATION;
			if (onGround && !inWater && !inLava) {
				groundDrag *= worldObj.getBlock(MathHelper.floor_double(posX), MathHelper.floor_double(boundingBox.minY) - 1, MathHelper.floor_double(posZ)).slipperiness;
				acceleration = getAIMoveSpeed() * (float) (0.16277136D / (groundDrag * groundDrag * groundDrag));
			}
			moveFlying(strafe, forward, acceleration);
			motionY += moveVertical * acceleration;
			moveEntity(motionX, motionY, motionZ);
			motionX *= groundDrag;
			if (hasNoGravity) {
				motionY *= drag;
			} else if (inWater || inLava) {
				motionY = motionY * drag - GRAVITY / (inWater ? 16 : 4);
			} else {
				motionY = (motionY - GRAVITY) * drag;
			}
			motionZ *= groundDrag;
			slowMotion.remember(this);
		}
		AquaticMovement.updateLimbs(this, 4);
	}

	@Override
	public boolean isOnLadder() {
		return false;
	}

	@Override
	protected void fall(float distance) {
	}

	@Override
	protected void updateFallState(double distance, boolean onGround) {
	}

	private void moveRandomlyTowards(BlockPos pos) {
		int height = pos.getY() - MathHelper.floor_double(boundingBox.minY);
		int range = 6;
		int verticalRange = 8;
		int steps = getSteps(pos);
		if (steps < 15) {
			range = verticalRange = steps / 2;
		}
		Vec3 target = AirPositions.findAnywhere(this, range, verticalRange, height > 2 ? 4 : height < -2 ? -4 : 0, pos.getX() + 0.5D - posX, pos.getZ() + 0.5D - posZ, Math.PI / 10);
		if (target != null) {
			getNavigator().tryMoveToXYZ(target.xCoord, target.yCoord, target.zCoord, 1);
		}
	}

	private class BeeNavigator extends AquaticPathNavigator {

		private BeeNavigator() {
			super(EntityBee.this, EntityBee.this.worldObj, Movement.FLY);
		}

		@Override
		public float getPathSearchRange() {
			return Math.max(super.getPathSearchRange(), TOO_FAR);
		}

		@Override
		public void onUpdateNavigation() {
			if (!isPollinating()) {
				super.onUpdateNavigation();
			}
		}
	}

	private class BeeLookHelper extends ExtendedEntityLookHelper {

		private BeeLookHelper() {
			super(EntityBee.this);
		}

		@Override
		public void onUpdateLook() {
			if (!isAngry()) {
				super.onUpdateLook();
			}
		}

		@Override
		protected boolean shouldStayHorizontal() {
			return !isPollinating();
		}
	}

	/* Tasks */

	private class StingTask extends EntityAIMeleeAttack {

		private StingTask() {
			super(EntityBee.this, 1.4D);
		}

		@Override
		public boolean shouldExecute() {
			return isAngry() && !hasStung() && super.shouldExecute();
		}

		@Override
		public boolean continueExecuting() {
			return isAngry() && !hasStung() && super.continueExecuting();
		}
	}

	/**
	 * Other bees only join in if this one can see the attacker.
	 */
	private class RetaliateTask extends EntityAIRetaliate {

		private RetaliateTask() {
			super(EntityBee.this, ALERT_RANGE, true);
		}

		@Override
		protected boolean callsForHelpAgainst(EntityLivingBase attacker) {
			return getEntitySenses().canSee(attacker);
		}

		@Override
		public boolean shouldExecute() {
			return !(getAITarget() instanceof EntityPlayer && NeutralAnger.isUniversal(worldObj)) && super.shouldExecute();
		}

		@Override
		public boolean continueExecuting() {
			return isAngry() && super.continueExecuting();
		}
	}

	private class AttackAngryPlayerTask extends NeutralTasks.AttackAngryAt {

		private AttackAngryPlayerTask() {
			super(EntityBee.this, anger);
		}

		@Override
		public boolean shouldExecute() {
			return !hasStung() && super.shouldExecute();
		}

		@Override
		public boolean continueExecuting() {
			return isAngry() && !hasStung() && super.continueExecuting();
		}
	}

	private class FloatTask extends EntityAISwimming {

		private FloatTask() {
			super(EntityBee.this);
		}

		@Override
		public void updateTask() {
			if (rand.nextFloat() < 0.8F) {
				motionY += 0.01D;
			}
		}
	}

	private abstract class PeacefulTask extends EntityAIBase {

		protected abstract boolean isUseful();

		@Override
		public boolean shouldExecute() {
			return !isAngry() && isUseful();
		}

		@Override
		public boolean continueExecuting() {
			return !isAngry() && isUseful();
		}
	}

	private class EnterHiveTask extends PeacefulTask {

		private static final double REACH = 2;

		@Override
		protected boolean isUseful() {
			if (hivePos == null || !wantsToEnterHive() || getDistanceSq(hivePos.getX() + 0.5D, hivePos.getY() + 0.5D, hivePos.getZ() + 0.5D) >= REACH * REACH) {
				return false;
			}
			TileEntityBeeHive hive = getHive();
			if (hive != null && hive.isFullOfBees()) {
				hivePos = null;
				return false;
			}
			return hive != null;
		}

		@Override
		public boolean continueExecuting() {
			return false;
		}

		@Override
		public void startExecuting() {
			getHive().tryEnterHive(EntityBee.this, hasNectar());
		}
	}

	private class LocateHiveTask extends PeacefulTask {

		@Override
		protected boolean isUseful() {
			return hiveCooldown == 0 && hivePos == null && wantsToEnterHive();
		}

		@Override
		public boolean continueExecuting() {
			return false;
		}

		@Override
		public void startExecuting() {
			hiveCooldown = HIVE_COOLDOWN;
			List<BlockPos> hives = findHivesWithSpace();
			if (hives.isEmpty()) {
				return;
			}
			for (BlockPos hive : hives) {
				if (!goToHiveTask.unreachableHives.contains(hive)) {
					hivePos = hive;
					return;
				}
			}
			goToHiveTask.unreachableHives.clear();
			hivePos = hives.get(0);
		}

		/**
		 * @return The nearest one first
		 */
		@SuppressWarnings("unchecked")
		private List<BlockPos> findHivesWithSpace() {
			int x = MathHelper.floor_double(posX);
			int z = MathHelper.floor_double(posZ);
			List<BlockPos> hives = new ArrayList<>();
			for (int chunkX = x - HIVE_SEARCH_RANGE >> 4; chunkX <= x + HIVE_SEARCH_RANGE >> 4; chunkX++) {
				for (int chunkZ = z - HIVE_SEARCH_RANGE >> 4; chunkZ <= z + HIVE_SEARCH_RANGE >> 4; chunkZ++) {
					if (!worldObj.getChunkProvider().chunkExists(chunkX, chunkZ)) {
						continue;
					}
					for (TileEntity tile : ((Map<ChunkPosition, TileEntity>) worldObj.getChunkFromChunkCoords(chunkX, chunkZ).chunkTileEntityMap).values()) {
						if (tile instanceof TileEntityBeeHive hive && !hive.isInvalid() && !hive.isFullOfBees()) {
							BlockPos pos = new BlockPos(hive.xCoord, hive.yCoord, hive.zCoord);
							if (isNear(pos, HIVE_SEARCH_RANGE)) {
								hives.add(pos);
							}
						}
					}
				}
			}
			hives.sort(Comparator.comparingDouble(pos -> getDistanceSq(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D)));
			return hives;
		}
	}

	private class GoToHiveTask extends PeacefulTask {

		private static final int MAX_UNREACHABLE = 3;
		private static final int DIRECT_DISTANCE = 16;
		private static final int MAX_STUCK_TICKS = 60;

		private final List<BlockPos> unreachableHives = new ArrayList<>();
		private int ticks;
		private int stuckTicks;
		private PathEntity lastPath;

		private GoToHiveTask() {
			setMutexBits(1);
		}

		@Override
		protected boolean isUseful() {
			return hivePos != null && isNear(hivePos, TOO_FAR) && !hasHome() && wantsToEnterHive() && !hasArrived() && getHive() != null;
		}

		private boolean hasArrived() {
			PathEntity path = getNavigator().getPath();
			return isNear(hivePos, 2) || path != null && path.isFinished() && reaches(path, hivePos, 1);
		}

		@Override
		public void startExecuting() {
			ticks = 0;
			stuckTicks = 0;
		}

		@Override
		public void resetTask() {
			getNavigator().clearPathEntity();
		}

		@Override
		public void updateTask() {
			if (hivePos == null) {
				return;
			}
			if (++ticks > MAX_TRAVEL_TICKS) {
				giveUp();
			} else if (getNavigator().noPath()) {
				if (!isNear(hivePos, DIRECT_DISTANCE)) {
					moveRandomlyTowards(hivePos);
				} else if (!goDirectly()) {
					giveUp();
				} else {
					PathEntity path = getNavigator().getPath();
					if (path != null && !path.isSamePath(lastPath)) {
						lastPath = path;
					} else if (++stuckTicks > MAX_STUCK_TICKS) {
						dropHive();
					}
				}
			}
		}

		private boolean goDirectly() {
			((BeeNavigator) getNavigator()).setMaxPathPoints(HIVE_PATH_POINTS);
			PathEntity path = getNavigator().getPathToXYZ(hivePos.getX(), hivePos.getY(), hivePos.getZ());
			((BeeNavigator) getNavigator()).setMaxPathPoints(PATH_POINTS);
			getNavigator().setPath(path, 1);
			return reaches(path, hivePos, isNear(hivePos, 3) ? 1 : 2);
		}

		private void giveUp() {
			unreachableHives.add(hivePos);
			if (unreachableHives.size() > MAX_UNREACHABLE) {
				unreachableHives.remove(0);
			}
			dropHive();
		}
	}

	private class GoToKnownFlowerTask extends PeacefulTask {

		private int ticks;

		private GoToKnownFlowerTask() {
			setMutexBits(1);
		}

		@Override
		protected boolean isUseful() {
			return flowerPos != null && !hasHome() && ticksWithoutNectar > KNOWN_FLOWER_TICKS && !isNear(flowerPos, 2);
		}

		@Override
		public void startExecuting() {
			ticks = 0;
		}

		@Override
		public void resetTask() {
			getNavigator().clearPathEntity();
		}

		@Override
		public void updateTask() {
			if (flowerPos == null) {
				return;
			}
			if (++ticks > MAX_TRAVEL_TICKS || !isNear(flowerPos, TOO_FAR)) {
				dropFlower();
			} else if (getNavigator().noPath()) {
				moveRandomlyTowards(flowerPos);
			}
		}
	}

	private class PollinateTask extends PeacefulTask {

		private static final int FULL_TICKS = 400;
		private static final int MAX_TICKS = 600;
		private static final int SOUND_INTERVAL = 60;
		private static final int MOVE_CHANCE = 25;
		private static final int RANGE = 5;
		private static final int MAX_TRIES = 5;
		private static final int UNREACHABLE_TICKS = 600;
		private static final double MIN_DISTANCE = 0.1D;
		private static final double SPEED = 0.35D;
		private static final float HOVER_RANGE = 0.33333334F;

		private final Map<BlockPos, Long> unreachableFlowers = new HashMap<>();
		private int ticks;
		private int pollinatedTicks;
		private int lastSound;
		private Vec3 hoverPos;

		private PollinateTask() {
			setMutexBits(1);
		}

		@Override
		protected boolean isUseful() {
			if (flowerCooldown > 0 || hasNectar() || worldObj.isRaining()) {
				return false;
			}
			BlockPos flower = findFlower();
			if (flower == null) {
				flowerCooldown = MathHelper.getRandomIntegerInRange(rand, MIN_FLOWER_RETRY, MAX_FLOWER_RETRY);
				return false;
			}
			flowerPos = flower;
			return true;
		}

		private BlockPos findFlower() {
			long now = worldObj.getTotalWorldTime();
			unreachableFlowers.values().removeIf(until -> until <= now);
			for (int i = 0; i < MAX_TRIES; i++) {
				ChunkCoordinates found = NearbyBlocks.findNearest(EntityBee.this, RANGE, RANGE,
						(block, world, x, y, z) -> isValidFlower(world, x, y, z) && !unreachableFlowers.containsKey(new BlockPos(x, y, z)));
				if (found == null) {
					return null;
				}
				BlockPos flower = new BlockPos(found);
				if (reaches(getNavigator().getPathToXYZ(flower.getX(), flower.getY(), flower.getZ()), flower, 1)) {
					return flower;
				}
				unreachableFlowers.put(flower, now + UNREACHABLE_TICKS);
			}
			return null;
		}

		@Override
		public boolean continueExecuting() {
			return !isAngry() && isPollinating() && flowerPos != null && !worldObj.isRaining() && (pollinatedTicks <= FULL_TICKS || rand.nextFloat() < 0.2F);
		}

		@Override
		public void startExecuting() {
			ticks = 0;
			pollinatedTicks = 0;
			lastSound = 0;
			hoverPos = null;
			setBeeFlag(POLLINATING, true);
			resetTicksWithoutNectar();
		}

		@Override
		public void resetTask() {
			if (pollinatedTicks > FULL_TICKS) {
				setHasNectar(true);
			}
			setBeeFlag(POLLINATING, false);
			getNavigator().clearPathEntity();
			flowerCooldown = FLOWER_COOLDOWN;
		}

		@Override
		public void updateTask() {
			if (flowerPos == null) {
				return;
			}
			if (++ticks > MAX_TICKS) {
				dropFlower();
				return;
			}
			Vec3 flower = Vec3.createVectorHelper(flowerPos.getX() + 0.5D, flowerPos.getY() + 0.6D, flowerPos.getZ() + 0.5D);
			if (getDistance(flower.xCoord, flower.yCoord, flower.zCoord) > 1) {
				hoverPos = flower;
				moveToHoverPos();
				return;
			}
			if (hoverPos == null) {
				hoverPos = flower;
			}
			if (getDistance(hoverPos.xCoord, hoverPos.yCoord, hoverPos.zCoord) > MIN_DISTANCE) {
				moveToHoverPos();
			} else {
				if (rand.nextInt(MOVE_CHANCE) == 0) {
					hoverPos = Vec3.createVectorHelper(flower.xCoord + getHoverOffset(), flower.yCoord, flower.zCoord + getHoverOffset());
					moveToHoverPos();
				}
				getLookHelper().setLookPosition(flower.xCoord, flower.yCoord, flower.zCoord, 10, getVerticalFaceSpeed());
			}
			pollinatedTicks++;
			if (rand.nextFloat() < 0.05F && pollinatedTicks > lastSound + SOUND_INTERVAL) {
				lastSound = pollinatedTicks;
				playSound(Reference.MCAssetVer + ":entity.bee.pollinate", 1, 1);
			}
		}

		private void moveToHoverPos() {
			getMoveHelper().setMoveTo(hoverPos.xCoord, hoverPos.yCoord, hoverPos.zCoord, SPEED);
		}

		private float getHoverOffset() {
			return (rand.nextFloat() * 2 - 1) * HOVER_RANGE;
		}
	}

	private class GrowCropsTask extends PeacefulTask {

		private static final int CHANCE = 33;
		private static final int GROW_EFFECT = 2005;

		@Override
		protected boolean isUseful() {
			return cropsGrown < MAX_CROPS && hasNectar() && getHive() != null;
		}

		@Override
		public void updateTask() {
			if (rand.nextInt(CHANCE) != 0) {
				return;
			}
			int x = MathHelper.floor_double(posX);
			int y = MathHelper.floor_double(boundingBox.minY);
			int z = MathHelper.floor_double(posZ);
			for (int i = 1; i <= 2; i++) {
				if (grow(x, y - i, z)) {
					worldObj.playAuxSFX(GROW_EFFECT, x, y - i, z, 0);
					cropsGrown++;
				}
			}
		}

		private boolean grow(int x, int y, int z) {
			Block block = worldObj.getBlock(x, y, z);
			if (!BeePlantRegistry.isCrop(block) || !((IGrowable) block).func_149851_a/*canFertilize*/(worldObj, x, y, z, false)) {
				return false;
			}
			if (block instanceof BlockTorchflowerCrop || block instanceof BlockPitcherCrop || block instanceof BaseCaveVines) {
				// They only grow by one stage, which can be another block
				((IGrowable) block).func_149853_b/*fertilize*/(worldObj, rand, x, y, z);
			} else {
				worldObj.setBlockMetadataWithNotify(x, y, z, worldObj.getBlockMetadata(x, y, z) + 1, 3);
			}
			return true;
		}
	}

	private class WanderTask extends EntityAIBase {

		private static final int CHANCE = 7;
		private static final int RANGE = 8;

		private WanderTask() {
			setMutexBits(1);
		}

		@Override
		public boolean shouldExecute() {
			return getNavigator().noPath() && rand.nextInt(CHANCE) == 0;
		}

		@Override
		public boolean continueExecuting() {
			return !getNavigator().noPath();
		}

		@Override
		public void startExecuting() {
			Vec3 direction = getLook(1);
			double x = direction.xCoord;
			double z = direction.zCoord;
			if (getHive() != null && !isNear(hivePos, TOO_FAR / 2)) {
				x = hivePos.getX() + 0.5D - posX;
				z = hivePos.getZ() + 0.5D - posZ;
			}
			Vec3 target = AirPositions.findAboveGround(EntityBee.this, RANGE, 7, 1, 3, x, z, Math.PI / 2, true);
			if (target == null) {
				target = AirPositions.findAnywhere(EntityBee.this, RANGE, 4, -2, x, z, Math.PI / 2);
			}
			if (target != null) {
				getNavigator().tryMoveToXYZ(target.xCoord, target.yCoord, target.zCoord, 1);
			}
		}
	}
}
