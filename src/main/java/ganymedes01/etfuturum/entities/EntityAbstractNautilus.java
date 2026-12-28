package ganymedes01.etfuturum.entities;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.client.sound.NautilusRidingSound;
import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.entities.ai.AquaticMovement;
import ganymedes01.etfuturum.entities.ai.AquaticPathNavigator;
import ganymedes01.etfuturum.entities.ai.EntityAISwim;
import ganymedes01.etfuturum.entities.ai.EntityAITemptWith;
import ganymedes01.etfuturum.entities.ai.SlowMotion;
import ganymedes01.etfuturum.entities.ai.SwimmingLookHelper;
import ganymedes01.etfuturum.entities.ai.SwimmingMoveHelper;
import ganymedes01.etfuturum.items.ItemNautilusArmor;
import ganymedes01.etfuturum.lib.GUIIDs;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.potion.ModPotions;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFishFood;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.FakePlayer;

import java.util.List;
import java.util.UUID;

/**
 * What nautiluses have in common. They are tamed with pufferfish, wear a saddle and armor, and let their rider breathe. With a saddle the rider steers
 * them, and holds the jump key to dash.
 */
public abstract class EntityAbstractNautilus extends EntityAnimal implements IEntityOwnable {

	private static final int HEALING = 2;
	private static final int FLAGS = 16;
	private static final int FLAG_TAME = 1;
	private static final int FLAG_SADDLE = 2;
	private static final int FLAG_DASHING = 4;
	private static final int ARMOR = 17;

	public static final int SADDLE_SLOT = 0;
	public static final int ARMOR_SLOT = 1;

	private static final UUID ARMOR_MODIFIER = UUID.fromString("5C1D3B0E-52F5-4A2B-8D0C-1E6B4A7F9D23");
	private static final float RADIANS = (float) Math.PI / 180F;

	private static final int SPAWN_DEPTH = 25;
	private static final int MIN_SPAWN_DEPTH = 5;
	private static final float EYE_HEIGHT = 0.2751F;
	private static final int TAME_CHANCE = 3;

	private static final double WATER_DRAG = 0.9D;
	private static final float RIDDEN_ACCELERATION = 0.0325F;
	private static final float RIDDEN_LAND_ACCELERATION = 0.02F;
	private static final float RIDDEN_TURN_SPEED = 0.5F;

	private static final int DASH_COOLDOWN = 40;
	private static final int DASH_TICKS = 5;
	private static final float WATER_DASH = 1.2F;
	private static final float LAND_DASH = 0.5F;
	private static final int NOT_CHARGING = -1;

	private static final int EFFECT_TICKS = 60;
	private static final int EFFECT_INTERVAL = 40;

	private static final int HOME_RADIUS = 32;
	private static final int SMALL_HOME_RADIUS = 16;
	private static final int HOME_BUFFER = 8;

	private static final int ANGER_TICKS = 400;
	private static final int MIN_HUNT_COOLDOWN = 2400;
	private static final int MAX_HUNT_COOLDOWN = 3600;

	private final SwimmingMoveHelper swimming;
	private final SlowMotion slowMotion = new SlowMotion();
	private final NautilusInventory inventory = new NautilusInventory();
	private final OwnerReference owner = new OwnerReference();
	private EntityLivingBase attacker;
	private int angerTicks;
	private int huntCooldown;

	private int dashCooldown;
	private int dashCharge = NOT_CHARGING;
	private boolean wasJumping;
	private boolean wasDashing;
	private boolean playsRidingSound;

	protected EntityAbstractNautilus(World world) {
		super(world);
		setSize(0.875F, 0.95F);
		huntCooldown = getHuntCooldown();
		moveHelper = swimming = new SwimmingMoveHelper(this, 85, 10, 0.011F, 0) {
			@Override
			public void onUpdateMoveHelper() {
				if (getPilot() == null) {
					super.onUpdateMoveHelper();
				}
			}
		};
		lookHelper = new SwimmingLookHelper(this, 10);
		navigator = new AquaticPathNavigator(this, world, AquaticPathNavigator.Movement.SWIM);
		tasks.addTask(0, new SteeredTask());
		tasks.addTask(2, new EntityAITemptWith(this, getTemptSpeed(), EntityAbstractNautilus::isFish) {
			@Override
			protected double getStopDistance() {
				return isChild() ? super.getStopDistance() : 3.5D;
			}
		});
		tasks.addTask(3, new ChargeTask());
		tasks.addTask(6, new EntityAISwim(this, 1).limit());
		tasks.addTask(7, new EntityAIWatchClosest(this, EntityPlayer.class, 6));
		tasks.addTask(7, new EntityAILookIdle(this));
	}

