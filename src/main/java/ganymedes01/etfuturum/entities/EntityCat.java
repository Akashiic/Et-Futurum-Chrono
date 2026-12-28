package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.compat.CompatBelowCore;
import ganymedes01.etfuturum.core.handlers.MobSoundHandler;
import ganymedes01.etfuturum.core.handlers.ParrotShoulderHandler;
import ganymedes01.etfuturum.core.utils.helpers.BlockPos;
import ganymedes01.etfuturum.entities.ai.EndermanBlocks;
import ganymedes01.etfuturum.entities.ai.EntityAICustomAvoidEntity;
import ganymedes01.etfuturum.entities.ai.EntityAICustomNearestAttackableTarget;
import ganymedes01.etfuturum.entities.ai.EntityAIMoveToBlock;
import ganymedes01.etfuturum.entities.ai.EntityAITemptWith;
import ganymedes01.etfuturum.recipes.ModRecipes;
import ganymedes01.etfuturum.world.CatSpawner;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIFollowOwner;
import net.minecraft.entity.ai.EntityAILeapAtTarget;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAIOcelotAttack;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Lives in villages. It is an ocelot for everything that is afraid of those or looks for a sitting one, but doesn't share its behaviour.
 */
public class EntityCat extends EntityOcelot {

	private static final int FLAGS = 19;
	private static final int FLAG_LYING = 1;
	private static final int FLAG_RELAXED = 2;
	private static final int COLLAR_COLOR = 20;

	private static final int DEFAULT_COLLAR_COLOR = 14;
	private static final float BABY_CHANCE = 0.05F;
	private static final int TAME_CHANCE = 3;
	private static final int HUNT_CHANCE = 3;
	private static final int SOUND_INTERVAL = 120;
	private static final int PURR_INTERVAL = 5;
	private static final int BEGGING_INTERVAL = 100;

	private static final double SNEAK_SPEED = 0.6D;
	private static final double WALK_SPEED = 0.8D;
	private static final double SPRINT_SPEED = 1.33D;

	private TemptTask temptTask;
	/** Unlike the pose, which it also has when it sits on something by itself. */
	private boolean orderedToSit;

	private float lying, prevLying;
	private float lyingTail, prevLyingTail;
	private float relaxed, prevRelaxed;
	private boolean nextToSleeper;

	public EntityCat(World world) {
		super(world);
		setSize(0.6F, 0.7F);
		tasks.taskEntries.clear();
		targetTasks.taskEntries.clear();
		temptTask = new TemptTask();
		tasks.addTask(1, new EntityAISwimming(this));
		tasks.addTask(1, new PanicTask());
		tasks.addTask(2, aiSit);
		tasks.addTask(3, new RelaxOnOwnerTask());
		tasks.addTask(4, temptTask);
		tasks.addTask(4, new AvoidPlayersTask());
		tasks.addTask(5, new LieOnBedTask());
		tasks.addTask(6, new EntityAIFollowOwner(this, 1, 10, 5));
		tasks.addTask(7, new SitOnBlockTask());
		tasks.addTask(8, new EntityAILeapAtTarget(this, 0.3F));
		tasks.addTask(9, new AttackTask());
		tasks.addTask(10, new EntityAIMate(this, WALK_SPEED));
		tasks.addTask(11, new EntityAIWander(this, WALK_SPEED));
		tasks.addTask(12, new EntityAIWatchClosest(this, EntityPlayer.class, 10));
		targetTasks.addTask(1, new HuntTask(EntityRabbit.class, prey -> true));
		targetTasks.addTask(1, new HuntTask(EntityTurtle.class, prey -> ((EntityTurtle) prey).isChild() && !prey.isInWater()));
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(3);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(FLAGS, (byte) 0);
		dataWatcher.addObject(COLLAR_COLOR, (byte) DEFAULT_COLLAR_COLOR);
	}

	private boolean getMobFlag(int flag) {
		return (dataWatcher.getWatchableObjectByte(FLAGS) & flag) != 0;
	}

	private void setMobFlag(int flag, boolean value) {
		byte flags = dataWatcher.getWatchableObjectByte(FLAGS);
		dataWatcher.updateObject(FLAGS, (byte) (value ? flags | flag : flags & ~flag));
	}

