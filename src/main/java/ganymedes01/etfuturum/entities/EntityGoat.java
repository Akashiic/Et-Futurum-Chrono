package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.api.OverworldAPI;
import ganymedes01.etfuturum.blocks.BaseLog;
import ganymedes01.etfuturum.blocks.BlockBambooBlock;
import ganymedes01.etfuturum.blocks.BlockNetherStem;
import ganymedes01.etfuturum.blocks.BlockStrippedLogCompat;
import ganymedes01.etfuturum.blocks.BlockStrippedNewLog;
import ganymedes01.etfuturum.blocks.BlockStrippedNewWood;
import ganymedes01.etfuturum.blocks.BlockStrippedOldLog;
import ganymedes01.etfuturum.blocks.BlockStrippedOldWood;
import ganymedes01.etfuturum.core.utils.helpers.BlockPos;
import ganymedes01.etfuturum.entities.ai.EntityAIFollowAdult;
import ganymedes01.etfuturum.entities.ai.EntityAIIdleWalk;
import ganymedes01.etfuturum.entities.ai.EntityAILongJump;
import ganymedes01.etfuturum.entities.ai.EntityAITemptWith;
import ganymedes01.etfuturum.entities.ai.PowderSnowAvoidingPathNavigator;
import ganymedes01.etfuturum.items.ItemGoatHorn;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLog;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class EntityGoat extends EntityAnimal implements EntityAILongJump.Jumper, IHeadTurnLimit {

	private static final int FLAGS = 16;
	private static final int FLAG_SCREAMING = 1;
	private static final int FLAG_LEFT_HORN = 2;
	private static final int FLAG_RIGHT_HORN = 4;
	private static final int FLAG_LOWERING_HEAD = 8;
	private static final int FLAG_LONG_JUMPING = 16;

	private static final double SCREAMING_CHANCE = 0.02D;
	private static final float MISSING_HORN_CHANCE = 0.1F;
	private static final float BABY_CHANCE = 0.05F;
	private static final float FALL_REDUCTION = 10;
	private static final float MAX_HEAD_TURN = 15;
	private static final int LOWER_HEAD_TICKS = 20;
	private static final float RAM_ANGLE = 30;
	private static final float BABY_RAM_ANGLE = 52.5F;

	private static final float JUMPING_SCALE = 0.7F;
	private static final int MIN_RAM_COOLDOWN = 600;
	private static final int MAX_RAM_COOLDOWN = 6000;
	private static final int MIN_SCREAMING_RAM_COOLDOWN = 100;
	private static final int MAX_SCREAMING_RAM_COOLDOWN = 300;

	private int ramCooldown;
	private int headTicks;
	private int prevHeadTicks;

	public EntityGoat(World world) {
		super(world);
		setSize(0.9F, 1.3F);
		navigator = new PowderSnowAvoidingPathNavigator(this, world);
		ramCooldown = MathHelper.getRandomIntegerInRange(rand, MIN_RAM_COOLDOWN, MAX_RAM_COOLDOWN);
		tasks.addTask(0, new EntityAISwimming(this));
		tasks.addTask(1, new EntityAIPanic(this, 2));
		tasks.addTask(2, new EntityAIMate(this, 1));
		tasks.addTask(3, new EntityAITemptWith(this, 1.25D, this::isBreedingItem));
		tasks.addTask(4, new RamTask());
		tasks.addTask(5, new EntityAILongJump<>(this, 600, 1200, 5, 5));
		tasks.addTask(6, new EntityAIFollowAdult(this, 1.25D));
		tasks.addTask(7, new EntityAIIdleWalk(this, 1, 2, 2, 1, EntityPlayer.class, 6));
		tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 6, 0.045F));
	}

	@Override
	public float getMaxHeadTurn() {
		return MAX_HEAD_TURN;
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(2);
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(10);
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.2D);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(FLAGS, (byte) (FLAG_LEFT_HORN | FLAG_RIGHT_HORN));
	}

	private boolean getMobFlag(int flag) {
		return (dataWatcher.getWatchableObjectByte(FLAGS) & flag) != 0;
	}

	private void setMobFlag(int flag, boolean value) {
		byte flags = dataWatcher.getWatchableObjectByte(FLAGS);
		dataWatcher.updateObject(FLAGS, (byte) (value ? flags | flag : flags & ~flag));
	}

	public boolean isScreaming() {
		return getMobFlag(FLAG_SCREAMING);
	}

	public void setScreaming(boolean screaming) {
		setMobFlag(FLAG_SCREAMING, screaming);
	}

	public boolean hasLeftHorn() {
		return getMobFlag(FLAG_LEFT_HORN);
	}

	public boolean hasRightHorn() {
		return getMobFlag(FLAG_RIGHT_HORN);
	}

	private boolean isLongJumping() {
		return getMobFlag(FLAG_LONG_JUMPING);
	}

	/**
	 * @return How far it lowers its head to ram something in radians, 0 if it doesn't
	 */
	public float getRamAngle(float partialTicks) {
		float ticks = prevHeadTicks + (headTicks - prevHeadTicks) * partialTicks;
		return (float) Math.toRadians(ticks / LOWER_HEAD_TICKS * (isChild() ? BABY_RAM_ANGLE : RAM_ANGLE));
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setBoolean("IsScreamingGoat", isScreaming());
		nbt.setBoolean("HasLeftHorn", hasLeftHorn());
		nbt.setBoolean("HasRightHorn", hasRightHorn());
		nbt.setInteger("RamCooldown", ramCooldown);
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		setScreaming(nbt.getBoolean("IsScreamingGoat"));
		setMobFlag(FLAG_LEFT_HORN, !nbt.hasKey("HasLeftHorn") || nbt.getBoolean("HasLeftHorn"));
		setMobFlag(FLAG_RIGHT_HORN, !nbt.hasKey("HasRightHorn") || nbt.getBoolean("HasRightHorn"));
		if (nbt.hasKey("RamCooldown")) {
			ramCooldown = nbt.getInteger("RamCooldown");
		}
	}

	@Override
	public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
		setScreaming(rand.nextDouble() < SCREAMING_CHANCE);
		IEntityLivingData group = AgeableGroupData.join(this, super.onSpawnWithEgg(data), BABY_CHANCE);
		if (!isChild() && rand.nextFloat() < MISSING_HORN_CHANCE) {
			setMobFlag(rand.nextBoolean() ? FLAG_LEFT_HORN : FLAG_RIGHT_HORN, false);
		}
		return group;
	}

	@Override
	public EntityAgeable createChild(EntityAgeable parent) {
		EntityGoat child = new EntityGoat(worldObj);
		EntityAgeable chosen = rand.nextBoolean() ? this : parent;
		child.setScreaming(chosen instanceof EntityGoat goat && goat.isScreaming() || rand.nextDouble() < SCREAMING_CHANCE);
		return child;
	}

	@Override
	public boolean getCanSpawnHere() {
		int x = MathHelper.floor_double(posX);
		int y = MathHelper.floor_double(boundingBox.minY);
		int z = MathHelper.floor_double(posZ);
		Block ground = worldObj.getBlock(x, y - 1, z);
		return (ground == Blocks.grass || ground == Blocks.stone || ground == Blocks.snow_layer || ground == Blocks.snow || ground == Blocks.packed_ice || ground == Blocks.gravel)
				&& worldObj.getFullBlockLightValue(x, y, z) > 8 && worldObj.checkNoEntityCollision(boundingBox)
				&& worldObj.getCollidingBoundingBoxes(this, boundingBox).isEmpty() && !worldObj.isAnyLiquid(boundingBox) && livesInBiome(x, z);
	}

	/**
	 * If the peaks of newer versions generate, goats only live there. Otherwise they are in the mountains of vanilla.
	 */
	private boolean livesInBiome(int x, int z) {
		return !OverworldAPI.isGenerated(worldObj) || !worldObj.getBiomeGenForCoords(x, z).getClass().getName().startsWith("net.minecraft.");
	}

	@Override
	public boolean isAIEnabled() {
		return true;
	}

	@Override
	public void onLivingUpdate() {
		super.onLivingUpdate();
		if (worldObj.isRemote) {
			prevHeadTicks = headTicks;
			headTicks = MathHelper.clamp_int(headTicks + (getMobFlag(FLAG_LOWERING_HEAD) ? 1 : -2), 0, LOWER_HEAD_TICKS);
		} else {
			if (ramCooldown > 0) {
				ramCooldown--;
			}
		}
	}

	/* Long jumps */

	@Override
	public void moveEntityWithHeading(float strafe, float forward) {
		if (isLongJumping()) {
			EntityAILongJump.move(this);
			prevLimbSwingAmount = limbSwingAmount;
			limbSwingAmount *= 0.6F;
		} else {
			super.moveEntityWithHeading(strafe, forward);
		}
	}

	@Override
	public void setLongJumping(boolean jumping) {
		setMobFlag(FLAG_LONG_JUMPING, jumping);
		double x = posX;
		double y = posY;
		double z = posZ;
		setScaleForAge(isChild());
		setPosition(x, y, z);
		if (jumping) {
			playSound(getSound("long_jump"), 1, 1);
		} else {
			playSound(getStepSound(), 2, 1);
		}
	}

	@Override
	public float getJumpingScale() {
		return JUMPING_SCALE;
	}

	@Override
	public void setScaleForAge(boolean isChild) {
		setScale((isChild ? 0.5F : 1) * (isLongJumping() ? JUMPING_SCALE : 1));
	}

	@Override
	protected void fall(float distance) {
		super.fall(distance - FALL_REDUCTION);
	}

	/* Food and milk */

	@Override
	public boolean isBreedingItem(ItemStack stack) {
		return stack != null && stack.getItem() == Items.wheat;
	}

	@Override
	public boolean interact(EntityPlayer player) {
		ItemStack held = player.getHeldItem();
		if (held != null && held.getItem() == Items.bucket && !isChild()) {
			if (!worldObj.isRemote) {
				playSound(getSound("milk"), 1, 1);
				giveMilk(player, held);
			}
			return true;
		}
		boolean food = isBreedingItem(held);
		boolean used = super.interact(player);
		if (used && food && !worldObj.isRemote) {
			playSound(getSound("eat"), 1, 0.8F + rand.nextFloat() * 0.4F);
		}
		return used;
	}

	private static void giveMilk(EntityPlayer player, ItemStack bucket) {
		ItemStack milk = new ItemStack(Items.milk_bucket);
		if (player.capabilities.isCreativeMode) {
			if (!player.inventory.hasItemStack(milk)) {
				player.inventory.addItemStackToInventory(milk);
			}
			return;
		}
		bucket.stackSize--;
		if (bucket.stackSize <= 0) {
			player.inventory.setInventorySlotContents(player.inventory.currentItem, milk);
		} else if (!player.inventory.addItemStackToInventory(milk)) {
			player.dropPlayerItemWithRandomChoice(milk, false);
		}
	}

	@Override
	protected Item getDropItem() {
		return null;
	}

	/* Horns */

	/**
	 * A goat always has the same instrument in its horns.
	 */
	public ItemStack createHorn() {
		int instrument = new Random(getUniqueID().hashCode()).nextInt(ItemGoatHorn.REGULAR_INSTRUMENTS);
		return ModItems.GOAT_HORN.newItemStack(1, isScreaming() ? ItemGoatHorn.REGULAR_INSTRUMENTS + instrument : instrument);
	}

	/**
	 * @return false if it has no horn left, or is a baby
	 */
	public boolean dropHorn() {
		if (isChild() || !hasLeftHorn() && !hasRightHorn()) {
			return false;
		}
		boolean left = hasLeftHorn() && (!hasRightHorn() || rand.nextBoolean());
		setMobFlag(left ? FLAG_LEFT_HORN : FLAG_RIGHT_HORN, false);
		EntityItem item = new EntityItem(worldObj, posX, posY, posZ, createHorn());
		item.motionX = rand.nextFloat() * 0.4D - 0.2D;
		item.motionY = 0.3D + rand.nextFloat() * 0.4D;
		item.motionZ = rand.nextFloat() * 0.4D - 0.2D;
		item.delayBeforeCanPickup = 10;
		worldObj.spawnEntityInWorld(item);
		return true;
	}

	/**
	 * Goats lose a horn when they ram stone, some ores or trees.
	 */
	public static boolean breaksHorns(World world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		if (block == Blocks.stone || block == Blocks.packed_ice || block == Blocks.iron_ore || block == Blocks.coal_ore || block == Blocks.emerald_ore
				|| ModBlocks.COPPER_ORE.isEnabled() && block == ModBlocks.COPPER_ORE.get()) {
			return true;
		}
		if (!(block instanceof BlockLog) || block instanceof BlockNetherStem || block instanceof BlockBambooBlock || block instanceof BlockStrippedLogCompat || block instanceof BlockStrippedOldLog
				|| block instanceof BlockStrippedOldWood || block instanceof BlockStrippedNewLog || block instanceof BlockStrippedNewWood) {
			return false;
		}
		//Only a log is natural, blocks with bark on all sides are not
		int meta = world.getBlockMetadata(x, y, z);
		return block instanceof BaseLog ? (meta & 3) == 0 : (meta & 12) != 12;
	}

	/* Sounds */

	private String getSound(String name) {
		return Reference.MCAssetVer + ":entity.goat." + (isScreaming() ? "screaming." : "") + name;
	}

	private static String getStepSound() {
		return Reference.MCAssetVer + ":entity.goat.step";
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
	protected void func_145780_a/*playStepSound*/(int x, int y, int z, Block block) {
		playSound(getStepSound(), 0.15F, 1);
	}

	@Override
	protected float getSoundVolume() {
		return 1;
	}

	private enum RamPhase {
		APPROACH, LOWER_HEAD, RAM
	}

	/**
	 * Walks to a place in line with its target, lowers its head and runs into the target.
	 */
	private class RamTask extends EntityAIBase {

		private static final double RANGE = 16;
		private static final int MIN_DISTANCE = 4;
		private static final int MAX_DISTANCE = 7;
		private static final double APPROACH_SPEED = 1.25D;
		private static final double RAM_SPEED = 3;
		private static final int MAX_APPROACH_TICKS = 160;
		private static final int MAX_RAM_TICKS = 200;
		private static final int MAX_STUCK_TICKS = 10;

		private EntityLivingBase target;
		private BlockPos targetBlock;
		private BlockPos start;
		private RamPhase phase;
		private int ticks;
		private int stuckTicks;
		private double endX;
		private double endZ;
		private double directionX;
		private double directionZ;

		private RamTask() {
			setMutexBits(7);
		}

		@Override
		public boolean shouldExecute() {
			if (ramCooldown > 0 || !onGround || isInWater() || isRiding() || getLeashed()) {
				return false;
			}
			target = findTarget();
			if (target == null || !chooseStart()) {
				ramCooldown = getFailCooldown();
				return false;
			}
			return true;
		}

		private int getFailCooldown() {
			return isScreaming() ? MIN_SCREAMING_RAM_COOLDOWN : MIN_RAM_COOLDOWN;
		}

		private EntityLivingBase findTarget() {
			EntityLivingBase nearest = null;
			List<EntityLivingBase> entities = worldObj.getEntitiesWithinAABB(EntityLivingBase.class, boundingBox.expand(RANGE, RANGE, RANGE));
			entities.sort(Comparator.comparingDouble(EntityGoat.this::getDistanceSqToEntity));
			for (EntityLivingBase entity : entities) {
				if (canRam(entity) && getDistanceSqToEntity(entity) <= RANGE * RANGE && getEntitySenses().canSee(entity)) {
					nearest = entity;
					break;
				}
			}
			return nearest;
		}

		private boolean canRam(EntityLivingBase entity) {
			if (!entity.isEntityAlive() || entity instanceof EntityGoat || entity.isEntityInvulnerable()) {
				return false;
			}
			if (entity instanceof EntityPlayer player) {
				return !player.capabilities.disableDamage && worldObj.difficultySetting != EnumDifficulty.PEACEFUL;
			}
			return !(entity instanceof EntityArmourStand) || worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing");
		}

		/**
		 * Goats only ram along an axis. From each side of the target they start as far away as they can walk in a straight line.
		 */
		private boolean chooseStart() {
			targetBlock = getBlock(target);
			List<BlockPos> starts = new ArrayList<>();
			for (int side = 0; side < 4; side++) {
				int stepX = side == 0 ? 1 : side == 1 ? -1 : 0;
				int stepZ = side == 2 ? 1 : side == 3 ? -1 : 0;
				int distance = 0;
				while (distance < MAX_DISTANCE && canWalkAt(targetBlock.getX() + stepX * (distance + 1), targetBlock.getY(), targetBlock.getZ() + stepZ * (distance + 1))) {
					distance++;
				}
				if (distance >= MIN_DISTANCE) {
					starts.add(new BlockPos(targetBlock.getX() + stepX * distance, targetBlock.getY(), targetBlock.getZ() + stepZ * distance));
				}
			}
			starts.sort(Comparator.comparingDouble(pos -> getDistanceSq(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D)));
			for (BlockPos pos : starts) {
				if (canReach(pos)) {
					start = pos;
					return true;
				}
			}
			return false;
		}

		private boolean canWalkAt(int x, int y, int z) {
			return World.doesBlockHaveSolidTopSurface(worldObj, x, y - 1, z) && isFree(x, y, z) && isFree(x, y + 1, z);
		}

		private boolean isFree(int x, int y, int z) {
			Block block = worldObj.getBlock(x, y, z);
			return block.getBlocksMovement(worldObj, x, y, z) && !block.getMaterial().isLiquid() && block != Blocks.fire
					&& !(ModBlocks.POWDER_SNOW.isEnabled() && block == ModBlocks.POWDER_SNOW.get());
		}

		private boolean canReach(BlockPos pos) {
			if (isAt(pos)) {
				return true;
			}
			PathEntity path = getNavigator().getPathToXYZ(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
			if (path == null) {
				return false;
			}
			PathPoint end = path.getFinalPathPoint();
			return end.xCoord == pos.getX() && end.yCoord == pos.getY() && end.zCoord == pos.getZ();
		}

		private BlockPos getBlock(EntityLivingBase entity) {
			return new BlockPos(MathHelper.floor_double(entity.posX), MathHelper.floor_double(entity.boundingBox.minY + 0.001D), MathHelper.floor_double(entity.posZ));
		}

		private boolean isAt(BlockPos pos) {
			BlockPos own = getBlock(EntityGoat.this);
			return own.getX() == pos.getX() && own.getY() == pos.getY() && own.getZ() == pos.getZ();
		}

		@Override
		public void startExecuting() {
			ticks = 0;
			approach();
		}

		private void approach() {
			phase = RamPhase.APPROACH;
			setMobFlag(FLAG_LOWERING_HEAD, false);
			getNavigator().tryMoveToXYZ(start.getX() + 0.5D, start.getY(), start.getZ() + 0.5D, APPROACH_SPEED);
		}

		@Override
		public boolean continueExecuting() {
			return ramCooldown == 0;
		}

		@Override
		public boolean isInterruptible() {
			return phase != RamPhase.RAM;
		}

		@Override
		public void updateTask() {
			ticks++;
			if (phase == RamPhase.RAM) {
				ram();
				return;
			}
			if (!canRam(target) || getDistanceSqToEntity(target) > 2 * RANGE * RANGE || phase == RamPhase.APPROACH && ticks > MAX_APPROACH_TICKS) {
				ramCooldown = getFailCooldown();
				return;
			}
			getLookHelper().setLookPositionWithEntity(target, 30, 30);
			BlockPos block = getBlock(target);
			if (block.getX() != targetBlock.getX() || block.getY() != targetBlock.getY() || block.getZ() != targetBlock.getZ()) {
				if (chooseStart()) {
					approach();
				} else {
					ramCooldown = getFailCooldown();
				}
			} else if (phase == RamPhase.APPROACH) {
				if (isAt(start)) {
					phase = RamPhase.LOWER_HEAD;
					ticks = 0;
					getNavigator().clearPathEntity();
					setMobFlag(FLAG_LOWERING_HEAD, true);
				} else if (getDistanceSq(start.getX() + 0.5D, start.getY(), start.getZ() + 0.5D) < 2) {
					//The navigator already stops next to its goal
					getNavigator().clearPathEntity();
					getMoveHelper().setMoveTo(start.getX() + 0.5D, start.getY(), start.getZ() + 0.5D, APPROACH_SPEED);
				} else if (getNavigator().noPath()) {
					getNavigator().tryMoveToXYZ(start.getX() + 0.5D, start.getY(), start.getZ() + 0.5D, APPROACH_SPEED);
				}
			} else {
				faceTarget();
				if (ticks >= LOWER_HEAD_TICKS) {
					startRamming();
				}
			}
		}

		private void faceTarget() {
			float yaw = (float) Math.toDegrees(Math.atan2(target.posZ - posZ, target.posX - posX)) - 90;
			rotationYaw += MathHelper.clamp_float(MathHelper.wrapAngleTo180_float(yaw - rotationYaw), -30, 30);
			renderYawOffset = rotationYaw;
		}

		private void startRamming() {
			phase = RamPhase.RAM;
			playSound(getSound("prepare_ram"), 1, 1);
			ticks = 0;
			stuckTicks = 0;
			endX = targetBlock.getX() + 0.5D + 0.5D * Integer.signum(targetBlock.getX() - start.getX());
			endZ = targetBlock.getZ() + 0.5D + 0.5D * Integer.signum(targetBlock.getZ() - start.getZ());
			double distance = Math.sqrt((endX - posX) * (endX - posX) + (endZ - posZ) * (endZ - posZ));
			directionX = (endX - posX) / distance;
			directionZ = (endZ - posZ) / distance;
		}

		private void ram() {
			EntityLivingBase victim = findVictim();
			if (victim != null) {
				hit(victim);
				playSound(getSound("ram_impact"), 1, 1);
				finish();
				return;
			}
			int x = MathHelper.floor_double(posX + directionX);
			int y = MathHelper.floor_double(boundingBox.minY + 0.001D);
			int z = MathHelper.floor_double(posZ + directionZ);
			if (breaksHorns(worldObj, x, y, z) || breaksHorns(worldObj, x, y + 1, z)) {
				playSound(getSound("ram_impact"), 1, 1);
				if (dropHorn()) {
					playSound(Reference.MCAssetVer + ":entity.goat.horn_break", 1, 1);
				}
				finish();
				return;
			}
			stuckTicks = isCollidedHorizontally ? stuckTicks + 1 : 0;
			double left = (endX - posX) * directionX + (endZ - posZ) * directionZ;
			if (left < 0.25D || ticks > MAX_RAM_TICKS || stuckTicks > MAX_STUCK_TICKS || isInWater()) {
				finish();
				return;
			}
			getMoveHelper().setMoveTo(endX, boundingBox.minY, endZ, RAM_SPEED);
		}

		private EntityLivingBase findVictim() {
			List<EntityLivingBase> touched = worldObj.getEntitiesWithinAABB(EntityLivingBase.class, boundingBox.expand(0.1D, 0, 0.1D));
			for (EntityLivingBase entity : touched) {
				if (canRam(entity)) {
					return entity;
				}
			}
			return null;
		}

		private void hit(EntityLivingBase victim) {
			//Nobody holds it against a goat
			EntityLivingBase enemy = victim.getAITarget();
			float damage = isChild() ? 1 : (float) getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue();
			victim.attackEntityFrom(DamageSource.causeMobDamage(EntityGoat.this), damage);
			victim.setRevengeTarget(enemy);

			double strength = MathHelper.clamp_float(getAIMoveSpeed() * 1.65F, 0.2F, 3) + 0.25D * (getLevel(Potion.moveSpeed) - getLevel(Potion.moveSlowdown));
			strength *= isChild() ? 1 : 2.5D;
			if (victim instanceof EntityPlayer player && player.isBlocking()) {
				strength *= 0.5D;
			}
			strength *= 1 - victim.getEntityAttribute(SharedMonsterAttributes.knockbackResistance).getAttributeValue();
			if (strength > 0) {
				victim.isAirBorne = true;
				victim.velocityChanged = true;
				victim.motionX = victim.motionX / 2 + directionX * strength;
				victim.motionZ = victim.motionZ / 2 + directionZ * strength;
				if (victim.onGround) {
					victim.motionY = Math.min(0.4D, victim.motionY / 2 + strength);
				}
			}
		}

		private int getLevel(Potion potion) {
			PotionEffect effect = getActivePotionEffect(potion);
			return effect == null ? 0 : effect.getAmplifier() + 1;
		}

		private void finish() {
			ramCooldown = isScreaming() ? MathHelper.getRandomIntegerInRange(rand, MIN_SCREAMING_RAM_COOLDOWN, MAX_SCREAMING_RAM_COOLDOWN)
					: MathHelper.getRandomIntegerInRange(rand, MIN_RAM_COOLDOWN, MAX_RAM_COOLDOWN);
		}

		@Override
		public void resetTask() {
			setMobFlag(FLAG_LOWERING_HEAD, false);
			getNavigator().clearPathEntity();
			target = null;
			if (ramCooldown == 0) {
				ramCooldown = getFailCooldown();
			}
		}
	}
}