	/**
	 * @return The name of the mob in the names of its sounds
	 */
	protected abstract String getSoundName();

	protected abstract double getTemptSpeed();

	protected abstract double getChargeSpeed();

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(3);
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(15);
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(1);
		getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(0.3D);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(FLAGS, (byte) 0);
		dataWatcher.addObject(ARMOR, (byte) 0);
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

	public boolean isSaddled() {
		return getMobFlag(FLAG_SADDLE);
	}

	public boolean isDashing() {
		return getMobFlag(FLAG_DASHING);
	}

	/**
	 * @return The armor it wears, or null
	 */
	public ItemNautilusArmor.Tier getArmor() {
		int armor = dataWatcher.getWatchableObjectByte(ARMOR);
		return armor == 0 ? null : ItemNautilusArmor.Tier.byId(armor - 1);
	}

	/**
	 * @return The saddle and the armor
	 */
	public IInventory getInventory() {
		return inventory;
	}

	protected OwnerReference getOwnerReference() {
		return owner;
	}

	@Override
	public String func_152113_b/*getOwnerId*/() {
		return owner.isEmpty() ? "" : owner.getId().toString();
	}

	@Override
	public Entity getOwner() {
		return owner.get(worldObj);
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setBoolean("Tame", isTamed());
		owner.writeToNBT(nbt);
		nbt.setTag("Items", Utils.writeItemStacksToNBT(new ItemStack[]{inventory.getStackInSlot(SADDLE_SLOT), inventory.getStackInSlot(ARMOR_SLOT)}));
		nbt.setInteger("HuntCooldown", huntCooldown);
		if (hasHome() && !getLeashed()) {
			ChunkCoordinates home = getHomePosition();
			nbt.setIntArray("Home", new int[]{home.posX, home.posY, home.posZ, (int) func_110174_bM/*getMaximumHomeDistance*/()});
		}
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		setTamed(nbt.getBoolean("Tame"));
		owner.readFromNBT(nbt);
		ItemStack[] items = new ItemStack[inventory.getSizeInventory()];
		Utils.loadItemStacksFromNBT(nbt.getTagList("Items", 10), items);
		inventory.setInventorySlotContents(SADDLE_SLOT, items[SADDLE_SLOT]);
		inventory.setInventorySlotContents(ARMOR_SLOT, items[ARMOR_SLOT]);
		if (nbt.hasKey("HuntCooldown")) {
			huntCooldown = nbt.getInteger("HuntCooldown");
		}
		int[] home = nbt.getIntArray("Home");
		if (home.length == 4) {
			setHomeArea(home[0], home[1], home[2], home[3]);
		}
	}

	@Override
	public boolean isAIEnabled() {
		return true;
	}

	@Override
	public float getEyeHeight() {
		return isChild() ? EYE_HEIGHT / 2 : EYE_HEIGHT;
	}

	@Override
	public boolean canBreatheUnderwater() {
		return true;
	}

	/* Spawning */

	@Override
	public boolean getCanSpawnHere() {
		int x = MathHelper.floor_double(posX);
		int y = MathHelper.floor_double(boundingBox.minY);
		int z = MathHelper.floor_double(posZ);
		int seaLevel = worldObj.provider.getAverageGroundLevel() - 1;
		return y >= seaLevel - SPAWN_DEPTH && y <= seaLevel - MIN_SPAWN_DEPTH && isWater(x, y - 1, z) && isWater(x, y, z) && isWater(x, y + 1, z)
				&& worldObj.checkNoEntityCollision(boundingBox) && worldObj.getCollidingBoundingBoxes(this, boundingBox).isEmpty();
	}

