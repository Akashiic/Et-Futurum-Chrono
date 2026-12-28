package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.entities.ai.EntityAICustomNearestAttackableTarget;
import ganymedes01.etfuturum.entities.ai.EntityAITemptWith;
import ganymedes01.etfuturum.lib.GUIIDs;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLeashKnot;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIArrowAttack;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIFollowParent;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.FakePlayer;

import java.util.List;
import java.util.Locale;

/**
 * Not a horse for the game, because those bring their own inventory, screen and steering.
 */
public class EntityLlama extends EntityAnimal implements IRangedAttackMob {

	private static final int FLAGS = 16;
	private static final int FLAG_TAME = 1;
	private static final int FLAG_CHEST = 2;
	private static final int STRENGTH = 17;
	private static final int VARIANT = 18;
	private static final int CARPET = 19;

	public static final int NO_CARPET = -1;
	public static final int CARPET_SLOT = 0;
	public static final int FIRST_CHEST_SLOT = 1;
	public static final int CHEST_ROWS = 3;
	public static final int MAX_STRENGTH = 5;

	private static final int MAX_TEMPER = 30;
	private static final int THROW_TEMPER = 5;
	private static final int THROW_CHANCE = 50;
	private static final float BABY_CHANCE = 0.05F;
	private static final float MAX_STRENGTH_CHANCE = 0.04F;
	private static final float STRONGER_CHILD_CHANCE = 0.03F;
	private static final int REGENERATION_CHANCE = 900;
	private static final int SOUND_INTERVAL = 400;
	private static final float SAFE_FALL = 6;
	private static final float FALL_DAMAGE = 0.5F;
	private static final double LEASH_SPEED = 2;

	private static final double MIN_HEALTH = 15;
	private static final double MAX_HEALTH = 30;
	private static final double SPEED = 0.175D;
	private static final double MIN_SPEED = 0.1125D;
	private static final double MAX_SPEED = 0.3375D;

	private final LlamaInventory inventory = new LlamaInventory();
	private final OwnerReference owner = new OwnerReference();
	private int temper;
	private boolean didSpit;
	private EntityLlama caravanHead;
	private EntityLlama caravanTail;