	/**
	 * The variant is stored where ocelots have their skin.
	 */
	public Variant getVariant() {
		return Variant.byId(getTameSkin());
	}

	public void setVariant(Variant variant) {
		setTameSkin(variant.ordinal());
	}

	/**
	 * @return The colour in the order of wool
	 */
	public int getCollarColor() {
		return dataWatcher.getWatchableObjectByte(COLLAR_COLOR) & 15;
	}

	public void setCollarColor(int color) {
		dataWatcher.updateObject(COLLAR_COLOR, (byte) (color & 15));
	}

	public boolean isLying() {
		return getMobFlag(FLAG_LYING);
	}

	public void setLying(boolean lying) {
		setMobFlag(FLAG_LYING, lying);
	}

	private boolean isRelaxed() {
		return getMobFlag(FLAG_RELAXED);
	}

	public boolean isOrderedToSit() {
		return orderedToSit;
	}

	public void setOrderedToSit(boolean sit) {
		orderedToSit = sit;
		aiSit.setSitting(sit);
	}

	/**
	 * @return If it asks a player for fish
	 */
	public boolean isBegging() {
		return temptTask.isRunning() && !isTamed();
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setString("variant", getVariant().getName());
		nbt.setByte("CollarColor", (byte) getCollarColor());
		nbt.setBoolean("Sitting", orderedToSit);
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		if (nbt.hasKey("variant")) {
			setVariant(Variant.byName(nbt.getString("variant")));
		}
		setCollarColor(nbt.hasKey("CollarColor") ? nbt.getByte("CollarColor") : DEFAULT_COLLAR_COLOR);
		orderedToSit = nbt.getBoolean("Sitting");
	}