	private boolean isWater(int x, int y, int z) {
		return worldObj.getBlock(x, y, z).getMaterial() == Material.water;
	}

	/**
	 * Tamed ones are persistent.
	 */
	@Override
	protected boolean canDespawn() {
		return !isTamed();
	}

	/* Players */

	private static boolean isFish(ItemStack stack) {
		return stack != null && (stack.getItem() == Items.fish || stack.getItem() == Items.cooked_fished || isFishBucket(stack));
	}

	private static boolean isFishBucket(ItemStack stack) {
		return isEnabledItem(stack, ModItems.PUFFERFISH_BUCKET) || isEnabledItem(stack, ModItems.COD_BUCKET) || isEnabledItem(stack, ModItems.SALMON_BUCKET)
				|| isEnabledItem(stack, ModItems.TROPICAL_FISH_BUCKET);
	}

	private static boolean isEnabledItem(ItemStack stack, ModItems item) {
		return item.isEnabled() && stack.getItem() == item.get();
	}

	private static boolean isPufferfish(ItemStack stack) {
		return stack.getItem() == Items.fish && stack.getItemDamage() == ItemFishFood.FishType.PUFFERFISH.func_150976_a/*getItemDamage*/()
				|| isEnabledItem(stack, ModItems.PUFFERFISH_BUCKET);
	}

	/**
	 * @return If it eats that now. Wild adults only want pufferfish.
	 */
	@Override
	public boolean isBreedingItem(ItemStack stack) {
		return stack != null && (isTamed() || isChild() ? isFish(stack) : isPufferfish(stack));
	}

	@Override
	public boolean interact(EntityPlayer player) {
		ItemStack held = player.getHeldItem();
		if (SpawnEggOffspring.isLeftToMob(held)) {
			return super.interact(player);
		}
		if (!worldObj.isRemote) {
			func_110163_bv/*enablePersistence*/();
		}
		if (riddenByEntity != null || !isChild() && isTamed() && player.isSneaking()) {
			return openInventory(player);
		}
		if (isBreedingItem(held)) {
			return feed(player, held);
		}
		if (held != null && !isChild() && (equipFrom(player, held) || held.getItem() instanceof ItemShears && unequip(player, held) || held.interactWithEntity(player, this))) {
			return true;
		}
		if (isChild() || !isTamed() || player instanceof FakePlayer) {
			return false;
		}
		if (!worldObj.isRemote) {
			player.mountEntity(this);
		}
		return true;
	}

	private boolean openInventory(EntityPlayer player) {
		if (!isTamed() || riddenByEntity != null && riddenByEntity != player || player instanceof FakePlayer) {
			return false;
		}
		if (!worldObj.isRemote) {
			player.openGui(EtFuturum.instance, GUIIDs.NAUTILUS, worldObj, getEntityId(), 0, 0);
		}
		return true;
	}

	private boolean feed(EntityPlayer player, ItemStack stack) {
		boolean isTaming = !isTamed() && !isChild();
		boolean isHurt = getHealth() < getMaxHealth();
		if (!isTaming && !isHurt && !isChild() && (!canBreed() || getGrowingAge() != 0 || isInLove())) {
			return false;
		}
		if (worldObj.isRemote) {
			return true;
		}
		consume(player, stack);
		playSound(getSound("eat"), 1, 1 + (rand.nextFloat() - rand.nextFloat()) * 0.2F);
		if (isTaming) {
			if (rand.nextInt(TAME_CHANCE) == 0) {
				tameBy(player);
			}
			worldObj.setEntityState(this, (byte) (isTamed() ? 7 : 6));
		} else if (isHurt) {
			heal(HEALING * getNutrition(stack));
		} else if (isChild()) {
			addGrowth(-getGrowingAge() / 20 / 10);
		} else {
			func_146082_f/*setInLove*/(player);
		}
		return true;
	}

	protected boolean canBreed() {
		return true;
	}