	public EntityLlama(World world) {
		super(world);
		setSize(0.9F, 1.87F);
		stepHeight = 1;
		getNavigator().setAvoidsWater(true);
		tasks.addTask(0, new EntityAISwimming(this));
		tasks.addTask(1, new RunAroundTask());
		tasks.addTask(2, new FollowCaravanTask());
		tasks.addTask(3, new EntityAIArrowAttack(this, 1.25D, 40, 20));
		tasks.addTask(3, new EntityAIPanic(this, 1.2D));
		tasks.addTask(4, new EntityAIMate(this, 1));
		tasks.addTask(5, new EntityAITemptWith(this, 1.25D, stack -> stack.getItem() == Item.getItemFromBlock(Blocks.hay_block)));
		tasks.addTask(6, new EntityAIFollowParent(this, 1));
		tasks.addTask(7, new EntityAIWander(this, 0.7D));
		tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 6));
		tasks.addTask(9, new EntityAILookIdle(this));
		targetTasks.addTask(1, new RetaliateTask());
		targetTasks.addTask(2, new AttackWolfTask());
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(MAX_HEALTH);
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(SPEED);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(FLAGS, (byte) 0);
		dataWatcher.addObject(STRENGTH, (byte) 1);
		dataWatcher.addObject(VARIANT, (byte) 0);
		dataWatcher.addObject(CARPET, (byte) NO_CARPET);
	}

	@Override
	public boolean isAIEnabled() {
		return true;
	}

	private boolean getMobFlag(int flag) {
		return (dataWatcher.getWatchableObjectByte(FLAGS) & flag) != 0;
	}

	private void setMobFlag(int flag, boolean value) {
		byte flags = dataWatcher.getWatchableObjectByte(FLAGS);
		dataWatcher.updateObject(FLAGS, (byte) (value ? flags | flag : flags & ~flag));
	}

	public boolean isTamed() {
		return getMobFlag(FLAG_TAME);
	}

	public void setTamed(boolean tamed) {
		setMobFlag(FLAG_TAME, tamed);
	}

	public boolean hasChest() {
		return getMobFlag(FLAG_CHEST);
	}

	public void setChest(boolean chest) {
		setMobFlag(FLAG_CHEST, chest);
	}

	public int getStrength() {
		return dataWatcher.getWatchableObjectByte(STRENGTH);
	}

	public void setStrength(int strength) {
		dataWatcher.updateObject(STRENGTH, (byte) MathHelper.clamp_int(strength, 1, MAX_STRENGTH));
	}

	public Variant getVariant() {
		return Variant.byId(dataWatcher.getWatchableObjectByte(VARIANT));
	}

	public void setVariant(Variant variant) {
		dataWatcher.updateObject(VARIANT, (byte) variant.ordinal());
	}

	/**
	 * @return The colour of the carpet it wears in the order of wool, or {@link #NO_CARPET}
	 */
	public int getCarpetColor() {
		return dataWatcher.getWatchableObjectByte(CARPET);
	}

	/**
	 * @return The carpet, followed by the slots of the chest, of which only the ones for its strength can be used
	 */
	public IInventory getInventory() {
		return inventory;
	}

	/**
	 * @return How many columns its chest has, 0 without one
	 */
	public int getInventoryColumns() {
		return hasChest() ? getStrength() : 0;
	}

	public boolean isTraderLlama() {
		return false;
	}

	public static boolean isCarpet(ItemStack stack) {
		return stack != null && stack.getItem() == Item.getItemFromBlock(Blocks.carpet);
	}

	/**
	 * @return If it is a chest or a carpet and there is place for it
	 */
	public boolean canWear(ItemStack stack) {
		if (!isTamed() || isChild()) {
			return false;
		}
		return isCarpet(stack) ? getCarpetColor() == NO_CARPET : !hasChest() && stack.getItem() == Item.getItemFromBlock(Blocks.chest);
	}

	/**
	 * Does not take the item.
	 */
	public void putOn(ItemStack stack) {
		if (isCarpet(stack)) {
			ItemStack carpet = stack.copy();
			carpet.stackSize = 1;
			inventory.setInventorySlotContents(CARPET_SLOT, carpet);
		} else {
			setChest(true);
			playSound(getSound("chest"), 1, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1);
		}
	}

	private static boolean isFood(ItemStack stack) {
		return stack != null && (stack.getItem() == Items.wheat || stack.getItem() == Item.getItemFromBlock(Blocks.hay_block));
	}

	/**
	 * Only for others that ask, llamas are fed in their own way.
	 */
	@Override
	public boolean isBreedingItem(ItemStack stack) {
		return !isChild() && stack != null && stack.getItem() == Item.getItemFromBlock(Blocks.hay_block);
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setInteger("Variant", getVariant().ordinal());
		nbt.setInteger("Strength", getStrength());
		nbt.setInteger("Temper", temper);
		nbt.setBoolean("Tame", isTamed());
		nbt.setBoolean("ChestedHorse", hasChest());
		owner.writeToNBT(nbt);
		nbt.setTag("Items", Utils.writeItemStacksToNBT(inventory.copyItems()));
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		setVariant(Variant.byId(nbt.getInteger("Variant")));
		setStrength(nbt.getInteger("Strength"));
		temper = nbt.getInteger("Temper");
		setTamed(nbt.getBoolean("Tame"));
		setChest(nbt.getBoolean("ChestedHorse"));
		owner.readFromNBT(nbt);
		ItemStack[] items = new ItemStack[inventory.getSizeInventory()];
		Utils.loadItemStacksFromNBT(nbt.getTagList("Items", 10), items);
		for (int slot = 0; slot < items.length; slot++) {
			inventory.setInventorySlotContents(slot, items[slot]);
		}
	}

	/* Spawning */

	@Override
	public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
		super.onSpawnWithEgg(null);
		setStrength(1 + rand.nextInt(rand.nextFloat() < MAX_STRENGTH_CHANCE ? MAX_STRENGTH : 3));
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(MIN_HEALTH + rand.nextInt(8) + rand.nextInt(9));
		setHealth(getMaxHealth());
		GroupData group = data instanceof GroupData groupData ? groupData : new GroupData(Utils.getRandom(Variant.VALUES, rand));
		setVariant(group.variant);
		if (!isTraderLlama()) {
			group.ages = AgeableGroupData.join(this, group.ages, BABY_CHANCE);
		}
		return group;
	}

	@Override
	public int getMaxSpawnedInChunk() {
		return 6;
	}

	@Override
	public EntityAgeable createChild(EntityAgeable parent) {
		EntityLlama child = createKid();
		EntityLlama other = parent instanceof EntityLlama llama ? llama : this;
		int strength = rand.nextInt(Math.max(getStrength(), other.getStrength())) + 1;
		child.setStrength(rand.nextFloat() < STRONGER_CHILD_CHANCE ? strength + 1 : strength);
		child.setVariant((rand.nextBoolean() ? this : other).getVariant());
		child.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(inherit(getBaseHealth(), other.getBaseHealth(), MIN_HEALTH, MAX_HEALTH));
		child.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(inherit(getBaseSpeed(), other.getBaseSpeed(), MIN_SPEED, MAX_SPEED));
		child.setHealth(child.getMaxHealth());
		return child;
	}

	protected EntityLlama createKid() {
		return new EntityLlama(worldObj);
	}

	private double getBaseHealth() {
		return getEntityAttribute(SharedMonsterAttributes.maxHealth).getBaseValue();
	}

	private double getBaseSpeed() {
		return getEntityAttribute(SharedMonsterAttributes.movementSpeed).getBaseValue();
	}

	/**
	 * @return Something around the average of both parents, reflected at the limits
	 */
	private double inherit(double first, double second, double min, double max) {
		first = MathHelper.clamp_double(first, min, max);
		second = MathHelper.clamp_double(second, min, max);
		double range = Math.abs(first - second) + (max - min) * 0.3D;
		double quality = (rand.nextDouble() + rand.nextDouble() + rand.nextDouble()) / 3 - 0.5D;
		double value = (first + second) / 2 + range * quality;
		return value > max ? 2 * max - value : value < min ? 2 * min - value : value;
	}

	@Override
	public boolean canMateWith(EntityAnimal other) {
		return other != this && other instanceof EntityLlama llama && canBeParent() && llama.canBeParent();
	}

	private boolean canBeParent() {
		return riddenByEntity == null && ridingEntity == null && isTamed() && !isChild() && getHealth() >= getMaxHealth() && isInLove();
	}

	/* Players */

	@Override
	public boolean interact(EntityPlayer player) {
		ItemStack held = player.getHeldItem();
		if (held != null && held.getItem() == Items.spawn_egg) {
			return super.interact(player);
		}
		if (riddenByEntity != null || !isChild() && isTamed() && player.isSneaking()) {
			boolean canOpen = isTamed() && (riddenByEntity == null || riddenByEntity == player);
			if (canOpen && !worldObj.isRemote) {
				player.openGui(EtFuturum.instance, GUIIDs.LLAMA, worldObj, getEntityId(), getInventoryColumns(), 0);
			}
			return canOpen;
		}
		if (held != null) {
			if (isFood(held)) {
				if (worldObj.isRemote) {
					return true;
				}
				boolean ate = eat(player, held.getItem() == Items.wheat);
				if (ate) {
					consume(player, held);
				}
				return ate;
			}
			if (!isTamed()) {
				playSound(getSound("angry"), getSoundVolume(), getSoundPitch());
				return true;
			}
			if (canWear(held)) {
				if (!worldObj.isRemote) {
					putOn(held);
					consume(player, held);
				}
				return true;
			}
		}
		if (isChild()) {
			return super.interact(player);
		}
		if (held != null && held.interactWithEntity(player, this)) {
			return true;
		}
		if (!canBeMountedBy(player)) {
			return false;
		}
		if (!worldObj.isRemote) {
			player.rotationYaw = rotationYaw;
			player.rotationPitch = rotationPitch;
			player.mountEntity(this);
		}
		return true;
	}

	protected boolean canBeMountedBy(EntityPlayer player) {
		return !(player instanceof FakePlayer);
	}

	private static void consume(EntityPlayer player, ItemStack stack) {
		if (!player.capabilities.isCreativeMode && --stack.stackSize <= 0) {
			player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
		}
	}

	private boolean eat(EntityPlayer player, boolean isWheat) {
		boolean used = false;
		if (!isWheat && isTamed() && getGrowingAge() == 0 && !isInLove()) {
			func_146082_f/*setInLove*/(player);
			used = true;
		}
		if (getHealth() < getMaxHealth()) {
			heal(isWheat ? 2 : 10);
			used = true;
		}
		if (isChild()) {
			addGrowth(isWheat ? 10 : 90);
			Utils.spawnHappyParticles(this, 1, 0.5D, 0);
			used = true;
		}
		if ((used || !isTamed()) && temper < MAX_TEMPER) {
			temper = Math.min(temper + (isWheat ? 3 : 6), MAX_TEMPER);
			used = true;
		}
		if (used) {
			playSound(getSound("eat"), 1, 1 + (rand.nextFloat() - rand.nextFloat()) * 0.2F);
		}
		return used;
	}

	private void tameBy(EntityPlayer player) {
		owner.set(player);
		setTamed(true);
		func_110163_bv/*enablePersistence*/();
		worldObj.setEntityState(this, (byte) 7);
	}

	/**
	 * Hearts for a tamed one, and smoke for one that threw its rider off.
	 */
	@Override
	public void handleHealthUpdate(byte state) {
		if (state != 6 && state != 7) {
			super.handleHealthUpdate(state);
			return;
		}
		for (int i = 0; i < 7; i++) {
			worldObj.spawnParticle(state == 7 ? "heart" : "smoke", posX + (rand.nextFloat() * 2 - 1) * width, posY + 0.5D + rand.nextFloat() * height,
					posZ + (rand.nextFloat() * 2 - 1) * width, rand.nextGaussian() * 0.02D, rand.nextGaussian() * 0.02D, rand.nextGaussian() * 0.02D);
		}
	}

	@Override
	public double getMountedYOffset() {
		return 1.37D;
	}

	@Override
	public void updateRiderPosition() {
		super.updateRiderPosition();
		if (riddenByEntity != null) {
			float yaw = renderYawOffset * (float) Math.PI / 180;
			riddenByEntity.setPosition(posX + 0.3D * MathHelper.sin(yaw), riddenByEntity.posY, posZ - 0.3D * MathHelper.cos(yaw));
			if (riddenByEntity instanceof EntityLivingBase living) {
				living.renderYawOffset = renderYawOffset;
			}
		}
	}

	@Override
	public boolean canBePushed() {
		return riddenByEntity == null && super.canBePushed();
	}

	@Override
	public boolean isOnLadder() {
		return false;
	}

	/* Updates */

	@Override
	public void onLivingUpdate() {
		super.onLivingUpdate();
		if (!worldObj.isRemote && isEntityAlive() && rand.nextInt(REGENERATION_CHANCE) == 0) {
			heal(1);
		}
	}

	@Override
	protected void updateLeashedState() {
		super.updateLeashedState();
		if (getLeashed() && getLeashedToEntity() != null && getDistanceToEntity(getLeashedToEntity()) > 4) {
			getNavigator().setSpeed(LEASH_SPEED);
		}
	}

	@Override
	protected void fall(float distance) {
		int damage = FallRules.getDamage(this, (distance - SAFE_FALL) * FALL_DAMAGE);
		if (damage <= 0) {
			return;
		}
		attackEntityFrom(DamageSource.fall, damage);
		FallRules.hurtRider(riddenByEntity, distance);
		Block ground = worldObj.getBlock(MathHelper.floor_double(posX), MathHelper.floor_double(posY - 0.2D), MathHelper.floor_double(posZ));
		playSound(ground.stepSound.getStepResourcePath(), ground.stepSound.getVolume() * 0.5F, ground.stepSound.getPitch() * 0.75F);
	}

	@Override
	public void attackEntityWithRangedAttack(EntityLivingBase target, float power) {
		EntityLlamaSpit spit = new EntityLlamaSpit(worldObj, this);
		double x = target.posX - posX;
		double y = target.boundingBox.minY + target.height / 3 - spit.posY;
		double z = target.posZ - posZ;
		spit.setThrowableHeading(x, y + MathHelper.sqrt_double(x * x + z * z) * 0.2D, z, 1.5F, 10);
		worldObj.spawnEntityInWorld(spit);
		worldObj.playSoundAtEntity(this, getSound("spit"), 1, 1 + (rand.nextFloat() - rand.nextFloat()) * 0.2F);
		didSpit = true;
	}

	/* Caravans */

	public boolean isInCaravan() {
		return caravanHead != null;
	}

	private boolean isLastInCaravan() {
		return caravanTail == null || caravanTail.isDead || caravanTail.caravanHead != this;
	}

	private void leaveCaravan() {
		if (caravanHead != null) {
			caravanHead.caravanTail = null;
		}
		caravanHead = null;
	}

	/* Drops and sounds */

	@Override
	protected Item getDropItem() {
		return Items.leather;
	}

	@Override
	protected void dropFewItems(boolean hitByPlayer, int looting) {
		int count = rand.nextInt(3) + Math.round(rand.nextFloat() * looting);
		if (count > 0) {
			dropItem(Items.leather, count);
		}
	}

	@Override
	public void onDeath(DamageSource source) {
		super.onDeath(source);
		if (worldObj.isRemote) {
			return;
		}
		for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
			ItemStack stack = inventory.getStackInSlotOnClosing(slot);
			if (stack != null) {
				entityDropItem(stack, 0);
			}
		}
		if (hasChest()) {
			setChest(false);
			entityDropItem(new ItemStack(Blocks.chest), 0);
		}
	}

	private static String getSound(String name) {
		return Reference.MCAssetVer + ":entity.llama." + name;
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
		playSound(getSound("step"), 0.15F, 1);
	}

	@Override
	protected float getSoundVolume() {
		return 0.8F;
	}

	@Override
	public int getTalkInterval() {
		return SOUND_INTERVAL;
	}

	public enum Variant {
		CREAMY, WHITE, BROWN, GRAY;

		public static final Variant[] VALUES = values();

		public String getName() {
			return name().toLowerCase(Locale.ENGLISH);
		}

		public static Variant byId(int id) {
			return VALUES[MathHelper.clamp_int(id, 0, VALUES.length - 1)];
		}
	}

	private static class GroupData implements IEntityLivingData {

		private final Variant variant;
		private IEntityLivingData ages;

		private GroupData(Variant variant) {
			this.variant = variant;
		}
	}

	private class LlamaInventory extends InventoryBasic {

		private LlamaInventory() {
			super("Llama", false, FIRST_CHEST_SLOT + MAX_STRENGTH * CHEST_ROWS);
		}

		@Override
		public String getInventoryName() {
			return getCommandSenderName();
		}

		@Override
		public boolean hasCustomInventoryName() {
			return true;
		}

		private ItemStack[] copyItems() {
			ItemStack[] items = new ItemStack[getSizeInventory()];
			for (int slot = 0; slot < items.length; slot++) {
				items[slot] = getStackInSlot(slot);
			}
			return items;
		}

		@Override
		public void markDirty() {
			super.markDirty();
			if (worldObj.isRemote) {
				return;
			}
			ItemStack carpet = getStackInSlot(CARPET_SLOT);
			int color = isCarpet(carpet) ? carpet.getItemDamage() & 15 : NO_CARPET;
			if (color != getCarpetColor()) {
				dataWatcher.updateObject(CARPET, (byte) color);
				if (color != NO_CARPET && ticksExisted > 20) {
					playSound(getSound("swag"), 0.5F, 1);
				}
			}
		}
	}

	private class RetaliateTask extends EntityAIHurtByTarget {

		private RetaliateTask() {
			super(EntityLlama.this, false);
		}

		/**
		 * It is content after it spat once.
		 */
		@Override
		public boolean continueExecuting() {
			if (didSpit) {
				didSpit = false;
				return false;
			}
			return super.continueExecuting();
		}
	}

	private class AttackWolfTask extends EntityAICustomNearestAttackableTarget {

		private AttackWolfTask() {
			super(EntityLlama.this, EntityWolf.class, 5, false, true, wolf -> !((EntityWolf) wolf).isTamed());
		}

		@Override
		protected double getTargetDistance() {
			return super.getTargetDistance() * 0.25D;
		}
	}

	/**
	 * Runs around with a rider until it is tamed or throws the rider off.
	 */
	private class RunAroundTask extends EntityAIBase {

		private Vec3 target;

		private RunAroundTask() {
			setMutexBits(1);
		}

		@Override
		public boolean shouldExecute() {
			if (isTamed() || riddenByEntity == null) {
				return false;
			}
			target = RandomPositionGenerator.findRandomTarget(EntityLlama.this, 5, 4);
			return target != null;
		}

		@Override
		public boolean continueExecuting() {
			return !isTamed() && !getNavigator().noPath() && riddenByEntity != null;
		}

		@Override
		public void startExecuting() {
			getNavigator().tryMoveToXYZ(target.xCoord, target.yCoord, target.zCoord, 1.2D);
		}

		@Override
		public void updateTask() {
			Entity rider = riddenByEntity;
			if (rider == null || rand.nextInt(THROW_CHANCE) != 0) {
				return;
			}
			if (rider instanceof EntityPlayer player) {
				if (rand.nextInt(MAX_TEMPER) < temper) {
					tameBy(player);
					return;
				}
				temper = Math.min(temper + THROW_TEMPER, MAX_TEMPER);
			}
			rider.mountEntity(null);
			playSound(getSound("angry"), getSoundVolume(), getSoundPitch());
			worldObj.setEntityState(EntityLlama.this, (byte) 6);
		}
	}

	/**
	 * Walks behind another llama, the first of which is on a lead.
	 */
	private class FollowCaravanTask extends EntityAIBase {

		private static final int PATH_INTERVAL = 5;
		private static final int MAX_LENGTH = 8;
		private static final double SPEED = 2.1D;
		private static final double MAX_SPEED = 3;
		private static final double MIN_DISTANCE = 2;
		private static final double MAX_DISTANCE = 26;
		private static final int SEARCH_INTERVAL = 5;

		private double speed = SPEED;
		private int ticksUntilCheck;
		private int searchCooldown;

		private FollowCaravanTask() {
			setMutexBits(1);
		}

		@Override
		public boolean shouldExecute() {
			if (getLeashed() || isInCaravan() || --searchCooldown > 0) {
				return false;
			}
			searchCooldown = SEARCH_INTERVAL;
			List<EntityLlama> llamas = worldObj.getEntitiesWithinAABB(EntityLlama.class, boundingBox.expand(9, 4, 9));
			EntityLlama closest = getClosest(llamas, true);
			if (closest == null) {
				closest = getClosest(llamas, false);
			}
			if (closest == null || getDistanceSqToEntity(closest) < MIN_DISTANCE * MIN_DISTANCE || !closest.getLeashed() && !isFirstLeashed(closest, 1)) {
				return false;
			}
			caravanHead = closest;
			closest.caravanTail = EntityLlama.this;
			return true;
		}

		/**
		 * @param inCaravan If it has to follow another one, and not to be on a lead
		 */
		private EntityLlama getClosest(List<EntityLlama> llamas, boolean inCaravan) {
			EntityLlama closest = null;
			for (EntityLlama llama : llamas) {
				if (llama != EntityLlama.this && (inCaravan ? llama.isInCaravan() : llama.getLeashed()) && llama.isLastInCaravan()
						&& (closest == null || getDistanceSqToEntity(llama) <= getDistanceSqToEntity(closest))) {
					closest = llama;
				}
			}
			return closest;
		}

		private boolean isFirstLeashed(EntityLlama llama, int length) {
			for (; length <= MAX_LENGTH && llama.isInCaravan(); length++) {
				llama = llama.caravanHead;
				if (llama.getLeashed()) {
					return true;
				}
			}
			return false;
		}

		@Override
		public boolean continueExecuting() {
			if (!isInCaravan() || !caravanHead.isEntityAlive() || !isFirstLeashed(EntityLlama.this, 0)) {
				return false;
			}
			if (getDistanceSqToEntity(caravanHead) > MAX_DISTANCE * MAX_DISTANCE) {
				if (speed <= MAX_SPEED) {
					speed *= 1.2D;
					ticksUntilCheck = 40;
					return true;
				}
				if (ticksUntilCheck == 0) {
					return false;
				}
			}
			if (ticksUntilCheck > 0) {
				ticksUntilCheck--;
			}
			return true;
		}

		@Override
		public void updateTask() {
			if (!isInCaravan() || getLeashedToEntity() instanceof EntityLeashKnot) {
				return;
			}
			double distance = getDistanceToEntity(caravanHead);
			double step = Math.max(distance - MIN_DISTANCE, 0) / Math.max(distance, 0.01D);
			if (step > 0 && (ticksExisted + getEntityId()) % PATH_INTERVAL == 0) {
				getNavigator().tryMoveToXYZ(posX + (caravanHead.posX - posX) * step, posY + (caravanHead.posY - posY) * step, posZ + (caravanHead.posZ - posZ) * step, speed);
			}
		}

		@Override
		public void resetTask() {
			leaveCaravan();
			speed = SPEED;
		}
	}
}