	@Override
	public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
		//An ocelot would bring kittens of its own kind
		getEntityAttribute(SharedMonsterAttributes.followRange).applyModifier(new AttributeModifier("Random spawn bonus", rand.nextGaussian() * 0.05D, 1));
		setVariant(chooseVariant());
		return AgeableGroupData.join(this, data, BABY_CHANCE);
	}

	/**
	 * Only full moons and witch huts bring entirely black cats.
	 */
	private Variant chooseVariant() {
		if (CatSpawner.isInWitchHut(worldObj, MathHelper.floor_double(posX), MathHelper.floor_double(posY), MathHelper.floor_double(posZ))) {
			return Variant.ALL_BLACK;
		}
		int variants = worldObj.getCurrentMoonPhaseFactor() >= 0.9F ? Variant.VALUES.length : Variant.ALL_BLACK.ordinal();
		return Variant.byId(rand.nextInt(variants));
	}

	@Override
	public EntityCat createChild(EntityAgeable parent) {
		EntityCat child = new EntityCat(worldObj);
		EntityCat other = parent instanceof EntityCat cat ? cat : this;
		child.setVariant((rand.nextBoolean() ? this : other).getVariant());
		if (isTamed()) {
			child.func_152115_b/*setOwnerId*/(func_152113_b/*getOwnerId*/());
			child.setTamed(true);
			child.setCollarColor(mixColors(getCollarColor(), other.getCollarColor()));
		}
		return child;
	}

	/**
	 * @return What the dyes of both colours make, or one of them if they can't be mixed
	 */
	private int mixColors(int first, int second) {
		InventoryCrafting grid = new InventoryCrafting(new Container() {
			@Override
			public boolean canInteractWith(EntityPlayer player) {
				return false;
			}
		}, 2, 1);
		grid.setInventorySlotContents(0, new ItemStack(Items.dye, 1, 15 - first));
		grid.setInventorySlotContents(1, new ItemStack(Items.dye, 1, 15 - second));
		int mixed = ModRecipes.getDyeColor(CraftingManager.getInstance().findMatchingRecipe(grid, worldObj));
		return mixed >= 0 ? mixed : rand.nextBoolean() ? first : second;
	}

	@Override
	public boolean getCanSpawnHere() {
		int x = MathHelper.floor_double(posX);
		int y = MathHelper.floor_double(boundingBox.minY);
		int z = MathHelper.floor_double(posZ);
		return worldObj.getBlock(x, y - 1, z) == Blocks.grass && worldObj.getFullBlockLightValue(x, y, z) > 8 && worldObj.checkNoEntityCollision(boundingBox)
				&& worldObj.getCollidingBoundingBoxes(this, boundingBox).isEmpty() && !worldObj.isAnyLiquid(boundingBox);
	}

	@Override
	public boolean attackEntityAsMob(Entity target) {
		return target.attackEntityFrom(DamageSource.causeMobDamage(this), (float) getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue());
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		if (!isEntityInvulnerable()) {
			orderedToSit = false;
		}
		return super.attackEntityFrom(source, amount);
	}

	@Override
	public void onUpdate() {
		super.onUpdate();
		if (worldObj.isRemote) {
			updatePose();
		} else if (ticksExisted % PURR_INTERVAL == 0 && (isLying() || isRelaxed())) {
			playSound("mob.cat.purr", 0.6F + 0.4F * (rand.nextFloat() - rand.nextFloat()), 1);
		}
	}

	private void updatePose() {
		prevLying = lying;
		prevLyingTail = lyingTail;
		prevRelaxed = relaxed;
		boolean isLying = isLying();
		lying = MathHelper.clamp_float(lying + (isLying ? 0.15F : -0.22F), 0, 1);
		lyingTail = MathHelper.clamp_float(lyingTail + (isLying ? 0.08F : -0.13F), 0, 1);
		relaxed = MathHelper.clamp_float(relaxed + (isRelaxed() ? 0.1F : -0.13F), 0, 1);
		nextToSleeper = false;
		if (isLying) {
			AxisAlignedBB area = AxisAlignedBB.getBoundingBox(Math.floor(posX) - 2, Math.floor(posY) - 2, Math.floor(posZ) - 2, Math.floor(posX) + 3, Math.floor(posY) + 3, Math.floor(posZ) + 3);
			for (Object player : worldObj.playerEntities) {
				if (((EntityPlayer) player).isPlayerSleeping() && ((EntityPlayer) player).boundingBox.intersectsWith(area)) {
					nextToSleeper = true;
					break;
				}
			}
		}
	}

	public float getLyingAmount(float partialTicks) {
		return prevLying + (lying - prevLying) * partialTicks;
	}

	public float getLyingTailAmount(float partialTicks) {
		return prevLyingTail + (lyingTail - prevLyingTail) * partialTicks;
	}

	public float getRelaxedAmount(float partialTicks) {
		return prevRelaxed + (relaxed - prevRelaxed) * partialTicks;
	}

	public boolean isNextToSleeper() {
		return nextToSleeper;
	}

	/* Players */

	@Override
	public boolean isBreedingItem(ItemStack stack) {
		return stack != null && stack.getItem() == Items.fish && stack.getItemDamage() <= 1;
	}

	@Override
	public boolean interact(EntityPlayer player) {
		ItemStack held = player.getHeldItem();
		boolean isOwner = isTamed() && func_152114_e/*isOwner*/(player);
		if (isOwner) {
			int color = MobDyes.getColor(held);
			if (color >= 0 && color != getCollarColor()) {
				if (!worldObj.isRemote) {
					MobDyes.playSound(this);
					setCollarColor(color);
					consume(player, held);
					func_110163_bv/*enablePersistence*/();
				}
				return true;
			}
			if (isBreedingItem(held) && getHealth() < getMaxHealth()) {
				if (!worldObj.isRemote) {
					heal(((ItemFood) Items.fish).func_150905_g/*getHealAmount*/(held));
					consume(player, held);
					MobSoundHandler.playEatSound(this);
				}
				return true;
			}
		} else if (!isTamed() && isBreedingItem(held)) {
			if (!worldObj.isRemote) {
				consume(player, held);
				tryToTame(player);
				func_110163_bv/*enablePersistence*/();
				MobSoundHandler.playEatSound(this);
			}
			return true;
		}

		boolean wasOrderedToSit = orderedToSit;
		boolean used = super.interact(player);
		//Ocelots also stand up or sit down when the item was used
		setOrderedToSit(isOwner && !used && !worldObj.isRemote ? !wasOrderedToSit : wasOrderedToSit);
		if (used && !worldObj.isRemote) {
			func_110163_bv/*enablePersistence*/();
		}
		if (isOwner && !used && held != null) {
			//Other mods have items for mobs
			held.interactWithEntity(player, this);
		}
		return used || isOwner;
	}

	private void tryToTame(EntityPlayer player) {
		boolean tamed = rand.nextInt(TAME_CHANCE) == 0;
		if (tamed) {
			setTamed(true);
			func_152115_b/*setOwnerId*/(player.getUniqueID().toString());
			setOrderedToSit(true);
			setAttackTarget(null);
			getNavigator().clearPathEntity();
		}
		worldObj.setEntityState(this, (byte) (tamed ? 7 : 6));
	}

	private static void consume(EntityPlayer player, ItemStack stack) {
		if (!player.capabilities.isCreativeMode && --stack.stackSize <= 0) {
			player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
		}
	}

	@Override
	public String getCommandSenderName() {
		return hasCustomNameTag() ? getCustomNameTag() : StatCollector.translateToLocal("entity.etfuturum.cat.name");
	}

	/* Drops and sounds */

	@Override
	protected Item getDropItem() {
		return Items.string;
	}

	@Override
	protected void dropFewItems(boolean hitByPlayer, int looting) {
		int count = rand.nextInt(3);
		if (count > 0) {
			dropItem(Items.string, count);
		}
	}

	@Override
	protected String getLivingSound() {
		return isTamed() ? super.getLivingSound() : MobSoundHandler.getCatSound(this, "stray_ambient");
	}

	@Override
	public int getTalkInterval() {
		return SOUND_INTERVAL;
	}

	@Override
	protected float getSoundVolume() {
		return 1;
	}

	public enum Variant {
		TABBY, BLACK, RED, SIAMESE, BRITISH_SHORTHAIR, CALICO, PERSIAN, RAGDOLL, WHITE, JELLIE, ALL_BLACK;

		public static final Variant[] VALUES = values();

		private final String name = name().toLowerCase(Locale.ENGLISH);

		public String getName() {
			return name;
		}

		public static Variant byId(int id) {
			return id >= 0 && id < VALUES.length ? VALUES[id] : BLACK;
		}

		public static Variant byName(String name) {
			for (Variant variant : VALUES) {
				if (name.equals(variant.name) || name.equals("minecraft:" + variant.name)) {
					return variant;
				}
			}
			return BLACK;
		}
	}

	private class PanicTask extends EntityAIPanic {

		private PanicTask() {
			super(EntityCat.this, 1.5D);
		}

		@Override
		public boolean shouldExecute() {
			return !orderedToSit && super.shouldExecute();
		}
	}

	private class HuntTask extends EntityAICustomNearestAttackableTarget {

		private HuntTask(Class<? extends Entity> prey, IEntitySelector selector) {
			super(EntityCat.this, prey, HUNT_CHANCE, false, false, selector);
		}

		@Override
		public boolean shouldExecute() {
			return !isTamed() && super.shouldExecute();
		}
	}

	private class AvoidPlayersTask extends EntityAICustomAvoidEntity {

		private AvoidPlayersTask() {
			super(EntityCat.this, EntityPlayer.class, 16, WALK_SPEED, SPRINT_SPEED,
					player -> !((EntityPlayer) player).capabilities.isCreativeMode && !ParrotShoulderHandler.isSpectating((EntityPlayer) player));
		}

		@Override
		public boolean shouldExecute() {
			return !isTamed() && super.shouldExecute();
		}

		@Override
		public boolean continueExecuting() {
			return !isTamed() && super.continueExecuting();
		}
	}

	/**
	 * Quick movements of the player scare the cat, until it trusts that player for a while.
	 */
	private class TemptTask extends EntityAITemptWith {

		private static final double SCARE_DISTANCE = 6;

		private boolean running;
		private EntityPlayer trusted;
		private double playerX, playerY, playerZ;
		private float playerYaw, playerPitch;

		private TemptTask() {
			super(EntityCat.this, SNEAK_SPEED, EntityCat.this::isBreedingItem);
		}

		private boolean isRunning() {
			return running;
		}

		@Override
		public boolean shouldExecute() {
			return !isTamed() && super.shouldExecute();
		}

		@Override
		public boolean continueExecuting() {
			return !isTamed() && super.continueExecuting() && !isScared();
		}

		private boolean isScared() {
			if (player == trusted) {
				return false;
			}
			if (getDistanceSqToEntity(player) < SCARE_DISTANCE * SCARE_DISTANCE) {
				if (player.getDistanceSq(playerX, playerY, playerZ) > 0.01D || Math.abs(player.rotationPitch - playerPitch) > 5 || Math.abs(player.rotationYaw - playerYaw) > 5) {
					return true;
				}
			} else {
				playerX = player.posX;
				playerY = player.posY;
				playerZ = player.posZ;
			}
			playerYaw = player.rotationYaw;
			playerPitch = player.rotationPitch;
			return false;
		}

		@Override
		public void startExecuting() {
			super.startExecuting();
			running = true;
			playerX = player.posX;
			playerY = player.posY;
			playerZ = player.posZ;
			playerYaw = player.rotationYaw;
			playerPitch = player.rotationPitch;
		}

		@Override
		public void updateTask() {
			super.updateTask();
			if (trusted == null && rand.nextInt(600) == 0) {
				trusted = player;
			} else if (rand.nextInt(500) == 0) {
				trusted = null;
			}
			if (ticksExisted % BEGGING_INTERVAL == 0) {
				MobSoundHandler.playBeggingSound(EntityCat.this);
			}
		}

		@Override
		public void resetTask() {
			super.resetTask();
			running = false;
		}
	}

	private class AttackTask extends EntityAIOcelotAttack {

		private static final double PATH_END_DISTANCE = 2;

		private AttackTask() {
			super(EntityCat.this);
		}

		@Override
		public void updateTask() {
			super.updateTask();
			EntityLivingBase prey = getAttackTarget();
			//The path may end out of reach of prey that is this small
			if (prey != null && getDistanceSqToEntity(prey) < PATH_END_DISTANCE * PATH_END_DISTANCE) {
				getMoveHelper().setMoveTo(prey.posX, prey.posY, prey.posZ, WALK_SPEED);
			}
		}
	}

	private abstract class RestOnBlockTask extends EntityAIMoveToBlock {

		private static final double CENTER_DISTANCE = 0.2D;

		private RestOnBlockTask(double speed, int height) {
			super(EntityCat.this, speed, 8, height);
		}

		@Override
		protected boolean isAtDestination() {
			return getDistanceSq(destinationBlock.getX() + 0.5D, destinationBlock.getY() + 1, destinationBlock.getZ() + 0.5D) < 1;
		}

		@Override
		public void updateTask() {
			super.updateTask();
			double x = destinationBlock.getX() + 0.5D;
			double z = destinationBlock.getZ() + 0.5D;
			//Paths end at the edge of the block
			if (getIsAboveDestination() && getDistanceSq(x, posY, z) > CENTER_DISTANCE * CENTER_DISTANCE) {
				getMoveHelper().setMoveTo(x, posY, z, SNEAK_SPEED);
			}
		}
	}

	/**
	 * Lies down on a bed. The cat goes there over and over again while nothing else happens.
	 */
	private class LieOnBedTask extends RestOnBlockTask {

		private static final int INTERVAL = 80;
		private static final int SEARCH_HEIGHT = 6;

		private LieOnBedTask() {
			super(1.1D, SEARCH_HEIGHT);
		}

		@Override
		public boolean shouldExecute() {
			if (!isTamed() || orderedToSit || isLying()) {
				return false;
			}
			return super.shouldExecute();
		}

		@Override
		protected int getSearchDelay() {
			return INTERVAL;
		}

		/**
		 * Beds next to it are for the task to sit.
		 */
		@Override
		protected int getSearchStart() {
			return -2;
		}

		@Override
		public boolean continueExecuting() {
			return isTamed() && !orderedToSit && super.continueExecuting();
		}

		@Override
		public void startExecuting() {
			super.startExecuting();
			setSitting(false);
		}

		@Override
		public void updateTask() {
			super.updateTask();
			setSitting(false);
			setLying(getIsAboveDestination());
		}

		@Override
		public void resetTask() {
			super.resetTask();
			setLying(false);
		}

		@Override
		protected boolean shouldMoveTo(World world, BlockPos pos) {
			return world.getBlock(pos.getX(), pos.getY(), pos.getZ()) instanceof BlockBed && world.isAirBlock(pos.getX(), pos.getY() + 1, pos.getZ());
		}
	}

	/**
	 * Sits on closed chests, burning furnaces and the foot of beds.
	 */
	private class SitOnBlockTask extends RestOnBlockTask {

		private SitOnBlockTask() {
			super(WALK_SPEED, 1);
		}

		@Override
		public boolean shouldExecute() {
			return isTamed() && !orderedToSit && super.shouldExecute();
		}

		@Override
		public boolean continueExecuting() {
			return isTamed() && !orderedToSit && super.continueExecuting();
		}

		@Override
		public void updateTask() {
			super.updateTask();
			setSitting(getIsAboveDestination());
		}

		@Override
		public void resetTask() {
			super.resetTask();
			setSitting(false);
		}

		@Override
		protected boolean shouldMoveTo(World world, BlockPos pos) {
			int x = pos.getX();
			int y = pos.getY();
			int z = pos.getZ();
			if (!world.isAirBlock(x, y + 1, z)) {
				return false;
			}
			Block block = world.getBlock(x, y, z);
			if (block == Blocks.chest) {
				return world.getTileEntity(x, y, z) instanceof TileEntityChest chest && chest.numPlayersUsing < 1;
			}
			return block == Blocks.lit_furnace || block instanceof BlockBed && !BlockBed.isBlockHeadOfBed(world.getBlockMetadata(x, y, z));
		}
	}

	/**
	 * Lies down next to its sleeping owner, and may bring a gift in the morning.
	 */
	private class RelaxOnOwnerTask extends EntityAIBase {

		private static final double OWNER_DISTANCE = 10;
		private static final int RELAX_TICKS = 16;
		private static final int PATH_INTERVAL = 10;
		private static final float GIFT_CHANCE = 0.7F;
		/** The part of the day in which there is no gift for waking up. */
		private static final int DAY_START = 362;
		private static final int DAY_END = 23667;
		private static final int NIGHT_SKIP = 100;

		private EntityPlayer owner;
		private BlockPos goal;
		private boolean sleptWell;
		private long lastTime;
		private int ticks;
		private int ticksOnBed;

		private RelaxOnOwnerTask() {
			setMutexBits(3);
		}

		@Override
		public boolean shouldExecute() {
			if (!isTamed() || orderedToSit || !(getOwner() instanceof EntityPlayer player) || !player.isPlayerSleeping() || getDistanceSqToEntity(player) > OWNER_DISTANCE * OWNER_DISTANCE) {
				return false;
			}
			int x = MathHelper.floor_double(player.posX);
			int y = MathHelper.floor_double(player.posY);
			int z = MathHelper.floor_double(player.posZ);
			if (player.playerLocation != null) {
				x = player.playerLocation.posX;
				y = player.playerLocation.posY;
				z = player.playerLocation.posZ;
			}
			if (!(worldObj.getBlock(x, y, z) instanceof BlockBed)) {
				return false;
			}
			int meta = worldObj.getBlockMetadata(x, y, z);
			if (BlockBed.isBlockHeadOfBed(meta)) {
				int[] direction = BlockBed.field_149981_a[BlockBed.getDirection(meta)];
				x -= direction[0];
				z -= direction[1];
			}
			owner = player;
			goal = new BlockPos(x, y, z);
			return !isOccupied();
		}

		private boolean isOccupied() {
			AxisAlignedBB area = AxisAlignedBB.getBoundingBox(goal.getX() - 2, goal.getY() - 2, goal.getZ() - 2, goal.getX() + 3, goal.getY() + 3, goal.getZ() + 3);
			for (EntityCat cat : (List<EntityCat>) worldObj.getEntitiesWithinAABB(EntityCat.class, area)) {
				if (cat != EntityCat.this && (cat.isLying() || cat.isRelaxed())) {
					return true;
				}
			}
			return false;
		}

		@Override
		public boolean continueExecuting() {
			return isTamed() && !orderedToSit && owner.isPlayerSleeping() && owner.isEntityAlive() && !isOccupied();
		}

		@Override
		public void startExecuting() {
			setSitting(false);
			sleptWell = false;
			lastTime = worldObj.getWorldTime();
			ticks = 0;
			ticksOnBed = 0;
		}

		@Override
		public void updateTask() {
			setSitting(false);
			sleptWell |= owner.isPlayerFullyAsleep();
			lastTime = worldObj.getWorldTime();
			if (ticks++ % PATH_INTERVAL == 0) {
				getNavigator().tryMoveToXYZ(goal.getX() + 0.5D, goal.getY() + 1, goal.getZ() + 0.5D, 1.1D);
			}
			if (getDistanceSq(goal.getX() + 0.5D, goal.getY() + 0.5D, goal.getZ() + 0.5D) < 1) {
				ticksOnBed++;
				boolean lie = ticksOnBed > RELAX_TICKS;
				setLying(lie);
				setMobFlag(FLAG_RELAXED, !lie);
				if (!lie) {
					getLookHelper().setLookPositionWithEntity(owner, 45, 45);
				}
			} else {
				setLying(false);
			}
		}

		@Override
		public void resetTask() {
			setLying(false);
			setMobFlag(FLAG_RELAXED, false);
			getNavigator().clearPathEntity();
			//The night ends before anyone sees that the last player was fully asleep
			sleptWell |= worldObj.getWorldTime() - lastTime > NIGHT_SKIP;
			int time = (int) (worldObj.getWorldTime() % 24000);
			if (sleptWell && !owner.isPlayerSleeping() && (time < DAY_START || time > DAY_END) && rand.nextFloat() < GIFT_CHANCE) {
				bringGift();
			}
			owner = null;
		}

		private void bringGift() {
			Entity center = getLeashed() && getLeashedToEntity() != null ? getLeashedToEntity() : EntityCat.this;
			teleportNear(MathHelper.floor_double(center.posX) + rand.nextInt(11) - 5, MathHelper.floor_double(center.posY) + rand.nextInt(5) - 2,
					MathHelper.floor_double(center.posZ) + rand.nextInt(11) - 5);
			float yaw = renderYawOffset * (float) Math.PI / 180;
			EntityItem gift = new EntityItem(worldObj, Math.floor(posX) + 0.5D - MathHelper.sin(yaw) * 0.5D, posY, Math.floor(posZ) + 0.5D + MathHelper.cos(yaw) * 0.5D, chooseGift());
			gift.delayBeforeCanPickup = 10;
			worldObj.spawnEntityInWorld(gift);
		}

		private void teleportNear(int x, int y, int z) {
			if (!worldObj.blockExists(x, y, z)) {
				return;
			}
			int minY = CompatBelowCore.getMinY(worldObj);
			while (y > minY && !worldObj.getBlock(x, y - 1, z).getMaterial().blocksMovement()) {
				y--;
			}
			double offsetX = x + 0.5D - posX;
			double offsetY = y - boundingBox.minY;
			double offsetZ = z + 0.5D - posZ;
			AxisAlignedBB target = boundingBox.getOffsetBoundingBox(offsetX, offsetY, offsetZ);
			Block ground = worldObj.getBlock(x, y - 1, z);
			if (y > minY && !EndermanBlocks.isDangerous(ground) && !EndermanBlocks.isDangerous(worldObj.getBlock(x, y, z)) && worldObj.getCollidingBoundingBoxes(EntityCat.this, target).isEmpty() && !worldObj.isAnyLiquid(target)
					&& !worldObj.func_147470_e/*isBurning*/(target)) {
				setPositionAndUpdate(x + 0.5D, y, z + 0.5D);
			}
		}

		/**
		 * All of them are as likely, except for the membranes.
		 */
		private ItemStack chooseGift() {
			List<Item> gifts = new ArrayList<>();
			gifts.add(Items.chicken);
			gifts.add(Items.feather);
			gifts.add(Items.rotten_flesh);
			gifts.add(Items.string);
			if (ModItems.RABBIT_HIDE.isEnabled()) {
				gifts.add(ModItems.RABBIT_HIDE.get());
				gifts.add(ModItems.RABBIT_FOOT.get());
			}
			int roll = rand.nextInt(gifts.size() * 10 + (ModItems.PHANTOM_MEMBRANE.isEnabled() ? 2 : 0)) / 10;
			return new ItemStack(roll < gifts.size() ? gifts.get(roll) : ModItems.PHANTOM_MEMBRANE.get());
		}
	}
}