	private static int getNutrition(ItemStack fish) {
		if (fish.getItem() instanceof ItemFood food) {
			return food.func_150905_g/*getHealAmount*/(fish);
		}
		return isEnabledItem(fish, ModItems.COD_BUCKET) || isEnabledItem(fish, ModItems.SALMON_BUCKET) ? 2 : 1;
	}

	private static void consume(EntityPlayer player, ItemStack stack) {
		if (player.capabilities.isCreativeMode) {
			return;
		}
		ItemStack left = isFishBucket(stack) ? new ItemStack(Items.water_bucket) : null;
		if (--stack.stackSize <= 0) {
			player.inventory.setInventorySlotContents(player.inventory.currentItem, left);
		} else if (left != null && !player.inventory.addItemStackToInventory(left)) {
			player.dropPlayerItemWithRandomChoice(left, false);
		}
	}

	public void tameBy(EntityPlayer player) {
		owner.set(player);
		setTamed(true);
		getNavigator().clearPathEntity();
		func_110163_bv/*enablePersistence*/();
	}

	/**
	 * Hearts for a tamed one, and smoke if it wants more.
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

	/* Saddle and armor */

	public static boolean isSaddle(ItemStack stack) {
		return stack != null && stack.getItem() == Items.saddle;
	}

	public static boolean isArmor(ItemStack stack) {
		return stack != null && stack.getItem() instanceof ItemNautilusArmor;
	}

	/**
	 * Puts one saddle or armor on, the stack does not change.
	 *
	 * @return False if it can't wear that, or already wears one
	 */
	public boolean equip(ItemStack stack) {
		int slot = isSaddle(stack) ? SADDLE_SLOT : isArmor(stack) ? ARMOR_SLOT : -1;
		if (slot < 0 || !isEntityAlive() || isChild() || !isTamed() || inventory.getStackInSlot(slot) != null) {
			return false;
		}
		ItemStack equipment = stack.copy();
		equipment.stackSize = 1;
		inventory.setInventorySlotContents(slot, equipment);
		return true;
	}

	private boolean equipFrom(EntityPlayer player, ItemStack stack) {
		if (worldObj.isRemote) {
			return isTamed() && (isSaddle(stack) && !isSaddled() || isArmor(stack) && getArmor() == null);
		}
		if (!equip(stack)) {
			return false;
		}
		if (!player.capabilities.isCreativeMode && --stack.stackSize <= 0) {
			player.setCurrentItemOrArmor(0, null);
		}
		return true;
	}

	private boolean unequip(EntityPlayer player, ItemStack shears) {
		if (!isSaddled() && getArmor() == null) {
			return false;
		}
		if (!worldObj.isRemote) {
			int slot = getArmor() == null ? SADDLE_SLOT : ARMOR_SLOT;
			entityDropItem(inventory.getStackInSlotOnClosing(slot), 0);
			inventory.markDirty();
			playSound(Reference.MCAssetVer + (slot == SADDLE_SLOT ? ":item.saddle.unequip" : ":item.armor.unequip_nautilus"), 1, 1);
			shears.damageItem(1, player);
		}
		return true;
	}

	@Override
	public int getTotalArmorValue() {
		ItemNautilusArmor.Tier armor = getArmor();
		return super.getTotalArmorValue() + (armor == null ? 0 : armor.protection);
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
	}

	/* Riding */

	/**
	 * @return The player that steers it, or null
	 */
	private EntityPlayer getPilot() {
		return isSaddled() && riddenByEntity instanceof EntityPlayer player ? player : null;
	}

	@Override
	public double getMountedYOffset() {
		return isChild() ? 0.5D : 1.1375D;
	}

	@Override
	public boolean shouldDismountInWater(Entity rider) {
		return false;
	}

	@Override
	public boolean shouldRiderFaceForward(EntityPlayer player) {
		return getPilot() == player;
	}

	@Override
	public boolean canBePushed() {
		return riddenByEntity == null && super.canBePushed();
	}

	@Override
	public boolean isOnLadder() {
		return false;
	}

	/**
	 * @return How far the dash is charged, from 0 to 1
	 */
	public float getDashCharge() {
		return dashCharge <= 0 ? 0 : dashCharge < 10 ? dashCharge * 0.1F : 0.8F + 0.2F / (dashCharge - 9);
	}

	public int getDashCooldown() {
		return dashCooldown;
	}

	/**
	 * Runs on both sides, but the client only needs it to show the bar of the dash.
	 */
	private void updateDash() {
		if (dashCooldown > 0 && --dashCooldown == 0 && !worldObj.isRemote) {
			playSound(getSoundForPlace("dash_ready"), 1, 1);
		}
		if (worldObj.isRemote) {
			if (isDashing() && !wasDashing) {
				dashCooldown = DASH_COOLDOWN;
			}
			wasDashing = isDashing();
		} else if (isDashing() && dashCooldown < DASH_COOLDOWN - DASH_TICKS) {
			setMobFlag(FLAG_DASHING, false);
		}
		EntityPlayer pilot = getPilot();
		boolean isJumping = pilot != null && pilot.isJumping;
		if (pilot == null || dashCooldown > 0) {
			dashCharge = NOT_CHARGING;
		} else if (isJumping) {
			if (!wasJumping) {
				dashCharge = 0;
			} else if (dashCharge != NOT_CHARGING) {
				dashCharge++;
			}
		} else if (dashCharge != NOT_CHARGING) {
			float charge = getDashCharge();
			dashCharge = NOT_CHARGING;
			if (!worldObj.isRemote) {
				dash(pilot, charge);
			}
		}
		wasJumping = isJumping;
	}

	private void dash(EntityPlayer pilot, float charge) {
		double strength = (charge >= 0.9F ? 1 : 0.4D + 0.4D * charge / 0.9D) * (isInWater() ? WATER_DASH : LAND_DASH) * getSpeed();
		Vec3 look = pilot.getLookVec();
		motionX += look.xCoord * strength;
		motionY += look.yCoord * strength;
		motionZ += look.zCoord * strength;
		isAirBorne = true;
		dashCooldown = DASH_COOLDOWN;
		setMobFlag(FLAG_DASHING, true);
		playSound(getSoundForPlace("dash"), 1, 1);
		VibrationManager.emit(VibrationEvent.ENTITY_ACTION, this);
	}

	/* Updates */

	@Override
	public void onLivingUpdate() {
		updateDash();
		super.onLivingUpdate();
		if (worldObj.isRemote) {
			if (isInWater()) {
				spawnBubbles();
			}
			updateRidingSound();
		} else {
			giveBreath();
		}
	}

	private void giveBreath() {
		if (ModPotions.breathOfTheNautilus != null && riddenByEntity instanceof EntityPlayer player
				&& (worldObj.getTotalWorldTime() % EFFECT_INTERVAL == 0 || !player.isPotionActive(ModPotions.breathOfTheNautilus))) {
			player.addPotionEffect(new PotionEffect(ModPotions.breathOfTheNautilus.id, EFFECT_TICKS, 0, true));
		}
	}

	private void spawnBubbles() {
		double x = posX - prevPosX;
		double y = posY - prevPosY;
		double z = posZ - prevPosZ;
		double speed = Math.sqrt(x * x + y * y + z * z);
		if (rand.nextFloat() >= MathHelper.clamp_double(speed * 2, 0.15D, 1)) {
			return;
		}
		float yaw = rotationYaw * RADIANS;
		float pitch = MathHelper.clamp_float(rotationPitch, -10, 10) * RADIANS;
		double lookX = -MathHelper.sin(yaw) * MathHelper.cos(pitch);
		double lookY = -MathHelper.sin(pitch);
		double lookZ = MathHelper.cos(yaw) * MathHelper.cos(pitch);
		double spread = rand.nextDouble() * 0.8D * (1 + speed);
		worldObj.spawnParticle("bubble", posX - lookX * 1.1D, posY - lookY + 0.25D, posZ - lookZ * 1.1D,
				(rand.nextFloat() - 0.5D) * spread, (rand.nextFloat() - 0.5D) * spread, (rand.nextFloat() - 0.5D) * spread);
	}

	@SideOnly(Side.CLIENT)
	private void updateRidingSound() {
		boolean isRidden = riddenByEntity != null && riddenByEntity == Minecraft.getMinecraft().thePlayer;
		if (isRidden && !playsRidingSound) {
			Minecraft.getMinecraft().getSoundHandler().playSound(new NautilusRidingSound(this, getSound("riding")));
		}
		playsRidingSound = isRidden;
	}

	@Override
	protected void updateAITick() {
		slowMotion.restore(this);
		if (angerTicks > 0 && (--angerTicks == 0 || !attacker.isEntityAlive())) {
			angerTicks = 0;
			attacker = null;
		}
		if (huntCooldown > 0) {
			huntCooldown--;
		}
		updateHome();
	}

	/**
	 * Tamed ones stay around the place where the player left them.
	 */
	private void updateHome() {
		if (getLeashed() || !isTamed()) {
			return;
		}
		if (riddenByEntity != null) {
			detachHome();
			return;
		}
		int radius = isSaddled() || isChild() ? SMALL_HOME_RADIUS : HOME_RADIUS;
		int x = MathHelper.floor_double(posX);
		int y = MathHelper.floor_double(posY);
		int z = MathHelper.floor_double(posZ);
		int range = radius + HOME_BUFFER;
		if (!hasHome() || func_110174_bM/*getMaximumHomeDistance*/() != radius || getHomePosition().getDistanceSquared(x, y, z) >= range * range) {
			setHomeArea(x, y, z, radius);
		}
	}

	/**
	 * Swims to the best of a few places, so this keeps it in its home.
	 */
	@Override
	public float getBlockPathWeight(int x, int y, int z) {
		if (!hasHome()) {
			return 0;
		}
		return Math.min((float) (func_110174_bM/*getMaximumHomeDistance*/() - Math.sqrt(getHomePosition().getDistanceSquared(x, y, z))), 0);
	}

	/* Movement */

	private double getSpeed() {
		return getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue();
	}

	@Override
	public boolean handleWaterMovement() {
		return inWater = AquaticMovement.touchWater(this, inWater, getSplashSound());
	}

	@Override
	public boolean isPushedByWater() {
		return false;
	}

	@Override
	public int getVerticalFaceSpeed() {
		return 1;
	}

	@Override
	public void moveEntityWithHeading(float strafe, float forward) {
		EntityPlayer pilot = getPilot();
		if (pilot == null) {
			if (isInWater()) {
				swim(0, worldObj.isRemote ? 0 : swimming.getVertical(), moveForward, getAIMoveSpeed());
			} else {
				super.moveEntityWithHeading(strafe, forward);
			}
		} else if (worldObj.isRemote) {
			// The server moves it, everything else would only make it shake
			AquaticMovement.updateLimbs(this, 4);
		} else {
			moveWithPilot(pilot);
		}
		slowMotion.remember(this);
	}

	private void moveWithPilot(EntityPlayer pilot) {
		rotationYaw += MathHelper.wrapAngleTo180_float(pilot.rotationYaw - rotationYaw) * RIDDEN_TURN_SPEED;
		rotationPitch = pilot.rotationPitch * 0.5F;
		renderYawOffset = rotationYawHead = rotationYaw;
		float vertical = 0;
		float forward = 0;
		if (pilot.moveForward != 0) {
			float direction = pilot.moveForward < 0 ? -0.5F : 1;
			forward = MathHelper.cos(pilot.rotationPitch * RADIANS) * direction;
			vertical = -MathHelper.sin(pilot.rotationPitch * RADIANS) * direction;
		}
		if (isInWater()) {
			swim(pilot.moveStrafing, vertical, forward, RIDDEN_ACCELERATION * (float) getSpeed());
		} else {
			setAIMoveSpeed(RIDDEN_LAND_ACCELERATION * (float) getSpeed());
			super.moveEntityWithHeading(pilot.moveStrafing, forward);
		}
		moveForward = 0;
	}

	private void swim(float strafe, float vertical, float forward, float acceleration) {
		float length = Math.max(MathHelper.sqrt_float(strafe * strafe + vertical * vertical + forward * forward), 1);
		moveFlying(strafe / length, forward / length, acceleration);
		motionY += vertical / length * acceleration;
		moveEntity(motionX, motionY, motionZ);
		motionX *= WATER_DRAG;
		motionY *= WATER_DRAG;
		motionZ *= WATER_DRAG;
		AquaticMovement.updateLimbs(this, 4);
	}

	/* Attacks */

	private int getHuntCooldown() {
		return MathHelper.getRandomIntegerInRange(rand, MIN_HUNT_COOLDOWN, MAX_HUNT_COOLDOWN);
	}

	/**
	 * Makes it hunt the next pufferfish that it sees.
	 */
	public void setHuntCooldown(int ticks) {
		huntCooldown = ticks;
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		if (!super.attackEntityFrom(source, amount)) {
			return false;
		}
		if (!worldObj.isRemote && source.getEntity() instanceof EntityLivingBase living && living != this && living != riddenByEntity && isAttackable(living)) {
			attacker = living;
			angerTicks = ANGER_TICKS;
		}
		return true;
	}

	private static boolean isAttackable(EntityLivingBase entity) {
		return entity.isEntityAlive() && !(entity instanceof EntityPlayer player && player.capabilities.disableDamage);
	}

	protected boolean isAngry() {
		return attacker != null;
	}

	@Override
	public boolean allowLeashing() {
		return !isAngry() && super.allowLeashing();
	}

	/* Drops and sounds */

	@Override
	protected Item getDropItem() {
		return null;
	}

	protected String getSound(String name) {
		return Reference.MCAssetVer + ":entity." + getSoundName() + "." + name;
	}

	private String getSoundForPlace(String name) {
		return getSound(isInsideOfMaterial(Material.water) ? name : name + "_land");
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
	}

	private class NautilusInventory extends InventoryBasic {

		private NautilusInventory() {
			super("Nautilus", false, 2);
		}

		@Override
		public String getInventoryName() {
			return getCommandSenderName();
		}

		@Override
		public boolean hasCustomInventoryName() {
			return true;
		}

		@Override
		public int getInventoryStackLimit() {
			return 1;
		}

		@Override
		public void markDirty() {
			super.markDirty();
			if (worldObj.isRemote) {
				return;
			}
			boolean hasSaddle = isSaddle(getStackInSlot(SADDLE_SLOT));
			if (hasSaddle != isSaddled()) {
				setMobFlag(FLAG_SADDLE, hasSaddle);
				if (hasSaddle && ticksExisted > 20) {
					playSound(Reference.MCAssetVer + (isInsideOfMaterial(Material.water) ? ":item.nautilus_saddle_underwater_equip" : ":item.nautilus_saddle_equip"), 1, 1);
				}
			}
			ItemStack stack = getStackInSlot(ARMOR_SLOT);
			ItemNautilusArmor.Tier armor = isArmor(stack) ? ItemNautilusArmor.Tier.byId(stack.getItemDamage()) : null;
			if (armor != getArmor()) {
				dataWatcher.updateObject(ARMOR, (byte) (armor == null ? 0 : armor.ordinal() + 1));
				updateKnockbackResistance(armor);
				if (armor != null && ticksExisted > 20) {
					playSound(Reference.MCAssetVer + ":item.armor.equip_nautilus", 1, 1);
				}
			}
		}

		private void updateKnockbackResistance(ItemNautilusArmor.Tier armor) {
			IAttributeInstance resistance = getEntityAttribute(SharedMonsterAttributes.knockbackResistance);
			AttributeModifier old = resistance.getModifier(ARMOR_MODIFIER);
			if (old != null) {
				resistance.removeModifier(old);
			}
			if (armor != null && armor.knockbackResistance > 0) {
				resistance.applyModifier(new AttributeModifier(ARMOR_MODIFIER, "Nautilus armor", armor.knockbackResistance, 0));
			}
		}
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

	/**
	 * Rams who has hurt it, and a pufferfish from time to time.
	 */
	private class ChargeTask extends EntityAIBase {

		private static final int COOLDOWN = 80;
		private static final double MAX_DISTANCE = 12;
		private static final double SIGHT_RANGE = 11;
		private static final float KNOCKBACK = 2;

		private EntityLivingBase target;
		private double startX, startY, startZ;
		private double speedX, speedY, speedZ;
		private int nextCharge;

		private ChargeTask() {
			setMutexBits(3);
		}

		@Override
		public boolean shouldExecute() {
			if (ticksExisted < nextCharge || isTamed() || isChild() || isInLove() || !isInWater()) {
				return false;
			}
			target = findTarget();
			if (target == null) {
				return false;
			}
			startX = posX;
			startY = posY;
			startZ = posZ;
			if (!canReach()) {
				nextCharge = ticksExisted + COOLDOWN;
				return false;
			}
			return true;
		}

		private EntityLivingBase findTarget() {
			if (attacker != null) {
				return isAttackable(attacker) && attacker.isInWater() && attacker.worldObj == worldObj ? attacker : null;
			}
			if (huntCooldown > 0) {
				return null;
			}
			huntCooldown = getHuntCooldown();
			return rand.nextBoolean() ? findPufferfish() : null;
		}

		@SuppressWarnings("unchecked")
		private EntityLivingBase findPufferfish() {
			EntityPufferfish nearest = null;
			for (EntityPufferfish fish : (List<EntityPufferfish>) worldObj.getEntitiesWithinAABB(EntityPufferfish.class, boundingBox.expand(SIGHT_RANGE, SIGHT_RANGE, SIGHT_RANGE))) {
				if (fish.isEntityAlive() && fish.isInWater() && getEntitySenses().canSee(fish) && (nearest == null || getDistanceSqToEntity(fish) < getDistanceSqToEntity(nearest))) {
					nearest = fish;
				}
			}
			return nearest;
		}

		private boolean canReach() {
			return isAttackable(target) && !isTamed() && getDistanceSq(startX, startY, startZ) < MAX_DISTANCE * MAX_DISTANCE
					&& getDistanceSqToEntity(target) < SIGHT_RANGE * SIGHT_RANGE && getEntitySenses().canSee(target);
		}

		@Override
		public boolean continueExecuting() {
			return target != null && canReach();
		}

		@Override
		public void startExecuting() {
			getNavigator().clearPathEntity();
			double x = target.posX - posX;
			double y = target.boundingBox.minY - boundingBox.minY;
			double z = target.posZ - posZ;
			double scale = getChargeSpeed() / Math.max(Math.sqrt(x * x + y * y + z * z), 1.0E-4D);
			speedX = x * scale;
			speedY = y * scale;
			speedZ = z * scale;
			playSound(getSound("dash"), 1, 1);
		}

		@Override
		public void resetTask() {
			target = null;
			nextCharge = ticksExisted + COOLDOWN;
		}

		@Override
		@SuppressWarnings("unchecked")
		public void updateTask() {
			faceEntity(target, 360, 360);
			renderYawOffset = rotationYawHead = rotationYaw;
			motionX = speedX;
			motionY = speedY;
			motionZ = speedZ;
			for (EntityLivingBase entity : (List<EntityLivingBase>) worldObj.getEntitiesWithinAABB(EntityLivingBase.class, boundingBox)) {
				if (entity != EntityAbstractNautilus.this && entity != riddenByEntity && isAttackable(entity)) {
					ram(entity);
					target = null;
					return;
				}
			}
		}

		private void ram(EntityLivingBase entity) {
			entity.attackEntityFrom(DamageSource.causeMobDamage(EntityAbstractNautilus.this), (float) getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue());
			double strength = MathHelper.clamp_double(getChargeSpeed() * getSpeed(), 0.2D, 2) * KNOCKBACK
					* (1 - entity.getEntityAttribute(SharedMonsterAttributes.knockbackResistance).getAttributeValue());
			if (strength > 0) {
				float yaw = rotationYaw * RADIANS;
				entity.motionX = entity.motionX / 2 - MathHelper.sin(yaw) * strength;
				entity.motionY = entity.onGround ? Math.min(0.4D, entity.motionY / 2 + strength) : entity.motionY;
				entity.motionZ = entity.motionZ / 2 + MathHelper.cos(yaw) * strength;
				entity.velocityChanged = true;
			}
			motionX *= 0.6D;
			motionZ *= 0.6D;
		}
	}
}
